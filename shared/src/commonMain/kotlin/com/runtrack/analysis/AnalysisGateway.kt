package com.runtrack.analysis

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.analysis.TrainingAnalysis

/** Порт к серверу для ИИ-анализа. */
interface AnalysisGateway {
    /** Подключён ли ИИ на сервере. */
    suspend fun checkAvailable(): GatewayResult<Unit>

    suspend fun explain(request: AnalysisRequest): GatewayResult<TrainingAnalysis>
}
