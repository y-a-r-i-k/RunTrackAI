package com.runtrack.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import com.runtrack.app.export.ExportButton
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.diary.DiaryState
import com.runtrack.domain.model.Workout
import com.runtrack.domain.profile.BodyProfile
import com.runtrack.domain.profile.kilocalories
import com.runtrack.domain.profile.steps
import com.runtrack.domain.statistics.FigureRef
import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.domain.statistics.TrainingStatistics
import com.runtrack.domain.statistics.WeekStatistics
import com.runtrack.domain.statistics.compareWorkouts
import com.runtrack.domain.statistics.explain
import com.runtrack.domain.statistics.personalRecords
import com.runtrack.domain.statistics.trainingStatistics
import com.runtrack.goals.GoalsState
import kotlin.time.Clock
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn

/** Вкладки раздела: каждая помещается на экран без долгой прокрутки. */
internal enum class StatisticsView {
    TOTALS, GOALS, LEADERBOARD, WEEKS, COMPARISON;

    /** У цели свой срок, а рекорды и сравнение ищем за всё время, поэтому там период выбирать не нужно. */
    val hasPeriod: Boolean get() = this == TOTALS || this == WEEKS
}

private fun Strings.viewTitle(view: StatisticsView): String = when (view) {
    StatisticsView.TOTALS -> totals
    StatisticsView.GOALS -> goalsAndRecords
    StatisticsView.WEEKS -> byWeeks
    StatisticsView.COMPARISON -> thenAndNow
    StatisticsView.LEADERBOARD -> leaderboard.title
}

