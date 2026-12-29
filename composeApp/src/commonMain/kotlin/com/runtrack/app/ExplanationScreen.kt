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
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.Explanation
import com.runtrack.domain.statistics.Totals
import com.runtrack.i18n.formatDate

/** «Откуда цифра»: формула с подставленными числами и тренировки, из которых она получена. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExplanationScreen(explanation: Explanation, onClose: () -> Unit) {
    val words = strings
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(words.whereFrom) },
                navigationIcon = { TextButton(onClick = onClose) { Text(words.back) } },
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
                is Explanation.Distance -> distanceWorkouts(words, words.workouts, explanation.totals)
                is Explanation.Duration ->
                    workouts(words, words.workouts, words.fullDates(explanation.totals), explanation.totals.workouts) { formatDuration(it.durationSec) }
                is Explanation.Pace -> paceWorkouts(words, words.workouts, explanation)
                is Explanation.DistanceChange -> {
                    distanceWorkouts(words, words.after, explanation.now)
                    distanceWorkouts(words, words.before, explanation.before)
                }
                is Explanation.PaceChange -> {
                    paceWorkouts(words, words.after, explanation.now)
                    paceWorkouts(words, words.before, explanation.before)
                }
            }
        }
    }
}

@Composable
private fun FormulaCard(explanation: Explanation) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.title(explanation), style = MaterialTheme.typography.labelLarge)
            Text(strings.formula(explanation), style = MaterialTheme.typography.titleLarge)
            strings.notes(explanation).forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

private fun LazyListScope.distanceWorkouts(words: Strings, title: String, totals: Totals) {
    val subtitle = "${words.fullDates(totals)}: ${words.exactDistance(totals.distanceMeters)}"
    workouts(words, title, subtitle, totals.workouts) { words.exactDistance(it.distanceMeters.toLong()) }
}

private fun LazyListScope.paceWorkouts(words: Strings, title: String, pace: Explanation.Pace) {
    val totals = pace.totals
    workouts(words, title, "${words.fullDates(totals)}: ${words.division(pace)}", totals.paceWorkouts) { words.distanceAndTime(it) }

    // Показываем и то, что не вошло: иначе бегун решит, что тренировка потерялась
    if (totals.skippedInPace.isNotEmpty()) {
        workouts(words, words.notInPace, words.notInPaceReason, totals.skippedInPace) { words.distanceAndTime(it) }
    }
}

private fun LazyListScope.workouts(
    words: Strings,
    title: String,
    subtitle: String,
    workouts: List<Workout>,
    value: (Workout) -> String,
) {
    item {
        Column {
            Text("$title: ${workouts.size}", style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
    items(workouts) { workout ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${words.language.formatDate(workout.date)} · ${words.workoutType(workout.type)}", Modifier.weight(1f))
            Text(value(workout))
        }
    }
}

private fun Strings.distanceAndTime(workout: Workout): String =
    distanceInTime(exactDistance(workout.distanceMeters.toLong()), formatDuration(workout.durationSec))
