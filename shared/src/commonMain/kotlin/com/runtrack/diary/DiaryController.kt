package com.runtrack.diary

import com.runtrack.domain.ai.ParseResult
import com.runtrack.network.ParseRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Логика экрана дневника. Не знает ни о Compose, ни о HTTP, поэтому проверяется обычными тестами. */
class DiaryController(private val gateway: WorkoutGateway) {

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
