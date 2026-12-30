package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.templates.TemplatesState

/** Раздел «Тренировки»: список шаблонов или шаги открытого шаблона. */
@Composable
internal fun TemplatesScreen(
    state: TemplatesState,
    onLevelChange: (TemplateLevel) -> Unit,
    onOpen: (WorkoutTemplate) -> Unit,
    onClose: () -> Unit,
    onRefresh: () -> Unit,
) {
    // Создаём здесь, а не в списке: после возврата из шаблона прокрутка останется на месте
    val listState = rememberLazyListState()
    val opened = state.opened

    if (opened != null) {
        BackHandler(onClose)
        TemplateDetails(opened, onClose)
        return
    }

    TemplatesScaffold(
        title = "Тренировки",
        actions = { TextButton(onClick = onRefresh, enabled = !state.isBusy) { Text("Обновить") } },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier,
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { LevelFilter(state.level, onLevelChange) }
            state.error?.let { error ->
                item { Text(error, color = MaterialTheme.colorScheme.error) }
            }
            if (state.visibleTemplates.isEmpty() && !state.isBusy && state.error == null) {
                item { Text("Для этого уровня шаблонов пока нет") }
            }
            items(state.visibleTemplates, key = { it.id }) { template ->
                Card(onClick = { onOpen(template) }, modifier = Modifier.fillMaxWidth()) {
                    TemplateSummary(template, Modifier.padding(16.dp))
                }
            }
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
                label = { Text(if (level == TemplateLevel.ANY) "Все" else level.title()) },
            )
        }
    }
}

@Composable
private fun TemplateSummary(template: WorkoutTemplate, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(template.title, style = MaterialTheme.typography.titleMedium)
        if (template.description.isNotEmpty()) Text(template.description)
        Text(template.summary(), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TemplateDetails(template: WorkoutTemplate, onClose: () -> Unit) {
    TemplatesScaffold(
        title = template.title,
        navigation = { TextButton(onClick = onClose) { Text("Назад") } },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (template.description.isNotEmpty()) Text(template.description)
                    Text(template.summary(), style = MaterialTheme.typography.bodySmall)
                }
            }
            itemsIndexed(template.steps) { index, step -> StepCard(number = index + 1, step) }
        }
    }
}

@Composable
private fun StepCard(number: Int, step: TemplateStep) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("$number. ${step.title}", style = MaterialTheme.typography.titleMedium)
            Text(step.describe())
            if (step.hint.isNotEmpty()) Text(step.hint, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplatesScaffold(
    title: String,
    navigation: @Composable () -> Unit = {},
    actions: @Composable () -> Unit = {},
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(title) }, navigationIcon = navigation, actions = { actions() }) },
    ) { innerPadding -> content(Modifier.padding(innerPadding).fillMaxSize()) }
}
