package com.runtrack.app

import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.Change
import com.runtrack.domain.statistics.WorkoutComparison
import kotlin.math.absoluteValue

/** «Лёгкая, 10,0 км» или «Интервалы, 6 × 200 м, отдых 2:00». */
internal fun Workout.comparisonTitle(): String {
    if (segments.isEmpty()) return "${type.title()}, ${formatDistance(distanceMeters)}"
    val series = segments.joinToString(" + ") { segment ->
        val rest = if (segment.restSec > 0) ", отдых ${formatDuration(segment.restSec)}" else ""
        "${segment.reps} × ${segment.distanceMeters} м$rest"
    }
    return "${type.title()}, $series"
}

/** Вывод делаем только из того, что известно. Когда скорость и самочувствие спорят, говорим об обоих. */
internal fun WorkoutComparison.verdict(): String = when (feeling) {
    Change.BETTER -> when (speed) {
        Change.BETTER -> "Стало быстрее и легче"
        Change.SAME -> "Стало легче в том же темпе"
        Change.WORSE -> "Легче, но медленнее"
    }
    Change.SAME -> when (speed) {
        Change.BETTER -> "Быстрее при том же самочувствии"
        Change.SAME -> "Без изменений"
        Change.WORSE -> "Медленнее при том же самочувствии"
    }
    Change.WORSE -> when (speed) {
        Change.BETTER -> "Быстрее, но тяжелее"
        Change.SAME -> "Тяжелее в том же темпе"
        Change.WORSE -> "Сейчас медленнее и тяжелее"
    }
    null -> when (speed) {
        Change.BETTER -> "Стало быстрее"
        Change.SAME -> "Темп почти не изменился"
        Change.WORSE -> "Сейчас медленнее"
    }
}

internal fun WorkoutComparison.paceChange(): String {
    val difference = "${formatPace(paceDifferenceSec.absoluteValue)} на километр"
    return when {
        paceDifferenceSec == 0L -> "Темп тот же"
        paceDifferenceSec < 0 -> "Темп быстрее на $difference"
        else -> "Темп медленнее на $difference"
    }
}
