package com.runtrack.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.week.DayPlan
import com.runtrack.domain.week.PlannedWorkout
import com.runtrack.domain.week.WeekPlan
import com.runtrack.i18n.formatDayAndMonth
import com.runtrack.templates.TemplatesState
import com.runtrack.week.WeekPlanState
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

internal class WeekPlanActions(
    val onShowWeek: (LocalDate) -> Unit,
    val onRefresh: () -> Unit,
    val onAdd: (WorkoutTemplate, LocalDate) -> Unit,
    val onDone: (PlannedWorkout, Boolean) -> Unit,
    val onMove: (PlannedWorkout, LocalDate) -> Unit,
    val onRemove: (PlannedWorkout) -> Unit,
    val onOpen: (WorkoutTemplate) -> Unit,
)

internal fun today(): LocalDate = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())

private fun Strings.weekday(date: LocalDate): String = weekdays[date.dayOfWeek.ordinal]

/** Вкладка «План на неделю»: семь дней с тренировками из шаблонов. */
@Composable
internal fun WeekPlanScreen(
    state: WeekPlanState,
    templates: TemplatesState,
    tabs: @Composable () -> Unit,
    actions: WeekPlanActions,
) {
    val today = today()
    val plan = state.plan
    // День, для которого выбирают тренировку. null, если окно выбора закрыто
    var choosingFor by remember { mutableStateOf<LocalDate?>(null) }

    TemplatesScaffold(
        title = strings.workouts,
        tabs = tabs,
        actions = { RefreshButton(actions.onRefresh, enabled = !state.isBusy) },
    ) { contentModifier ->
        LazyVerticalGrid(
            // Как в шаблонах: один столбец на телефоне, три на мониторе
            columns = GridCells.Adaptive(minSize = 300.dp),
            modifier = contentModifier,
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            fullWidthItem { WeekHeader(state, today, actions.onShowWeek) }
            state.error?.let { error ->
                fullWidthItem { Text(strings.describe(error), color = MaterialTheme.colorScheme.error) }
            }
            if (plan != null) {
                fullWidthItem { if (plan.total == 0) Text(strings.emptyWeekHint) else WeekProgress(plan) }
                items(plan.days, key = { it.date.toString() }) { day ->
                    DayCard(day, plan, templates, today, isBusy = state.isBusy, onAdd = { choosingFor = day.date }, actions)
                }
            }
        }
    }

    choosingFor?.let { day ->
        TemplateDialog(
            templates = templates,
            onChoose = {
                choosingFor = null
                actions.onAdd(it, day)
            },
            onDismiss = { choosingFor = null },
        )
    }
}

@Composable
private fun WeekHeader(state: WeekPlanState, today: LocalDate, onShowWeek: (LocalDate) -> Unit) {
    val monday = state.week.start
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onShowWeek(monday.minus(1, DateTimeUnit.WEEK)) }, enabled = !state.isBusy) {
            Icon(AppIcons.Previous, contentDescription = strings.previousWeek)
        }
        Text(strings.dates(state.week), style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = { onShowWeek(monday.plus(1, DateTimeUnit.WEEK)) }, enabled = !state.isBusy) {
            Icon(AppIcons.Next, contentDescription = strings.nextWeek)
        }
        if (today !in state.week) {
            TextButton(onClick = { onShowWeek(today) }, enabled = !state.isBusy) { Text(strings.thisWeek) }
        }
    }
}

