package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.runtrack.domain.model.Workout
import com.runtrack.domain.plan.DistanceComparison
import com.runtrack.domain.plan.comparePlan

/** План и факт по отрезкам. Ничего не рисует, если тренировка записана без плана. */
@Composable
internal fun PlanComparisonView(workout: Workout) {
    val plan = workout.plan ?: return
    val comparison = workout.comparePlan() ?: return

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("План: ${plan.title}", style = MaterialTheme.typography.labelLarge)
        comparison.distances.forEach { DistanceResult(it) }
        if (comparison.extra.isNotEmpty()) {
            Text("Сверх плана: ${comparison.extra.joinToString("; ") { it.describe() }}")
        }
    }
}

@Composable
private fun DistanceResult(result: DistanceComparison) {
    Text(result.doneTitle(), fontWeight = FontWeight.Bold)
    LinearProgressIndicator(
        // Сделали больше плана: полоса просто полная
        progress = { (result.doneReps.toFloat() / result.plannedReps).coerceAtMost(1f) },
        modifier = Modifier.fillMaxWidth(),
    )
    Text("По плану: ${result.planned.joinToString("; ") { it.describe() }}")
    result.averageTitle()?.let { Text(it) }

    val slowReps = result.slowReps
    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        result.repTimesSec.forEachIndexed { index, time ->
            val isSlow = index + 1 in slowReps
            Text(
                "${index + 1}) ${formatDuration(time)}",
                color = if (isSlow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isSlow) FontWeight.Bold else null,
            )
        }
    }
    // Словами, а не только цветом: цвет различают не все
    result.paceTitle()?.let { Text(it) }
}
