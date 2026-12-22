package com.runtrack.server.repository

import com.runtrack.domain.model.Workout
import java.util.concurrent.ConcurrentHashMap

/** Хранит тренировки до перезапуска сервера. */
class InMemoryWorkoutRepository : WorkoutRepository {
    // Ktor обрабатывает запросы параллельно, обычная Map могла бы повредиться
    private val workouts = ConcurrentHashMap<String, Workout>()

    override suspend fun findAll(): List<Workout> = workouts.values.sortedByDescending { it.date }

    override suspend fun save(workout: Workout) {
        workouts[workout.id] = workout
    }
}
