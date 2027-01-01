package com.runtrack.domain.statistics

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate

class ExplanationTest {
    /** Среда. */
    private val today = LocalDate(2026, 12, 30)
    private val monday = LocalDate(2026, 12, 28)

    private val easy = workout("easy", "2026-12-28", meters = 10_040, seconds = 3_300)
    private val intervals = workout("intervals", "2026-12-29", meters = 1_600, seconds = 1_300, WorkoutType.INTERVALS)
    private val lastWeek = workout("last-week", "2026-12-22", meters = 5_000, seconds = 1_500)
    private val before = workout("before", "2026-12-01", meters = 8_000, seconds = 2_800)
    private val future = workout("future", "2026-12-31", meters = 7_000, seconds = 2_100)

    private val statistics = statistics(easy, intervals, lastWeek, before, future)

    @Test
    fun distanceIsMadeOfWorkoutsOfThePeriod() {
        val explanation = assertIs<Explanation.Distance>(statistics.explain(FigureRef.Distance()))

        assertEquals(listOf(easy, intervals, lastWeek), explanation.totals.workouts)
        assertEquals(16_640, explanation.totals.distanceMeters)
        assertEquals(LocalDate(2026, 12, 7)..today, explanation.totals.dates)
    }

    @Test
    fun weekShowsOnlyItsWorkoutsAndEndsToday() {
        val explanation = assertIs<Explanation.Duration>(statistics.explain(FigureRef.Duration(monday)))

        assertEquals(listOf(easy, intervals), explanation.totals.workouts)
        assertEquals(4_600, explanation.totals.durationSec)
        // Неделя ещё идёт. Дата до воскресенья обещала бы и тренировку с будущей датой, а она не считается
        assertEquals(monday..today, explanation.totals.dates)
        assertEquals(LocalDate(2026, 12, 21)..LocalDate(2026, 12, 27), statistics.weeks[2].totals.dates)
    }

    @Test
    fun paceLeavesIntervalsOut() {
        val explanation = assertIs<Explanation.Pace>(statistics.explain(FigureRef.Pace(monday)))

        assertEquals(listOf(easy), explanation.totals.paceWorkouts)
        assertEquals(listOf(intervals), explanation.totals.skippedInPace)
        assertEquals(10_040, explanation.totals.paceDistanceMeters)
        assertEquals(3_300, explanation.totals.paceDurationSec)
        assertEquals(328, explanation.paceSec)
    }

    @Test
    fun changesShowBothPeriods() {
        val distance = assertIs<Explanation.DistanceChange>(statistics.explain(FigureRef.DistanceChange))
        assertEquals(listOf(before), distance.before.workouts)
        assertEquals(listOf(easy, intervals, lastWeek), distance.now.workouts)
        assertEquals(108, distance.percent)

        val pace = assertIs<Explanation.PaceChange>(statistics.explain(FigureRef.PaceChange))
        assertEquals(350, pace.before.paceSec)
        assertEquals(319, pace.now.paceSec)
        assertEquals(-31, pace.paceSec)
        assertEquals(LocalDate(2026, 11, 9)..LocalDate(2026, 12, 2), pace.before.totals.dates)
    }

    @Test
    fun explainsExactlyTheNumbersOnTheScreen() {
        val figures = statistics.weeks.map { it.monday to it.totals } + (null to statistics.totals)
        figures.forEach { (monday, totals) ->
            assertEquals(Explanation.Distance(totals), statistics.explain(FigureRef.Distance(monday)))
            assertEquals(Explanation.Duration(totals), statistics.explain(FigureRef.Duration(monday)))
            assertEquals(totals.paceSec, (statistics.explain(FigureRef.Pace(monday)) as Explanation.Pace?)?.paceSec)
        }
    }

    @Test
    fun hasNothingToExplainWithoutANumber() {
        val onlyIntervals = statistics(intervals)

        assertNull(onlyIntervals.explain(FigureRef.Pace()))
        assertNull(onlyIntervals.explain(FigureRef.PaceChange))
        assertNull(onlyIntervals.explain(FigureRef.DistanceChange))
        assertNull(onlyIntervals.explain(FigureRef.Distance(LocalDate(2020, 1, 6))))
    }

    private fun statistics(vararg workouts: Workout) =
        trainingStatistics(workouts.toList(), today, StatisticsPeriod.MONTH, DistanceUnit.KILOMETERS)

    private fun workout(id: String, date: String, meters: Int, seconds: Int, type: WorkoutType = WorkoutType.EASY) =
        Workout(id, LocalDate.parse(date), type, meters, seconds)
}
