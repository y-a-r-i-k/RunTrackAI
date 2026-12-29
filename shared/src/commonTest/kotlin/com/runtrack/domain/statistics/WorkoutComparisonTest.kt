package com.runtrack.domain.statistics

import com.runtrack.domain.ai.workoutFromSegments
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class WorkoutComparisonTest {
    private val today = LocalDate(2026, 12, 30)

    @Test
    fun comparesLatestWithFirst() {
        val result = compare(
            run("2026-12-15", seconds = 3_500, feeling = 1),
            run("2026-12-01", seconds = 3_600, feeling = 2),
            run("2026-12-29", seconds = 3_300, feeling = 4),
        ).single()

        assertEquals(listOf("2026-12-29", "2026-12-15", "2026-12-01"), result.attempts.map { it.date.toString() })
        assertEquals(-30, result.paceDifferenceSec)
        assertEquals(Change.BETTER, result.speed)
        assertEquals(Change.BETTER, result.feeling)
    }

    @Test
    fun treatsGpsErrorAsSameDistance() {
        assertEquals(1, compare(run("2026-12-01", meters = 10_500), run("2026-12-29")).size)
        assertEquals(1, compare(run("2026-12-01", meters = 9_500), run("2026-12-29")).size)
        assertTrue(compare(run("2026-12-01", meters = 10_501), run("2026-12-29")).isEmpty())
        assertTrue(compare(run("2026-12-01", meters = 9_499), run("2026-12-29")).isEmpty())
    }

    @Test
    fun comparesPaceWhenDistancesDifferSlightly() {
        // Времени ушло больше, но и пробежали больше: темп тот же, 6:00
        val result = compare(run("2026-12-01"), run("2026-12-29", meters = 10_300, seconds = 3_708)).single()

        assertEquals(0, result.paceDifferenceSec)
        assertEquals(Change.SAME, result.speed)
    }

    @Test
    fun ignoresPaceDifferenceWithinOnePercent() {
        // Темп был 6:00, один процент это 3,6 секунды
        assertEquals(Change.SAME, compare(run("2026-12-01"), run("2026-12-29", seconds = 3_570)).single().speed)
        assertEquals(Change.BETTER, compare(run("2026-12-01"), run("2026-12-29", seconds = 3_560)).single().speed)
        assertEquals(Change.WORSE, compare(run("2026-12-01"), run("2026-12-29", seconds = 3_640)).single().speed)
    }

    @Test
    fun doesNotGuessMissingFeeling() {
        assertNull(compare(run("2026-12-01", feeling = 2), run("2026-12-29")).single().feeling)
        assertNull(compare(run("2026-12-01"), run("2026-12-29", feeling = 2)).single().feeling)
    }

    @Test
    fun reportsHarderAndSameFeeling() {
        assertEquals(Change.WORSE, compare(run("2026-12-01", feeling = 4), run("2026-12-29", feeling = 3)).single().feeling)
        assertEquals(Change.SAME, compare(run("2026-12-01", feeling = 3), run("2026-12-29", feeling = 3)).single().feeling)
    }

    @Test
    fun doesNotMixTypes() {
        assertTrue(compare(run("2026-12-01", type = WorkoutType.RACE), run("2026-12-29")).isEmpty())
    }

    @Test
    fun comparesIntervalsWithoutRest() {
        val result = compare(
            intervals("2026-12-01", Segment(6, 200, 30, 30, restSec = 120)),
            intervals("2026-12-29", Segment(6, 200, 27, 29, restSec = 120)),
        ).single()

        assertEquals(180, result.before.runningSec)
        assertEquals(168, result.now.runningSec)
        assertEquals(150, result.before.runningPaceSecPerKm)
        assertEquals(140, result.now.runningPaceSecPerKm)
        assertEquals(Change.BETTER, result.speed)
    }

    @Test
    fun doesNotCompareDifferentIntervals() {
        val base = intervals("2026-12-29", Segment(6, 200, 30, 30, restSec = 120))

        listOf(
            Segment(8, 200, 30, 30, restSec = 120),
            Segment(6, 400, 60, 60, restSec = 120),
            Segment(6, 200, 30, 30, restSec = 60),
        ).forEach { other -> assertTrue(compare(intervals("2026-12-01", other), base).isEmpty()) }
        // Та же дистанция одним куском тоже не серия
        assertTrue(compare(run("2026-12-01", meters = 1_200, seconds = 180), base).isEmpty())
    }

    @Test
    fun skipsIntervalsWithoutSegments() {
        val workouts = arrayOf(run("2026-12-01", type = WorkoutType.INTERVALS), run("2026-12-29", type = WorkoutType.INTERVALS))

        assertTrue(compare(*workouts).isEmpty())
    }

    @Test
    fun needsTwoDifferentDays() {
        assertTrue(compare().isEmpty())
        assertTrue(compare(run("2026-12-29")).isEmpty())
        assertTrue(compare(run("2026-12-29"), run("2026-12-29", seconds = 3_000)).isEmpty())
    }

    @Test
    fun ignoresFutureWorkouts() {
        assertTrue(compare(run("2026-12-29"), run("2026-12-31")).isEmpty())
    }

    @Test
    fun usesEachWorkoutOnceAndPutsRecentFirst() {
        // 10,4 км похожа и на 10, и на 10,8, но попадает только в группу самой новой
        val result = compare(
            run("2026-12-01", meters = 5_000),
            run("2026-12-02", meters = 5_000),
            run("2026-12-03", meters = 10_400),
            run("2026-12-04", meters = 10_000),
            run("2026-12-05", meters = 10_800),
        )

        assertEquals(listOf(10_800, 5_000), result.map { it.now.distanceMeters })
        assertEquals(listOf(10_800, 10_400), result.first().attempts.map { it.distanceMeters })
    }

    private fun compare(vararg workouts: Workout) = compareWorkouts(workouts.toList(), today)

    private var nextId = 0

    private fun run(
        date: String,
        meters: Int = 10_000,
        seconds: Int = 3_600,
        type: WorkoutType = WorkoutType.EASY,
        feeling: Int? = null,
    ) = Workout("w${nextId++}", LocalDate.parse(date), type, meters, seconds, feeling = feeling)

    private fun intervals(date: String, vararg segments: Segment) =
        workoutFromSegments(WorkoutType.INTERVALS, segments.toList(), date = LocalDate.parse(date))
}
