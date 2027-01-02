package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.diary.DiaryState
import com.runtrack.diary.WorkoutForm
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.domain.plan.phraseExample

/** Экран записи: фраза, файл или пробежки с телефона, затем проверка и сохранение. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecordScreen(
    state: DiaryState,
    onTextChange: (String) -> Unit,
    onParse: () -> Unit,
    onImportFile: () -> Unit,
    onCancelPlan: () -> Unit,
    onDraftChange: (WorkoutForm) -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onClose: () -> Unit,
    /** Пробежки из хранилища устройства. Пусто там, где его нет. */
    fromPhone: @Composable () -> Unit,
) {
    BackHandler(onClose)
    // Правка сохранённой тренировки открыта в дневнике, здесь ей не место
    val draft = state.draft?.takeUnless { it.isSaved }

    Scaffold(
        topBar = { TopAppBar(title = { Text(strings.recordWorkout) }, navigationIcon = { BackButton(onClose) }) },
    ) { innerPadding ->
        Column(
            // imePadding поднимает форму над клавиатурой телефона
            Modifier.padding(innerPadding).imePadding().readableWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.plan?.let { PlanHeader(it, state.isBusy, onCancelPlan) }
            PhraseCard(state, onTextChange, onParse)
            state.error?.let { Text(strings.describe(it), color = MaterialTheme.colorScheme.error) }
            if (draft != null) {
                DraftCard(draft, state.isBusy, onDraftChange, onSave, onDiscard)
            } else {
                FileCard(state.isBusy, onImportFile)
                // Там готовые пробежки без отрезков, сравнить их с планом нельзя
                if (state.plan == null) fromPhone()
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
private fun PhraseCard(state: DiaryState, onTextChange: (String) -> Unit, onParse: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(strings.inWords, style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.text,
                onValueChange = onTextChange,
                modifier = Modifier.fillMaxWidth(),
                // Пока ждём ответ, фразу менять нельзя: иначе разбор придёт уже не к ней
                enabled = !state.isBusy,
                label = { Text(strings.howWasRun) },
                supportingText = { Text(state.plan?.let { strings.phraseExample(it.phraseExample()) } ?: strings.phraseExamplesText()) },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onParse, enabled = !state.isBusy && state.text.isNotBlank()) { Text(strings.parse) }
                // ИИ отвечает не сразу
                if (state.isBusy) CircularProgressIndicator(Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun FileCard(isBusy: Boolean, onImportFile: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(strings.fromFile, style = MaterialTheme.typography.titleMedium)
            Text(strings.gpxHint)
            OutlinedButton(onClick = onImportFile, enabled = !isBusy) { Text(strings.uploadGpx) }
        }
    }
}
