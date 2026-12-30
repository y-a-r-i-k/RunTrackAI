package com.runtrack.diary

import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.MAX_GPX_BYTES
import com.runtrack.domain.gpx.PickedFile
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.gpx.toWorkout
import com.runtrack.domain.gpx.unsupportedFormatReason
import com.runtrack.domain.model.WorkoutType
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
        when (val result = gateway.parse(_state.value.text)) {
            is ParseResult.Success -> _state.update { it.copy(draft = result.workout) }
            is ParseResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
    }

    /** Файл не знает, лёгкая это была пробежка или темповая, поэтому тип выбирает бегун. */
    fun onDraftTypeChange(type: WorkoutType) {
        _state.update { it.copy(draft = it.draft?.copy(type = type)) }
    }

    suspend fun importFile(file: PickedFile) = whenIdle {
        // Черновик от прошлого файла или фразы убираем, чтобы не принять его за новый
        _state.update { it.copy(draft = null) }
        when (val result = file.send()) {
            is GpxImportResult.Success -> _state.update { it.copy(draft = result.run.toWorkout(timeZone)) }
            is GpxImportResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
    }

    private suspend fun PickedFile.send(): GpxImportResult {
        // Быстрый отказ до отправки. Это только удобство: переименованный файл сюда пройдёт,
        // поэтому содержимое проверяет сервер
        val format = TrackFormat.fromFileName(name) ?: return GpxImportResult.Failure(unsupportedFormatReason())
        if (sizeBytes > MAX_GPX_BYTES) return GpxImportResult.Failure("Файл больше 10 МБ")
        val bytes = try {
            readBytes()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            // Файл могли удалить или перенести между выбором и чтением
            return GpxImportResult.Failure("Не получилось прочитать файл")
        }
        return gateway.importTrack(format, bytes)
    }

    suspend fun saveDraft() = whenIdle {
        val draft = _state.value.draft ?: return@whenIdle
        when (val result = gateway.save(draft)) {
            is GatewayResult.Success -> _state.update { state ->
                state.copy(
                    // Новая идёт первой и среди тренировок того же дня: sortedByDescending не меняет порядок равных
                    workouts = (listOf(result.value) + state.workouts).sortedByDescending { it.date },
                    text = "",
                    draft = null,
                )
            }
            // Черновик остаётся: после сбоя сети не нужно вводить фразу заново
            is GatewayResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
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
