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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.diary.DiaryState
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.model.paceSecPerKm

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
    onDraftTypeChange: (WorkoutType) -> Unit,
    onImportGpx: (() -> Unit)?,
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
            item { PhraseInput(state, onTextChange, onParse, onImportGpx) }
            state.error?.let { error ->
                item { Text(error, color = MaterialTheme.colorScheme.error) }
            }
            state.draft?.let { draft ->
                item { DraftCard(draft, state.isBusy, onSave, onDiscard, onDraftTypeChange) }
            }
            // При ошибке список может быть пустым просто потому, что не загрузился
            if (state.workouts.isEmpty() && !state.isBusy && state.error == null) {
                item { Text("Пока нет ни одной тренировки. Запишите первую!") }
            }
            items(state.workouts, key = { it.id }) { workout ->
                Card(Modifier.fillMaxWidth()) { WorkoutInfo(workout, Modifier.padding(16.dp)) }
            }
        }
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
            placeholder = { Text("6x200 по 29, отдых 2 мин") },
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
private fun DraftCard(
    draft: Workout,
    isBusy: Boolean,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onTypeChange: (WorkoutType) -> Unit,
) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Проверьте, всё ли верно", style = MaterialTheme.typography.labelLarge)
            WorkoutInfo(draft)
            // Без отрезков тренировка приходит из файла, а в нём нет типа
            if (draft.segments.isEmpty()) TypePicker(draft.type, enabled = !isBusy, onTypeChange)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave, enabled = !isBusy) { Text("Сохранить") }
                TextButton(onClick = onDiscard, enabled = !isBusy) { Text("Отмена") }
            }
        }
    }
}

@Composable
private fun TypePicker(selected: WorkoutType, enabled: Boolean, onSelect: (WorkoutType) -> Unit) {
    // FlowRow переносит варианты на новую строку, если экран узкий
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WorkoutType.entries.forEach { type ->
            FilterChip(
                selected = type == selected,
                onClick = { onSelect(type) },
                enabled = enabled,
                label = { Text(type.title()) },
            )
        }
    }
}

@Composable
private fun WorkoutInfo(workout: Workout, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(workout.type.title(), style = MaterialTheme.typography.titleMedium)
        workout.segments.forEach { Text(it.describe()) }
        Text(
            "${formatDistance(workout.distanceMeters)} · ${formatDuration(workout.durationSec)} · " +
                "${formatDuration(workout.paceSecPerKm)} мин/км",
        )
        Text(workout.date.toString(), style = MaterialTheme.typography.bodySmall)
    }
}
