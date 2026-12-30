package com.runtrack.domain.gpx

import com.runtrack.domain.model.GeoPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone

class SummarizeTrackTest {
    private val start = Instant.parse("2026-12-20T22:30:00Z")
    private val now = start + 1.days

    @Test
    fun oneDegreeOfLatitudeIsAbout111Kilometers() {
        assertEquals(111_195.0, distanceBetween(GeoPoint(55.0, 37.0), GeoPoint(56.0, 37.0)), absoluteTolerance = 1.0)
        // На широте 60 градусов меридианы вдвое ближе друг к другу, чем на экваторе
        assertEquals(55_597.0, distanceBetween(GeoPoint(60.0, 37.0), GeoPoint(60.0, 38.0)), absoluteTolerance = 5.0)
    }

    @Test
    fun countsDistanceAndTime() {
        val result = summarize(segment(point(0.0, 0), point(500.0, 150), point(1000.0, 300)))

        assertEquals(GpxImportResult.Success(ImportedRun(start, distanceMeters = 1000, durationSec = 300)), result)
    }

    @Test
    fun pauseBetweenSegmentsIsNotCounted() {
        val result = summarize(
            segment(point(0.0, 0), point(1000.0, 300)),
            // Десять минут паузы и 200 метров пешком до следующего старта
            segment(point(1200.0, 900), point(2200.0, 1200)),
        )

        assertEquals(GpxImportResult.Success(ImportedRun(start, distanceMeters = 2000, durationSec = 600)), result)
    }

    @Test
    fun rejectsImplausibleTracks() {
        assertIs<GpxImportResult.Failure>(summarize())
        assertIs<GpxImportResult.Failure>(summarize(segment(point(0.0, 0))))
        // Время идёт назад
        assertIs<GpxImportResult.Failure>(summarize(segment(point(0.0, 300), point(1000.0, 0))))
        // Стоит на месте
        assertIs<GpxImportResult.Failure>(summarize(segment(point(0.0, 0), point(0.0, 300))))
        // 60 км/ч
        assertIs<GpxImportResult.Failure>(summarize(segment(point(0.0, 0), point(1000.0, 60))))
        // Трое суток
        assertIs<GpxImportResult.Failure>(summarize(segment(point(0.0, 0), point(1000.0, 3 * 86_400))))
        // 600 км
        assertIs<GpxImportResult.Failure>(summarize(segment(point(0.0, 0), point(600_000.0, 47 * 3600))))
        // Дата из будущего
        assertIs<GpxImportResult.Failure>(
            summarizeTrack(listOf(segment(point(0.0, 0), point(1000.0, 300))), now = start - 2.days),
        )
    }

    @Test
    fun dateIsLocalForTheRunner() {
        val run = ImportedRun(start, distanceMeters = 1000, durationSec = 300)

        assertEquals(LocalDate(2026, 12, 20), run.toWorkout(TimeZone.UTC).date)
        // 22:30 по Гринвичу это уже половина второго ночи в Москве
        assertEquals(LocalDate(2026, 12, 21), run.toWorkout(UtcOffset(hours = 3).asTimeZone()).date)
    }

    private fun summarize(vararg segments: TrackSegment) = summarizeTrack(segments.toList(), now)

    private fun segment(vararg points: TrackPoint) = TrackSegment(points.toList())

    /** Точка в [meters] метрах к северу от старта через [second] секунд после него. */
    private fun point(meters: Double, second: Int) =
        TrackPoint(GeoPoint(55.75 + meters / 111_194.93, 37.61), start + second.seconds)
}
