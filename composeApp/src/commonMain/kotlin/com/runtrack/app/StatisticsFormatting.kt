package com.runtrack.app

import com.runtrack.app.i18n.Strings
import com.runtrack.domain.statistics.WeekStatistics
import com.runtrack.i18n.formatDayAndMonth
import kotlin.math.absoluteValue
import kotlinx.datetime.LocalDateRange

/** 45 000 → «12 ч 30 мин». Секунды в сумме за недели только мешают. */
internal fun Strings.formatHours(totalSec: Long): String {
    val total = (totalSec + 30) / 60
    return if (total < 60) "$total $minutes" else "${total / 60} $hours ${total % 60} $minutes"
}

/** 330 → «5:30». Без часов: темп всегда читают в минутах на километр. */
internal fun formatPace(secPerKm: Long): String = "${secPerKm / 60}:${(secPerKm % 60).toString().padStart(2, '0')}"

/** «28.12–03.01» или «Dec 28–Jan 3». */
internal fun Strings.dates(week: WeekStatistics): String =
    dates(week.monday..week.sunday)

internal fun Strings.dates(dates: LocalDateRange): String =
    "${language.formatDayAndMonth(dates.start)}–${language.formatDayAndMonth(dates.endInclusive)}"

/** Изменение объёма словами, чтобы смысл не держался на одном знаке или цвете. */
internal fun Strings.describeDistanceTrend(percent: Int?): String = when {
    percent == null -> nothingToCompareYet
    percent > 0 -> volumeMore(percent)
    percent < 0 -> volumeLess(percent.absoluteValue)
    else -> volumeSame
}

internal fun Strings.describePaceTrend(secPerKm: Long?): String = when {
    secPerKm == null -> nothingToCompareYet
    secPerKm < 0 -> paceFaster(formatPace(secPerKm.absoluteValue))
    secPerKm > 0 -> paceSlower(formatPace(secPerKm))
    else -> paceSame
}
