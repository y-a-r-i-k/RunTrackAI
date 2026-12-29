package com.runtrack.i18n

import com.runtrack.domain.model.WORKOUT_DISTANCE_METERS
import com.runtrack.domain.model.WORKOUT_YEARS
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

// Готовых форматов по языку в общем коде Kotlin нет: java.util.Locale есть только на JVM и Android

/** Как записывают дату: «29.12.2026», «29/12/2026», «29-12-2026» или «2026-12-29». */
internal enum class DateStyle(val separator: Char, val isYearFirst: Boolean = false) {
    DOTS('.'),
    SLASHES('/'),
    DASHES('-'),
    ISO('-', isYearFirst = true),
}

private val ENGLISH_MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
private val DATE_NUMBERS = Regex("""(\d{1,4})[./-](\d{1,2})[./-](\d{1,4})""")
private val KILOMETERS = Regex("""(\d{1,4})(?:[.,](\d{1,3}))?""")

/** Полная дата. В таком же виде её принимает [parseDate]. */
fun Language.formatDate(date: LocalDate): String {
    val day = date.day.twoDigits()
    val month = date.month.number.twoDigits()
    val year = date.year.toString().padStart(4, '0')
    val parts = if (dateStyle.isYearFirst) listOf(year, month, day) else listOf(day, month, year)
    return parts.joinToString(dateStyle.separator.toString())
}

/** День и месяц для графиков: «28.12». Там, где порядок чисел спорный, месяц словом: «Dec 28». */
fun Language.formatDayAndMonth(date: LocalDate): String =
    if (dateStyle.isYearFirst) {
        "${ENGLISH_MONTHS[date.month.number - 1]} ${date.day}"
    } else {
        "${date.day.twoDigits()}${dateStyle.separator}${date.month.number.twoDigits()}"
    }

/** null, если такой даты нет или она записана не в том порядке, который принят в языке. */
internal fun Language.parseDate(text: String): LocalDate? {
    val (first, month, last) = DATE_NUMBERS.matchEntire(text.trim())?.destructured ?: return null
    val (day, year) = if (dateStyle.isYearFirst) last to first else first to last
    if (day.length > 2 || year.length != 4) return null
    return try {
        LocalDate(year.toInt(), month.toInt(), day.toInt()).takeIf { it.year in WORKOUT_YEARS }
    } catch (_: IllegalArgumentException) {
        // Например, 31.02.2026
        null
    }
}

/** 10500 → «10,5» или «10.5». Метры не округляем, иначе простое открытие формы меняло бы дистанцию. */
fun Language.formatKilometers(meters: Long): String {
    val fraction = (meters % 1000).toString().padStart(3, '0').trimEnd('0')
    return if (fraction.isEmpty()) "${meters / 1000}" else "${meters / 1000}$decimalSeparator$fraction"
}

/** 8240 → «8,2» или «8.2»: одна цифра после разделителя, для итогов. */
fun Language.formatRoundedKilometers(meters: Long): String {
    val hundredsOfMeters = (meters + 50) / 100
    return "${hundredsOfMeters / 10}$decimalSeparator${hundredsOfMeters % 10}"
}

/** Точку и запятую принимаем в любом языке: перепутать с чем-то другим их здесь нельзя. */
internal fun parseKilometers(text: String): Int? {
    val (whole, fraction) = KILOMETERS.matchEntire(text.trim())?.destructured ?: return null
    return (whole.toInt() * 1000 + fraction.padEnd(3, '0').toInt()).takeIf { it in WORKOUT_DISTANCE_METERS }
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')
