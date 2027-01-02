package com.runtrack.domain.gpx

import com.runtrack.domain.model.GeoPoint
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class TrackAnalysisTest {
    private val start = Instant.parse("2026-12-20T08:00:00Z")

    /** Бежим по меридиану: там градус широты всегда занимает одно расстояние. */
    private fun point(meters: Double, time: Duration) = TrackPoint(GeoPoint(meters / METERS_PER_DEGREE, 0.0), start + time)

    /** Каждый километр в своём темпе, точка каждые 100 м. */
    private fun run(vararg minutesPerKilometer: Int): TrackSegment {
        var time = Duration.ZERO
        val points = mutableListOf(point(0.0, time))
        minutesPerKilometer.forEachIndexed { kilometer, pace ->
            repeat(10) {
                time += pace.minutes / 10
                points += point(kilometer * 1000.0 + (it + 1) * 100, time)
            }
        }
        return TrackSegment(points)
    }

    private fun assertClose(expected: Duration, actual: Duration?) =
        assertTrue(abs((expected - assertNotNull(actual)).inWholeMilliseconds) < 500, "Ожидали $expected, получили $actual")

    @Test
    fun findsFastestPartInside() {
        val track = listOf(run(6, 4, 4, 6))

        assertClose(8.minutes, track.bestTime(2_000))
        assertClose(20.minutes, track.bestTime(3_999))
        assertNull(track.bestTime(5_000))
    }

    @Test
    fun startOfThePartMayLieBetweenPoints() {
        // Две точки через 10 км: половина расстояния это половина времени
        val track = listOf(TrackSegment(listOf(point(0.0, 0.minutes), point(10_000.0, 50.minutes))))

        assertClose(25.minutes, track.bestTime(5_000))
    }

    @Test
    fun pauseCountsAsTimeButNotAsDistance() {
        val first = TrackSegment(listOf(point(0.0, 0.minutes), point(1_000.0, 4.minutes)))
        // За десять минут паузы проехали три километра
        val second = TrackSegment(listOf(point(4_000.0, 14.minutes), point(5_000.0, 18.minutes)))

        assertClose(18.minutes, listOf(first, second).bestTime(1_999))
        assertClose(4.minutes, listOf(first, second).bestTime(999))
        assertNull(listOf(first, second).bestTime(2_100))
    }

    @Test
    fun standingStillDoesNotBreakCalculation() {
        val still = TrackSegment(List(5) { point(0.0, it.seconds) })

        assertNull(listOf(still).bestTime(1_000))
        assertNotNull(listOf(still).middlePoint())
        assertNull(emptyList<TrackSegment>().bestTime(1_000))
    }

    @Test
    fun middleIsHalfOfDistanceNotOfTime() {
        val track = listOf(run(10, 4, 4, 4))

        assertEquals(2.0, assertNotNull(track.middlePoint()).latitude * METERS_PER_DEGREE / 1000, absoluteTolerance = 0.11)
        assertNull(emptyList<TrackSegment>().middlePoint())
    }

    private companion object {
        /** Длина окружности Земли в той же модели, что и в коде, делённая на 360. */
        const val METERS_PER_DEGREE = 6_371_000.0 * 2 * 3.141592653589793 / 360
    }
}
