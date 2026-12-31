package com.runtrack.server.repository

import com.runtrack.domain.week.PlannedWorkout
import com.runtrack.domain.week.weekOf
import com.runtrack.server.auth.UserId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate

class InMemoryWeekPlanRepositoryTest {
    @Test
    fun followsContract() = runBlocking {
        checkWeekPlanRepository(InMemoryWeekPlanRepository(), UserId(Uuid.random()), UserId(Uuid.random()))
    }
}

class PostgresWeekPlanRepositoryTest : PostgresTest() {
    @Test
    fun followsContractAndDisappearsWithUser() = runBlocking {
        val storage = newStorage()
        val anna = storage.newUser("anna@example.com")
        checkWeekPlanRepository(storage.weekPlans, anna, storage.newUser("boris@example.com"))

        execute("DELETE FROM users")

        assertEquals(emptyList(), storage.weekPlans.find(anna, week))
    }
}

private val thursday = LocalDate(2026, 12, 31)
private val sunday = LocalDate(2027, 1, 3)
private val week = weekOf(thursday)

// SQL в названии намеренно: он должен сохраниться как обычные буквы
private val first = PlannedWorkout("p-1", thursday, "easy", "'; DROP TABLE users CASCADE; --")

/** Один набор проверок на обе реализации: память и база обязаны вести себя одинаково. */
private suspend fun checkWeekPlanRepository(plans: WeekPlanRepository, anna: UserId, boris: UserId) {
    val second = first.copy(id = "p-2", date = sunday, isDone = true)
    val nextWeek = first.copy(id = "p-3", date = LocalDate(2027, 1, 4))
    listOf(first, second, nextWeek).forEach { plans.save(anna, it) }

    assertEquals(listOf(first, second), plans.find(anna, week))
    assertEquals(listOf(second), plans.find(anna, sunday..sunday))
    assertEquals(emptyList(), plans.find(boris, week))

    // Тот же id у другого бегуна это другая тренировка: ни замена, ни удаление чужую не трогают
    plans.save(boris, first.copy(title = "Чужая"))
    plans.delete(boris, second.id)
    plans.delete(boris, first.id)
    assertEquals(listOf(first, second), plans.find(anna, week))

    // Правка и перенос меняют тренировку, но не порядок
    val moved = first.copy(date = sunday, isDone = true)
    plans.save(anna, moved)
    assertEquals(listOf(moved, second), plans.find(anna, week))

    repeat(2) { plans.delete(anna, first.id) }
    assertEquals(listOf(second), plans.find(anna, week))
}
