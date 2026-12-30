package com.runtrack.domain.model

import com.runtrack.domain.plan.WorkoutPlan
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

// Не внутри класса: закрытый companion object мешает kotlinx.serialization найти сериализатор
private val WORKOUT_ID = Regex("[A-Za-z0-9_-]{1,64}")

// Общие для модели и формы ввода, чтобы форма не пропустила то, что модель отклонит
val WORKOUT_YEARS = 1970..2100
val WORKOUT_DISTANCE_METERS = 1..1_000_000
val WORKOUT_DURATION_SEC = 1..2_592_000

/** id приходит и отдельно от тренировки, в адресе запроса на удаление, поэтому проверка общая. */
fun isWorkoutId(id: String): Boolean = WORKOUT_ID.matches(id)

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
    /** План, по которому бежали. null, если тренировку записали без плана. */
    val plan: WorkoutPlan? = null,
) {
    // Проверка живёт в модели, чтобы неверные данные не прошли ни из HTTP-запроса, ни из ответа LLM
    init {
        // id приходит от клиента, поэтому разрешаем только безопасные символы
        require(isWorkoutId(id)) { "Недопустимый id тренировки" }
        require(date.year in WORKOUT_YEARS) { "Недопустимая дата тренировки" }
        require(distanceMeters in WORKOUT_DISTANCE_METERS) { "Дистанция должна быть от 1 м до 1000 км" }
        require(durationSec in WORKOUT_DURATION_SEC) { "Время должно быть от 1 секунды до 30 суток" }
        require(segments.size <= 50) { "В тренировке может быть не больше 50 серий" }
        require(feeling == null || feeling in 1..5) { "Самочувствие должно быть от 1 до 5" }
    }
}

enum class WorkoutType { EASY, LONG, INTERVALS, TEMPO, RACE }
