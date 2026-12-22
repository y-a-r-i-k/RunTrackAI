package com.runtrack.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class Workout(
    val id: String,
    val date: LocalDate,
    val type: WorkoutType,
    val distanceMeters: Int,
    val durationSec: Int,
    val segments: List<Segment> = emptyList(),
    /** Самочувствие от 1 (тяжело) до 5 (легко). null, если бегун его не указал. */
    val feeling: Int? = null,
) {
    // Проверка живёт в модели, чтобы неверные данные не прошли ни из HTTP-запроса, ни из ответа LLM
    init {
        require(distanceMeters > 0) { "Дистанция должна быть больше нуля" }
        require(durationSec > 0) { "Время должно быть больше нуля" }
        require(feeling == null || feeling in 1..5) { "Самочувствие должно быть от 1 до 5" }
    }
}

enum class WorkoutType { EASY, LONG, INTERVALS, TEMPO, RACE }
