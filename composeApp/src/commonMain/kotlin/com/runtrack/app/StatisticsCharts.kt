package com.runtrack.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.domain.statistics.ChartAxis
import com.runtrack.domain.statistics.WeekStatistics
import com.runtrack.domain.statistics.distanceAxis
import com.runtrack.domain.statistics.paceAxis
import com.runtrack.i18n.formatDayAndMonth
import kotlin.math.ceil

// Графики рисуем сами на Canvas: их два и они простые, отдельная библиотека ради них не нужна

/** Место слева под подписи оси. */
private val axisWidth = 44.dp

/** Место снизу под даты. */
private val datesHeight = 24.dp

/** Столбцы: один столбец на неделю. */
@Composable
internal fun DistanceChart(weeks: List<WeekStatistics>, selected: Int, onSelect: (Int) -> Unit) {
    val unit = strings.unit
    val axis = distanceAxis(weeks.maxOf { unit.toThousandths(it.totals.distanceMeters) })
    val barColor = MaterialTheme.colorScheme.primary

    WeekChart(weeks, selected, onSelect, axis, tickLabel = { (it / 1000).toString() }, tickFraction = axis::fraction) {
        weeks.forEachIndexed { index, week ->
            if (week.totals.distanceMeters > 0) {
                val width = minOf(weekWidth * 0.7f, 24.dp.toPx())
                val top = y(axis.fraction(unit.toThousandths(week.totals.distanceMeters)))
                val bar = Rect(Offset(centerX(index) - width / 2, top), Size(width, area.bottom - top))
                val radius = CornerRadius(minOf(4.dp.toPx(), bar.height))
                // Скругляем только верх: низ столбца стоит на оси
                val shape = RoundRect(bar, topLeft = radius, topRight = radius)
                scope.drawPath(Path().apply { addRoundRect(shape) }, barColor)
            }
        }
    }
}

/** Линия темпа. Быстрый темп это меньшее число, поэтому ось перевёрнута: рост формы выглядит как подъём. */
@Composable
internal fun PaceChart(weeks: List<WeekStatistics>, selected: Int, onSelect: (Int) -> Unit) {
    val axis = paceAxis(weeks.mapNotNull { it.totals.paceSec })
    val lineColor = MaterialTheme.colorScheme.primary

    WeekChart(weeks, selected, onSelect, axis, tickLabel = ::formatPace, tickFraction = { 1 - axis.fraction(it) }) {
        val points = weeks.mapIndexed { index, week ->
            week.totals.paceSec?.let { Offset(centerX(index), y(1 - axis.fraction(it))) }
        }
        // Через неделю без данных линию не ведём: темпа там не было
        points.zipWithNext().forEach { (from, to) ->
            if (from != null && to != null) scope.drawLine(lineColor, from, to, 2.dp.toPx(), StrokeCap.Round)
        }
        points.filterNotNull().forEach { scope.drawCircle(lineColor, radius = 4.dp.toPx(), center = it) }
    }
}

/** Размеры области графика: переводит номер недели и долю оси в точки экрана. */
private class Plot(val scope: DrawScope, val area: Rect, weekCount: Int) : Density by scope {
    val weekWidth: Float = area.width / weekCount
    fun centerX(index: Int): Float = area.left + weekWidth * (index + 0.5f)
    fun y(fraction: Float): Float = area.bottom - area.height * fraction
}

/** Общее для двух графиков: сетка, подписи, выбор недели нажатием или мышью. Сами данные рисует [drawData]. */
@Composable
private fun WeekChart(
    weeks: List<WeekStatistics>,
    selected: Int,
    onSelect: (Int) -> Unit,
    axis: ChartAxis,
    tickLabel: (Long) -> String,
    tickFraction: (Long) -> Float,
    drawData: Plot.() -> Unit,
) {
    val language = strings.language
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val selectionColor = MaterialTheme.colorScheme.secondaryContainer
    // Обработчик касаний запускается один раз, а вызывать он должен всегда свежую функцию
    val currentOnSelect by rememberUpdatedState(onSelect)

    Canvas(
        Modifier.fillMaxWidth().height(200.dp).pointerInput(weeks.size) {
            awaitPointerEventScope {
                while (true) {
                    // Касание не забираем себе, поэтому список под пальцем по-прежнему прокручивается
                    val x = awaitPointerEvent().changes.first().position.x - axisWidth.toPx()
                    val weekWidth = (size.width - axisWidth.toPx()) / weeks.size
                    if (x >= 0) currentOnSelect((x / weekWidth).toInt().coerceIn(weeks.indices))
                }
            }
        },
    ) {
        // Отступ сверху нужен, чтобы верхняя подпись не обрезалась
        val area = Rect(axisWidth.toPx(), 8.dp.toPx(), size.width, size.height - datesHeight.toPx())
        val plot = Plot(this, area, weeks.size)

        drawRect(selectionColor, Offset(area.left + plot.weekWidth * selected, area.top), Size(plot.weekWidth, area.height))
        axis.ticks.forEach { tick ->
            val y = plot.y(tickFraction(tick))
            drawLine(gridColor, Offset(area.left, y), Offset(area.right, y), 1.dp.toPx())
            val label = textMeasurer.measure(tickLabel(tick), labelStyle)
            drawText(label, topLeft = Offset(area.left - 8.dp.toPx() - label.size.width, y - label.size.height / 2))
        }
        drawDates(plot, weeks.map { language.formatDayAndMonth(it.monday) }, textMeasurer, labelStyle)
        plot.drawData()
    }
}

/** Подписывает столько недель, сколько помещается без наложения, начиная с последней. */
private fun DrawScope.drawDates(plot: Plot, dates: List<String>, textMeasurer: TextMeasurer, style: TextStyle) {
    val labels = dates.map { textMeasurer.measure(it, style) }
    val labelWidth = labels.maxOf { it.size.width }
    // Крайнюю подпись сдвигаем внутрь, иначе она вылезет за край графика. Соседней нужно на столько же больше места
    val shift = ((labelWidth - plot.weekWidth) / 2).coerceAtLeast(0f)
    val step = ceil((labelWidth + shift + 8.dp.toPx()) / plot.weekWidth).toInt()
    for (index in dates.lastIndex downTo 0 step step) {
        val label = labels[index]
        val left = (plot.centerX(index) - label.size.width / 2).coerceAtMost(size.width - label.size.width)
        drawText(label, topLeft = Offset(left, plot.area.bottom + 6.dp.toPx()))
    }
}
