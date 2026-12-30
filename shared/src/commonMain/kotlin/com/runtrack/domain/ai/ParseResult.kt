package com.runtrack.domain.ai

import com.runtrack.domain.model.Workout
import com.runtrack.error.AppError
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Результат разбора. Неудача здесь обычная ситуация, а не авария,
 * поэтому это значение, а не исключение: when заставит обработать оба случая.
 */
@Serializable
sealed interface ParseResult {
    @Serializable
    @SerialName("success")
    data class Success(val workout: Workout) : ParseResult

    @Serializable
    @SerialName("failure")
    data class Failure(val reason: AppError) : ParseResult
}
