package com.runtrack.app

import com.runtrack.domain.plan.DistanceComparison
import com.runtrack.domain.plan.PlannedSeries

/** «200 м: сделано 6 из 8». */
internal fun DistanceComparison.doneTitle(): String = "$distanceMeters м: сделано $doneReps из $plannedReps"

/** «8 × 200 м, отдых 1:30». */
internal fun PlannedSeries.describe(): String {
    val rest = if (restSec > 0) ", отдых ${formatDuration(restSec)}" else ""
    return "$reps × $distanceMeters м$rest"
}

/** «В среднем 0:31, темп 2:35 мин/км». null, если таких отрезков не бегали. */
internal fun DistanceComparison.averageTitle(): String? {
    val time = averageSec ?: return null
    val pace = paceSecPerKm ?: return null
    return "В среднем ${formatDuration(time)}, темп ${formatDuration(pace)} мин/км"
}

/** Где просел темп. null, если об этом нельзя судить: время каждого отрезка неизвестно или он один. */
internal fun DistanceComparison.paceTitle(): String? {
    val usual = usualSec ?: return null
    return when {
        repTimesSec.size < 2 -> null
        slowReps.isEmpty() -> "Темп не просел: все отрезки близко к обычному времени ${formatDuration(usual)} или быстрее"
        else -> "Темп просел: ${if (slowReps.size == 1) "отрезок" else "отрезки"} ${slowReps.joinToString()}. " +
            "Обычное время ${formatDuration(usual)}"
    }
}
