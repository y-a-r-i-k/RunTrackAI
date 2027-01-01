package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.domain.goal.GoalProgress
import com.runtrack.domain.goal.goalProgress
import com.runtrack.domain.model.Workout
import com.runtrack.goals.GoalsState
import com.runtrack.i18n.formatExactDistance
import com.runtrack.i18n.formatThousandths
import kotlin.time.Clock
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn

/** Что можно сделать с целью. onDone вызывается, только если сервер принял изменение. */
internal class GoalActions(
    val onSave: (Goal, onDone: () -> Unit) -> Unit,
    val onRemove: (GoalPeriod, onDone: () -> Unit) -> Unit,
    val onDismissError: () -> Unit,
)

/** Цели на неделю и на месяц с прогрессом. */
@Composable
internal fun GoalCards(workouts: List<Workout>, state: GoalsState, actions: GoalActions) {
    var editing by rememberSaveable { mutableStateOf<GoalPeriod?>(null) }
    val today = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GoalPeriod.entries.forEach { period ->
            GoalCard(
                progress = goalProgress(workouts, state.goals.orEmpty(), period, today),
                // Пока цели не загрузились, менять нечего: мы ещё не знаем, есть ли она
                onEdit = if (state.goals == null) null else ({ editing = period }),
            )
        }
        // Ошибку сохранения показывает само окно
        if (editing == null) {
            state.error?.let { Text(strings.describe(it), color = MaterialTheme.colorScheme.error) }
        }
    }

    editing?.let { period ->
        GoalDialog(
            period = period,
            current = state.goals?.find { it.period == period },
            state = state,
            actions = actions,
            onClose = {
                editing = null
                actions.onDismissError()
            },
        )
    }
}

@Composable
private fun GoalCard(progress: GoalProgress, onEdit: (() -> Unit)?) {
    val target = progress.targetMeters
    val percent = progress.percent
    val unit = strings.unit
    val done = progress.shownDone(unit)

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.goalTitle(progress.period), style = MaterialTheme.typography.titleMedium)
            Text(
                strings.dates(progress.dates),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (target == null || percent == null) {
                Text(withUnit(done), style = MaterialTheme.typography.headlineSmall)
            } else {
                Text(
                    strings.doneOf(strings.language.formatThousandths(done), withUnit(unit.toThousandths(target.toLong()))),
                    style = MaterialTheme.typography.headlineSmall,
                )
                LinearProgressIndicator(progress = { (percent / 100f).coerceAtMost(1f) }, modifier = Modifier.fillMaxWidth())
                val result = if (progress.isReached) strings.goalReached else strings.goalLeft(withUnit(unit.toThousandths(target.toLong()) - done))
                Text("$percent% · $result")
            }
            onEdit?.let { TextButton(onClick = it) { Text(if (target == null) strings.setGoal else strings.edit) } }
        }
    }
}

@Composable
private fun withUnit(thousandths: Long): String = "${strings.language.formatThousandths(thousandths)} ${strings.distanceUnit}"

@Composable
private fun GoalDialog(period: GoalPeriod, current: Goal?, state: GoalsState, actions: GoalActions, onClose: () -> Unit) {
    val unit = strings.unit
    val currentText = current?.let { strings.language.formatExactDistance(it.distanceMeters.toLong(), unit) }.orEmpty()
    var text by rememberSaveable { mutableStateOf(currentText) }
    // Поле не трогали, значит цель прежняя: пересчёт в мили и обратно сдвинул бы её на метр
    val goal = if (current != null && text == currentText) current else Goal.fromText(period, text, unit)
    val limits = Goal.limits(unit)
    val error = state.error

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(strings.goalTitle(period)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(MAX_GOAL_LENGTH) },
                    label = { Text(strings.distanceLabel()) },
                    supportingText = { Text(strings.goalLimits(limits.first, limits.last)) },
                    // Пустое поле ещё не ошибка: человек просто не начал вводить
                    isError = goal == null && text.isNotEmpty(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (error != null) Text(strings.describe(error), color = MaterialTheme.colorScheme.error)
                if (current != null) {
                    TextButton(onClick = { actions.onRemove(period, onClose) }, enabled = !state.isBusy) { Text(strings.removeGoal) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { goal?.let { actions.onSave(it, onClose) } }, enabled = goal != null && !state.isBusy) {
                Text(strings.save)
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(strings.cancel) } },
    )
}

/** «1000,000»: длиннее не бывает ни одна верная цель. */
private const val MAX_GOAL_LENGTH = 8
