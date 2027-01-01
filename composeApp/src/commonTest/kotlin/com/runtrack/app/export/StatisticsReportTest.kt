package com.runtrack.app.export

import com.runtrack.app.i18n.RussianStrings
import com.runtrack.app.i18n.stringsFor
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.domain.statistics.trainingStatistics
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class StatisticsReportTest {
    private val today = LocalDate(2026, 12, 30)
    private val easy = Workout("1", LocalDate(2026, 12, 29), WorkoutType.EASY, distanceMeters = 10_000, durationSec = 3_300, feeling = 4)
    private val intervals = Workout(
        "2", LocalDate(2026, 12, 22), WorkoutType.INTERVALS, distanceMeters = 1_200, durationSec = 780,
        segments = listOf(Segment(reps = 6, distanceMeters = 200, timeSecMin = 30, timeSecMax = 30, restSec = 120)),
    )
    private val old = Workout("3", LocalDate(2026, 6, 1), WorkoutType.LONG, distanceMeters = 21_000, durationSec = 7_200)

    private fun report(language: Language = Language.RUSSIAN, vararg workouts: Workout): String =
        stringsFor(language, DistanceUnit.KILOMETERS).statisticsReport(trainingStatistics(workouts.toList(), today, StatisticsPeriod.MONTH, DistanceUnit.KILOMETERS))

    @Test
    fun `в отчёте те же итоги, что на экране, и только тренировки периода`() {
        val html = report(workouts = arrayOf(easy, intervals, old))

        assertTrue("07.12.2026 – 30.12.2026" in html, html)
        assertTrue("<strong>11,2 км</strong>" in html, html)
        assertTrue("<strong>5:30</strong>" in html, html)
        assertTrue("6 × 200 м по 0:30, отдых 2:00" in html, html)
        assertFalse("21,0 км" in html, html)
    }

    @Test
    fun `в милях километров в отчёте не остаётся`() {
        for (language in Language.entries) {
            val statistics = trainingStatistics(listOf(easy, intervals), today, StatisticsPeriod.MONTH, DistanceUnit.MILES)
            val words = stringsFor(language, DistanceUnit.MILES)
            val html = words.statisticsReport(statistics)

            assertFalse(Regex("""\b${words.kilometers}\b""") in html, language.name)
            assertTrue("<strong>8:51</strong>" in html, language.name)
        }
    }

    @Test
    fun `интервалы, не вошедшие в темп, названы`() {
        assertTrue("${RussianStrings(DistanceUnit.KILOMETERS).notInPace}: 1." in report(workouts = arrayOf(easy, intervals)))
        assertFalse(RussianStrings(DistanceUnit.KILOMETERS).notInPace in report(workouts = arrayOf(easy)))
    }

    @Test
    fun `без темпа отчёт строится без второго графика`() {
        val html = report(workouts = arrayOf(intervals))

        assertEquals(1, html.split("<svg").size - 1)
        assertFalse("NaN" in html, html)
    }

    @Test
    fun `отчёт собирается на каждом языке`() {
        for (language in Language.entries) {
            val html = report(language, easy, intervals)
            assertTrue("<html lang=\"${language.code}\">" in html)
            assertTrue(html.trimEnd().endsWith("</html>"))
        }
    }

    @Test
    fun `текст не становится разметкой`() {
        assertEquals("&lt;b a=&quot;1&quot;&gt;Tom &amp; Yazdır&#39;ı&lt;/b&gt;", escapeHtml("<b a=\"1\">Tom & Yazdır'ı</b>"))
    }
}
