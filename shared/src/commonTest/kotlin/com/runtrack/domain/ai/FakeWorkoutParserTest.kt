package com.runtrack.domain.ai

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.WorkoutType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest

class FakeWorkoutParserTest {
    private val parser = FakeWorkoutParser()

    @Test
    fun parsesIntervalsWithRest() = runTest {
        val workout = assertIs<ParseResult.Success>(parser.parse("6x200 по 29, отдых 2 мин")).workout

        assertEquals(WorkoutType.INTERVALS, workout.type)
        assertEquals(listOf(Segment(6, 200, 29, 29, 120)), workout.segments)
        assertEquals(1200, workout.distanceMeters)
        assertEquals(6 * 29 + 5 * 120, workout.durationSec)
    }

    @Test
    fun parsesCyrillicSignRangeAndSeconds() = runTest {
        val workout = assertIs<ParseResult.Success>(parser.parse("6х200 м по 28-29 сек, отдых 90 сек")).workout

        assertEquals(listOf(Segment(6, 200, 28, 29, 90)), workout.segments)
    }

    @Test
    fun parsesMinutesAndMissingRest() = runTest {
        val workout = assertIs<ParseResult.Success>(parser.parse("5×1000 по 3:30")).workout

        assertEquals(listOf(Segment(5, 1000, 210, 210, 0)), workout.segments)
    }

    @Test
    fun returnsFailureForUnknownText() = runTest {
        assertIs<ParseResult.Failure>(parser.parse("просто побегал в парке"))
        assertIs<ParseResult.Failure>(parser.parse("0x200 по 29"))
        assertIs<ParseResult.Failure>(parser.parse(""))
    }

    @Test
    fun tooBigNumbersAreFailureNotCrash() = runTest {
        assertIs<ParseResult.Failure>(FakeWorkoutParser().parse("99x99999 по 29"))
    }
}
