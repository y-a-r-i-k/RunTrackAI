package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.diary.WorkoutForm
import com.runtrack.domain.ai.AiNote
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.model.paceSec
import com.runtrack.i18n.formatDate
import com.runtrack.i18n.formatThousandths
import kotlinx.datetime.LocalDate

/** Форма тренировки: одна и та же для проверки новой записи и для правки сохранённой. */
@Composable
internal fun DraftCard(
    form: WorkoutForm,
    isBusy: Boolean,
    onChange: (WorkoutForm) -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (form.isSaved) strings.editWorkout else strings.checkDraft,
                style = MaterialTheme.typography.titleMedium,
            )
            form.aiNote?.let { AiNoteView(it) }
            if (form.hasFixedTotals) {
                form.source.segments.forEach { Text(strings.describe(it)) }
                Text(strings.totals(form.source))
                PlanComparisonView(form.source)
            } else {
                FormField(
                    // Единицы самой формы, а не настройки: их могли сменить, пока форма открыта
                    strings.distanceLabel(form.unit),
                    form.distance,
                    form.isDistanceValid,
                    form.language.formatThousandths(10_500),
                    isBusy,
                ) { onChange(form.copy(distance = it)) }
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
private fun AiNoteView(note: AiNote) {
    Column {
        Text(strings.analysis.phraseReadByAi, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (note.unusedNumbers.isNotEmpty()) Text(strings.analysis.unusedNumbers(note.unusedNumbers.joinToString()))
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

/** «10,0 км · 55:00 · 5:30 мин/км». */
private fun Strings.totals(workout: Workout): String =
    "${formatDistance(workout.distanceMeters)} · ${formatDuration(workout.durationSec)} · ${formatPace(workout.paceSec(unit))} $paceUnit"
