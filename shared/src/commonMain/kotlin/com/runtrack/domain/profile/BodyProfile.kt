package com.runtrack.domain.profile

import kotlinx.serialization.Serializable

@Serializable
enum class Gender { MALE, FEMALE }

/** Параметры бегуна из личного кабинета. Всё по желанию: null значит, что бегун это не указал. */
@Serializable
data class BodyProfile(
    val gender: Gender? = null,
    val heightCm: Int? = null,
    /** В граммах, чтобы хранить 72,5 кг целым числом. */
    val weightGrams: Int? = null,
    /** Своя длина шага. Без неё шаги считаются по росту и темпу. */
    val stepLengthCm: Int? = null,
) {
    // Как и в Workout: проверка в модели не пропустит неверные данные и в обход экрана
    init {
        require(heightCm == null || heightCm in HEIGHT_CM) { "Недопустимый рост" }
        require(weightGrams == null || weightGrams in WEIGHT_GRAMS) { "Недопустимый вес" }
        require(stepLengthCm == null || stepLengthCm in STEP_LENGTH_CM) { "Недопустимая длина шага" }
    }

    companion object {
        val HEIGHT_CM = 100..250
        val WEIGHT_GRAMS = 20_000..300_000
        val STEP_LENGTH_CM = 30..250
    }
}
