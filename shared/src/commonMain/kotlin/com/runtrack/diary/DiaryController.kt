package com.runtrack.diary

import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.MAX_GPX_BYTES
import com.runtrack.domain.gpx.PickedFile
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.gpx.toWorkout
import com.runtrack.domain.gpx.unsupportedFormatReason
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.plan.ResultPhrase
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.domain.plan.completePhrase
import com.runtrack.domain.plan.phraseExample
import com.runtrack.domain.plan.withPlan
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import com.runtrack.network.ParseRequest
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext

/** Логика экрана дневника. Не знает ни о Compose, ни о HTTP, поэтому проверяется обычными тестами. */
class DiaryController(
    private val gateway: WorkoutGateway,
    /** Функции, а не значения: язык и единицы меняют, пока приложение открыто. */
    private val language: () -> Language,
    private val unit: () -> DistanceUnit,
    private val timeZone: TimeZone = TimeZoneContext.System.currentTimeZone(),
) {

    private val _state = MutableStateFlow(DiaryState())
    val state: StateFlow<DiaryState> = _state.asStateFlow()

    fun onTextChange(text: String) {
        // Черновик относился к старой фразе, показывать его рядом с новой было бы обманом
        _state.update { it.copy(text = text.take(ParseRequest.MAX_LENGTH), draft = null, error = null) }
    }

    fun discardDraft() {
        _state.update { it.copy(draft = null) }
    }

    suspend fun refresh() = whenIdle {
        when (val result = gateway.loadAll()) {
            is GatewayResult.Success -> _state.update { it.copy(workouts = result.value) }
            is GatewayResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
    }

    suspend fun parse() = whenIdle {
        val plan = _state.value.plan
        val result = if (plan == null) gateway.parse(_state.value.text, language()) else parseResult(_state.value.text, plan)
        when (result) {
            is ParseResult.Success -> _state.update { it.copy(draft = WorkoutForm(result.workout, isSaved = false, language(), unit(), aiNote = result.aiNote)) }
            is ParseResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
    }

    /** Разбирает результат по плану. Парсер о плане не знает, поэтому длину отрезка подставляем до него. */
    private suspend fun parseResult(text: String, plan: WorkoutPlan): ParseResult =
        when (val phrase = plan.completePhrase(text, language())) {
            is ResultPhrase.Problem -> ParseResult.Failure(phrase.reason)
            // Дополненная фраза длиннее введённой, а сервер принимает ограниченную
            is ResultPhrase.Ready -> if (phrase.text.length > ParseRequest.MAX_LENGTH) {
                ParseResult.Failure(AppError.PhraseTooLong)
            } else when (val result = gateway.parse(phrase.text, language())) {
                is ParseResult.Success -> result.workout.withPlan(plan, phrase.hasRest)
                    ?.let { result.copy(workout = it) }
                    ?: ParseResult.Failure(AppError.PlanSeriesNeeded(plan.phraseExample()))
                is ParseResult.Failure -> result
            }
        }

    /** Следующая фраза будет результатом этого плана. */
    fun startResult(plan: WorkoutPlan) {
        _state.update { if (it.isBusy) it else it.copy(plan = plan, draft = null, error = null) }
    }

    fun cancelResult() {
        // Черновик сравнивали с планом, без плана он уже другой
        _state.update { if (it.isBusy) it else it.copy(plan = null, draft = null, error = null) }
    }

    fun onDraftChange(form: WorkoutForm) {
        // Пока форма сохраняется, менять её поздно: на сервер уже ушли прежние значения
        _state.update { if (it.isBusy || it.draft == null) it else it.copy(draft = form) }
    }

    /** Открывает сохранённую тренировку для правки. */
    fun edit(workout: Workout) {
        _state.update { if (it.isBusy) it else it.copy(draft = WorkoutForm(workout, isSaved = true, language(), unit()), error = null) }
    }

    suspend fun delete(workout: Workout) = whenIdle {
        when (val result = gateway.delete(workout.id)) {
            is GatewayResult.Success -> _state.update { state ->
                state.copy(
                    workouts = state.workouts.filterNot { it.id == workout.id },
                    // Иначе открытая правка вернула бы удалённую тренировку
                    draft = state.draft?.takeUnless { it.source.id == workout.id },
                )
            }
            is GatewayResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
    }

    suspend fun importFile(file: PickedFile) = whenIdle {
        // Черновик от прошлого файла или фразы убираем, чтобы не принять его за новый.
        // План тоже: в файле только итоги, сравнивать по отрезкам нечего
        _state.update { it.copy(draft = null, plan = null) }
        when (val result = file.send()) {
            is GpxImportResult.Success -> _state.update { it.copy(draft = WorkoutForm(result.run.toWorkout(timeZone), isSaved = false, language(), unit())) }
            is GpxImportResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
    }

    private suspend fun PickedFile.send(): GpxImportResult {
        // Быстрый отказ до отправки. Это только удобство: переименованный файл сюда пройдёт,
        // поэтому содержимое проверяет сервер
        val format = TrackFormat.fromFileName(name) ?: return GpxImportResult.Failure(unsupportedFormatReason())
        if (sizeBytes != null && sizeBytes > MAX_GPX_BYTES) return GpxImportResult.Failure(AppError.FileTooLarge)
        val bytes = try {
            readBytes()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            // Файл могли удалить или перенести между выбором и чтением
            return GpxImportResult.Failure(AppError.FileUnreadable)
        }
        // Размер могли не назвать или назвать неверно
        if (bytes.size > MAX_GPX_BYTES) return GpxImportResult.Failure(AppError.FileTooLarge)
        return gateway.importTrack(format, bytes)
    }

    suspend fun saveDraft() = whenIdle {
        val form = _state.value.draft ?: return@whenIdle
        val workout = form.toWorkout() ?: return@whenIdle
        when (val result = gateway.save(workout)) {
            is GatewayResult.Success -> _state.update { state ->
                state.copy(
                    workouts = state.workouts.withSaved(result.value),
                    // После правки старой тренировки начатая фраза ещё пригодится
                    text = if (form.isSaved) state.text else "",
                    plan = if (form.isSaved) state.plan else null,
                    draft = null,
                )
            }
            // Черновик остаётся: после сбоя сети не нужно вводить фразу заново
            is GatewayResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
    }

    /** Сохраняет несколько готовых тренировок. После ошибки останавливается, а уже сохранённые остаются в дневнике. */
    suspend fun saveAll(workouts: List<Workout>) = whenIdle {
        for (workout in workouts) {
            when (val result = gateway.save(workout)) {
                is GatewayResult.Success -> _state.update { it.copy(workouts = it.workouts.withSaved(result.value)) }
                is GatewayResult.Failure -> {
                    _state.update { it.copy(error = result.reason) }
                    return@whenIdle
                }
            }
        }
    }

    /** Порядок как на сервере: новая первой в своём дне, исправленная на прежнем месте. */
    private fun List<Workout>.withSaved(saved: Workout): List<Workout> {
        val updated = if (any { it.id == saved.id }) map { if (it.id == saved.id) saved else it } else listOf(saved) + this
        // sortedByDescending не меняет порядок равных
        return updated.sortedByDescending { it.date }
    }

    /** Одновременно выполняется только один запрос. */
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
