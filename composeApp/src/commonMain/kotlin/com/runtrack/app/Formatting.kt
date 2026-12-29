package com.runtrack.app

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.WorkoutType

// Русские подписи живут в UI: домену всё равно, на каком языке его показывают
internal fun WorkoutType.title(): String = when (this) {
    WorkoutType.EASY -> "Лёгкая"
    WorkoutType.LONG -> "Длительная"
    WorkoutType.INTERVALS -> "Интервалы"
    WorkoutType.TEMPO -> "Темповая"
    WorkoutType.RACE -> "Соревнование"
}

/** Шкала из модели: 1 тяжело, 5 легко. */
internal fun feelingTitle(feeling: Int): String = when (feeling) {
    1 -> "Очень тяжело"
    2 -> "Тяжело"
    3 -> "Нормально"
    4 -> "Легко"
    else -> "Очень легко"
}

/** 8200 → «8,2 км». String.format есть только на JVM, поэтому считаем вручную. */
internal fun formatDistance(meters: Int): String = formatDistance(meters.toLong())

/** Сумма за период может не поместиться в Int. */
internal fun formatDistance(meters: Long): String {
    val hundredsOfMeters = (meters + 50) / 100
    return "${hundredsOfMeters / 10},${hundredsOfMeters % 10} км"
}

/** 330 → «5:30», 5280 → «1:28:00». */
internal fun formatDuration(totalSec: Int): String = formatDuration(totalSec.toLong())

internal fun formatDuration(totalSec: Long): String {
    val hours = totalSec / 3600
    val minutes = totalSec / 60 % 60
    val seconds = (totalSec % 60).toString().padStart(2, '0')
    return if (hours > 0) "$hours:${minutes.toString().padStart(2, '0')}:$seconds" else "$minutes:$seconds"
}

/** «6 × 200 м по 0:28–0:29, отдых 2:00». */
internal fun Segment.describe(): String {
    val time = if (timeSecMin == timeSecMax) {
        formatDuration(timeSecMin)
    } else {
        "${formatDuration(timeSecMin)}–${formatDuration(timeSecMax)}"
    }
    val rest = if (restSec > 0) ", отдых ${formatDuration(restSec)}" else ""
    return "$reps × $distanceMeters м по $time$rest"
}
