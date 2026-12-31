package com.runtrack.app.export

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.runtrack.app.AppIcons
import com.runtrack.app.i18n.strings
import com.runtrack.diary.DiaryController
import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.domain.statistics.trainingStatistics
import kotlin.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn

internal class ExportActions(val saveDiary: () -> Unit, val saveReport: () -> Unit)

/** Файлы собираются на устройстве из уже загруженных тренировок, поэтому серверу о выгрузке знать не нужно. */
@Composable
internal fun rememberExport(controller: DiaryController, period: StatisticsPeriod): ExportActions {
    val words = strings
    var isFailed by remember { mutableStateOf(false) }

    val saveDiary = rememberFileSaver(
        ExportFormat.CSV,
        content = { controller.loadedWorkouts().takeIf { it.isNotEmpty() }?.let(words::diaryCsv) },
        onFailure = { isFailed = true },
    )
    val saveReport = rememberFileSaver(
        ExportFormat.HTML,
        content = {
            trainingStatistics(controller.loadedWorkouts(), today(), period, words.unit)
                .takeIf { it.totals.workoutCount > 0 }
                ?.let(words::statisticsReport)
        },
        onFailure = { isFailed = true },
    )

    if (isFailed) {
        AlertDialog(
            onDismissRequest = { isFailed = false },
            title = { Text(words.fileNotSaved) },
            text = { Text(words.tryAgain) },
            confirmButton = { TextButton(onClick = { isFailed = false }) { Text(words.ok) } },
        )
    }
    return ExportActions(
        saveDiary = { saveDiary("runtrack-diary-${today()}.${ExportFormat.CSV.extension}") },
        saveReport = { saveReport("runtrack-report-${today()}.${ExportFormat.HTML.extension}") },
    )
}

@Composable
internal fun ExportButton(description: String, onClick: () -> Unit, enabled: Boolean) {
    IconButton(onClick = onClick, enabled = enabled) { Icon(AppIcons.Download, contentDescription = description) }
}

/** Android мог создать экран заново, пока выбирали место для файла, и тогда список ещё загружается. */
private suspend fun DiaryController.loadedWorkouts(): List<Workout> = state.first { !it.isBusy }.workouts

private fun today(): LocalDate = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())
