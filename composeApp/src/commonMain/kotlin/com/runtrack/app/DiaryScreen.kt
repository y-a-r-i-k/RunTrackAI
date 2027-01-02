package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.app.export.ExportButton
import com.runtrack.app.i18n.strings
import com.runtrack.diary.DiaryState
import com.runtrack.diary.WorkoutForm
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.paceSec
import com.runtrack.domain.profile.BodyProfile
import com.runtrack.domain.profile.kilocalories
import com.runtrack.domain.profile.steps
import com.runtrack.i18n.formatDate
import com.runtrack.i18n.formatRoundedDistance

/** Всё, что можно сделать с открытой тренировкой. Собрано вместе, чтобы не передавать пять функций через каждый экран. */
internal class WorkoutActions(
    val onEdit: (Workout) -> Unit,
    val onDelete: (Workout) -> Unit,
    val onDraftChange: (WorkoutForm) -> Unit,
    val onSave: () -> Unit,
    val onDiscard: () -> Unit,
    val onFillProfile: () -> Unit,
)

/**
 * Раздел «Дневник»: список тренировок и подробности одной из них.
 * На широком экране они стоят рядом, на узком подробности открываются вместо списка.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DiaryScreen(
    state: DiaryState,
    isWide: Boolean,
    openedId: String?,
    onOpen: (Workout) -> Unit,
    onClose: () -> Unit,
    onRecord: () -> Unit,
    onRefresh: () -> Unit,
    onExport: () -> Unit,
    actions: WorkoutActions,
    /** null, пока не загрузился: тогда шагов и калорий просто не видно. */
    profile: BodyProfile?,
    /** ИИ-анализ под открытой тренировкой. */
    analysis: @Composable (Workout) -> Unit,
) {
    // Создаём здесь, а не в списке: после возврата из тренировки прокрутка останется на месте
    val listState = rememberLazyListState()
    // Удалённая тренировка пропадёт из списка, и открытой она тоже быть перестанет
    val opened = state.workouts.find { it.id == openedId }

    if (opened != null && !isWide) {
        BackHandler(onClose)
        Scaffold(
            // Без заголовка: тип и дата крупно написаны в самой карточке
            topBar = { TopAppBar(title = {}, navigationIcon = { BackButton(onClose) }) },
        ) { innerPadding ->
            WorkoutDetails(opened, state, actions, profile, analysis, Modifier.padding(innerPadding), showError = true)
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.diary) },
                actions = {
                    ExportButton(strings.exportDiary, onExport, enabled = !state.isBusy && state.workouts.isNotEmpty())
                    RefreshButton(onRefresh, enabled = !state.isBusy)
                    SettingsButton()
                },
            )
        },
        floatingActionButton = {
            // На широком экране такая кнопка уже есть в меню
            if (!isWide) {
                ExtendedFloatingActionButton(
                    text = { Text(strings.recordWorkout) },
                    icon = { Icon(AppIcons.Add, contentDescription = null) },
                    onClick = onRecord,
                )
            }
        },
    ) { innerPadding ->
        if (isWide) {
            // Пока ничего не выбрали, показываем последнюю тренировку, а не пустое место
            val shown = opened ?: state.workouts.firstOrNull()
            Row(Modifier.padding(innerPadding)) {
                WorkoutList(state, listState, selectedId = shown?.id, onOpen, Modifier.width(340.dp))
                if (shown != null) WorkoutDetails(shown, state, actions, profile, analysis, Modifier.weight(1f), showError = false)
            }
        } else {
            WorkoutList(state, listState, selectedId = null, onOpen, Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun WorkoutList(
    state: DiaryState,
    listState: LazyListState,
    selectedId: String?,
    onOpen: (Workout) -> Unit,
    modifier: Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        // Снизу больше места, чтобы кнопка записи не закрывала последнюю тренировку
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.error?.let { error ->
            item { Text(strings.describe(error), color = MaterialTheme.colorScheme.error) }
        }
        // При ошибке список может быть пустым просто потому, что не загрузился
        if (state.workouts.isEmpty() && !state.isBusy && state.error == null) {
            item { Text(strings.noWorkouts) }
        }
        items(state.workouts, key = { it.id }) { workout ->
            WorkoutRow(workout, isSelected = workout.id == selectedId, onClick = { onOpen(workout) })
        }
    }
}

/** Только главное: остальное видно, когда тренировку откроют. */
@Composable
private fun WorkoutRow(workout: Workout, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) colors.secondaryContainer else colors.surfaceContainer),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.workoutType(workout.type), style = MaterialTheme.typography.titleMedium)
                Text(
                    strings.language.formatDate(workout.date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.formatDistance(workout.distanceMeters), style = MaterialTheme.typography.titleMedium)
                Text(
                    "${formatPace(workout.paceSec(strings.unit))} ${strings.paceUnit}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WorkoutDetails(
    workout: Workout,
    state: DiaryState,
    actions: WorkoutActions,
    profile: BodyProfile?,
    analysis: @Composable (Workout) -> Unit,
    modifier: Modifier,
    showError: Boolean,
) {
    val form = state.draft?.takeIf { it.isSaved && it.source.id == workout.id }

    // У другой тренировки своя прокрутка и своё окно удаления
    key(workout.id) {
        Column(
            modifier.imePadding().readableWidth().verticalScroll(rememberScrollState()).padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (showError) state.error?.let { Text(strings.describe(it), color = MaterialTheme.colorScheme.error) }
            if (form != null) {
                DraftCard(form, state.isBusy, actions.onDraftChange, actions.onSave, actions.onDiscard)
            } else {
                WorkoutCard(workout, state.isBusy, profile, actions)
                analysis(workout)
            }
        }
    }
}

@Composable
private fun WorkoutCard(workout: Workout, isBusy: Boolean, profile: BodyProfile?, actions: WorkoutActions) {
    var askBeforeDelete by remember { mutableStateOf(false) }
    val steps = profile?.let(workout::steps)
    val kilocalories = profile?.let(workout::kilocalories)

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column {
                Text(strings.workoutType(workout.type), style = MaterialTheme.typography.headlineSmall)
                Text(strings.language.formatDate(workout.date), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Metric(strings.distanceLabel(), strings.language.formatRoundedDistance(workout.distanceMeters.toLong(), strings.unit))
                Metric(strings.time, formatDuration(workout.durationSec))
                Metric(strings.paceLabel(), formatPace(workout.paceSec(strings.unit)))
                if (steps != null) Metric(strings.profile.steps, formatEstimate(steps.toLong()))
                if (kilocalories != null) Metric("${strings.profile.calories}, ${strings.profile.kilocalories}", formatEstimate(kilocalories.toLong()))
            }
            if (profile != null && steps == null && kilocalories == null) {
                TextButton(onClick = actions.onFillProfile) { Text(strings.profile.fillIn) }
            }
            workout.segments.forEach { Text(strings.describe(it)) }
            PlanComparisonView(workout)
            workout.feeling?.let { Text(strings.feelingLine(it)) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { actions.onEdit(workout) }, enabled = !isBusy) { Text(strings.edit) }
                OutlinedButton(onClick = { askBeforeDelete = true }, enabled = !isBusy) { Text(strings.delete) }
            }
        }
    }
    if (askBeforeDelete) {
        ConfirmDialog(
            title = strings.deleteWorkoutQuestion,
            text = "${strings.workoutType(workout.type)}, ${strings.language.formatDate(workout.date)}. ${strings.workoutCannotBeRestored}",
            confirm = strings.delete,
            onConfirm = { askBeforeDelete = false; actions.onDelete(workout) },
            onDismiss = { askBeforeDelete = false },
        )
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.headlineMedium)
    }
}
