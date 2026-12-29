package com.runtrack.diary

import com.runtrack.domain.model.WORKOUT_DISTANCE_METERS
import com.runtrack.domain.model.WORKOUT_DURATION_SEC
import com.runtrack.domain.model.WORKOUT_YEARS
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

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
    val type: WorkoutType = source.type,
    val feeling: Int? = source.feeling,
    val date: String = formatDate(source.date),
    val distance: String = formatKilometers(source.distanceMeters.toLong()),
    val duration: String = formatClock(source.durationSec),
) {
    /** У серий дистанцию и время считает код по отрезкам. Правка вручную разошлась бы с ними. */
    val hasFixedTotals: Boolean get() = source.segments.isNotEmpty()

    val dateProblem: String? get() = if (parseDate(date) == null) "Например: 29.12.2026" else null
    val distanceProblem: String? get() = if (parseKilometers(distance) == null) "Например: 10,5" else null
    val durationProblem: String? get() = if (parseClock(duration) == null) "Например: 55:30 или 1:05:00" else null

    /** null, если какое-то поле заполнено неверно. */
    fun toWorkout(): Workout? {
        val newDate = parseDate(date) ?: return null
        val newDistance = parseKilometers(distance) ?: return null
        val newDuration = parseClock(duration) ?: return null
        return source.copy(
            type = type,
            feeling = feeling,
            date = newDate,
            distanceMeters = newDistance,
            durationSec = newDuration,
        )
    }

    companion object {
        /** Длиннее не бывает ни одно верное значение. */
        const val MAX_FIELD_LENGTH = 10
    }
}

private val DATE = Regex("""(\d{1,2})\.(\d{1,2})\.(\d{4})""")
private val KILOMETERS = Regex("""(\d{1,4})(?:[.,](\d{1,3}))?""")
private val CLOCK = Regex("""(?:(\d{1,3}):([0-5]\d)|(\d{1,3})):([0-5]\d)""")

/** «29.12.2026». */
fun formatDate(date: LocalDate): String =
    "${date.day.twoDigits()}.${date.month.number.twoDigits()}.${date.year.toString().padStart(4, '0')}"

/** 10500 → «10,5». Метры не округляем, иначе простое открытие формы меняло бы дистанцию. */
fun formatKilometers(meters: Long): String {
    val fraction = (meters % 1000).toString().padStart(3, '0').trimEnd('0')
    return if (fraction.isEmpty()) "${meters / 1000}" else "${meters / 1000},$fraction"
}

/** 3330 → «55:30», 3900 → «1:05:00». */
internal fun formatClock(totalSec: Int): String {
    val hours = totalSec / 3600
    val minutes = totalSec / 60 % 60
    val seconds = (totalSec % 60).twoDigits()
    return if (hours > 0) "$hours:${minutes.twoDigits()}:$seconds" else "$minutes:$seconds"
}

internal fun parseDate(text: String): LocalDate? {
    val (day, month, year) = DATE.matchEntire(text.trim())?.destructured ?: return null
    return try {
        LocalDate(year.toInt(), month.toInt(), day.toInt()).takeIf { it.year in WORKOUT_YEARS }
    } catch (_: IllegalArgumentException) {
        // Например, 31.02.2026
        null
    }
}

internal fun parseKilometers(text: String): Int? {
    val (whole, fraction) = KILOMETERS.matchEntire(text.trim())?.destructured ?: return null
    return (whole.toInt() * 1000 + fraction.padEnd(3, '0').toInt()).takeIf { it in WORKOUT_DISTANCE_METERS }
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
