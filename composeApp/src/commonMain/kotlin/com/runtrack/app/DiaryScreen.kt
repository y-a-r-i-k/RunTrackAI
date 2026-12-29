package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.diary.DiaryState
import com.runtrack.diary.WorkoutForm
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.model.paceSecPerKm
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.domain.plan.phraseExample
import com.runtrack.i18n.formatDate
import com.runtrack.i18n.formatKilometers
import kotlinx.datetime.LocalDate

/** Экран дневника: получает готовое состояние и сообщает о действиях пользователя. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DiaryScreen(
    state: DiaryState,
    onTextChange: (String) -> Unit,
    onParse: () -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onRefresh: () -> Unit,
    onDraftChange: (WorkoutForm) -> Unit,
    onEdit: (Workout) -> Unit,
    onDelete: (Workout) -> Unit,
    onImportGpx: (() -> Unit)?,
    onCancelResult: () -> Unit,
    onSignOut: () -> Unit,
    languageMenu: @Composable () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // В немецком и французском кнопки длиннее: на узком экране название уменьшается, а не рвётся на две строки
                    Text(
                        "RunTrack AI",
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = MaterialTheme.typography.titleLarge.fontSize),
                    )
                },
                actions = {
                    languageMenu()
                    TextButton(onClick = onRefresh, enabled = !state.isBusy) { Text(strings.refresh) }
                    TextButton(onClick = onSignOut) { Text(strings.signOut) }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.plan?.let { plan ->
                item { PlanHeader(plan, state.isBusy, onCancelResult) }
            }
            item { PhraseInput(state, onTextChange, onParse, onImportGpx) }
            state.error?.let { error ->
                item { Text(strings.describe(error), color = MaterialTheme.colorScheme.error) }
            }
            state.draft?.takeUnless { it.isSaved }?.let { form ->
                item { DraftCard(form, state.isBusy, onDraftChange, onSave, onDiscard) }
            }
            // При ошибке список может быть пустым просто потому, что не загрузился
            if (state.workouts.isEmpty() && !state.isBusy && state.error == null) {
                item { Text(strings.noWorkouts) }
            }
            items(state.workouts, key = { it.id }) { workout ->
                val form = state.draft?.takeIf { it.isSaved && it.source.id == workout.id }
                // Правим на месте карточки, чтобы не искать форму вверху длинного списка
                if (form != null) {
                    DraftCard(form, state.isBusy, onDraftChange, onSave, onDiscard)
                } else {
                    WorkoutCard(workout, state.isBusy, onEdit = { onEdit(workout) }, onDelete = { onDelete(workout) })
                }
            }
        }
    }
}

/** Напоминает, к какому плану относится следующая фраза. */
@Composable
private fun PlanHeader(plan: WorkoutPlan, isBusy: Boolean, onCancel: () -> Unit) {
    Column {
        Text(strings.planResult(plan.title), style = MaterialTheme.typography.titleMedium)
        plan.series.forEach { Text(strings.describe(it)) }
        Text(
            "${strings.phraseExample(plan.phraseExample())}. ${strings.planHint}",
            style = MaterialTheme.typography.bodySmall,
        )
        TextButton(onClick = onCancel, enabled = !isBusy) { Text(strings.recordWithoutPlan) }
    }
}

@Composable
private fun PhraseInput(
    state: DiaryState,
    onTextChange: (String) -> Unit,
    onParse: () -> Unit,
    onImportGpx: (() -> Unit)?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = state.text,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxWidth(),
            // Пока ждём ответ, фразу менять нельзя: иначе разбор придёт уже не к ней
            enabled = !state.isBusy,
            label = { Text(strings.howWasRun) },
            placeholder = { Text(state.plan?.let { strings.phraseExample(it.phraseExample()) } ?: strings.phraseExamplesText()) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onParse, enabled = !state.isBusy && state.text.isNotBlank()) { Text(strings.parse) }
            if (onImportGpx != null) {
                OutlinedButton(onClick = onImportGpx, enabled = !state.isBusy) { Text(strings.uploadGpx) }
            }
        }
    }
}

