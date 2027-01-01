package com.runtrack.app.export

import com.runtrack.app.dates
import com.runtrack.app.formatDistance
import com.runtrack.app.formatPace
import com.runtrack.app.i18n.Strings
import com.runtrack.domain.statistics.ChartAxis
import com.runtrack.domain.statistics.WeekStatistics
import com.runtrack.domain.statistics.distanceAxis
import com.runtrack.domain.statistics.paceAxis
import com.runtrack.i18n.formatDayAndMonth
import kotlin.math.roundToInt

// Те же два графика, что и на экране, но в SVG: Canvas из Compose в файл не вставить.
// Деления осей считает общий ChartAxis, поэтому шкалы совпадают

private const val WIDTH = 440
private const val HEIGHT = 210
private const val LEFT = 44
private const val TOP = 10
private const val BOTTOM = 182

/** Подпись даты занимает около 40 точек, поэтому на 26 неделях подписываем не каждую. */
private const val MAX_DATES = 6

internal fun Strings.distanceSvg(weeks: List<WeekStatistics>): String {
    val axis = distanceAxis(weeks.maxOf { unit.toThousandths(it.totals.distanceMeters) })
    val plot = SvgPlot(weeks.size, axis::fraction)
    val barWidth = minOf(plot.weekWidth * 0.7f, 24f)
    val bars = weeks.withIndex().filter { it.value.totals.distanceMeters > 0 }.joinToString("") { (index, week) ->
        val meters = week.totals.distanceMeters
        val top = plot.y(unit.toThousandths(meters))
        val hint = "${dates(week)}: ${formatDistance(meters)}"
        "<rect class=\"data\" x=\"${svg(plot.centerX(index) - barWidth / 2)}\" y=\"${svg(top)}\" width=\"${svg(barWidth)}\" " +
            "height=\"${svg(BOTTOM - top)}\"><title>${escapeHtml(hint)}</title></rect>"
    }
    return svgChart(volumeByWeek, weeks, axis, plot, tickLabel = { (it / 1000).toString() }, data = bars)
}

/** Быстрый темп это меньшее число, поэтому ось перевёрнута, как и на экране. */
internal fun Strings.paceSvg(weeks: List<WeekStatistics>): String {
    val axis = paceAxis(weeks.mapNotNull { it.totals.paceSec })
    val plot = SvgPlot(weeks.size) { 1 - axis.fraction(it) }
    // Через неделю без данных линию не ведём: темпа там не было
    val lines = weeks.zipWithNext().withIndex().joinToString("") { (index, pair) ->
        val from = pair.first.totals.paceSec
        val to = pair.second.totals.paceSec
        if (from == null || to == null) "" else svgLine("line", plot.centerX(index), plot.y(from), plot.centerX(index + 1), plot.y(to))
    }
    val points = weeks.withIndex().joinToString("") { (index, week) ->
        val pace = week.totals.paceSec ?: return@joinToString ""
        val hint = "${dates(week)}: ${formatPace(pace)} $paceUnit"
        "<circle class=\"data\" cx=\"${svg(plot.centerX(index))}\" cy=\"${svg(plot.y(pace))}\" r=\"4\"><title>${escapeHtml(hint)}</title></circle>"
    }
    return svgChart(paceByWeek, weeks, axis, plot, tickLabel = ::formatPace, data = lines + points)
}

/** Переводит номер недели и значение в точки рисунка. */
private class SvgPlot(weekCount: Int, private val fraction: (Long) -> Float) {
    val weekWidth: Float = (WIDTH - LEFT).toFloat() / weekCount
    fun centerX(index: Int): Float = LEFT + weekWidth * (index + 0.5f)
    fun y(value: Long): Float = BOTTOM - (BOTTOM - TOP) * fraction(value)
}

/** Общее для двух графиков: сетка, подписи оси и даты. */
private fun Strings.svgChart(
    title: String,
    weeks: List<WeekStatistics>,
    axis: ChartAxis,
    plot: SvgPlot,
    tickLabel: (Long) -> String,
    data: String,
): String {
    val grid = axis.ticks.joinToString("") { tick ->
        val y = plot.y(tick)
        svgLine("grid", LEFT.toFloat(), y, WIDTH.toFloat(), y) +
            "<text x=\"${LEFT - 8}\" y=\"${svg(y + 4)}\" text-anchor=\"end\">${escapeHtml(tickLabel(tick))}</text>"
    }
    // Считаем от последней недели: текущая должна быть подписана всегда
    val step = (weeks.size + MAX_DATES - 1) / MAX_DATES
    val dates = (weeks.lastIndex downTo 0 step step).joinToString("") { index ->
        val text = escapeHtml(language.formatDayAndMonth(weeks[index].monday))
        // Подпись под узким последним столбцом вылезла бы за край, поэтому прижимаем её вправо
        val isTight = index == weeks.lastIndex && plot.weekWidth < 40
        val x = if (isTight) WIDTH.toFloat() else plot.centerX(index)
        "<text x=\"${svg(x)}\" y=\"${BOTTOM + 20}\" text-anchor=\"${if (isTight) "end" else "middle"}\">$text</text>"
    }
    return "<svg viewBox=\"0 0 $WIDTH $HEIGHT\" role=\"img\" aria-label=\"${escapeHtml(title)}\">$grid$dates$data</svg>"
}

private fun svgLine(style: String, x1: Float, y1: Float, x2: Float, y2: Float): String =
    "<line class=\"$style\" x1=\"${svg(x1)}\" y1=\"${svg(y1)}\" x2=\"${svg(x2)}\" y2=\"${svg(y2)}\"/>"

/** Одной цифры после точки глазу достаточно, а файл короче. */
private fun svg(value: Float): String = ((value * 10).roundToInt() / 10.0).toString()
