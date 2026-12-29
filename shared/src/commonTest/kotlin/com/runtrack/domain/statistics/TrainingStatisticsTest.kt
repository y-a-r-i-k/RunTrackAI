package com.runtrack.domain.statistics

import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate

class TrainingStatisticsTest {
    /** Среда. Её неделя: с 28 декабря по 3 января. */
    private val today = LocalDate(2026, 12, 30)

    @Test
    fun splitsWorkoutsByCalendarWeeks() {
        val result = statistics(
            run("2026-12-28", meters = 5_000),
            run("2026-12-30", meters = 3_000),
            run("2026-12-27", meters = 10_000),
        )

        assertEquals(
            listOf("2026-12-07" to 0L, "2026-12-14" to 0L, "2026-12-21" to 10_000L, "2026-12-28" to 8_000L),
            result.weeks.map { it.monday.toString() to it.totals.distanceMeters },
        )
        assertEquals(LocalDate(2027, 1, 3), result.weeks.last().sunday)
        assertEquals(18_000, result.totals.distanceMeters)
        assertEquals(3, result.totals.workoutCount)
    }

    @Test
    fun keepsWeekWholeAcrossNewYear() {
        val workouts = listOf(run("2026-12-31", meters = 5_000), run("2027-01-01", meters = 4_000))

        val week = trainingStatistics(workouts, LocalDate(2027, 1, 3), StatisticsPeriod.MONTH).weeks.last()

        assertEquals(LocalDate(2026, 12, 28), week.monday)
        assertEquals(9_000, week.totals.distanceMeters)
    }

    @Test
    fun ignoresWorkoutsOutsidePeriod() {
        val result = statistics(run("2026-12-06"), run("2026-12-31"))

        assertEquals(0, result.totals.workoutCount)
        assertNull(result.totals.paceSecPerKm)
    }

    @Test
    fun returnsRequestedNumberOfWeeksEvenWithoutWorkouts() {
        StatisticsPeriod.entries.forEach { period ->
            assertEquals(period.weeks, trainingStatistics(emptyList(), today, period).weeks.size)
        }
    }

    @Test
    fun averagesPaceByDistanceNotByWorkout() {
        // 1 км по 10:00 и 9 км по 5:00. Среднее из двух темпов дало бы 7:30, а на деле 5:30
        val result = statistics(
            run("2026-12-28", meters = 1_000, seconds = 600),
            run("2026-12-29", meters = 9_000, seconds = 2_700),
        )

        assertEquals(330, result.totals.paceSecPerKm)
    }

    @Test
    fun countsIntervalsInDistanceButNotInPace() {
        val intervals = run("2026-12-28", meters = 1_200, seconds = 771, type = WorkoutType.INTERVALS)

        val withRun = statistics(intervals, run("2026-12-29", meters = 10_000, seconds = 3_300))
        assertEquals(11_200, withRun.totals.distanceMeters)
        assertEquals(330, withRun.totals.paceSecPerKm)

        assertNull(statistics(intervals).totals.paceSecPerKm)
    }

    @Test
    fun comparesWithPreviousPeriodUpToTheSameWeekday() {
        val result = statistics(
            run("2026-12-30", meters = 12_000, seconds = 3_600),
            run("2026-12-02", meters = 10_000, seconds = 3_200),
            // Четверг: в текущем периоде четверга ещё не было, поэтому и здесь его не считаем
            run("2026-12-03", meters = 50_000, seconds = 20_000),
        )

        assertEquals(Trend(distancePercent = 20, paceSecPerKm = -20), result.trend)
    }

    @Test
    fun hasNoTrendWithoutPreviousPeriod() {
        assertEquals(Trend(null, null), statistics(run("2026-12-30")).trend)
    }

    @Test
    fun showsFullDropWhenCurrentPeriodIsEmpty() {
        assertEquals(Trend(distancePercent = -100, paceSecPerKm = null), statistics(run("2026-12-01")).trend)
    }

    @Test
    fun doesNotOverflowOnHugeTotals() {
        val workouts = List(3_000) { run("2026-12-28", meters = 1_000_000, seconds = 2_592_000) }

        val totals = trainingStatistics(workouts, today, StatisticsPeriod.MONTH).totals

        assertEquals(3_000_000_000, totals.distanceMeters)
        assertEquals(2_592, totals.paceSecPerKm)
    }

    private fun statistics(vararg workouts: Workout) =
        trainingStatistics(workouts.toList(), today, StatisticsPeriod.MONTH)

    private fun run(date: String, meters: Int = 5_000, seconds: Int = 1_500, type: WorkoutType = WorkoutType.EASY) =
        Workout("run", LocalDate.parse(date), type, meters, seconds)
}
