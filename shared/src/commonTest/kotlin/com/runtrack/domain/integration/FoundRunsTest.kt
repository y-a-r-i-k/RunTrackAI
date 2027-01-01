package com.runtrack.domain.integration

import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset

private val now = Instant.parse("2026-12-31T12:00:00Z")
private val start = Instant.parse("2026-12-20T08:00:00Z")

class FoundRunsTest {
    private fun run(
        id: String = "a",
        from: Int = 0,
        to: Int = 30,
        distance: Double? = 5000.0,
        pauses: List<TimeSpan> = emptyList(),
        offset: UtcOffset? = null,
        startedAt: Instant = start,
    ) = RecordedRun(id, startedAt + from.minutes, startedAt + to.minutes, pauses, distance, offset)

    private fun pause(from: Int, to: Int) = TimeSpan(start + from.minutes, start + to.minutes)

    private fun find(vararg runs: RecordedRun, account: String = "runner@example.com") =
        runs.toList().toFoundRuns(account, TimeZone.UTC, now)

    @Test
    fun runBecomesEasyWorkout() {
        val workout = find(run()).workouts.single()
        assertEquals(listOf(5000, 1800), listOf(workout.distanceMeters, workout.durationSec))
        assertEquals(LocalDate(2026, 12, 20), workout.date)
        assertEquals(WorkoutType.EASY, workout.type)
    }

    /** На этом держится защита от повторного добавления. */
    @Test
    fun idIsTheSameEveryTimeButDiffersBetweenAccounts() {
        assertEquals(find(run()).workouts, find(run()).workouts)
        assertNotEquals(find(run()).workouts.single().id, find(run(), account = "other@example.com").workouts.single().id)
    }

    @Test
    fun pausesAreSubtractedOnce() {
        assertEquals(25.minutes, run(pauses = listOf(pause(10, 15))).movingTime())
        // Пересекаются и вложены друг в друга
        assertEquals(20.minutes, run(pauses = listOf(pause(12, 20), pause(10, 15), pause(11, 12))).movingTime())
        // Выходят за края пробежки
        assertEquals(20.minutes, run(pauses = listOf(pause(-5, 5), pause(25, 40))).movingTime())
        assertEquals(30.minutes, run(pauses = listOf(pause(-9, -5), pause(31, 40))).movingTime())
    }

    /** В поездке дата берётся по месту пробежки, а не по поясу телефона. */
    @Test
    fun dateIsLocalToTheRun() {
        val evening = Instant.parse("2026-12-20T22:30:00Z")
        assertEquals(LocalDate(2026, 12, 21), find(run(startedAt = evening, offset = UtcOffset(hours = 3))).workouts.single().date)
        assertEquals(LocalDate(2026, 12, 20), find(run(startedAt = evening)).workouts.single().date)
    }

    @Test
    fun unsuitableRecordsAreCountedNotHidden() {
        val found = find(
            run("no-distance", distance = null),
            run("zero", from = 60, to = 90, distance = 0.0),
            // 30 км за полчаса это машина
            run("car", from = 120, to = 150, distance = 30_000.0),
            run("bad id!", from = 180, to = 210),
            run("good", from = 240, to = 270),
        )
        assertEquals(1, found.workouts.size)
        assertEquals(4, found.skipped)
    }

    @Test
    fun runRecordedByTwoAppsIsShownOnce() {
        val found = find(run("phone", from = 2, to = 29, distance = 4600.0), run("watch"), run("no-distance", from = 1, to = 30, distance = null))
        assertEquals(listOf(5000), found.workouts.map { it.distanceMeters })
        assertEquals(0, found.skipped)
    }

    @Test
    fun runsOneAfterAnotherAreDifferentAndNewestIsFirst() {
        val found = find(run("warm-up", from = 0, to = 10, distance = 1500.0), run("main", from = 10, to = 40))
        assertEquals(listOf(5000, 1500), found.workouts.map { it.distanceMeters })
    }

    @Test
    fun similarMeansSameDayAndAlmostSameDistance() {
        val run = find(run()).workouts.single()
        fun written(meters: Int, day: Int = 20) = Workout("w", LocalDate(2026, 12, day), WorkoutType.TEMPO, meters, 1750)

        assertTrue(run.looksLike(written(5150)))
        assertFalse(run.looksLike(written(5151)))
        assertFalse(run.looksLike(written(5000, day = 21)))
    }
}
