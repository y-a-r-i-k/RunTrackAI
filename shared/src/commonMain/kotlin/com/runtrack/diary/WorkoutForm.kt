package com.runtrack.diary

import com.runtrack.domain.ai.AiNote
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.WORKOUT_DURATION_SEC
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.i18n.Language
import com.runtrack.i18n.formatDate
import com.runtrack.i18n.formatExactDistance
import com.runtrack.i18n.parseDate
import com.runtrack.i18n.parseDistance

/**
 * Тренировка, которую бегун проверяет или исправляет.
 *
 * Поля хранятся текстом: пока человек печатает, там бывает «10,» или «5:», и это ещё не ошибка модели.
 * Настоящий [Workout] получается только из правильно заполненной формы.
 */
data class WorkoutForm(
    val source: Workout,
    /** false, если тренировка только что разобрана из фразы или файла. */
    val isSaved: Boolean,
    /** На каком языке записаны дата и дистанция. Не меняется, пока форма открыта, чтобы не портить набранное. */
    val language: Language,
    /** В чём записана дистанция. Тоже не меняется, пока форма открыта. */
    val unit: DistanceUnit,
    val type: WorkoutType = source.type,
    val feeling: Int? = source.feeling,
    val date: String = language.formatDate(source.date),
    val distance: String = source.distanceText(language, unit),
    val duration: String = formatClock(source.durationSec),
    /** null, если черновик составил не ИИ. */
    val aiNote: AiNote? = null,
) {
    /** У серий дистанцию и время считает код по отрезкам. Правка вручную разошлась бы с ними. */
    val hasFixedTotals: Boolean get() = source.segments.isNotEmpty()

    val isDateValid: Boolean get() = language.parseDate(date) != null
    val isDistanceValid: Boolean get() = distanceMeters() != null
    val isDurationValid: Boolean get() = parseClock(duration) != null

    /** null, если какое-то поле заполнено неверно. */
    fun toWorkout(): Workout? {
        val newDate = language.parseDate(date) ?: return null
        val newDistance = distanceMeters() ?: return null
        val newDuration = parseClock(duration) ?: return null
        return source.copy(
            type = type,
            feeling = feeling,
            date = newDate,
            distanceMeters = newDistance,
            durationSec = newDuration,
        )
    }

    /** Поле не трогали, значит дистанция прежняя: пересчёт в мили и обратно сдвинул бы её на метр. */
    private fun distanceMeters(): Int? =
        if (distance == source.distanceText(language, unit)) source.distanceMeters else parseDistance(distance, unit)

    companion object {
        /** Длиннее не бывает ни одно верное значение. */
        const val MAX_FIELD_LENGTH = 10
    }
}

private fun Workout.distanceText(language: Language, unit: DistanceUnit): String =
    language.formatExactDistance(distanceMeters.toLong(), unit)

private val CLOCK = Regex("""(?:(\d{1,3}):([0-5]\d)|(\d{1,3})):([0-5]\d)""")

/** 3330 → «55:30», 3900 → «1:05:00». */
internal fun formatClock(totalSec: Int): String {
    val hours = totalSec / 3600
    val minutes = totalSec / 60 % 60
    val seconds = (totalSec % 60).twoDigits()
    return if (hours > 0) "$hours:${minutes.twoDigits()}:$seconds" else "$minutes:$seconds"
}

internal fun parseClock(text: String): Int? {
    val (hours, minutesAfterHours, minutes, seconds) = CLOCK.matchEntire(text.trim())?.destructured ?: return null
    val total = if (hours.isEmpty()) {
        minutes.toInt() * 60 + seconds.toInt()
    } else {
        hours.toInt() * 3600 + minutesAfterHours.toInt() * 60 + seconds.toInt()
    }
    return total.takeIf { it in WORKOUT_DURATION_SEC }
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')
