package com.runtrack.app.export

import com.runtrack.app.i18n.EnglishStrings
import com.runtrack.app.i18n.RussianStrings
import com.runtrack.app.i18n.stringsFor
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.plan.PlannedSeries
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class DiaryCsvTest {
    private val run = Workout("1", LocalDate(2026, 12, 29), WorkoutType.EASY, distanceMeters = 10_500, durationSec = 3_465, feeling = 4)

    @Test
    fun `русская таблица с точкой с запятой и дробной запятой`() {
        val csv = RussianStrings(DistanceUnit.KILOMETERS).diaryCsv(listOf(run))

        assertEquals(
            "\uFEFFДата;Тип;Дистанция, км;Время;Темп, мин/км;Самочувствие, 1–5;Отрезки;План\r\n".withQuotedCommas() +
                "2026-12-29;Лёгкая;\"10,5\";0:57:45;0:05:30;4;;\r\n",
            csv,
        )
    }

    @Test
    fun `английская таблица с запятой и дробной точкой`() {
        val row = EnglishStrings(DistanceUnit.KILOMETERS).diaryCsv(listOf(run)).lines()[1]

        assertEquals("2026-12-29,Easy,10.5,0:57:45,0:05:30,4,,", row)
    }

    @Test
    fun `в милях и дистанция, и темп, и заголовки`() {
        val (header, row) = EnglishStrings(DistanceUnit.MILES).diaryCsv(listOf(run)).lines()

        assertTrue("\"Distance, mi\"" in header && "\"Pace, min/mi\"" in header, header)
        assertEquals("2026-12-29,Easy,6.524,0:57:45,0:08:51,4,,", row)
    }

    @Test
    fun `время каждого повтора не теряется`() {
        val series = Segment(reps = 3, distanceMeters = 200, timeSecMin = 28, timeSecMax = 31, restSec = 120, repTimesSec = listOf(28, 30, 31))
        val csv = RussianStrings(DistanceUnit.KILOMETERS).diaryCsv(listOf(run.copy(segments = listOf(series))))

        assertTrue("\"3 × 200 м по 0:28–0:31, отдых 2:00 (0:28, 0:30, 0:31)\"" in csv, csv)
    }

    @Test
    fun `название плана не становится формулой и не рвёт ячейку`() {
        fun cellFor(title: String): String {
            val plan = WorkoutPlan(title, listOf(PlannedSeries(reps = 1, distanceMeters = 200)))
            return RussianStrings(DistanceUnit.KILOMETERS).diaryCsv(listOf(run.copy(plan = plan))).lines()[1].substringAfter(";4;;")
        }

        assertEquals("'=1+1", cellFor("=1+1"))
        assertEquals("'@SUM(A1)", cellFor("@SUM(A1)"))
        assertEquals("\"Горка; \"\"длинная\"\"\"", cellFor("Горка; \"длинная\""))
    }

    @Test
    fun `у каждого языка в строке столько же ячеек, сколько в заголовке`() {
        for (language in Language.entries) {
            val separator = if (language.decimalSeparator == ',') ';' else ','
            val (header, row) = stringsFor(language, DistanceUnit.KILOMETERS).diaryCsv(listOf(run)).lines()
            assertEquals(header.cellCount(separator), row.cellCount(separator), language.name)
        }
    }

    private fun String.withQuotedCommas(): String =
        removeSuffix("\r\n").split(";").joinToString(";") { if ("," in it) "\"$it\"" else it } + "\r\n"

    /** Разделители внутри кавычек ячейку не заканчивают. */
    private fun String.cellCount(separator: Char): Int = split("\"").filterIndexed { index, _ -> index % 2 == 0 }
        .sumOf { part -> part.count { it == separator } } + 1
}
