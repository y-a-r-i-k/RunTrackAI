package com.runtrack.app

import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.domain.statistics.WeekStatistics
import kotlin.math.absoluteValue
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

internal fun StatisticsPeriod.title(): String = when (this) {
    StatisticsPeriod.MONTH -> "4 недели"
    StatisticsPeriod.QUARTER -> "12 недель"
    StatisticsPeriod.HALF_YEAR -> "26 недель"
}

/** 45 000 → «12 ч 30 мин». Секунды в сумме за недели только мешают. */
internal fun formatHours(totalSec: Long): String {
    val minutes = (totalSec + 30) / 60
    return if (minutes < 60) "$minutes мин" else "${minutes / 60} ч ${minutes % 60} мин"
}

/** 330 → «5:30». Без часов: темп всегда читают в минутах на километр. */
internal fun formatPace(secPerKm: Long): String = "${secPerKm / 60}:${(secPerKm % 60).toString().padStart(2, '0')}"

/** 28 декабря → «28.12». */
internal fun LocalDate.dayAndMonth(): String = "${day.twoDigits()}.${month.number.twoDigits()}"

/** «28.12–03.01». */
internal fun WeekStatistics.dates(): String = "${monday.dayAndMonth()}–${sunday.dayAndMonth()}"

/** Изменение объёма словами, чтобы смысл не держался на одном знаке или цвете. */
internal fun describeDistanceTrend(percent: Int?): String = when {
    percent == null -> "сравнить пока не с чем"
    percent > 0 -> "на $percent% больше, чем раньше"
    percent < 0 -> "на ${percent.absoluteValue}% меньше, чем раньше"
    else -> "столько же, сколько раньше"
}

internal fun describePaceTrend(secPerKm: Long?): String = when {
    secPerKm == null -> "сравнить пока не с чем"
    secPerKm < 0 -> "на ${formatPace(secPerKm.absoluteValue)} быстрее, чем раньше"
    secPerKm > 0 -> "на ${formatPace(secPerKm)} медленнее, чем раньше"
    else -> "такой же, как раньше"
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')