@Composable
private fun WeekProgress(plan: WeekPlan) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${strings.done}: ${strings.doneOf(plan.done.toString(), plan.total.toString())}")
        LinearProgressIndicator(progress = { plan.done.toFloat() / plan.total }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun DayCard(
    day: DayPlan,
    plan: WeekPlan,
    templates: TemplatesState,
    today: LocalDate,
    isBusy: Boolean,
    onAdd: () -> Unit,
    actions: WeekPlanActions,
) {
    val isToday = day.date == today
    // Светлый фон, а не primaryContainer: на том не видна пустая галочка
    val colors = if (isToday) CardDefaults.cardColors(MaterialTheme.colorScheme.secondaryContainer) else CardDefaults.cardColors()
    Card(Modifier.fillMaxWidth(), colors = colors) {
        Column(Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(strings.weekday(day.date), style = MaterialTheme.typography.titleMedium)
                    val date = strings.language.formatDayAndMonth(day.date)
                    // Словом, а не только цветом: цвет различают не все
                    Text(if (isToday) "$date · ${strings.today}" else date, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onAdd, enabled = !isBusy && !day.isFull) {
                    Icon(AppIcons.Add, contentDescription = "${strings.chooseWorkout}: ${strings.weekday(day.date)}")
                }
            }
            day.workouts.forEach { workout ->
                // null, если шаблон удалили: тогда остаётся название, но открыть уже нечего
                val template = templates.library.find(workout.templateId)
                PlannedRow(workout, template, plan, today, isBusy, actions)
            }
        }
    }
}

@Composable
private fun PlannedRow(
    workout: PlannedWorkout,
    template: WorkoutTemplate?,
    plan: WeekPlan,
    today: LocalDate,
    isBusy: Boolean,
    actions: WeekPlanActions,
) {
    // Из шаблона название приходит на текущем языке, а сохранённое осталось бы на прежнем
    val title = template?.title ?: workout.title
    val doneDescription = "${strings.done}: $title"

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = workout.isDone,
            onCheckedChange = { actions.onDone(workout, it) },
            modifier = Modifier.semantics { contentDescription = doneDescription },
            enabled = !isBusy && workout.canBeDone(today),
        )
        Text(
            title,
            Modifier
                .weight(1f)
                .then(if (template == null) Modifier else Modifier.clickable { actions.onOpen(template) })
                .padding(vertical = 12.dp),
            textDecoration = if (workout.isDone) TextDecoration.LineThrough else null,
        )
        PlannedMenu(workout, title, plan, isBusy, actions)
    }
}

/** Перенос на другой день этой недели и удаление из плана. */
@Composable
private fun PlannedMenu(workout: PlannedWorkout, title: String, plan: WeekPlan, isBusy: Boolean, actions: WeekPlanActions) {
    var isOpen by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { isOpen = true }, enabled = !isBusy) {
            Icon(AppIcons.More, contentDescription = "${strings.edit}: $title")
        }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }) {
            Text(
                strings.moveTo,
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
            )
            plan.days.filter { it.date != workout.date }.forEach { day ->
                DropdownMenuItem(
                    text = { Text(strings.weekday(day.date)) },
                    onClick = {
                        isOpen = false
                        actions.onMove(workout, day.date)
                    },
                    enabled = !day.isFull,
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(strings.removeFromPlan) },
                onClick = {
                    isOpen = false
                    actions.onRemove(workout)
                },
            )
        }
    }
}

@Composable
private fun TemplateDialog(templates: TemplatesState, onChoose: (WorkoutTemplate) -> Unit, onDismiss: () -> Unit) {
    // Содержимое списка описывает обычная функция, а не composable, поэтому слова берём заранее
    val words = strings
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.chooseWorkout) },
        text = {
            LazyColumn {
                // Шаблоны могли не загрузиться, пустое окно этого не объяснило бы
                templates.error?.let { item { Text(words.describe(it), color = MaterialTheme.colorScheme.error) } }
                templateRows(words, words.myTemplates, templates.library.own, onChoose)
                templateRows(words, words.readyTemplates, templates.library.builtIn, onChoose)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
    )
}

private fun LazyListScope.templateRows(
    words: Strings,
    title: String,
    templates: List<WorkoutTemplate>,
    onChoose: (WorkoutTemplate) -> Unit,
) {
    if (templates.isEmpty()) return
    item { Text(title, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleSmall) }
    items(templates, key = { it.id }) { template ->
        Column(Modifier.fillMaxWidth().clickable { onChoose(template) }.padding(vertical = 8.dp)) {
            Text(template.title, color = MaterialTheme.colorScheme.onSurface)
            Text(words.summary(template), style = MaterialTheme.typography.bodySmall)
        }
    }
}
