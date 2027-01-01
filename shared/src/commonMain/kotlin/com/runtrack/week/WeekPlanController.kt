package com.runtrack.week

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.week.PlannedWorkout
import com.runtrack.domain.week.WeekPlan
import com.runtrack.domain.week.weekOf
import com.runtrack.domain.week.weekPlan
import com.runtrack.error.AppError
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateRange

data class WeekPlanState(
    val week: LocalDateRange,
    /** null, пока план не загрузился: пустая неделя и неизвестная это не одно и то же. */
    val workouts: List<PlannedWorkout>? = null,
    val error: AppError? = null,
    val isBusy: Boolean = false,
) {
    // Вычисляем, а не храним: так дни не разойдутся со списком
    val plan: WeekPlan? get() = workouts?.let { weekPlan(week, it) }
}

/** Логика плана на неделю. Устроена как GoalsController: не знает ни о Compose, ни о HTTP. */
class WeekPlanController(
    private val gateway: WeekPlanGateway,
    /** Функция, а не значение: приложение может быть открыто и после полуночи. */
    private val today: () -> LocalDate,
) {

    private val _state = MutableStateFlow(WeekPlanState(weekOf(today())))
    val state: StateFlow<WeekPlanState> = _state.asStateFlow()

    /** Показывает неделю, в которую попадает [date]. */
    suspend fun showWeek(date: LocalDate) = whenIdle {
        // Прошлую неделю убираем сразу, иначе её тренировки на миг оказались бы под новыми датами
        _state.update { it.copy(week = weekOf(date), workouts = null) }
        load()
    }

    suspend fun refresh() = whenIdle { load() }

    suspend fun add(template: WorkoutTemplate, day: LocalDate) =
        save(PlannedWorkout(Uuid.random().toString(), day, template.id, template.title))

    suspend fun setDone(workout: PlannedWorkout, isDone: Boolean) {
        if (!isDone || workout.canBeDone(today())) save(workout.copy(isDone = isDone))
    }

    suspend fun move(workout: PlannedWorkout, day: LocalDate) = save(workout.movedTo(day, today()))

    suspend fun remove(workout: PlannedWorkout) = whenIdle {
        gateway.delete(workout.id).applyTo { workouts, _ -> workouts.filterNot { it.id == workout.id } }
    }

    private suspend fun save(workout: PlannedWorkout) = whenIdle {
        gateway.save(workout).applyTo { workouts, saved ->
            if (workouts.any { it.id == saved.id }) workouts.map { if (it.id == saved.id) saved else it } else workouts + saved
        }
    }

    private suspend fun load() = gateway.loadWeek(_state.value.week.start).applyTo { _, loaded -> loaded }

    /** Меняет план только после ответа сервера: отметка на экране значит, что она действительно сохранена. */
    private fun <T> GatewayResult<T>.applyTo(change: (List<PlannedWorkout>, T) -> List<PlannedWorkout>) = when (this) {
        is GatewayResult.Success -> _state.update { it.copy(workouts = change(it.workouts.orEmpty(), value)) }
        is GatewayResult.Failure -> _state.update { it.copy(error = reason) }
    }

    /** Одновременно выполняется только один запрос: двойное нажатие не добавит тренировку дважды. */
    private suspend fun whenIdle(action: suspend () -> Unit) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, error = null) }
        try {
            action()
        } finally {
            _state.update { it.copy(isBusy = false) }
        }
    }
}
