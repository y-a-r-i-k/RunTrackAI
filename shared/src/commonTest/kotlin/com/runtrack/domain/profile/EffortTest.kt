package com.runtrack.domain.profile

import com.runtrack.domain.ai.workoutFromSegments
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class EffortTest {
    private val man = BodyProfile(Gender.MALE, heightCm = 180, weightGrams = 70_000)

    private fun workout(distanceMeters: Int, durationSec: Int) =
        Workout("a", LocalDate(2026, 12, 20), WorkoutType.EASY, distanceMeters, durationSec)

    @Test
    fun nothingIsGuessedWithoutParameters() {
        val run = workout(10_000, 3_300)
        assertNull(run.steps(BodyProfile(Gender.MALE, weightGrams = 70_000)))
        assertNull(run.kilocalories(BodyProfile(Gender.MALE, heightCm = 180)))
    }

    /** Числа из таблицы исследования: рост около 60 и 74 дюймов, 6 и 12 минут на милю. */
    @Test
    fun stepsMatchPublishedTable() {
        val short = BodyProfile(heightCm = 152)
        assertEquals(1_138, workout(1_609, 360).steps(short))
        assertEquals(1_999, workout(1_609, 720).steps(short))
        assertEquals(946, workout(1_609, 360).steps(BodyProfile(heightCm = 188)))
    }

    @Test
    fun ownStepLengthWins() {
        assertEquals(10_000, workout(10_000, 3_300).steps(man.copy(stepLengthCm = 100)))
    }

    /** (0,2 × 10 000 м + 3,5 × 55 мин) × 70 кг ÷ 200 = 767. */
    @Test
    fun caloriesOfRun() {
        assertEquals(767, workout(10_000, 3_300).kilocalories(man))
    }

    /** 5 км за час это ходьба: (0,1 × 5000 + 3,5 × 60) × 70 ÷ 200 = 249. */
    @Test
    fun slowWorkoutIsWalking() {
        val walk = workout(5_000, 3_600)
        assertEquals(249, walk.kilocalories(man))
        assertEquals(6_652, walk.steps(man))
        assertEquals(6_755, walk.steps(man.copy(gender = Gender.FEMALE)))
    }

    /** 1200 м за 15 минут с отдыхом похожи на ходьбу, но отрезки бежали быстро. */
    @Test
    fun restDoesNotTurnIntervalsIntoWalking() {
        val series = workoutFromSegments(WorkoutType.INTERVALS, listOf(Segment(6, 200, 40, 40, restSec = 132)))
        assertEquals(900, series.durationSec)
        assertEquals(102, series.kilocalories(man))
        assertEquals(workout(1_200, 240).steps(man), series.steps(man))
    }

    @Test
    fun longestWorkoutOfTallestRunnerStaysPositive() {
        val giant = BodyProfile(heightCm = 250, weightGrams = 300_000)
        listOf(workout(1_000_000, 1), workout(1_000_000, 2_592_000), workout(1, 2_592_000)).forEach {
            assertTrue(checkNotNull(it.steps(giant)) >= 0 && checkNotNull(it.kilocalories(giant)) >= 0)
        }
    }

    @Test
    fun rejectsImpossibleParameters() {
        assertFailsWith<IllegalArgumentException> { BodyProfile(heightCm = 99) }
        assertFailsWith<IllegalArgumentException> { BodyProfile(weightGrams = 300_001) }
        assertFailsWith<IllegalArgumentException> { BodyProfile(stepLengthCm = 0) }
    }
}
