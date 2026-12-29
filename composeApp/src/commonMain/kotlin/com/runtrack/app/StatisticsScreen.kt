package com.runtrack.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.diary.DiaryState
import com.runtrack.domain.statistics.FigureRef
import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.domain.statistics.TrainingStatistics
import com.runtrack.domain.statistics.WeekStatistics
import com.runtrack.domain.statistics.compareWorkouts
import com.runtrack.domain.statistics.explain
import com.runtrack.domain.statistics.trainingStatistics
import kotlin.time.Clock
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn

/** Две вкладки раздела. Сравнение не зависит от периода, поэтому живёт отдельно от итогов. */
internal enum class StatisticsView { TOTALS, COMPARISON }

/** Раздел «Статистика»: итоги, динамика и графики по тренировкам из дневника. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StatisticsScreen(
    state: DiaryState,
    period: StatisticsPeriod,
    onPeriodChange: (StatisticsPeriod) -> Unit,
    view: StatisticsView,
    onViewChange: (StatisticsView) -> Unit,
    onRefresh: () -> Unit,
) {
    // Пересчитываем, только когда изменились тренировки или период, а не при каждой перерисовке
    val statistics = remember(state.workouts, period) {
        val today = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())
        trainingStatistics(state.workouts, today, period)
    }

    val comparisons = remember(state.workouts) {
        compareWorkouts(state.workouts, Clock.System.todayIn(TimeZoneContext.System.currentTimeZone()))
    }

    // Создаём здесь, а не в списке: после возврата из расчёта прокрутка и выбранная неделя останутся на месте
    val listState = rememberLazyListState()
    val comparisonListState = rememberLazyListState()
    // Выбранная неделя общая для двух графиков: видно, как объём связан с темпом. Сначала это текущая
    var selectedWeek by remember(statistics.weeks) { mutableIntStateOf(statistics.weeks.lastIndex) }
    var openedFigure by remember { mutableStateOf<FigureRef?>(null) }

    // Содержимое списка описывает обычная функция, а не composable, поэтому слова берём заранее
    val words = strings
    val explanation = openedFigure?.let(statistics::explain)
    if (explanation != null) {
        BackHandler { openedFigure = null }
        ExplanationScreen(explanation, onClose = { openedFigure = null })
        return
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(strings.statistics) },
                    actions = { TextButton(onClick = onRefresh, enabled = !state.isBusy) { Text(strings.refresh) } },
                )
                PrimaryTabRow(selectedTabIndex = view.ordinal) {
                    StatisticsView.entries.forEach { item ->
                        Tab(selected = item == view, onClick = { onViewChange(item) }, text = { Text(if (item == StatisticsView.TOTALS) strings.totals else strings.thenAndNow) })
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            // У каждой вкладки своя прокрутка
            state = if (view == StatisticsView.TOTALS) listState else comparisonListState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (view == StatisticsView.TOTALS) item { PeriodFilter(period, onPeriodChange) }
            state.error?.let { error ->
                item { Text(strings.describe(error), color = MaterialTheme.colorScheme.error) }
            }
            if (view == StatisticsView.COMPARISON) {
                comparisonItems(words, comparisons, isLoaded = !state.isBusy && state.error == null)
            } else if (statistics.totals.workoutCount > 0) {
                item { Summary(statistics, onExplain = { openedFigure = it }) }
                item { Charts(statistics.weeks, selectedWeek, { selectedWeek = it }, onExplain = { openedFigure = it }) }
                item { WeekTable(statistics.weeks, onExplain = { openedFigure = it }) }
            } else if (!state.isBusy && state.error == null) {
                item { Text(strings.noWorkoutsInPeriod) }
            }
        }
    }
}

@Composable
private fun PeriodFilter(selected: StatisticsPeriod, onChange: (StatisticsPeriod) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatisticsPeriod.entries.forEach { period ->
            FilterChip(
                selected = period == selected,
                onClick = { onChange(period) },
                label = { Text(strings.period(period)) },
            )
        }
    }
}

@Composable
private fun Summary(statistics: TrainingStatistics, onExplain: (FigureRef) -> Unit) {
    val totals = statistics.totals
    val trend = statistics.trend
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Figure(
                label = strings.volume,
                value = strings.formatDistance(totals.distanceMeters),
                trend = strings.describeDistanceTrend(trend.distancePercent),
                onValueClick = { onExplain(FigureRef.Distance()) },
                // Когда сравнивать не с чем, то и объяснять нечего
                onTrendClick = trend.distancePercent?.let { { onExplain(FigureRef.DistanceChange) } },
            )
            totals.paceSecPerKm?.let { pace ->
                Figure(
                    label = strings.averagePace,
                    value = "${formatPace(pace)} ${strings.minutesPerKilometer}",
                    trend = strings.describePaceTrend(trend.paceSecPerKm),
                    onValueClick = { onExplain(FigureRef.Pace()) },
                    onTrendClick = trend.paceSecPerKm?.let { { onExplain(FigureRef.PaceChange) } },
                )
            }
            ExplainableText(
                strings.workoutsAndTime(totals.workoutCount, strings.formatHours(totals.durationSec)),
                onClick = { onExplain(FigureRef.Duration()) },
            )
            Text(
                strings.tapNumberHint,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun Figure(label: String, value: String, trend: String, onValueClick: () -> Unit, onTrendClick: (() -> Unit)?) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        ExplainableText(value, style = MaterialTheme.typography.headlineMedium, onClick = onValueClick)
        ExplainableText(trend, style = MaterialTheme.typography.bodyMedium, onClick = onTrendClick)
    }
}

/** Число, у которого можно посмотреть расчёт. Без [onClick] это обычный текст. */
@Composable
private fun ExplainableText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    textAlign: TextAlign? = null,
    onClick: (() -> Unit)?,
) {
    val clickable = if (onClick == null) {
        Modifier
    } else {
        Modifier.clickable(onClickLabel = strings.showCalculation, role = Role.Button, onClick = onClick)
    }
    Text(
        text,
        // Отступ внутри нажимаемой области, чтобы в число было легко попасть пальцем.
        // У обычного текста он такой же: иначе график прыгал бы при переходе на неделю без тренировок
        modifier.then(clickable).padding(vertical = 8.dp),
        style = style,
        textAlign = textAlign,
        textDecoration = if (onClick == null) null else TextDecoration.Underline,
    )
}

