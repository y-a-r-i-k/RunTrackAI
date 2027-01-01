package com.runtrack.app

import com.runtrack.app.i18n.Strings
import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.WorkoutComparison
import com.runtrack.domain.statistics.series
import kotlin.math.absoluteValue

/** «Лёгкая, 10,0 км» или «Интервалы, 6 × 200 м, отдых 2:00». */
internal fun Strings.comparisonTitle(workout: Workout): String {
    val content = if (workout.segments.isEmpty()) {
        formatDistance(workout.distanceMeters)
    } else {
        workout.series().joinToString(" + ") { describeSeries(it.reps, it.distanceMeters, it.restSec) }
    }
    return "${workoutType(workout.type)}, $content"
}

internal fun Strings.paceChange(comparison: WorkoutComparison): String {
    val differenceSec = comparison.paceDifferenceSec(unit)
    val difference = formatPace(differenceSec.absoluteValue)
    return when {
        differenceSec == 0L -> paceUnchanged
        differenceSec < 0 -> paceFasterPerUnit(difference)
        else -> paceSlowerPerUnit(difference)
    }
}
