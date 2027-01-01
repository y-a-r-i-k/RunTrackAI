package com.runtrack.domain.week

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

class WeekPlanTest {
    private val monday = LocalDate(2026, 12, 28)
    private val thursday = LocalDate(2026, 12, 31)
    private val sunday = LocalDate(2027, 1, 3)
    private val workout = PlannedWorkout("p-1", thursday, "easy", "Лёгкий бег")

    @Test
    fun weekStartsOnMondayAndCrossesNewYear() {
        listOf(monday, thursday, sunday).forEach { assertEquals(monday..sunday, weekOf(it), "$it") }
    }

    @Test
    fun planAlwaysHasSevenDays() {
        val plan = weekPlan(
            weekOf(thursday),
            listOf(
                workout.copy(isDone = true),
                workout.copy(id = "p-2"),
                workout.copy(id = "p-3", date = sunday),
                workout.copy(id = "p-4", date = LocalDate(2027, 1, 4)),
            ),
        )

        assertEquals(DayOfWeek.entries, plan.days.map { it.date.dayOfWeek })
        assertEquals(listOf(0, 0, 0, 2, 0, 0, 1), plan.days.map { it.workouts.size })
        assertEquals(1 to 3, plan.done to plan.total)
    }

    @Test
    fun dayIsFullAtLimit() {
        val workouts = List(PlannedWorkout.MAX_PER_DAY) { workout.copy(id = "p-$it") }
        assertTrue(DayPlan(thursday, workouts).isFull)
        assertFalse(DayPlan(thursday, workouts.drop(1)).isFull)
    }

    @Test
    fun futureWorkoutCannotBeDone() {
        assertTrue(workout.canBeDone(today = thursday))
        assertFalse(workout.canBeDone(today = monday))

        val done = workout.copy(isDone = true)
        assertTrue(done.movedTo(monday, today = thursday).isDone)
        assertEquals(workout.copy(date = sunday), done.movedTo(sunday, today = thursday))
    }

    @Test
    fun modelRejectsWrongValues() {
        listOf<() -> PlannedWorkout>(
            { workout.copy(id = "") },
            { workout.copy(id = "a/b") },
            { workout.copy(date = LocalDate(1969, 12, 31)) },
            { workout.copy(templateId = "'; --") },
            { workout.copy(title = " ") },
            { workout.copy(title = "я".repeat(101)) },
            { workout.copy(title = "a\u0000") },
        ).forEach { assertFailsWith<IllegalArgumentException> { it() } }
    }
}
