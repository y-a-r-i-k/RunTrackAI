package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.WorkoutComparison
import com.runtrack.domain.statistics.runningMeters
import com.runtrack.domain.statistics.runningPaceSecPerKm
import com.runtrack.domain.statistics.runningSec
import com.runtrack.i18n.formatDate

/** Вкладка «Раньше и сейчас»: одинаковые тренировки в первый и в последний раз. */
internal fun LazyListScope.comparisonItems(words: Strings, comparisons: List<WorkoutComparison>, isLoaded: Boolean) {
    if (comparisons.isNotEmpty()) {
        items(comparisons, key = { it.now.id }) { ComparisonCard(it) }
        item {
            Text(
                words.comparisonRules,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    } else if (isLoaded) {
        item {
            Text(words.nothingRepeated)
        }
    }
}

@Composable
private fun ComparisonCard(comparison: WorkoutComparison) {
    var showAll by rememberSaveable { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.comparisonTitle(comparison.now), style = MaterialTheme.typography.titleMedium)
            Text(strings.verdict(comparison.speed, comparison.feeling), style = MaterialTheme.typography.headlineSmall)
            Text(strings.paceChange(comparison))
            Attempt(strings.earlier, comparison.before)
            // Первый или последний раз мог быть случайным, поэтому остальные тоже можно посмотреть
            if (showAll) {
                comparison.attempts.drop(1).dropLast(1).asReversed().forEach { Attempt(strings.between, it) }
            }
            Attempt(strings.now, comparison.now)
            if (comparison.feeling == null) {
                Text(
                    strings.addFeelingHint,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (comparison.attempts.size > 2) {
                TextButton(onClick = { showAll = !showAll }) {
                    Text(if (showAll) strings.collapse else strings.showAll(comparison.attempts.size))
                }
            }
        }
    }
}

@Composable
private fun Attempt(label: String, workout: Workout) {
    Column {
        Text("$label, ${strings.language.formatDate(workout.date)}", style = MaterialTheme.typography.labelLarge)
        Text(
            strings.distanceInTime(strings.formatDistance(workout.runningMeters), formatDuration(workout.runningSec)) +
                " · ${formatPace(workout.runningPaceSecPerKm)} ${strings.minutesPerKilometer}",
        )
        workout.feeling?.let { Text(strings.feelingLine(it)) }
    }
}
