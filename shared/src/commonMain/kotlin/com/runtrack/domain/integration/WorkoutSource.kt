package com.runtrack.domain.integration

import com.runtrack.domain.model.Workout
import kotlinx.datetime.LocalDate

/**
 * Порт внешнего источника тренировок.
 * TODO(февраль): адаптеры Health Connect (Android) и импорт файлов GPX/FIT.
 */
interface WorkoutSource {
    suspend fun loadSince(date: LocalDate): List<Workout>
}
