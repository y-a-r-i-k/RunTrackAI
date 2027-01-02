package com.runtrack.domain.analysis

import com.runtrack.diary.GatewayResult
import com.runtrack.i18n.Language
import kotlinx.serialization.Serializable

/**
 * Порт ИИ: объясняет готовые цифры словами.
 * Сейчас за ним стоит Ollama, позже могут встать модель на устройстве или облако: ядро об этом не узнает.
 */
interface TrainingAnalyst {
    suspend fun explain(facts: TrainingFacts, language: Language): GatewayResult<TrainingAnalysis>
}

/** Объяснение из трёх коротких частей. Сервер показывает его, только если все числа в нём настоящие. */
@Serializable
data class TrainingAnalysis(
    /** Что получилось. */
    val summary: String,
    /** Что было с темпом. */
    val pace: String,
    /** На что обратить внимание дальше. */
    val attention: String,
)