@Composable
private fun WorkoutCard(workout: Workout, isBusy: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    var askBeforeDelete by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)) {
            WorkoutInfo(workout)
            Row {
                TextButton(onClick = onEdit, enabled = !isBusy) { Text(strings.edit) }
                TextButton(onClick = { askBeforeDelete = true }, enabled = !isBusy) { Text(strings.delete) }
            }
        }
    }
    if (askBeforeDelete) {
        ConfirmDialog(
            title = strings.deleteWorkoutQuestion,
            text = "${strings.workoutType(workout.type)}, ${strings.language.formatDate(workout.date)}. ${strings.workoutCannotBeRestored}",
            confirm = strings.delete,
            onConfirm = { askBeforeDelete = false; onDelete() },
            onDismiss = { askBeforeDelete = false },
        )
    }
}

@Composable
private fun DraftCard(
    form: WorkoutForm,
    isBusy: Boolean,
    onChange: (WorkoutForm) -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (form.isSaved) strings.editWorkout else strings.checkDraft,
                style = MaterialTheme.typography.labelLarge,
            )
            if (form.hasFixedTotals) {
                form.source.segments.forEach { Text(strings.describe(it)) }
                Text(strings.totals(form.source))
                PlanComparisonView(form.source)
            } else {
                FormField(strings.distanceKm, form.distance, form.isDistanceValid, form.language.formatKilometers(10_500), isBusy) { onChange(form.copy(distance = it)) }
                FormField(strings.time, form.duration, form.isDurationValid, "55:30, 1:05:00", isBusy) { onChange(form.copy(duration = it)) }
            }
            FormField(strings.date, form.date, form.isDateValid, form.language.formatDate(LocalDate(2026, 12, 29)), isBusy) { onChange(form.copy(date = it)) }
            ChoiceChips(WorkoutType.entries, form.type, !isBusy, { strings.workoutType(it) }) { onChange(form.copy(type = it)) }
            Text(strings.feeling, style = MaterialTheme.typography.labelLarge)
            ChoiceChips((1..5).toList(), form.feeling, !isBusy, { strings.feelingTitle(it) }) {
                // Повторное нажатие снимает выбор: указывать самочувствие не обязательно
                onChange(form.copy(feeling = if (it == form.feeling) null else it))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave, enabled = !isBusy && form.toWorkout() != null) { Text(strings.save) }
                TextButton(onClick = onDiscard, enabled = !isBusy) { Text(strings.cancel) }
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    isValid: Boolean,
    /** Верное значение, которое показываем, когда введено неверное. */
    example: String,
    isBusy: Boolean,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(WorkoutForm.MAX_FIELD_LENGTH)) },
        modifier = Modifier.fillMaxWidth(),
        enabled = !isBusy,
        label = { Text(label) },
        singleLine = true,
        isError = !isValid,
        supportingText = if (isValid) null else { { Text(strings.forExample(example)) } },
    )
}

@Composable
private fun <T> ChoiceChips(
    options: List<T>,
    selected: T?,
    enabled: Boolean,
    title: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    // FlowRow переносит варианты на новую строку, если экран узкий
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                enabled = enabled,
                label = { Text(title(option)) },
            )
        }
    }
}

@Composable
private fun WorkoutInfo(workout: Workout) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(strings.workoutType(workout.type), style = MaterialTheme.typography.titleMedium)
        workout.segments.forEach { Text(strings.describe(it)) }
        Text(strings.totals(workout))
        PlanComparisonView(workout)
        workout.feeling?.let { Text(strings.feelingLine(it)) }
        Text(strings.language.formatDate(workout.date), style = MaterialTheme.typography.bodySmall)
    }
}

/** «10,0 км · 55:00 · 5:30 мин/км». */
private fun Strings.totals(workout: Workout): String =
    "${formatDistance(workout.distanceMeters)} · ${formatDuration(workout.durationSec)} · ${formatDuration(workout.paceSecPerKm)} $minutesPerKilometer"
