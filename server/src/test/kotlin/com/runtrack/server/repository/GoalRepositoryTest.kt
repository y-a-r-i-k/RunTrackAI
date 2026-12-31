package com.runtrack.server.repository

import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.server.auth.UserId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid
import kotlinx.coroutines.runBlocking

class InMemoryGoalRepositoryTest {
    @Test
    fun followsContract() = runBlocking {
        checkGoalRepository(InMemoryGoalRepository(), UserId(Uuid.random()), UserId(Uuid.random()))
    }
}

class PostgresGoalRepositoryTest : PostgresTest() {
    @Test
    fun followsContract() = runBlocking {
        val storage = newStorage()
        val anna = storage.newUser("anna@example.com")
        checkGoalRepository(storage.goals, anna, storage.newUser("boris@example.com"))

        // Вместе с аккаунтом исчезают и цели
        storage.goals.save(anna, Goal(GoalPeriod.WEEK, 30_000))
        execute("DELETE FROM users")
        assertEquals(emptyList(), storage.goals.findAll(anna))
    }
}

/** Один набор проверок на обе реализации: память и база обязаны вести себя одинаково. */
private suspend fun checkGoalRepository(goals: GoalRepository, anna: UserId, boris: UserId) {
    val week = Goal(GoalPeriod.WEEK, 30_000)
    val month = Goal(GoalPeriod.MONTH, 120_000)
    val borisWeek = Goal(GoalPeriod.WEEK, 10_000)
    goals.save(anna, month)
    goals.save(anna, week)
    goals.save(boris, borisWeek)
    assertEquals(listOf(week, month), goals.findAll(anna))

    val changed = week.copy(distanceMeters = 35_000)
    goals.save(anna, changed)
    assertEquals(listOf(changed, month), goals.findAll(anna))
    assertEquals(listOf(borisWeek), goals.findAll(boris))

    repeat(2) { goals.delete(anna, GoalPeriod.WEEK) }
    assertEquals(listOf(month), goals.findAll(anna))
    assertEquals(listOf(borisWeek), goals.findAll(boris))
}
