package com.runtrack.server.leaderboard

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.server.gpx.TrackFile
import com.runtrack.server.gpx.importGpx
import com.runtrack.server.place.PlaceFinder
import com.runtrack.server.place.RunPlace
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

class RankedRunTest {
    private val place = RunPlace(cityId = 1, isOutside = false)
    private val places = PlaceFinder { place }

    private fun ranked(file: TrackFile, distanceMeters: Int? = null): RankedRun? {
        val run = assertIs<GpxImportResult.Success>(file.result).run
        return rankedRun("id", run.copy(distanceMeters = distanceMeters ?: run.distanceMeters), file.segments, places)
    }

    private fun track(kilometers: Int, secPerKm: Int) = importGpx(longGpx(kilometers, secPerKm).encodeToByteArray())

    @Test
    fun takesEverythingFromTheFile() {
        val run = assertNotNull(ranked(track(kilometers = 6, secPerKm = 300)))

        assertEquals(place, run.place)
        assertEquals(6_005, run.distanceMeters)
        assertEquals(1_499, run.best5kSec)
        assertNull(run.best10kSec)
        assertEquals(LocalDate(2026, 12, 20), run.date)
    }

    @Test
    fun impossiblyFastPartIsNotRecord() {
        val run = assertNotNull(ranked(track(kilometers = 11, secPerKm = 140)))

        assertNull(run.best5kSec)
        assertNull(run.best10kSec)
    }

    @Test
    fun runWithoutRealTrackIsNotRanked() {
        val file = track(kilometers = 6, secPerKm = 300)

        assertNull(ranked(TrackFile(file.result)), "дорожка в зале")
        assertNull(ranked(file, distanceMeters = 20_000), "трек короче, чем написано в итогах")
    }

    @Test
    fun dateIsLocalToTheRun() {
        val moment = Instant.parse("2026-12-20T22:30:00Z")

        assertEquals(LocalDate(2026, 12, 21), localDate(moment, longitude = 37.6), "в Москве уже понедельник")
        assertEquals(LocalDate(2026, 12, 20), localDate(moment, longitude = -74.0), "в Нью-Йорке ещё день")
    }
}

/** Запись по прямой на юг с точкой каждый километр. Один градус широты это около 111,2 км. */
internal fun longGpx(
    kilometers: Int,
    secPerKm: Int,
    start: Instant = Instant.parse("2026-12-20T08:00:00Z"),
    latitude: Double = 55.75,
    longitude: Double = 37.61,
): String {
    val points = (0..kilometers).joinToString("") {
        val time = Instant.fromEpochSeconds(start.epochSeconds + it * secPerKm)
        """<trkpt lat="${latitude - it * 0.009}" lon="$longitude"><time>$time</time></trkpt>"""
    }
    return """<gpx xmlns="http://www.topografix.com/GPX/1/1" version="1.1" creator="test"><trk><trkseg>$points</trkseg></trk></gpx>"""
}
