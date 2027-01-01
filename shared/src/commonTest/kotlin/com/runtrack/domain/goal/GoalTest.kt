package com.runtrack.domain.goal

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class GoalTest {
    // Четверг. Неделя переходит через Новый год: 28.12–03.01
    private val today = LocalDate(2026, 12, 31)

    @Test
    fun weekStartsOnMondayAndMonthOnFirstDay() {
        val workouts = listOf(run("2026-11-30"), run("2026-12-01"), run("2026-12-27"), run("2026-12-28"), run("2026-12-31"))

        val week = goalProgress(workouts, emptyList(), GoalPeriod.WEEK, today)
        assertEquals(LocalDate(2026, 12, 28)..LocalDate(2027, 1, 3), week.dates)
        assertEquals(20_000, week.doneMeters)

        val month = goalProgress(workouts, emptyList(), GoalPeriod.MONTH, today)
        assertEquals(LocalDate(2026, 12, 1)..LocalDate(2026, 12, 31), month.dates)
        assertEquals(40_000, month.doneMeters)
    }

    @Test
    fun monthEndsOnItsLastDay() {
        assertEquals(LocalDate(2027, 2, 28), GoalPeriod.MONTH.datesAround(LocalDate(2027, 2, 10)).endInclusive)
        assertEquals(LocalDate(2028, 2, 29), GoalPeriod.MONTH.datesAround(LocalDate(2028, 2, 29)).endInclusive)
    }

    @Test
    fun futureWorkoutsDoNotCount() {
        assertEquals(0, goalProgress(listOf(run("2027-01-02")), emptyList(), GoalPeriod.WEEK, today).doneMeters)
    }

    @Test
    fun usesGoalOfItsPeriod() {
        val goals = listOf(Goal(GoalPeriod.WEEK, 40_000), Goal(GoalPeriod.MONTH, 5_000))
        val workouts = listOf(run("2026-12-31"))

        val week = goalProgress(workouts, goals, GoalPeriod.WEEK, today)
        assertEquals(25, week.percent)
        assertFalse(week.isReached)

        val month = goalProgress(workouts, goals, GoalPeriod.MONTH, today)
        assertEquals(200, month.percent)
        assertTrue(month.isReached)
    }

    @Test
    fun almostReachedIsNotReached() {
        val goals = listOf(Goal(GoalPeriod.WEEK, 10_001))
        val progress = goalProgress(listOf(run("2026-12-31")), goals, GoalPeriod.WEEK, today)

        assertEquals(99, progress.percent)
        assertFalse(progress.isReached)
    }

    @Test
    fun withoutGoalThereIsNoPercent() {
        val progress = goalProgress(emptyList(), emptyList(), GoalPeriod.WEEK, today)

        assertNull(progress.percent)
        assertFalse(progress.isReached)
    }

    @Test
    fun readsGoalFromText() {
        assertEquals(Goal(GoalPeriod.WEEK, 30_500), Goal.fromText(GoalPeriod.WEEK, " 30,5 ", DistanceUnit.KILOMETERS))
        assertEquals(Goal(GoalPeriod.WEEK, 1_000), Goal.fromText(GoalPeriod.WEEK, "1", DistanceUnit.KILOMETERS))
        assertEquals(Goal(GoalPeriod.WEEK, 1_000_000), Goal.fromText(GoalPeriod.WEEK, "1000", DistanceUnit.KILOMETERS))
        listOf("", "0", "0.999", "1000.001", "9999", "-5", "много", "<b>5</b>").forEach {
            assertNull(Goal.fromText(GoalPeriod.WEEK, it, DistanceUnit.KILOMETERS), it)
        }
    }

    @Test
    fun readsGoalInMiles() {
        fun goal(text: String) = Goal.fromText(GoalPeriod.WEEK, text, DistanceUnit.MILES)

        assertEquals(1..621, Goal.limits(DistanceUnit.MILES))
        assertEquals(1..1_000, Goal.limits(DistanceUnit.KILOMETERS))
        assertEquals(32_187, goal("20")?.distanceMeters)
        assertEquals(1_609, goal("1")?.distanceMeters)
        assertEquals(999_403, goal("621")?.distanceMeters)
        listOf("0.99", "621.1", "1000").forEach { assertNull(goal(it), it) }
    }

    /** Метры округлены, поэтому здесь легко ошибиться в обе стороны: «19,9 из 20» у выполненной цели или «20 из 20» за метр до неё. */
    @Test
    fun wholeGoalIsShownOnlyWhenReached() {
        DistanceUnit.entries.forEach { unit ->
            for (count in Goal.limits(unit)) {
                val target = unit.toMeters(count * 1_000L)
                fun shown(done: Long) = GoalProgress(GoalPeriod.WEEK, today..today, done, target.toInt()).shownDone(unit)

                assertEquals(count * 1_000L, shown(target), "$count $unit")
                assertEquals(count * 1_000L - 100, shown(target - 1), "$count $unit")
            }
        }
    }

    @Test
    fun modelRejectsWrongGoal() {
        listOf(Int.MIN_VALUE, 0, 999, 1_000_001).forEach { assertFailsWith<IllegalArgumentException> { Goal(GoalPeriod.WEEK, it) } }
    }

    private fun run(date: String) = Workout(date, LocalDate.parse(date), WorkoutType.EASY, 10_000, 3_600)
}