/** Раздел «Статистика»: итоги с графиками, цели и рекорды, рейтинги, числа по неделям и сравнение одинаковых тренировок. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StatisticsScreen(
    state: DiaryState,
    isWide: Boolean,
    period: StatisticsPeriod,
    onPeriodChange: (StatisticsPeriod) -> Unit,
    view: StatisticsView,
    onViewChange: (StatisticsView) -> Unit,
    goals: GoalsState,
    goalActions: GoalActions,
    /** null, пока не загрузился. */
    profile: BodyProfile?,
    /** Рейтинги приходят с сервера и загружаются отдельно от дневника, поэтому вкладка рисует себя сама. */
    leaderboard: LazyListScope.() -> Unit,
    /** ИИ-анализ одной из недель, в которые бегали. */
    analysis: @Composable (List<WeekStatistics>) -> Unit,
    onOpenWorkout: (Workout) -> Unit,
    onRefresh: () -> Unit,
    onExport: () -> Unit,
) {
    // Пересчитываем, только когда изменились тренировки, период или единицы, а не при каждой перерисовке
    val unit = strings.unit
    val statistics = remember(state.workouts, period, unit) {
        val today = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())
        trainingStatistics(state.workouts, today, period, unit)
    }

    val comparisons = remember(state.workouts) {
        compareWorkouts(state.workouts, Clock.System.todayIn(TimeZoneContext.System.currentTimeZone()))
    }

    val records = remember(state.workouts) {
        personalRecords(state.workouts, Clock.System.todayIn(TimeZoneContext.System.currentTimeZone()))
    }

    // Создаём здесь, а не в списке: после возврата из расчёта прокрутка и выбранная неделя останутся на месте
    // У каждой вкладки своя прокрутка
    val listStates = StatisticsView.entries.associateWith { rememberLazyListState() }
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
                    actions = {
                        // Отчёт строится за выбранный период, поэтому там, где периода нет, нет и кнопки
                        if (view.hasPeriod) {
                            ExportButton(strings.downloadReport, onExport, enabled = !state.isBusy && statistics.totals.workoutCount > 0)
                        }
                        RefreshButton(onRefresh, enabled = !state.isBusy)
                        SettingsButton()
                    },
                )
                // Прокручиваемый ряд не растягивает вкладки на весь монитор и не рвёт длинные слова на телефоне
                PrimaryScrollableTabRow(selectedTabIndex = view.ordinal, edgePadding = 0.dp) {
                    StatisticsView.entries.forEach { item ->
                        Tab(selected = item == view, onClick = { onViewChange(item) }, text = { Text(strings.viewTitle(item)) })
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            // Графикам нужна вся ширина, а таблицу и текст на большом мониторе растягивать не стоит
            modifier = Modifier.padding(innerPadding).then(if (view == StatisticsView.TOTALS) Modifier.fillMaxSize() else Modifier.readableWidth()),
            state = listStates.getValue(view),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (view.hasPeriod) item { PeriodFilter(period, onPeriodChange) }
            // Рейтингам дневник не нужен, и ошибку они показывают свою
            state.error?.takeIf { view != StatisticsView.LEADERBOARD }?.let { error ->
                item { Text(strings.describe(error), color = MaterialTheme.colorScheme.error) }
            }
            if (view == StatisticsView.LEADERBOARD) {
                leaderboard()
            } else if (view == StatisticsView.COMPARISON) {
                comparisonItems(words, comparisons, isLoaded = !state.isBusy && state.error == null)
            } else if (view == StatisticsView.GOALS) {
                item { GoalCards(state.workouts, goals, goalActions) }
                recordItems(words, records, isLoaded = !state.isBusy && state.error == null, onOpenWorkout)
            } else if (statistics.totals.workoutCount == 0) {
                if (!state.isBusy && state.error == null) item { Text(strings.noWorkoutsInPeriod) }
            } else {
                if (view == StatisticsView.WEEKS) {
                    item { analysis(statistics.weeks.filter { it.totals.workoutCount > 0 }) }
                    item { WeekTable(statistics.weeks, onExplain = { openedFigure = it }) }
                } else {
                    item { Summary(statistics, profile, isWide, onExplain = { openedFigure = it }) }
                    item { Charts(statistics.weeks, isWide, selectedWeek, { selectedWeek = it }, onExplain = { openedFigure = it }) }
                }
                item { Text(strings.tapNumberHint, style = MaterialTheme.typography.bodySmall) }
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

private class Figure(
    val label: String,
    val value: String,
    /** null у оценки: точного расчёта за ней нет. */
    val ref: FigureRef?,
    val trend: String? = null,
    /** null, когда сравнивать не с чем: тогда и объяснять нечего. */
    val trendRef: FigureRef? = null,
)

/** Главные числа периода. Шаги и калории есть, только если в личном кабинете указано, из чего их считать. */
@Composable
private fun Summary(statistics: TrainingStatistics, profile: BodyProfile?, isWide: Boolean, onExplain: (FigureRef) -> Unit) {
    val totals = statistics.totals
    val trend = statistics.trend
    val figures = listOfNotNull(
        Figure(
            label = strings.volume,
            value = strings.formatDistance(totals.distanceMeters),
            ref = FigureRef.Distance(),
            trend = strings.describeDistanceTrend(trend.distancePercent),
            trendRef = trend.distancePercent?.let { FigureRef.DistanceChange },
        ),
        totals.paceSec?.let { pace ->
            Figure(
                label = strings.paceLabel(),
                value = formatPace(pace),
                ref = FigureRef.Pace(),
                trend = strings.describePaceTrend(trend.paceSec),
                trendRef = trend.paceSec?.let { FigureRef.PaceChange },
            )
        },
        Figure(strings.time, strings.formatHours(totals.durationSec), FigureRef.Duration()),
        // Расчёт общий со временем: там перечислены все тренировки периода
        Figure(strings.workouts, totals.workoutCount.toString(), FigureRef.Duration()),
        profile?.let { body -> totals.workouts.sumOrNull { it.steps(body) } }?.let { Figure(strings.profile.steps, formatEstimate(it), ref = null) },
        profile?.let { body -> totals.workouts.sumOrNull { it.kilocalories(body) } }?.let {
            Figure("${strings.profile.calories}, ${strings.profile.kilocalories}", formatEstimate(it), ref = null)
        },
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        figures.chunked(if (!isWide) 2 else if (figures.size > 4) 3 else 4).forEach { row ->
            // IntrinsicSize.Min и fillMaxHeight вместе дают карточкам в ряду одинаковую высоту
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { FigureCard(it, Modifier.weight(1f).fillMaxHeight(), onExplain) }
            }
        }
    }
}

/** null, если числа нет хотя бы у одной тренировки. Long: сумма многих может не поместиться в Int. */
private fun List<Workout>.sumOrNull(value: (Workout) -> Int?): Long? = fold(0L as Long?) { sum, workout ->
    value(workout)?.let { sum?.plus(it) }
}

@Composable
private fun FigureCard(figure: Figure, modifier: Modifier, onExplain: (FigureRef) -> Unit) {
    Card(modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(figure.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ExplainableText(figure.value, style = MaterialTheme.typography.headlineSmall, onClick = figure.ref?.let { { onExplain(it) } })
            figure.trend?.let { trend ->
                ExplainableText(trend, style = MaterialTheme.typography.bodyMedium, onClick = figure.trendRef?.let { { onExplain(it) } })
            }
        }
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
    isWide: Boolean,
    selected: Int,
    onSelect: (Int) -> Unit,
    onExplain: (FigureRef) -> Unit,
) {
    val week = weeks[selected]

    // Рядом на широком экране, друг под другом на узком
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        maxItemsInEachRow = if (isWide) 2 else 1,
    ) {
        ChartCard(
            title = strings.volumeByWeek,
            selection = "${strings.dates(week)}: ${strings.formatDistance(week.totals.distanceMeters)}",
            modifier = Modifier.weight(1f),
            onExplain = { onExplain(FigureRef.Distance(week.monday)) }.takeIf { week.totals.workoutCount > 0 },
        ) {
            DistanceChart(weeks, selected, onSelect)
        }
        if (weeks.any { it.totals.paceSec != null }) {
            val pace = week.totals.paceSec
            ChartCard(
                title = strings.paceByWeek,
                selection = "${strings.dates(week)}: ${pace?.let { "${formatPace(it)} ${strings.paceUnit}" } ?: strings.noData}",
                modifier = Modifier.weight(1f),
                onExplain = pace?.let { { onExplain(FigureRef.Pace(week.monday)) } },
            ) {
                PaceChart(weeks, selected, onSelect)
            }
        }
    }
}

@Composable
private fun ChartCard(title: String, selection: String, modifier: Modifier, onExplain: (() -> Unit)?, chart: @Composable () -> Unit) {
    Card(modifier) {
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
                val pace = week.totals.paceSec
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
