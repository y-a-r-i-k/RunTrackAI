package com.runtrack.domain.integration

import com.runtrack.domain.model.Workout
import kotlinx.datetime.LocalDate

/**
 * Порт внешнего источника тренировок.
 * TODO(февраль): адаптер Health Connect (Android).
 */
interface WorkoutSource {
    suspend fun loadSince(date: LocalDate): List<Workout>
}
