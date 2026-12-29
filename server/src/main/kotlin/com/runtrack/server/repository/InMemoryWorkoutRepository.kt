package com.runtrack.server.repository

import com.runtrack.domain.model.Workout
import com.runtrack.server.auth.UserId
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Хранит тренировки до перезапуска сервера. */
class InMemoryWorkoutRepository : WorkoutRepository {
    // Ktor обрабатывает запросы параллельно, поэтому пускаем к данным по одному
    private val mutex = Mutex()

    // mutableMapOf помнит порядок добавления, он нужен для тренировок за один день
    private val workouts = mutableMapOf<String, OwnedWorkout>()

    // Порядок как в PostgreSQL: сначала новые даты, внутри дня последняя добавленная
    override suspend fun findAll(owner: UserId): List<Workout> = mutex.withLock {
        workouts.values.filter { it.owner == owner }.map { it.workout }.reversed().sortedByDescending { it.date }
    }

    override suspend fun save(owner: UserId, workout: Workout): Boolean = mutex.withLock {
        val existing = workouts[workout.id]
        if (existing != null && existing.owner != owner) return@withLock false
        workouts[workout.id] = OwnedWorkout(owner, workout)
        true
    }

    override suspend fun delete(owner: UserId, id: String): Boolean = mutex.withLock {
        if (workouts[id]?.owner != owner) return@withLock false
        workouts.remove(id)
        true
    }

    private class OwnedWorkout(val owner: UserId, val workout: Workout)
}
