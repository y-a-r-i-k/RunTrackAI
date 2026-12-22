package com.runtrack.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.datetime.LocalDate

class WorkoutMetricsTest {
    @Test
    fun calculatesAveragePace() {
        val workout = Workout("1", LocalDate(2026, 12, 20), WorkoutType.EASY, distanceMeters = 10_000, durationSec = 3_300)

        assertEquals(330, workout.paceSecPerKm)
    }

    @Test
    fun rejectsInvalidSegment() {
        assertFailsWith<IllegalArgumentException> { Segment(6, 200, timeSecMin = 30, timeSecMax = 29) }
    }
}
