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
import com.runtrack.diary.formatDate
import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.WorkoutComparison
import com.runtrack.domain.statistics.runningMeters
import com.runtrack.domain.statistics.runningPaceSecPerKm
import com.runtrack.domain.statistics.runningSec

/** Вкладка «Раньше и сейчас»: одинаковые тренировки в первый и в последний раз. */
internal fun LazyListScope.comparisonItems(comparisons: List<WorkoutComparison>, isLoaded: Boolean) {
    if (comparisons.isNotEmpty()) {
        items(comparisons, key = { it.now.id }) { ComparisonCard(it) }
        item {
            Text(
                "Сравниваем первый и последний раз за всё время. Одинаковые пробежки: тот же тип, дистанция отличается " +
                    "не больше чем на 5%. Одинаковые серии: те же отрезки, повторы и отдых, а время и темп " +
                    "считаем без отдыха. На результат влияют ещё погода, рельеф и усталость.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    } else if (isLoaded) {
        item {
            Text(
                "Сравнить пока нечего. Повторите в другой день пробежку на ту же дистанцию или ту же серию, " +
                    "и здесь будет видно, что изменилось.",
            )
        }
    }
}

@Composable
private fun ComparisonCard(comparison: WorkoutComparison) {
    var showAll by rememberSaveable { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(comparison.now.comparisonTitle(), style = MaterialTheme.typography.titleMedium)
            Text(comparison.verdict(), style = MaterialTheme.typography.headlineSmall)
            Text(comparison.paceChange())
            Attempt("Раньше", comparison.before)
            // Первый или последний раз мог быть случайным, поэтому остальные тоже можно посмотреть
            if (showAll) {
                comparison.attempts.drop(1).dropLast(1).asReversed().forEach { Attempt("Между ними", it) }
            }
            Attempt("Сейчас", comparison.now)
            if (comparison.feeling == null) {
                Text(
                    "Укажите самочувствие в обеих тренировках, и будет видно, стало ли легче.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (comparison.attempts.size > 2) {
                TextButton(onClick = { showAll = !showAll }) {
                    Text(if (showAll) "Свернуть" else "Показать все: ${comparison.attempts.size}")
                }
            }
        }
    }
}

@Composable
private fun Attempt(label: String, workout: Workout) {
    Column {
        Text("$label, ${formatDate(workout.date)}", style = MaterialTheme.typography.labelLarge)
        Text(
            "${formatDistance(workout.runningMeters)} за ${formatDuration(workout.runningSec)} · " +
                "${formatPace(workout.runningPaceSecPerKm)} мин/км",
        )
        workout.feeling?.let { Text("Самочувствие: ${feelingTitle(it).lowercase()}") }
    }
}
