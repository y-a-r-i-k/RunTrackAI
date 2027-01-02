package com.runtrack.analysis

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.analysis.TrainingAnalysis
import com.runtrack.domain.model.Workout
import com.runtrack.error.AppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * К чему относится ответ ИИ. Дневник входит сюда целиком: стоит изменить тренировку, язык или единицы,
 * и ключ станет другим. Поэтому устаревший текст сам исчезает с экрана, следить за этим отдельно не нужно.
 */
data class AnalysisKey(val request: AnalysisRequest, val diary: List<Workout>)

sealed interface AnalysisStatus {
    data object InProgress : AnalysisStatus
    data class Ready(val analysis: TrainingAnalysis) : AnalysisStatus
    data class Failed(val reason: AppError) : AnalysisStatus
}

data class AnalysisState(
    /** false, пока сервер не подтвердил, что ИИ подключён: без него кнопку не показываем. */
    val isAvailable: Boolean = false,
    val answers: Map<AnalysisKey, AnalysisStatus> = emptyMap(),
) {
    /** Модель на сервере одна, поэтому второй вопрос ждёт ответа на первый. */
    val isBusy: Boolean get() = AnalysisStatus.InProgress in answers.values
}

/** Логика ИИ-анализа. Как и остальные контроллеры, не знает ни о Compose, ни о HTTP. */
class AnalysisController(private val gateway: AnalysisGateway) {

    private val _state = MutableStateFlow(AnalysisState())
    val state: StateFlow<AnalysisState> = _state.asStateFlow()

    suspend fun check() {
        val result = gateway.checkAvailable()
        // Нет связи ещё не значит, что ИИ отключили: в этом случае оставляем как было
        when {
            result is GatewayResult.Success -> _state.update { it.copy(isAvailable = true) }
            result == GatewayResult.Failure(AppError.AnalysisNotConfigured) -> _state.update { it.copy(isAvailable = false) }
        }
    }

    suspend fun explain(key: AnalysisKey) {
        if (_state.value.isBusy) return
        // Ответы о прежнем дневнике больше не понадобятся, а память занимают
        _state.update { state -> state.copy(answers = state.answers.filterKeys { it.diary == key.diary } + (key to AnalysisStatus.InProgress)) }
        var status: AnalysisStatus? = null
        try {
            status = when (val result = gateway.explain(key.request)) {
                is GatewayResult.Success -> AnalysisStatus.Ready(result.value)
                is GatewayResult.Failure -> AnalysisStatus.Failed(result.reason)
            }
        } finally {
            // При отмене ответа нет, и запись убираем: иначе ожидание не закончилось бы никогда
            val answer = status
            _state.update { it.copy(answers = if (answer == null) it.answers - key else it.answers + (key to answer)) }
        }
    }
}
