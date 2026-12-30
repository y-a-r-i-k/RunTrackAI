package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.runtrack.app.i18n.strings
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.domain.plan.toPlan
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.error.AppError
import com.runtrack.templates.TemplatesState

/** Раздел «Тренировки»: список шаблонов или шаги открытого шаблона. */
@Composable
internal fun TemplatesScreen(
    state: TemplatesState,
    onLevelChange: (TemplateLevel) -> Unit,
    onOpen: (WorkoutTemplate) -> Unit,
    onClose: () -> Unit,
    onRefresh: () -> Unit,
    onCreate: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onRecord: (WorkoutPlan) -> Unit,
    onDelete: () -> Unit,
) {
    // Создаём здесь, а не в списке: после возврата из шаблона прокрутка останется на месте
    val listState = rememberLazyListState()
    val opened = state.opened
    // Содержимое списка описывает обычная функция, а не composable, поэтому слова берём заранее
    val words = strings

    if (opened != null) {
        BackHandler(onClose)
        TemplateDetails(opened, state.isOpenedOwn, state.isBusy, state.error, onClose, onEdit, onCopy, onRecord, onDelete)
        return
    }

    TemplatesScaffold(
        title = strings.workouts,
        actions = { TextButton(onClick = onRefresh, enabled = !state.isBusy) { Text(strings.refresh) } },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier,
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { LevelFilter(state.level, onLevelChange) }
            state.error?.let { error ->
                item { Text(strings.describe(error), color = MaterialTheme.colorScheme.error) }
            }
            item { Button(onClick = onCreate, enabled = !state.isBusy) { Text(strings.createTemplate) } }
            templateGroup(words.myTemplates, state.visibleOwn, onOpen)
            templateGroup(words.readyTemplates, state.visibleBuiltIn, onOpen)
        }
    }
}

private fun LazyListScope.templateGroup(title: String, templates: List<WorkoutTemplate>, onOpen: (WorkoutTemplate) -> Unit) {
    // Заголовок над пустым местом только сбивал бы с толку
    if (templates.isEmpty()) return
    item { Text(title, style = MaterialTheme.typography.titleLarge) }
    items(templates, key = { it.id }) { template ->
        Card(onClick = { onOpen(template) }, modifier = Modifier.fillMaxWidth()) {
            TemplateSummary(template, Modifier.padding(16.dp))
        }
    }
}

@Composable
private fun LevelFilter(selected: TemplateLevel, onChange: (TemplateLevel) -> Unit) {
    // FlowRow переносит кнопки на новую строку, если они не помещаются на узком экране
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TemplateLevel.entries.forEach { level ->
            FilterChip(
                selected = level == selected,
                onClick = { onChange(level) },
                label = { Text(if (level == TemplateLevel.ANY) strings.allLevels else strings.level(level)) },
            )
        }
    }
}

@Composable
private fun TemplateSummary(template: WorkoutTemplate, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(template.title, style = MaterialTheme.typography.titleMedium)
        if (template.description.isNotEmpty()) Text(template.description)
        Text(strings.summary(template), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TemplateDetails(
    template: WorkoutTemplate,
    isOwn: Boolean,
    isBusy: Boolean,
    error: AppError?,
    onClose: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onRecord: (WorkoutPlan) -> Unit,
    onDelete: () -> Unit,
) {
    var isDeleting by remember { mutableStateOf(false) }
    if (isDeleting) {
        ConfirmDialog(
            title = strings.deleteTemplateQuestion,
            text = strings.templateCannotBeRestored,
            confirm = strings.delete,
            onConfirm = {
                isDeleting = false
                onDelete()
            },
            onDismiss = { isDeleting = false },
        )
    }

    TemplatesScaffold(
        title = template.title,
        navigation = { TextButton(onClick = onClose) { Text(strings.back) } },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (template.description.isNotEmpty()) Text(template.description)
                    Text(strings.summary(template), style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    template.toPlan()?.let { plan ->
                        Button(onClick = { onRecord(plan) }, enabled = !isBusy) { Text(strings.recordResult) }
                    }
                    if (isOwn) {
                        OutlinedButton(onClick = onEdit, enabled = !isBusy) { Text(strings.edit) }
                        OutlinedButton(onClick = { isDeleting = true }, enabled = !isBusy) { Text(strings.delete) }
                    }
                    OutlinedButton(onClick = onCopy, enabled = !isBusy) { Text(if (isOwn) strings.duplicate else strings.copyToMine) }
                }
            }
            error?.let { item { Text(strings.describe(it), color = MaterialTheme.colorScheme.error) } }
            itemsIndexed(template.steps) { index, step -> StepCard(number = index + 1, step) }
        }
    }
}

@Composable
private fun StepCard(number: Int, step: TemplateStep) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("$number. ${step.title}", style = MaterialTheme.typography.titleMedium)
            Text(strings.describe(step))
            if (step.hint.isNotEmpty()) Text(step.hint, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TemplatesScaffold(
    title: String,
    navigation: @Composable () -> Unit = {},
    actions: @Composable () -> Unit = {},
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(title) }, navigationIcon = navigation, actions = { actions() }) },
    ) { innerPadding -> content(Modifier.padding(innerPadding).fillMaxSize()) }
}
