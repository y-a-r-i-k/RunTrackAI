package com.runtrack.app

import com.runtrack.app.i18n.Strings
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Segment
import com.runtrack.i18n.formatExactDistance
import com.runtrack.i18n.formatRoundedDistance

// Подписи живут в UI: домену всё равно, на каком языке его показывают.
// Функции с получателем Strings зависят от языка, остальные одинаковы везде

/** «Самочувствие: тяжело». */
internal fun Strings.feelingLine(value: Int): String = "$feeling: ${feelingTitle(value).lowercase()}"

/** 8200 м → «8,2 км» или «5,1 ми». */
internal fun Strings.formatDistance(meters: Int): String = formatDistance(meters.toLong())

/** Сумма за период может не поместиться в Int. */
internal fun Strings.formatDistance(meters: Long, unit: DistanceUnit = this.unit): String =
    "${language.formatRoundedDistance(meters, unit)} ${shortUnit(unit)}"

/** «Дистанция, км»: подпись поля или столбца. */
internal fun Strings.distanceLabel(unit: DistanceUnit = this.unit): String = "$distance, ${shortUnit(unit)}"

/** «Темп, мин/км». */
internal fun Strings.paceLabel(): String = "$pace, $paceUnit"

/** «200 м». Отрезки меряют кругами стадиона, поэтому и с милями они в метрах, кроме ровной мили: «1 ми». */
internal fun Strings.repLength(meters: Int): String {
    val isWholeMiles = unit == DistanceUnit.MILES && meters >= DistanceUnit.MILES.toMeters(1_000) &&
        unit.toThousandths(meters.toLong()) % 1000 == 0L
    return if (isWholeMiles) "${language.formatExactDistance(meters.toLong(), unit)} $distanceUnit" else "$meters ${this.meters}"
}

/** 9437 → «≈ 9 440». Шаги и калории это оценка, и единицы в ней обещали бы точность, которой нет. */
internal fun formatEstimate(value: Long): String {
    val rounded = ((value + 5) / 10 * 10).toString()
    // Неразрывный пробел: число не должно разорваться на две строки
    return "≈\u00A0" + rounded.reversed().chunked(3).joinToString("\u00A0").reversed()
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
internal fun Strings.describe(segment: Segment): String {
    val from = formatDuration(segment.timeSecMin)
    val time = if (segment.timeSecMin == segment.timeSecMax) from else "$from–${formatDuration(segment.timeSecMax)}"
    return seriesInTime("${segment.reps} × ${repLength(segment.distanceMeters)}", time) + restPart(segment.restSec)
}

/** «6 × 200 м, отдых 2:00». */
internal fun Strings.describeSeries(reps: Int, distanceMeters: Int, restSec: Int): String =
    "$reps × ${repLength(distanceMeters)}${restPart(restSec)}"

/** «, отдых 2:00» или пусто, если отдыха не было. */
internal fun Strings.restPart(restSec: Int): String = if (restSec > 0) ", ${rest(formatDuration(restSec))}" else ""
