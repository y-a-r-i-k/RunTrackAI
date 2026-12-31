package com.runtrack.domain.ai

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.plan.PlannedSeries
import com.runtrack.domain.plan.ResultPhrase
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.domain.plan.completePhrase
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class PhraseLanguagesTest {
    private val today = LocalDate(2026, 12, 29)
    private val yesterday = LocalDate(2026, 12, 28)
    private val dayBefore = LocalDate(2026, 12, 27)
    private val parser = FakeWorkoutParser(today = { today })

    @Test
    fun examplesOnScreenAreUnderstood() = runTest {
        Language.entries.forEach { language ->
            val run = parse(language.phraseExamples.run(DistanceUnit.KILOMETERS), language)
            assertEquals(10_000 to 3_300, run.distanceMeters to run.durationSec, language.code)
            val inMiles = parse(language.phraseExamples.run(DistanceUnit.MILES), language)
            assertEquals(9_656 to 3_300, inMiles.distanceMeters to inMiles.durationSec, language.code)
            assertEquals(listOf(Segment(6, 200, 29, 29, 120)), parse(language.phraseExamples.series, language).segments, language.code)
        }
    }

    @Test
    fun shortResultIsCompletedInEveryLanguage() = runTest {
        val plan = WorkoutPlan("8 × 200", listOf(PlannedSeries(8, 200, 90)))
        Language.entries.forEach { language ->
            val inTime = language.phraseExamples.inTime
            val typed = if (inTime == ":") "6: 0:30" else "6 $inTime 0:30"
            val phrase = assertIs<ResultPhrase.Ready>(plan.completePhrase(typed, language), language.code)
            assertEquals(listOf(Segment(6, 200, 30, 30)), parse(phrase.text, language).segments, language.code)
        }
        listOf("did 6 of 8 in 30", "6 times 200 in 30", "6 reps at 30").forEach {
            assertEquals("6x200: 30", assertIs<ResultPhrase.Ready>(plan.completePhrase(it, Language.ENGLISH)).text.removePrefix("did "), it)
        }
    }

    /** Слова дня и самочувствия, время с часами. Дата, секунды, самочувствие. */
    @Test
    fun understandsDayTimeAndFeelingInEveryLanguage() = runTest {
        mapOf(
            Language.ENGLISH to "Yesterday 10 km in 1 hour 5 minutes, very hard",
            Language.RUSSIAN to "Вчера 10 км за 1 час 5 минут, очень тяжело",
            Language.SPANISH to "Ayer 10 km en 1 hora y 5 minutos, muy difícil",
            Language.PORTUGUESE to "Ontem 10 km em 1 hora e 5 minutos, muito difícil",
            Language.FRENCH to "Hier 10 km en 1h05, très dur",
            Language.GERMAN to "Gestern 10 km in 1 Stunde 5 Minuten, sehr schwer",
            Language.ITALIAN to "Ieri 10 km in 1 ora e 5 minuti, molto faticoso",
            Language.POLISH to "Wczoraj 10 km w 1 godzinę 5 minut, bardzo ciężko",
            Language.UKRAINIAN to "Вчора 10 км за 1 годину 5 хвилин, дуже важко",
            Language.TURKISH to "Dün 10 km 1 saat 5 dakika, çok zor",
            Language.DUTCH to "Gisteren 10 km in 1 uur 5 minuten, heel zwaar",
            Language.INDONESIAN to "Kemarin 10 km dalam 1 jam 5 menit, sangat berat",
        ).also { assertEquals(Language.entries.toSet(), it.keys) }.forEach { (language, phrase) ->
            val workout = parse(phrase, language)
            assertEquals(listOf<Any?>(yesterday, 10_000, 3_900, 1), workout.run { listOf(date, distanceMeters, durationSec, feeling) }, phrase)
        }
    }

    @Test
    fun understandsHalfHours() = runTest {
        mapOf(
            Language.ENGLISH to ("half an hour" to "an hour and a half"),
            Language.RUSSIAN to ("полчаса" to "полтора часа"),
            Language.SPANISH to ("media hora" to "una hora y media"),
            Language.PORTUGUESE to ("meia hora" to "uma hora e meia"),
            Language.FRENCH to ("une demi-heure" to "une heure et demie"),
            Language.GERMAN to ("einer halben Stunde" to "anderthalb Stunden"),
            Language.ITALIAN to ("mezz’ora" to "un'ora e mezza"),
            Language.POLISH to ("pół godziny" to "półtorej godziny"),
            Language.UKRAINIAN to ("півгодини" to "півтори години"),
            Language.TURKISH to ("yarım saat" to "bir buçuk saat"),
            Language.DUTCH to ("een half uur" to "anderhalf uur"),
            Language.INDONESIAN to ("setengah jam" to "satu setengah jam"),
        ).also { assertEquals(Language.entries.toSet(), it.keys) }.forEach { (language, words) ->
            val km = if (language == Language.RUSSIAN || language == Language.UKRAINIAN) "км" else "km"
            assertEquals(1_800, parse("5 $km ${words.first}", language).durationSec, words.first)
            assertEquals(5_400, parse("15 $km ${words.second}", language).durationSec, words.second)
        }
    }

    @Test
    fun understandsHowPeopleWriteInEnglish() = runTest {
        mapOf(
            "10k in 55:30" to 3_330, "Ran 10 km at 5:30/km" to 3_300, "10 km, 5:30 pace" to 3_300, "10 km in an hour" to 3_600,
            "10 km pace 5:30 per km" to 3_300, "10km in 1h 5m" to 3_900, "10 km in 1h05" to 3_900, "10.0 km in 55 mins" to 3_300,
        ).forEach { (phrase, seconds) ->
            assertEquals(10_000 to seconds, parse(phrase, Language.ENGLISH).run { distanceMeters to durationSec }, phrase)
        }
        listOf(
            "4x200 in 29, 31, 30, 33, rest 2 min", "4x200m @ 29, 31, 30 and 33, 2 min rest", "4 x 200 m: 29 31 30 33 with 2 minutes recovery",
            "4x200 at 29 s, 31 s, 30 s, 33 s, rest 2:00", "4x200 in 29/31/30/33, 120 s rest",
        ).forEach {
            assertEquals(listOf(Segment(4, 200, 29, 33, 120, listOf(29, 31, 30, 33))), parse(it, Language.ENGLISH).segments, it)
        }
        assertEquals(listOf(Segment(5, 1000, 240, 240, 180)), parse("5x1 km in 4 min, rest 3 min", Language.ENGLISH).segments)
    }

    @Test
    fun understandsEnglishTypeDayAndFeeling() = runTest {
        suspend fun parsed(words: String) = parse("$words, 10 km in 55 minutes", Language.ENGLISH)

        assertEquals(dayBefore, parsed("the day before yesterday").date)
        assertEquals(WorkoutType.LONG, parsed("Long run").type)
        assertEquals(WorkoutType.TEMPO, parsed("tempo").type)
        assertEquals(WorkoutType.RACE, parsed("Race").type)
        mapOf(
            "felt easy" to 4, "very easy" to 5, "ok" to 3, "hard" to 2,
            // Вид тренировки и отрицание о самочувствии ничего не говорят
            "easy run" to null, "not hard" to null, "wasn’t easy" to null,
        ).forEach { (words, feeling) -> assertEquals(feeling, parsed(words).feeling, words) }
    }

    @Test
    fun englishAndRussianWorkWithAnyInterface() = runTest {
        Language.entries.forEach { language ->
            assertEquals(3_300, parse("вчера 10 км за 55 минут", language).durationSec, language.code)
            assertEquals(yesterday, parse("yesterday 10 km in 55 minutes", language).date, language.code)
            assertEquals(120, parse("6x200: 29, отдых 2 мин", language).segments.single().restSec, language.code)
        }
    }

    @Test
    fun refusesInsteadOfGuessingInAnyLanguage() = runTest {
        listOf(
            "", "10 km", "6 miles", "5 miles in 4 minutes", "warm up 2 km, 6x200 in 29", "10 km in 55 minutes, heart rate 150",
            "6x200 in 29, 30, 31", "6x200 in 29, rest 200 m", "10 km in 5 minutes", "10 km in 55 minutes at 4:00",
            // Секунды вместо минут: километр за 4 секунды
            "6x1000 in 4",
        ).forEach { phrase ->
            Language.entries.forEach { assertIs<ParseResult.Failure>(parser.parse(phrase, it), "$phrase, ${it.code}") }
        }
        assertEquals(ParseResult.Failure(AppError.RestNotInTime), parser.parse("6x200 in 29, rest 200 m", Language.ENGLISH))
        assertEquals(ParseResult.Failure(AppError.UnknownNumber("150")), parser.parse("10 km in 55 min, 150 bpm", Language.ENGLISH))
    }

    private suspend fun parse(phrase: String, language: Language): Workout =
        assertIs<ParseResult.Success>(parser.parse(phrase, language), "${language.code}: $phrase").workout
}
