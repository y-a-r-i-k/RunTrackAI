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

class PersonalRecordsTest {
    private val today = LocalDate(2026, 12, 31)

    @Test
    fun findsBestTimeForEachDistance() {
        val slow = run("2026-12-01", meters = 5_000, seconds = 1_600)
        val fast = run("2026-12-10", meters = 5_000, seconds = 1_500)
        val ten = run("2026-12-20", meters = 10_000, seconds = 3_300)

        val times = records(ten, fast, slow).times

        assertEquals(listOf(TimeRecord(5_000, 1_500, fast), TimeRecord(10_000, 3_300, ten)), times)
    }

    @Test
    fun allowsSmallGpsError() {
        fun isFiveKilometers(meters: Int) = records(run("2026-12-01", meters)).times.isNotEmpty()

        assertTrue(isFiveKilometers(4_950))
        assertTrue(isFiveKilometers(5_250))
        assertTrue(!isFiveKilometers(4_949))
        assertTrue(!isFiveKilometers(5_251))
    }

    @Test
    fun repeatedResultKeepsFirstDate() {
        val first = run("2026-12-01")
        val again = run("2026-12-20")

        val records = records(again, first)

        assertEquals(first, records.times.single().workout)
        assertEquals(first, records.longestRun)
    }

    @Test
    fun takesFastestRepOfSeries() {
        val series = workoutFromSegments(
            WorkoutType.INTERVALS,
            listOf(Segment(5, 1_000, 230, 250, restSec = 120)),
            date = LocalDate(2026, 12, 5),
        )

        val records = records(series, run("2026-12-01", meters = 1_000, seconds = 240))

        // Вся серия это 5 км, но с отдыхом, поэтому рекорда на 5 км нет
        assertEquals(listOf(TimeRecord(1_000, 230, series)), records.times)
        assertEquals(1_000, records.longestRun?.distanceMeters)
    }

    @Test
    fun intervalsFromFileGiveOnlyVolume() {
        val records = records(run("2026-12-01", type = WorkoutType.INTERVALS))

        assertTrue(records.times.isEmpty())
        assertNull(records.longestRun)
        assertEquals(10_000, records.bestWeek?.distanceMeters)
    }

    @Test
    fun findsBestWeekAndMonth() {
        // Две пробежки в одной неделе, но в разных месяцах
        val records = records(
            run("2026-10-05", meters = 12_000), run("2026-10-20", meters = 12_000),
            run("2026-11-30", meters = 9_000), run("2026-12-01", meters = 9_000),
        )

        assertEquals(VolumeRecord(LocalDate(2026, 11, 30)..LocalDate(2026, 12, 6), 18_000), records.bestWeek)
        assertEquals(VolumeRecord(LocalDate(2026, 10, 1)..LocalDate(2026, 10, 31), 24_000), records.bestMonth)
    }

    @Test
    fun ignoresFutureWorkouts() {
        assertEquals(PersonalRecords(emptyList(), null, null, null), records(run("2027-01-01")))
    }

    private fun records(vararg workouts: Workout) = personalRecords(workouts.toList(), today)

    private fun run(date: String, meters: Int = 10_000, seconds: Int = 3_600, type: WorkoutType = WorkoutType.EASY) =
        Workout("$date-$meters", LocalDate.parse(date), type, meters, seconds)
}
