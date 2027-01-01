package com.runtrack.domain.ai

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.WorkoutType
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class FakeWorkoutParserTest {
    private val today = LocalDate(2026, 12, 29)
    private val parser = FakeWorkoutParser(today = { today })

    @Test
    fun parsesIntervalsWithRest() = runTest {
        val workout = assertIs<ParseResult.Success>(parser.parse("6x200 по 29, отдых 2 мин", Language.RUSSIAN)).workout

        assertEquals(WorkoutType.INTERVALS, workout.type)
        assertEquals(listOf(Segment(6, 200, 29, 29, 120)), workout.segments)
        assertEquals(1200, workout.distanceMeters)
        assertEquals(6 * 29 + 5 * 120, workout.durationSec)
    }

    @Test
    fun parsesCyrillicSignRangeAndSeconds() = runTest {
        val workout = assertIs<ParseResult.Success>(parser.parse("6х200 м по 28-29 сек, отдых 90 сек", Language.RUSSIAN)).workout

        assertEquals(listOf(Segment(6, 200, 28, 29, 90)), workout.segments)
    }

    @Test
    fun parsesMinutesAndMissingRest() = runTest {
        val workout = assertIs<ParseResult.Success>(parser.parse("5×1000 по 3:30", Language.RUSSIAN)).workout

        assertEquals(listOf(Segment(5, 1000, 210, 210, 0)), workout.segments)
    }

    @Test
    fun parsesMiles() = runTest {
        mapOf(
            "6 miles in 51:00" to (9_656 to 3_060),
            "6.2 mi in 51 minutes" to (9_978 to 3_060),
            // Темп без единиц относится к тому, в чём названа дистанция
            "6 miles at 8:30" to (9_656 to 3_060),
            "10 km at 5:30" to (10_000 to 3_300),
            "6 miles, 8:30/mi" to (9_656 to 3_060),
            "10 km, 8:30 per mile" to (10_000 to 3_169),
            "6 миль по 8:30 на милю" to (9_656 to 3_060),
            "6 миль по 5:30 на км" to (9_656 to 3_186),
            // «Мин» начинается как «ми», но это минуты
            "10 км за 55 мин" to (10_000 to 3_300),
        ).forEach { (phrase, expected) ->
            val workout = assertIs<ParseResult.Success>(parser.parse(phrase, Language.ENGLISH), phrase).workout
            assertEquals(expected, workout.distanceMeters to workout.durationSec, phrase)
        }
        val series = assertIs<ParseResult.Success>(parser.parse("3x1 mile in 7:00, rest 2 min", Language.ENGLISH)).workout
        assertEquals(listOf(Segment(3, 1_609, 420, 420, 120)), series.segments)
    }

    @Test
    fun returnsFailureForUnknownText() = runTest {
        assertIs<ParseResult.Failure>(parser.parse("просто побегал в парке", Language.RUSSIAN))
        assertIs<ParseResult.Failure>(parser.parse("0x200 по 29", Language.RUSSIAN))
        assertIs<ParseResult.Failure>(parser.parse("", Language.RUSSIAN))
    }

    @Test
    fun tooBigNumbersAreFailureNotCrash() = runTest {
        assertIs<ParseResult.Failure>(parser.parse("99x99999 по 29", Language.RUSSIAN))
    }

    @Test
    fun parsesRunsWrittenInDifferentWays() = runTest {
        mapOf(
            "10 км за 55 минут" to (10_000 to 3_300),
            "Пробежал 10км за 55:30" to (10_000 to 3_330),
            "10,5 км за 1:05:00" to (10_500 to 3_900),
            "10.25 км за 1 час 5 минут" to (10_250 to 3_900),
            "10 км за 1 ч 5 м" to (10_000 to 3_900),
            // Час и пять минут, а не 65 секунд
            "10 км за 1:05" to (10_000 to 3_900),
            "10 км за час" to (10_000 to 3_600),
            "за полчаса 5 километров" to (5_000 to 1_800),
            "30 мин 15 сек, 5 км" to (5_000 to 1_815),
            "3000 м за 15:00" to (3_000 to 900),
            "10 км по 5:30" to (10_000 to 3_300),
            "10 км, темп: 5:30 мин/км" to (10_000 to 3_300),
            "10 км 5:30/км" to (10_000 to 3_300),
            "10 км за 55 минут по 5:30" to (10_000 to 3_300),
            "Бегал в парке с Аней 5 км за 30 минут" to (5_000 to 1_800),
        ).forEach { (phrase, expected) ->
            val workout = assertIs<ParseResult.Success>(parser.parse(phrase, Language.RUSSIAN), phrase).workout
            assertEquals(expected, workout.distanceMeters to workout.durationSec, phrase)
            assertEquals(emptyList(), workout.segments, phrase)
        }
    }

    @Test
    fun understandsDayTypeAndFeeling() = runTest {
        suspend fun parse(words: String) = assertIs<ParseResult.Success>(parser.parse("$words 5 км за 30 минут", Language.RUSSIAN), words).workout

        assertEquals(today, parse("").date)
        assertEquals(LocalDate(2026, 12, 28), parse("Вчера").date)
        assertEquals(LocalDate(2026, 12, 27), parse("позавчера").date)

        assertEquals(WorkoutType.EASY, parse("").type)
        assertEquals(WorkoutType.LONG, parse("длительная").type)
        assertEquals(WorkoutType.TEMPO, parse("Темповый бег").type)
        assertEquals(WorkoutType.RACE, parse("соревнования").type)

        val feelings = mapOf(
            "очень тяжело" to 1, "Тяжело" to 2, "нормально" to 3, "легко" to 4, "очень легко" to 5,
            "" to null, "не тяжело" to null, "нелегко" to null, "лёгкая" to null,
        )
        feelings.forEach { (words, feeling) -> assertEquals(feeling, parse(words).feeling, words) }
    }

    @Test
    fun parsesSeveralSeriesWithDetails() = runTest {
        val workout = assertIs<ParseResult.Success>(
            parser.parse("вчера 3x1 км по 4:00 с отдыхом 3 мин + 4x100 по 15, тяжело", Language.RUSSIAN),
        ).workout

        assertEquals(listOf(Segment(3, 1000, 240, 240, 180), Segment(4, 100, 15, 15)), workout.segments)
        assertEquals(LocalDate(2026, 12, 28), workout.date)
        assertEquals(2, workout.feeling)
    }

    @Test
    fun parsesTimeOfEveryRep() = runTest {
        listOf(
            "4x200 по 29, 31, 30, 0:33, отдых 2 мин", "4x200: 29 31 30 33 отдых 2 мин",
            "4x200 м по 29 сек, 31 сек, 30 сек и 33 сек с отдыхом 2 мин", "4x200 по 29/31/30/33, отдых 120 сек",
        ).forEach {
            val workout = assertIs<ParseResult.Success>(parser.parse(it, Language.RUSSIAN), it).workout
            assertEquals(listOf(Segment(4, 200, 29, 33, 120, listOf(29, 31, 30, 33))), workout.segments, it)
            assertEquals(29 + 31 + 30 + 33 + 3 * 120, workout.durationSec, it)
        }

        // Следующая серия начинается с числа, но это не время повтора
        val twoSeries = assertIs<ParseResult.Success>(parser.parse("2x1000 по 4:00, 4:05, 4x100 по 15", Language.RUSSIAN)).workout
        assertEquals(listOf(Segment(2, 1000, 240, 245, 0, listOf(240, 245)), Segment(4, 100, 15, 15)), twoSeries.segments)
    }

    @Test
    fun refusesInsteadOfGuessing() = runTest {
        listOf(
            "10 км", "за 55 минут", "10 км за", "вчера",
            // Лишнее число: часть тренировки потерялась бы
            "разминка 2 км, 6x200 по 29", "10 км за 55 минут, пульс 150", "5 км за 30 минут и 3 км за 20 минут",
            "116x200 по 29", "6x200 по 3:305",
            // Перечислены не все времена или лишние
            "6x200 по 29, 30, 31", "2x200 по 29, 30, 31", "6x200 по 29, пульс 150", "2x200 по 29, 5 км", "6x200 по 0:00",
            // Отдых в метрах, а не в минутах
            "6x200 по 29, отдых 200 м",
            // Невозможный или противоречивый темп
            "10 км за 5 минут", "1 км за 40 минут", "10 км за 55 минут по 4:00", "0 км за 30 минут",
            "999 км за 999 минут", "99999999999 км за 30 минут",
        ).forEach { assertIs<ParseResult.Failure>(parser.parse(it, Language.RUSSIAN), it) }
    }
}
