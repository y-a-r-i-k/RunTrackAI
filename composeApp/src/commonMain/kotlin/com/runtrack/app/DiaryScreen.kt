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
import com.runtrack.diary.DiaryState
import com.runtrack.diary.WorkoutForm
import com.runtrack.diary.formatDate
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.model.paceSecPerKm
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.domain.plan.phraseExample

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
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RunTrack AI") },
                actions = {
                    TextButton(onClick = onRefresh, enabled = !state.isBusy) { Text("Обновить") }
                    TextButton(onClick = onSignOut) { Text("Выйти") }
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
                item { Text(error, color = MaterialTheme.colorScheme.error) }
            }
            state.draft?.takeUnless { it.isSaved }?.let { form ->
                item { DraftCard(form, state.isBusy, onDraftChange, onSave, onDiscard) }
            }
            // При ошибке список может быть пустым просто потому, что не загрузился
            if (state.workouts.isEmpty() && !state.isBusy && state.error == null) {
                item { Text("Пока нет ни одной тренировки. Запишите первую!") }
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
        Text("Результат по плану: ${plan.title}", style = MaterialTheme.typography.titleMedium)
        plan.series.forEach { Text(it.describe()) }
        Text(
            "${plan.phraseExample()}. Чтобы увидеть, где просел темп, перечислите время каждого отрезка через запятую. " +
                "Если не назвать отдых, возьмём его из плана.",
            style = MaterialTheme.typography.bodySmall,
        )
        TextButton(onClick = onCancel, enabled = !isBusy) { Text("Записать без плана") }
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
            label = { Text("Как побегали?") },
            placeholder = { Text(state.plan?.phraseExample() ?: "10 км за 55 минут или 6x200 по 29, отдых 2 мин") },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onParse, enabled = !state.isBusy && state.text.isNotBlank()) { Text("Разобрать") }
            if (onImportGpx != null) {
                OutlinedButton(onClick = onImportGpx, enabled = !state.isBusy) { Text("Загрузить GPX") }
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
                TextButton(onClick = onEdit, enabled = !isBusy) { Text("Изменить") }
                TextButton(onClick = { askBeforeDelete = true }, enabled = !isBusy) { Text("Удалить") }
            }
        }
    }
    if (askBeforeDelete) {
        ConfirmDialog(
            title = "Удалить тренировку?",
            text = "${workout.type.title()}, ${formatDate(workout.date)}. Вернуть её будет нельзя.",
            confirm = "Удалить",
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
                if (form.isSaved) "Изменить тренировку" else "Проверьте, всё ли верно",
                style = MaterialTheme.typography.labelLarge,
            )
            if (form.hasFixedTotals) {
                form.source.segments.forEach { Text(it.describe()) }
                Text(form.source.totals())
                PlanComparisonView(form.source)
            } else {
                FormField("Дистанция, км", form.distance, form.distanceProblem, isBusy) { onChange(form.copy(distance = it)) }
                FormField("Время", form.duration, form.durationProblem, isBusy) { onChange(form.copy(duration = it)) }
            }
            FormField("Дата", form.date, form.dateProblem, isBusy) { onChange(form.copy(date = it)) }
            ChoiceChips(WorkoutType.entries, form.type, !isBusy, { it.title() }) { onChange(form.copy(type = it)) }
            Text("Самочувствие", style = MaterialTheme.typography.labelLarge)
            ChoiceChips((1..5).toList(), form.feeling, !isBusy, ::feelingTitle) {
                // Повторное нажатие снимает выбор: указывать самочувствие не обязательно
                onChange(form.copy(feeling = if (it == form.feeling) null else it))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave, enabled = !isBusy && form.toWorkout() != null) { Text("Сохранить") }
                TextButton(onClick = onDiscard, enabled = !isBusy) { Text("Отмена") }
            }
        }
    }
}

@Composable
private fun FormField(label: String, value: String, problem: String?, isBusy: Boolean, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(WorkoutForm.MAX_FIELD_LENGTH)) },
        modifier = Modifier.fillMaxWidth(),
        enabled = !isBusy,
        label = { Text(label) },
        singleLine = true,
        isError = problem != null,
        supportingText = problem?.let { { Text(it) } },
    )
}

@Composable
private fun <T> ChoiceChips(
    options: List<T>,
    selected: T?,
    enabled: Boolean,
    title: (T) -> String,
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
        Text(workout.type.title(), style = MaterialTheme.typography.titleMedium)
        workout.segments.forEach { Text(it.describe()) }
        Text(workout.totals())
        PlanComparisonView(workout)
        workout.feeling?.let { Text("Самочувствие: ${feelingTitle(it).lowercase()}") }
        Text(formatDate(workout.date), style = MaterialTheme.typography.bodySmall)
    }
}

/** «10,0 км · 55:00 · 5:30 мин/км». */
private fun Workout.totals(): String =
    "${formatDistance(distanceMeters)} · ${formatDuration(durationSec)} · ${formatDuration(paceSecPerKm)} мин/км"
