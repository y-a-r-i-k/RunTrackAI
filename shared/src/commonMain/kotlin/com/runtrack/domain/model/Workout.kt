package com.runtrack.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

// Не внутри класса: закрытый companion object мешает kotlinx.serialization найти сериализатор
private val WORKOUT_ID = Regex("[A-Za-z0-9_-]{1,64}")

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
        // id приходит от клиента, поэтому разрешаем только безопасные символы
        require(WORKOUT_ID.matches(id)) { "Недопустимый id тренировки" }
        require(date.year in 1970..2100) { "Недопустимая дата тренировки" }
        require(distanceMeters in 1..1_000_000) { "Дистанция должна быть от 1 м до 1000 км" }
        require(durationSec in 1..2_592_000) { "Время должно быть от 1 секунды до 30 суток" }
        require(segments.size <= 50) { "В тренировке может быть не больше 50 серий" }
        require(feeling == null || feeling in 1..5) { "Самочувствие должно быть от 1 до 5" }
    }
}

enum class WorkoutType { EASY, LONG, INTERVALS, TEMPO, RACE }
