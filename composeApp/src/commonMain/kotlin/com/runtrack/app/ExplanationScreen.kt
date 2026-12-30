package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.diary.formatDate
import com.runtrack.diary.formatKilometers
import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.Explanation
import com.runtrack.domain.statistics.Totals

/** «Откуда цифра»: формула с подставленными числами и тренировки, из которых она получена. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExplanationScreen(explanation: Explanation, onClose: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Откуда цифра") },
                navigationIcon = { TextButton(onClick = onClose) { Text("Назад") } },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { FormulaCard(explanation) }
            when (explanation) {
                is Explanation.Distance -> distanceWorkouts("Тренировки", explanation.totals)
                is Explanation.Duration ->
                    workouts("Тренировки", explanation.totals.fullDates(), explanation.totals.workouts) { formatDuration(it.durationSec) }
                is Explanation.Pace -> paceWorkouts("Тренировки", explanation)
                is Explanation.DistanceChange -> {
                    distanceWorkouts("Стало", explanation.now)
                    distanceWorkouts("Было", explanation.before)
                }
                is Explanation.PaceChange -> {
                    paceWorkouts("Стало", explanation.now)
                    paceWorkouts("Было", explanation.before)
                }
            }
        }
    }
}

@Composable
private fun FormulaCard(explanation: Explanation) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(explanation.title(), style = MaterialTheme.typography.labelLarge)
            Text(explanation.formula(), style = MaterialTheme.typography.titleLarge)
            explanation.notes().forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

private fun LazyListScope.distanceWorkouts(title: String, totals: Totals) =
    workouts(title, "${totals.fullDates()}: ${totals.exactDistance()}", totals.workouts) { it.exactDistance() }

private fun LazyListScope.paceWorkouts(title: String, pace: Explanation.Pace) {
    val totals = pace.totals
    workouts(title, "${totals.fullDates()}: ${pace.division()}", totals.paceWorkouts) { it.distanceAndTime() }

    // Показываем и то, что не вошло: иначе бегун решит, что тренировка потерялась
    if (totals.skippedInPace.isNotEmpty()) {
        workouts("Не вошли в темп", "В их время входит отдых, и средний темп стал бы медленнее настоящего.", totals.skippedInPace) {
            it.distanceAndTime()
        }
    }
}

private fun LazyListScope.workouts(title: String, subtitle: String, workouts: List<Workout>, value: (Workout) -> String) {
    item {
        Column {
            Text("$title: ${workouts.size}", style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
    items(workouts) { workout ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${formatDate(workout.date)} · ${workout.type.title()}", Modifier.weight(1f))
            Text(value(workout))
        }
    }
}

private fun Workout.exactDistance(): String = "${formatKilometers(distanceMeters.toLong())} км"

private fun Workout.distanceAndTime(): String = "${exactDistance()} за ${formatDuration(durationSec)}"
