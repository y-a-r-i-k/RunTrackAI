package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.error.AppError
import com.runtrack.templates.StepForm
import com.runtrack.templates.TemplateEditor
import com.runtrack.templates.TemplateForm

/** Форма своего шаблона: одна и та же для нового, для правки и для копии. */
@Composable
internal fun TemplateFormScreen(
    editor: TemplateEditor,
    error: AppError?,
    isBusy: Boolean,
    onChange: ((TemplateForm) -> TemplateForm) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
) {
    var isLeaving by remember { mutableStateOf(false) }
    // Длинную форму обидно потерять из-за случайного нажатия, поэтому переспрашиваем
    val leave = { if (editor.hasChanges) isLeaving = true else onClose() }
    val form = editor.form

    BackHandler(leave)
    if (isLeaving) {
        ConfirmDialog(
            title = strings.leaveQuestion,
            text = strings.leaveWarning,
            confirm = strings.leave,
            onConfirm = onClose,
            onDismiss = { isLeaving = false },
        )
    }

    TemplatesScaffold(
        title = if (editor.isNew) strings.newTemplate else strings.editTemplate,
        navigation = { TextButton(onClick = leave, enabled = !isBusy) { Text(strings.back) } },
    ) { contentModifier ->
        LazyColumn(
            // imePadding поднимает форму над клавиатурой телефона
            modifier = contentModifier.imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { MainFields(form, onChange) }
            itemsIndexed(form.steps, key = { _, step -> step.key }) { index, step ->
                StepFields(
                    number = index + 1,
                    step = step,
                    isFirst = index == 0,
                    isLast = index == form.steps.lastIndex,
                    onChange = { change -> onChange { it.changeStep(step.key, change) } },
                    onMove = { offset -> onChange { it.moveStep(step.key, offset) } },
                    onRemove = { onChange { it.removeStep(step.key) } },
                )
            }
            item {
                OutlinedButton(onClick = { onChange { it.addStep() } }, enabled = form.canAddStep && !isBusy) {
                    Text(strings.addStep)
                }
            }
            // Ошибка рядом с кнопкой: наверху длинной формы её не было бы видно
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    error?.let { Text(strings.describe(it), color = MaterialTheme.colorScheme.error) }
                    Button(onClick = onSave, enabled = !isBusy) { Text(strings.save) }
                }
            }
        }
    }
}

@Composable
private fun MainFields(form: TemplateForm, onChange: ((TemplateForm) -> TemplateForm) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = form.title,
            onValueChange = { text -> onChange { it.withTitle(text) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(strings.templateTitle) },
            singleLine = true,
        )
        OutlinedTextField(
            value = form.description,
            onValueChange = { text -> onChange { it.withDescription(text) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(strings.templateDescription) },
        )
        Text(strings.categoryLabel, style = MaterialTheme.typography.labelLarge)
        ChoiceChips(TemplateCategory.entries, form.category, { strings.category(it) }) { category -> onChange { it.copy(category = category) } }
        Text(strings.levelLabel, style = MaterialTheme.typography.labelLarge)
        ChoiceChips(TemplateLevel.entries, form.level, { strings.level(it) }) { level -> onChange { it.copy(level = level) } }
    }
}

@Composable
private fun StepFields(
    number: Int,
    step: StepForm,
    isFirst: Boolean,
    isLast: Boolean,
    onChange: ((StepForm) -> StepForm) -> Unit,
    onMove: (offset: Int) -> Unit,
    onRemove: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.step(number), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = step.title,
                onValueChange = { text -> onChange { it.withTitle(text) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.whatToDo) },
                placeholder = { Text(strings.whatToDoExample) },
                singleLine = true,
            )
            ChoiceChips(StepUnit.entries, step.unit, { strings.stepUnit(it) }) { unit -> onChange { it.withUnit(unit) } }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = step.amount,
                    onValueChange = { text -> onChange { it.withAmount(text) } },
                    modifier = Modifier.weight(1f),
                    label = { Text(strings.stepAmount(step.unit)) },
                    placeholder = { Text(if (step.unit == StepUnit.SECONDS) "1:30" else "200") },
                    singleLine = true,
                    // Для времени нужно двоеточие, а на цифровой клавиатуре его нет
                    keyboardOptions = if (step.unit == StepUnit.SECONDS) KeyboardOptions.Default else NumberKeyboard,
                )
                OutlinedTextField(
                    value = step.reps,
                    onValueChange = { text -> onChange { it.withReps(text) } },
                    modifier = Modifier.weight(1f),
                    label = { Text(strings.repsLabel) },
                    singleLine = true,
                    keyboardOptions = NumberKeyboard,
                )
            }
            if (step.hasRest) {
                OutlinedTextField(
                    value = step.rest,
                    onValueChange = { text -> onChange { it.withRest(text) } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(strings.restBetweenReps) },
                    placeholder = { Text("1:30") },
                    singleLine = true,
                )
            }
            OutlinedTextField(
                value = step.hint,
                onValueChange = { text -> onChange { it.withHint(text) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.hintLabel) },
            )
            FlowRow {
                TextButton(onClick = { onMove(-1) }, enabled = !isFirst) { Text(strings.moveUp) }
                TextButton(onClick = { onMove(1) }, enabled = !isLast) { Text(strings.moveDown) }
                TextButton(onClick = onRemove, enabled = !(isFirst && isLast)) { Text(strings.removeStep) }
            }
        }
    }
}

private val NumberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

@Composable
private fun <T> ChoiceChips(options: List<T>, selected: T, title: @Composable (T) -> String, onSelect: (T) -> Unit) {
    // FlowRow переносит варианты на новую строку, если экран узкий
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(selected = option == selected, onClick = { onSelect(option) }, label = { Text(title(option)) })
        }
    }
}

@Composable
internal fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
    )
}
