package com.runtrack.server.repository

import com.runtrack.domain.model.Workout
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Хранит тренировки до перезапуска сервера. */
class InMemoryWorkoutRepository : WorkoutRepository {
    // Ktor обрабатывает запросы параллельно, поэтому пускаем к данным по одному
    private val mutex = Mutex()

    // mutableMapOf помнит порядок добавления, он нужен для тренировок за один день
    private val workouts = mutableMapOf<String, Workout>()

    // Порядок как в PostgreSQL: сначала новые даты, внутри дня последняя добавленная
    override suspend fun findAll(): List<Workout> = mutex.withLock {
        workouts.values.reversed().sortedByDescending { it.date }
    }

    override suspend fun save(workout: Workout): Unit = mutex.withLock {
        workouts[workout.id] = workout
    }
}
