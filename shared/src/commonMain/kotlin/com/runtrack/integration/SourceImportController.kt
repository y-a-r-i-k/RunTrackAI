package com.runtrack.integration

import com.runtrack.diary.DiaryController
import com.runtrack.domain.integration.FoundRuns
import com.runtrack.domain.integration.SourceProblem
import com.runtrack.domain.integration.SourceResult
import com.runtrack.domain.integration.WorkoutSource
import com.runtrack.domain.integration.looksLike
import com.runtrack.domain.integration.toFoundRuns
import com.runtrack.domain.model.Workout
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext

data class SourceImportState(
    /** null, пока пробежки не запрашивали. */
    val found: FoundRuns? = null,
    val selectedIds: Set<String> = emptySet(),
    val problem: SourceProblem? = null,
    val isBusy: Boolean = false,
) {
    /** Только те, которых ещё нет в дневнике. После сохранения пробежка сама исчезает из списка. */
    fun newRuns(diary: List<Workout>): List<Workout> {
        val savedIds = diary.map { it.id }.toSet()
        return found?.workouts.orEmpty().filterNot { it.id in savedIds }
    }
}

/** Переносит пробежки из внешнего источника в дневник: показать, дать выбрать, сохранить. */
class SourceImportController(
    private val source: WorkoutSource,
    private val diary: DiaryController,
    private val accountKey: String,
    private val timeZone: TimeZone = TimeZoneContext.System.currentTimeZone(),
    private val now: () -> Instant = { Clock.System.now() },
) {
    private val _state = MutableStateFlow(SourceImportState())
    val state: StateFlow<SourceImportState> = _state.asStateFlow()

    suspend fun load() = whenIdle {
        // Сверяемся со свежим дневником. Иначе уже добавленная пробежка показалась бы новой,
        // и повторное сохранение стёрло бы исправленные в ней тип и самочувствие
        diary.state.first { !it.isBusy }
        diary.refresh()
        // Причину показывает сам дневник
        if (diary.state.value.error != null) return@whenIdle

        when (val result = source.loadRuns(since = now() - HISTORY)) {
            is SourceResult.Success -> show(result.runs.toFoundRuns(accountKey, timeZone, now()))
            is SourceResult.Failure -> _state.update { it.copy(problem = result.problem) }
        }
    }

    private fun show(found: FoundRuns) {
        val workouts = diary.state.value.workouts
        // Похожие на уже записанные не отмечаем: лишний дубль заметить труднее, чем поставить галочку
        val selected = found.workouts.filter { run -> workouts.none { run.looksLike(it) } }
        _state.update { it.copy(found = found, selectedIds = selected.map { run -> run.id }.toSet()) }
    }

    fun toggle(id: String) {
        _state.update { if (it.isBusy) it else it.copy(selectedIds = if (id in it.selectedIds) it.selectedIds - id else it.selectedIds + id) }
    }

    /** true, если сохранились все выбранные. Причину неудачи показывает дневник. */
    suspend fun addSelected(): Boolean {
        whenIdle {
            val state = _state.value
            diary.saveAll(state.newRuns(diary.state.value.workouts).filter { it.id in state.selectedIds })
        }
        val saved = diary.state.value.workouts.map { it.id }.toSet()
        return saved.containsAll(_state.value.selectedIds)
    }

    /** Второе нажатие, пока идёт первое, ничего не делает. */
    private suspend fun whenIdle(action: suspend () -> Unit) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, problem = null) }
        try {
            action()
        } finally {
            _state.update { it.copy(isBusy = false) }
        }
    }

    companion object {
        /** Более старые записи Health Connect без отдельного разрешения не отдаёт. */
        val HISTORY = 30.days
    }
}
