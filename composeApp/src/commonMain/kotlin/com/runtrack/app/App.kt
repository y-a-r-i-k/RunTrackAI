package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.demo.sampleWorkouts
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.paceSecPerKm

/** Общий экран для Android и Web. TODO(январь): брать тренировки с сервера, а не из демо-данных. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    MaterialTheme {
        Scaffold(topBar = { TopAppBar(title = { Text("RunTrack AI") }) }) { innerPadding ->
            WorkoutList(sampleWorkouts, Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun WorkoutList(workouts: List<Workout>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(workouts, key = { it.id }) { WorkoutCard(it) }
    }
}

@Composable
private fun WorkoutCard(workout: Workout) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(workout.type.title(), style = MaterialTheme.typography.titleMedium)
            Text(
                "${formatDistance(workout.distanceMeters)} · ${formatDuration(workout.durationSec)} · " +
                    "${formatDuration(workout.paceSecPerKm)} мин/км",
            )
            Text(workout.date.toString(), style = MaterialTheme.typography.bodySmall)
        }
    }
}
