package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.domain.integration.SourceProblem
import com.runtrack.domain.integration.looksLike
import com.runtrack.domain.model.Workout
import com.runtrack.i18n.formatDate
import com.runtrack.integration.SourceImportController
import kotlinx.coroutines.launch

internal val HISTORY_DAYS = SourceImportController.HISTORY.inWholeDays.toInt()

/** Пробежки с телефона: показать новые, выбрать и добавить в дневник. */
@Composable
internal fun PhoneCard(
    source: PhoneSource,
    controller: SourceImportController,
    diary: List<Workout>,
    isDiaryBusy: Boolean,
    onAdded: () -> Unit,
) {
    val state by controller.state.collectAsState()
    val scope = rememberCoroutineScope()
    val isBusy = state.isBusy || isDiaryBusy
    // После ответа читаем ещё раз. Второй раз сами не спрашиваем: если отказали, об этом скажет текст
    val requestAccess = source.rememberAccessRequest(onAnswer = { scope.launch { controller.load() } })

    // Карточка внизу экрана, и ответ появился бы за его краем. Прокручиваем к нему сами
    val visibility = remember { BringIntoViewRequester() }
    LaunchedEffect(state.found, state.problem) {
        if (state.found != null || state.problem != null) visibility.bringIntoView()
    }

    Card(Modifier.fillMaxWidth().bringIntoViewRequester(visibility)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(strings.fromPhone, style = MaterialTheme.typography.titleMedium)
            Text(strings.healthHint(HISTORY_DAYS))
            OutlinedButton(
                onClick = {
                    scope.launch {
                        controller.load()
                        if (controller.state.value.problem == SourceProblem.NO_ACCESS) requestAccess()
                    }
                },
                enabled = !isBusy,
            ) { Text(strings.showRuns) }

            state.problem?.let {
                Text(strings.describe(it), color = MaterialTheme.colorScheme.error)
                if (it != SourceProblem.READ_FAILED) TextButton(onClick = source::openSettings) { Text(strings.openHealthConnect) }
            }
            state.found?.let { found ->
                val runs = state.newRuns(diary)
                if (runs.isEmpty()) {
                    Text(strings.noNewRuns(HISTORY_DAYS))
                } else {
                    runs.forEach { run ->
                        RunRow(run, run.id in state.selectedIds, isSimilar = diary.any { run.looksLike(it) }, isBusy) { controller.toggle(run.id) }
                    }
                    Text(strings.changeLaterHint, style = MaterialTheme.typography.bodySmall)
                    val selected = runs.count { it.id in state.selectedIds }
                    Button(onClick = { scope.launch { if (controller.addSelected()) onAdded() } }, enabled = !isBusy && selected > 0) {
                        Text(strings.addSelected(selected))
                    }
                }
                if (found.skipped > 0) Text(strings.skippedRuns(found.skipped), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun RunRow(run: Workout, isSelected: Boolean, isSimilar: Boolean, isBusy: Boolean, onToggle: () -> Unit) {
    Row(
        // Нажимается вся строка, а не только маленький квадрат
        Modifier.fillMaxWidth().toggleable(isSelected, enabled = !isBusy, role = Role.Checkbox, onValueChange = { onToggle() }).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = isSelected, onCheckedChange = null, enabled = !isBusy)
        Column {
            Text(strings.language.formatDate(run.date))
            Text(strings.distanceInTime(strings.formatDistance(run.distanceMeters), formatDuration(run.durationSec)), style = MaterialTheme.typography.bodyMedium)
            if (isSimilar) Text(strings.similarInDiary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun Strings.describe(problem: SourceProblem): String = when (problem) {
    SourceProblem.NO_ACCESS -> healthNoAccess
    SourceProblem.NOT_INSTALLED -> healthNotInstalled
    SourceProblem.READ_FAILED -> healthReadFailed
}
