package com.runtrack.server.repository

import com.runtrack.domain.model.Workout

// suspend сразу, хотя памяти он не нужен: запросы к PostgreSQL будут ждать ответа базы
interface WorkoutRepository {
    suspend fun findAll(): List<Workout>
    suspend fun save(workout: Workout)
}
