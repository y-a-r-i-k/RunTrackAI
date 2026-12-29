package com.runtrack.app

import com.runtrack.app.i18n.Strings
import com.runtrack.domain.model.Segment
import com.runtrack.i18n.formatRoundedKilometers

// Подписи живут в UI: домену всё равно, на каком языке его показывают.
// Функции с получателем Strings зависят от языка, остальные одинаковы везде

/** «Самочувствие: тяжело». */
internal fun Strings.feelingLine(value: Int): String = "$feeling: ${feelingTitle(value).lowercase()}"

/** 8200 → «8,2 км». */
internal fun Strings.formatDistance(meters: Int): String = formatDistance(meters.toLong())

/** Сумма за период может не поместиться в Int. */
internal fun Strings.formatDistance(meters: Long): String = "${language.formatRoundedKilometers(meters)} $kilometers"

/** 330 → «5:30», 5280 → «1:28:00». */
internal fun formatDuration(totalSec: Int): String = formatDuration(totalSec.toLong())

internal fun formatDuration(totalSec: Long): String {
    val hours = totalSec / 3600
    val minutes = totalSec / 60 % 60
    val seconds = (totalSec % 60).toString().padStart(2, '0')
    return if (hours > 0) "$hours:${minutes.toString().padStart(2, '0')}:$seconds" else "$minutes:$seconds"
}

/** «6 × 200 м по 0:28–0:29, отдых 2:00». */
internal fun Strings.describe(segment: Segment): String {
    val from = formatDuration(segment.timeSecMin)
    val time = if (segment.timeSecMin == segment.timeSecMax) from else "$from–${formatDuration(segment.timeSecMax)}"
    return seriesInTime("${segment.reps} × ${segment.distanceMeters} $meters", time) + restPart(segment.restSec)
}

/** «6 × 200 м, отдых 2:00». */
internal fun Strings.describeSeries(reps: Int, distanceMeters: Int, restSec: Int): String =
    "$reps × $distanceMeters $meters${restPart(restSec)}"

/** «, отдых 2:00» или пусто, если отдыха не было. */
internal fun Strings.restPart(restSec: Int): String = if (restSec > 0) ", ${rest(formatDuration(restSec))}" else ""
