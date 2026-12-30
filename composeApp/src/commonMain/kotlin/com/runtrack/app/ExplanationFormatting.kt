package com.runtrack.app

import com.runtrack.app.i18n.Strings
import com.runtrack.domain.statistics.Explanation
import com.runtrack.domain.statistics.Totals
import com.runtrack.i18n.formatDate
import com.runtrack.i18n.formatKilometers
import kotlin.math.absoluteValue

// В расчёте показываем точные значения, а не округлённые, как в статистике: иначе сложенные вручную числа не сошлись бы

internal fun Strings.title(explanation: Explanation): String = when (explanation) {
    is Explanation.Distance -> volume
    is Explanation.Duration -> time
    is Explanation.Pace -> averagePace
    is Explanation.DistanceChange -> volumeChange
    is Explanation.PaceChange -> paceChange
}

internal fun Strings.formula(explanation: Explanation): String = when (explanation) {
    is Explanation.Distance -> sumOfDistances(exactDistance(explanation.totals.distanceMeters))
    is Explanation.Duration -> sumOfTimes(formatDuration(explanation.totals.durationSec))
    is Explanation.Pace -> "$timeByDistance = ${division(explanation)}"
    is Explanation.DistanceChange -> {
        val old = language.formatKilometers(explanation.before.distanceMeters)
        val new = language.formatKilometers(explanation.now.distanceMeters)
        "$percentFormula = ($new − $old) ÷ $old × 100% = ${signed(explanation.percent.toLong()) { "$it%" }}"
    }
    is Explanation.PaceChange -> {
        val change = signed(explanation.secPerKm, ::formatPace)
        "$differenceFormula = ${formatPace(explanation.now.secPerKm)} − ${formatPace(explanation.before.secPerKm)} = $change $minutesPerKilometer"
    }
}

/** Что ещё нужно знать, чтобы получить то же число самому. */
internal fun Strings.notes(explanation: Explanation): List<String> = when (explanation) {
    is Explanation.Distance -> explanation.totals.distanceMeters.let {
        if (it % 100 == 0L) emptyList() else listOf(roundedInStatistics(formatDistance(it)))
    }
    is Explanation.Duration -> explanation.totals.durationSec.let {
        if (it % 60 == 0L) emptyList() else listOf(roundedToMinutes(formatHours(it)))
    }
    is Explanation.Pace -> listOf(paceIsNotAveraged, secondsDropped)
    is Explanation.DistanceChange -> listOf(percentsRounded, samePeriodLength)
    is Explanation.PaceChange -> listOf(minusMeansFaster, samePeriodLength)
}

/** «2:05:30 ÷ 23,54 км = 5:19 мин/км». */
internal fun Strings.division(pace: Explanation.Pace): String =
    "${formatDuration(pace.totals.paceDurationSec)} ÷ ${exactDistance(pace.totals.paceDistanceMeters)} = " +
        "${formatPace(pace.secPerKm)} $minutesPerKilometer"

internal fun Strings.exactDistance(meters: Long): String = "${language.formatKilometers(meters)} $kilometers"

/** С годом: прошлый период может начаться в другом году. */
internal fun Strings.fullDates(totals: Totals): String =
    "${language.formatDate(totals.dates.start)}–${language.formatDate(totals.dates.endInclusive)}"

/** Настоящий знак минуса и явный плюс: видно, что это изменение, а не само значение. */
private fun signed(value: Long, format: (Long) -> String): String {
    val sign = when {
        value > 0 -> "+"
        value < 0 -> "−"
        else -> ""
    }
    return sign + format(value.absoluteValue)
}
