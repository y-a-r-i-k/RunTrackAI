package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.runtrack.diary.DiaryState
import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.domain.statistics.TrainingStatistics
import com.runtrack.domain.statistics.WeekStatistics
import com.runtrack.domain.statistics.compareWorkouts
import com.runtrack.domain.statistics.trainingStatistics
import kotlin.time.Clock
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn

/** Две вкладки раздела. Сравнение не зависит от периода, поэтому живёт отдельно от итогов. */
internal enum class StatisticsView(val title: String) { TOTALS("Итоги"), COMPARISON("Раньше и сейчас") }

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

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Статистика") },
                    actions = { TextButton(onClick = onRefresh, enabled = !state.isBusy) { Text("Обновить") } },
                )
                PrimaryTabRow(selectedTabIndex = view.ordinal) {
                    StatisticsView.entries.forEach { item ->
                        Tab(selected = item == view, onClick = { onViewChange(item) }, text = { Text(item.title) })
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (view == StatisticsView.TOTALS) item { PeriodFilter(period, onPeriodChange) }
            state.error?.let { error ->
                item { Text(error, color = MaterialTheme.colorScheme.error) }
            }
            if (view == StatisticsView.COMPARISON) {
                comparisonItems(comparisons, isLoaded = !state.isBusy && state.error == null)
            } else if (statistics.totals.workoutCount > 0) {
                item { Summary(statistics) }
                item { Charts(statistics.weeks) }
                item { WeekTable(statistics.weeks) }
            } else if (!state.isBusy && state.error == null) {
                item { Text("За этот период тренировок нет. Запишите пробежку в дневнике, и здесь появятся графики.") }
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
                label = { Text(period.title()) },
            )
        }
    }
}

@Composable
private fun Summary(statistics: TrainingStatistics) {
    val totals = statistics.totals
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Figure("Объём", formatDistance(totals.distanceMeters), describeDistanceTrend(statistics.trend.distancePercent))
            totals.paceSecPerKm?.let { pace ->
                Figure("Средний темп", "${formatPace(pace)} мин/км", describePaceTrend(statistics.trend.paceSecPerKm))
            }
            Text("Тренировок: ${totals.workoutCount}, время: ${formatHours(totals.durationSec)}")
            Text(
                "Сравниваем с предыдущим периодом такой же длины. Темп считаем без интервальных тренировок: " +
                    "в их время входит отдых.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun Figure(label: String, value: String, trend: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.headlineMedium)
        Text(trend, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Charts(weeks: List<WeekStatistics>) {
    // Выбранная неделя общая для двух графиков: видно, как объём связан с темпом. Сначала это текущая
    var selected by remember(weeks) { mutableIntStateOf(weeks.lastIndex) }
    val week = weeks[selected]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ChartCard("Объём по неделям, км", "${week.dates()}: ${formatDistance(week.totals.distanceMeters)}") {
            DistanceChart(weeks, selected, onSelect = { selected = it })
        }
        if (weeks.any { it.totals.paceSecPerKm != null }) {
            val pace = week.totals.paceSecPerKm?.let { "${formatPace(it)} мин/км" } ?: "нет данных"
            ChartCard("Темп, мин/км (выше значит быстрее)", "${week.dates()}: $pace") {
                PaceChart(weeks, selected, onSelect = { selected = it })
            }
        }
    }
}

@Composable
private fun ChartCard(title: String, selection: String, chart: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(selection)
            chart()
        }
    }
}

/** Те же числа текстом: их прочитает программа для незрячих, а нарисованный график она не видит. */
@Composable
private fun WeekTable(weeks: List<WeekStatistics>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TableRow("Неделя", "Объём", "Время", "Темп", MaterialTheme.typography.labelLarge)
            weeks.asReversed().filter { it.totals.workoutCount > 0 }.forEach { week ->
                TableRow(
                    week.dates(),
                    formatDistance(week.totals.distanceMeters),
                    formatHours(week.totals.durationSec),
                    week.totals.paceSecPerKm?.let(::formatPace) ?: "–",
                    MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun TableRow(week: String, distance: String, time: String, pace: String, style: TextStyle) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(week, Modifier.weight(1.3f), style = style)
        Text(distance, Modifier.weight(1f), style = style, textAlign = TextAlign.End)
        Text(time, Modifier.weight(1.2f), style = style, textAlign = TextAlign.End)
        Text(pace, Modifier.weight(0.6f), style = style, textAlign = TextAlign.End)
    }
}
