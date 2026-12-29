package com.runtrack.server.repository

import com.runtrack.domain.model.Workout
import com.runtrack.server.auth.UserId

// Владелец обязателен в каждом методе: забыть про него и показать чужое не даст компилятор
interface WorkoutRepository {
    suspend fun findAll(owner: UserId): List<Workout>

    /** false, если тренировка с таким id уже есть у другого пользователя. Её мы не трогаем. */
    suspend fun save(owner: UserId, workout: Workout): Boolean

    /** false, если у этого владельца такой тренировки нет. */
    suspend fun delete(owner: UserId, id: String): Boolean
}
