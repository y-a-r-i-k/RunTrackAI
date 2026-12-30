package com.runtrack.domain.statistics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChartAxisTest {
    @Test
    fun distanceStartsFromZeroWithRoundTicks() {
        assertEquals(listOf(0L, 10_000, 20_000, 30_000, 40_000), distanceAxis(38_400).ticks)
        assertEquals(listOf(0L, 1_000), distanceAxis(400).ticks)
    }

    @Test
    fun paceShowsOnlyNeededRange() {
        assertEquals(listOf(315L, 330, 345, 360), paceAxis(listOf(355, 328, 341)).ticks)
    }

    @Test
    fun singlePaceStillHasHeight() {
        assertEquals(listOf(330L, 345), paceAxis(listOf(330)).ticks)
    }

    @Test
    fun everyValueFitsTheAxis() {
        listOf(1L, 999, 1_000, 40_001, 3_000_000_000).forEach { max ->
            val axis = distanceAxis(max)
            assertTrue(axis.fraction(max) in 0f..1f, "$max")
            assertTrue(axis.ticks.size <= 5, "$max")
        }
        val paces = listOf(120L, 2_592_000_000)
        assertTrue(paces.all { paceAxis(paces).fraction(it) in 0f..1f })
    }
}
