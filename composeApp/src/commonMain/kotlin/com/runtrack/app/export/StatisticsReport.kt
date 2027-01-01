package com.runtrack.app.export

import com.runtrack.app.dates
import com.runtrack.app.describe
import com.runtrack.app.describeDistanceTrend
import com.runtrack.app.describePaceTrend
import com.runtrack.app.formatDistance
import com.runtrack.app.formatDuration
import com.runtrack.app.formatHours
import com.runtrack.app.formatPace
import com.runtrack.app.i18n.Strings
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.paceSecPerKm
import com.runtrack.domain.statistics.TrainingStatistics
import com.runtrack.domain.statistics.WeekStatistics
import com.runtrack.i18n.formatDate

/**
 * Отчёт за период одной страницей HTML. Её открывает любой браузер, а через печать она сохраняется в PDF:
 * так не нужна отдельная библиотека для PDF, своя на каждой платформе.
 *
 * Числа берём готовыми из [TrainingStatistics], поэтому они всегда те же, что и на экране.
 */
internal fun Strings.statisticsReport(statistics: TrainingStatistics): String {
    val totals = statistics.totals
    val period = "${language.formatDate(totals.dates.start)} – ${language.formatDate(totals.dates.endInclusive)}"
    return """
        |<!DOCTYPE html>
        |<html lang="${language.code}">
        |<head>
        |<meta charset="UTF-8">
        |<meta name="viewport" content="width=device-width, initial-scale=1">
        |<meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'">
        |<title>${escapeHtml("$reportTitle, $period")}</title>
        |<style>$REPORT_STYLE</style>
        |</head>
        |<body>
        |<h1>${escapeHtml(reportTitle)}</h1>
        |<p class="muted">$period · RunTrack AI</p>
        |<p class="hint">${escapeHtml(reportPrintHint)}</p>
        |${summary(statistics)}
        |${charts(statistics.weeks)}
        |<h2>${escapeHtml(byWeeks)}</h2>
        |${weekTable(statistics.weeks)}
        |<h2>${escapeHtml(workouts)}</h2>
        |${workoutTable(totals.workouts)}
        |</body>
        |</html>
        |
    """.trimMargin()
}

private fun Strings.summary(statistics: TrainingStatistics): String {
    val totals = statistics.totals
    val cards = listOfNotNull(
        card(volume, formatDistance(totals.distanceMeters), describeDistanceTrend(statistics.trend.distancePercent)),
        totals.paceSecPerKm?.let { card("$averagePace, $minutesPerKilometer", formatPace(it), describePaceTrend(statistics.trend.paceSecPerKm)) },
        card(time, formatHours(totals.durationSec)),
        card(workouts, totals.workoutCount.toString()),
    ).joinToString("\n")
    // Без пояснения читатель не поймёт, почему темп не равен всему времени на всю дистанцию
    val skipped = totals.skippedInPace.size
    val note = if (skipped == 0) "" else "\n<p class=\"muted\">${escapeHtml("$notInPace: $skipped. $notInPaceReason")}</p>"
    return "<div class=\"cards\">\n$cards\n</div>$note"
}

private fun card(label: String, value: String, trend: String? = null): String {
    val trendLine = trend?.let { "<span class=\"muted\">${escapeHtml(it)}</span>" }.orEmpty()
    return "<div class=\"card\"><span class=\"muted\">${escapeHtml(label)}</span><strong>${escapeHtml(value)}</strong>$trendLine</div>"
}

private fun Strings.charts(weeks: List<WeekStatistics>): String {
    val distance = figure(volumeByWeek, distanceSvg(weeks))
    val pace = if (weeks.any { it.totals.paceSecPerKm != null }) "\n" + figure(paceByWeek, paceSvg(weeks)) else ""
    return "<div class=\"charts\">\n$distance$pace\n</div>"
}

private fun figure(title: String, svg: String): String = "<figure><figcaption>${escapeHtml(title)}</figcaption>$svg</figure>"

