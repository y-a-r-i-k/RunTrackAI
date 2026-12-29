package com.runtrack.app

import com.runtrack.app.i18n.Strings
import com.runtrack.domain.plan.DistanceComparison
import com.runtrack.domain.plan.PlannedSeries

/** «8 × 200 м, отдых 1:30». */
internal fun Strings.describe(series: PlannedSeries): String =
    describeSeries(series.reps, series.distanceMeters, series.restSec)

/** «В среднем 0:31, темп 2:35 мин/км». null, если таких отрезков не бегали. */
internal fun Strings.averageTitle(result: DistanceComparison): String? {
    val time = result.averageSec ?: return null
    val pace = result.paceSecPerKm ?: return null
    return averageRep(formatDuration(time), "${formatDuration(pace)} $minutesPerKilometer")
}

/** Где просел темп. null, если об этом нельзя судить: время каждого отрезка неизвестно или он один. */
internal fun Strings.paceTitle(result: DistanceComparison): String? {
    val usual = result.usualSec ?: return null
    return when {
        result.repTimesSec.size < 2 -> null
        result.slowReps.isEmpty() -> paceHeld(formatDuration(usual))
        else -> paceDropped(result.slowReps, formatDuration(usual))
    }
}
