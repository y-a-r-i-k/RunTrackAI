package com.runtrack.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.datetime.LocalDate

class WorkoutMetricsTest {
    @Test
    fun calculatesAveragePace() {
        val workout = Workout("1", LocalDate(2026, 12, 20), WorkoutType.EASY, distanceMeters = 10_000, durationSec = 3_300)

        assertEquals(330, workout.paceSec(DistanceUnit.KILOMETERS))
        // 5:30 × 1,609344 = 531,08 секунды
        assertEquals(531, workout.paceSec(DistanceUnit.MILES))
    }

    /** Мили хранятся целыми метрами. Ровный темп на милю не должен от этого терять секунду. */
    @Test
    fun evenPacePerMileStaysEven() {
        for (miles in 1..100) {
            val meters = DistanceUnit.MILES.toMeters(miles * 1_000L)
            assertEquals(510, DistanceUnit.MILES.paceSec(durationSec = miles * 510L, meters), "$miles")
            assertEquals(miles * 510, DistanceUnit.MILES.durationSec(paceSec = 510, meters.toInt()), "$miles")
        }
    }

    @Test
    fun rejectsInvalidSegment() {
        assertFailsWith<IllegalArgumentException> { Segment(6, 200, timeSecMin = 30, timeSecMax = 29) }
    }
}