private fun Strings.weekTable(weeks: List<WeekStatistics>): String = table(
    header = listOf(week, volume, time, "$pace, $minutesPerKilometer", workouts),
    rows = weeks.asReversed().filter { it.totals.workoutCount > 0 }.map { week ->
        val totals = week.totals
        listOf(
            dates(week),
            formatDistance(totals.distanceMeters),
            formatHours(totals.durationSec),
            totals.paceSecPerKm?.let { formatPace(it) } ?: "–",
            totals.workoutCount.toString(),
        )
    },
)

private fun Strings.workoutTable(workouts: List<Workout>): String = table(
    header = listOf(date, typeLabel, volume, time, "$pace, $minutesPerKilometer", feeling, segmentsLabel),
    rows = workouts.map { workout ->
        listOf(
            language.formatDate(workout.date),
            workoutType(workout.type),
            formatDistance(workout.distanceMeters),
            formatDuration(workout.durationSec),
            formatPace(workout.paceSecPerKm.toLong()),
            workout.feeling?.let { feelingTitle(it) } ?: "–",
            workout.segments.joinToString("; ") { describe(it) }.ifEmpty { "–" },
        )
    },
)

private fun table(header: List<String>, rows: List<List<String>>): String {
    val head = header.joinToString("") { "<th>${escapeHtml(it)}</th>" }
    val body = rows.joinToString("\n") { row -> "<tr>${row.joinToString("") { "<td>${escapeHtml(it)}</td>" }}</tr>" }
    return "<div class=\"table\"><table>\n<thead><tr>$head</tr></thead>\n<tbody>\n$body\n</tbody>\n</table></div>"
}

/** Весь текст вставляется в страницу только через эту функцию: тогда он останется текстом и не станет разметкой. */
internal fun escapeHtml(text: String): String = text
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")
    .replace("'", "&#39;")

// Шрифты системные: отчёт должен открываться и без интернета.
// Карточки и графики при печати не разрываем между страницами, а подсказку про печать прячем
private const val REPORT_STYLE = """
:root { color-scheme: light; }
body { margin: 0 auto; max-width: 960px; padding: 24px 16px; font: 15px/1.45 system-ui, sans-serif; color: #1b1f1d; background: #fff; }
h1 { margin: 0; font-size: 28px; }
h2 { margin: 28px 0 8px; font-size: 19px; break-after: avoid; }
p { margin: 4px 0 12px; }
.muted { color: #56605b; }
.hint { padding: 10px 14px; border-radius: 10px; background: #eef4f1; }
.cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); gap: 12px; margin: 16px 0 12px; }
.card { display: flex; flex-direction: column; padding: 14px 16px; border: 1px solid #d5dcd8; border-radius: 12px; break-inside: avoid; }
.card strong { font-size: 24px; }
.charts { display: grid; grid-template-columns: repeat(auto-fit, minmax(min(100%, 380px), 1fr)); gap: 12px; }
figure { margin: 0; padding: 14px 16px; border: 1px solid #d5dcd8; border-radius: 12px; break-inside: avoid; }
figcaption { margin-bottom: 8px; font-weight: 600; }
svg { display: block; width: 100%; height: auto; }
svg text { font-size: 12px; fill: #56605b; }
.grid { stroke: #d5dcd8; stroke-width: 1; }
.data { fill: #00705a; stroke: none; }
.line { fill: none; stroke: #00705a; stroke-width: 2; stroke-linecap: round; }
.table { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; font-variant-numeric: tabular-nums; }
th, td { padding: 7px 10px 7px 0; border-bottom: 1px solid #d5dcd8; text-align: left; vertical-align: top; }
th { color: #56605b; font-weight: 600; }
tr { break-inside: avoid; }
@media print {
  body { max-width: none; padding: 0 1px; font-size: 12px; }
  .hint { display: none; }
  .cards { grid-template-columns: repeat(4, 1fr); }
  .charts { grid-template-columns: 1fr 1fr; }
  .data, .line { print-color-adjust: exact; }
}
"""
