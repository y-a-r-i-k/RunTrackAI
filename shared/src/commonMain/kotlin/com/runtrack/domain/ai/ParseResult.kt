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
    data class Success(
        val workout: Workout,
        /** null, если фразу разобрали правила, а не ИИ. */
        val aiNote: AiNote? = null,
    ) : ParseResult

    @Serializable
    @SerialName("failure")
    data class Failure(val reason: AppError) : ParseResult
}

/** Говорит бегуну, что фразу разобрал ИИ и проверить её нужно внимательнее. */
@Serializable
data class AiNote(
    /** Числа из фразы, которые в тренировку не вошли, например пульс. Молча терять их нельзя. */
    val unusedNumbers: List<String> = emptyList(),
)