@Composable
private fun Charts(
    weeks: List<WeekStatistics>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onExplain: (FigureRef) -> Unit,
) {
    val week = weeks[selected]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ChartCard(
            title = strings.volumeByWeek,
            selection = "${strings.dates(week)}: ${strings.formatDistance(week.totals.distanceMeters)}",
            onExplain = { onExplain(FigureRef.Distance(week.monday)) }.takeIf { week.totals.workoutCount > 0 },
        ) {
            DistanceChart(weeks, selected, onSelect)
        }
        if (weeks.any { it.totals.paceSecPerKm != null }) {
            val pace = week.totals.paceSecPerKm
            ChartCard(
                title = strings.paceByWeek,
                selection = "${strings.dates(week)}: ${pace?.let { "${formatPace(it)} ${strings.minutesPerKilometer}" } ?: strings.noData}",
                onExplain = pace?.let { { onExplain(FigureRef.Pace(week.monday)) } },
            ) {
                PaceChart(weeks, selected, onSelect)
            }
        }
    }
}

@Composable
private fun ChartCard(title: String, selection: String, onExplain: (() -> Unit)?, chart: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            ExplainableText(selection, onClick = onExplain)
            chart()
        }
    }
}

/** Те же числа текстом: их прочитает программа для незрячих, а нарисованный график она не видит. */
@Composable
private fun WeekTable(weeks: List<WeekStatistics>, onExplain: (FigureRef) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            TableRow(strings.week, MaterialTheme.typography.labelLarge, Cell(strings.volume), Cell(strings.time), Cell(strings.pace))
            weeks.asReversed().filter { it.totals.workoutCount > 0 }.forEach { week ->
                val pace = week.totals.paceSecPerKm
                TableRow(
                    strings.dates(week),
                    MaterialTheme.typography.bodyMedium,
                    Cell(strings.formatDistance(week.totals.distanceMeters)) { onExplain(FigureRef.Distance(week.monday)) },
                    Cell(strings.formatHours(week.totals.durationSec)) { onExplain(FigureRef.Duration(week.monday)) },
                    if (pace == null) Cell("–") else Cell(formatPace(pace)) { onExplain(FigureRef.Pace(week.monday)) },
                )
            }
        }
    }
}

private class Cell(val text: String, val onClick: (() -> Unit)? = null)

@Composable
private fun TableRow(week: String, style: TextStyle, distance: Cell, time: Cell, pace: Cell) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(week, Modifier.weight(1.3f), style = style)
        ExplainableText(distance.text, Modifier.weight(1f), style, TextAlign.End, distance.onClick)
        ExplainableText(time.text, Modifier.weight(1.2f), style, TextAlign.End, time.onClick)
        ExplainableText(pace.text, Modifier.weight(0.6f), style, TextAlign.End, pace.onClick)
    }
}
