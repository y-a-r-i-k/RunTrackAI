package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.analysis.AnalysisController
import com.runtrack.analysis.AnalysisKey
import com.runtrack.analysis.AnalysisRequest
import com.runtrack.analysis.AnalysisStatus
import com.runtrack.analysis.AnalysisSubject
import com.runtrack.app.i18n.strings
import com.runtrack.domain.analysis.TrainingAnalysis
import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.WeekStatistics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Карточка ИИ-анализа: кнопка, ожидание, затем ответ. Если ИИ на сервере не включён, её нет совсем.
 * [scope] живёт дольше карточки: можно уйти на другой экран и вернуться к готовому ответу.
 */
@Composable
internal fun AnalysisCard(
    controller: AnalysisController,
    subject: AnalysisSubject,
    diary: List<Workout>,
    action: String,
    scope: CoroutineScope,
    /** Выбор недели. У тренировки выбирать нечего. */
    picker: @Composable () -> Unit = {},
) {
    val state by controller.state.collectAsState()
    if (!state.isAvailable) return
    val key = AnalysisKey(AnalysisRequest(subject, strings.language, strings.unit), diary)
    val explain: () -> Unit = { scope.launch { controller.explain(key) } }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(strings.analysis.title, style = MaterialTheme.typography.titleMedium)
            picker()
            when (val status = state.answers[key]) {
                null -> OutlinedButton(onClick = explain, enabled = !state.isBusy) { Text(action) }
                AnalysisStatus.InProgress -> Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(Modifier.size(24.dp))
                    Text(strings.analysis.thinking)
                }
                is AnalysisStatus.Ready -> Answer(status.analysis)
                is AnalysisStatus.Failed -> {
                    Text(strings.describe(status.reason), color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = explain, enabled = !state.isBusy) { Text(strings.tryAgain) }
                }
            }
        }
    }
}

/** [weeks] от старых к новым, только с тренировками. Сначала выбрана последняя. */
@Composable
internal fun WeekAnalysisCard(controller: AnalysisController, weeks: List<WeekStatistics>, diary: List<Workout>, scope: CoroutineScope) {
    var index by remember(weeks) { mutableIntStateOf(weeks.lastIndex) }
    // Кнопками, а не по графику: мышь по пути к карточке прошла бы над ним и сменила неделю
    val week = weeks[index]
    AnalysisCard(controller, AnalysisSubject.Week(week.monday, today()), diary, strings.analysis.explainWeek, scope) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { index-- }, enabled = index > 0) { Icon(AppIcons.Previous, contentDescription = strings.previousWeek) }
            Text(strings.dates(week))
            IconButton(onClick = { index++ }, enabled = index < weeks.lastIndex) { Icon(AppIcons.Next, contentDescription = strings.nextWeek) }
        }
    }
}

@Composable
private fun Answer(analysis: TrainingAnalysis) {
    Part(strings.analysis.summary, analysis.summary)
    Part(strings.pace, analysis.pace)
    Part(strings.analysis.attention, analysis.attention)
    Text(
        strings.analysis.disclaimer,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Part(title: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text)
    }
}
