package com.runtrack.app

import com.runtrack.app.i18n.Strings
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.statistics.Explanation
import com.runtrack.domain.statistics.Totals
import com.runtrack.i18n.formatDate
import com.runtrack.i18n.formatExactDistance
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
        val old = language.formatExactDistance(explanation.before.distanceMeters, unit)
        val new = language.formatExactDistance(explanation.now.distanceMeters, unit)
        "$percentFormula = ($new − $old) ÷ $old × 100% = ${signed(explanation.percent.toLong()) { "$it%" }}"
    }
    is Explanation.PaceChange -> {
        val change = signed(explanation.paceSec, ::formatPace)
        "$differenceFormula = ${formatPace(explanation.now.paceSec)} − ${formatPace(explanation.before.paceSec)} = $change $paceUnit"
    }
}

/** Что ещё нужно знать, чтобы получить то же число самому. */
internal fun Strings.notes(explanation: Explanation): List<String> = when (explanation) {
    is Explanation.Distance -> explanation.totals.distanceMeters.let {
        val isRounded = unit.toThousandths(it) % 100 != 0L
        listOfNotNull(if (isRounded) roundedInStatistics(formatDistance(it)) else null, milesNote())
    }
    is Explanation.Duration -> explanation.totals.durationSec.let {
        if (it % 60 == 0L) emptyList() else listOf(roundedToMinutes(formatHours(it)))
    }
    is Explanation.Pace -> listOf(paceIsNotAveraged, milesNote() ?: secondsDropped)
    is Explanation.DistanceChange -> listOfNotNull(percentsRounded, milesNote(), samePeriodLength)
    is Explanation.PaceChange -> listOf(minusMeansFaster, samePeriodLength)
}

/** Километры на этом экране точные, а у миль сумма округлённых слагаемых может отличаться в последней цифре. */
private fun Strings.milesNote(): String? = milesRounded.takeIf { unit == DistanceUnit.MILES }

/** «2:05:30 ÷ 23,54 км = 5:19 мин/км». */
internal fun Strings.division(pace: Explanation.Pace): String =
    "${formatDuration(pace.totals.paceDurationSec)} ÷ ${exactDistance(pace.totals.paceDistanceMeters)} = " +
        "${formatPace(pace.paceSec)} $paceUnit"

internal fun Strings.exactDistance(meters: Long): String = "${language.formatExactDistance(meters, unit)} $distanceUnit"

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
