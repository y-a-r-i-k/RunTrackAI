package com.runtrack.server.ai

import com.runtrack.domain.ai.AiNote
import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.ai.FallbackWorkoutParser
import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.JsonPrimitive

// Настоящая модель в тестах не нужна: проверяем запрос и обработку ответа на подставном HTTP-движке
class OllamaWorkoutParserTest {
    private val today = LocalDate(2026, 12, 29)
    private val note = "в субботу десятку за час, пульс 150, тяжело"
    private val sent = mutableListOf<String>()

    private fun reply(
        distanceQuote: String = "десятку",
        timeQuote: String = "за час",
        phrase: String = "10 km in 1 h, hard",
        weekday: String = "SATURDAY",
        daysAgo: Int = 0,
    ) = """{"distanceQuote":"$distanceQuote","timeQuote":"$timeQuote","phrase":"$phrase","daysAgo":$daysAgo,"weekday":"$weekday"}"""

    @Test
    fun rewrittenPhraseBecomesWorkout() {
        val result = assertIs<ParseResult.Success>(parse(reply()))

        with(result.workout) {
            assertEquals(listOf<Any?>(10_000, 3600, 2, LocalDate(2026, 12, 26)), listOf(distanceMeters, durationSec, feeling, date))
        }
        assertEquals(AiNote(unusedNumbers = listOf("150")), result.aiNote)
        assertContains(sent.single(), """"think":false""")
    }

    @Test
    fun dayBecomesLatestPastDate() {
        // 29 декабря 2026 это вторник
        mapOf(
            reply(weekday = "NONE") to 29,
            reply(weekday = "NONE", daysAgo = 3) to 26,
            reply(weekday = "MONDAY") to 28,
            reply(weekday = "TUESDAY") to 22,
        ).forEach { (reply, expected) ->
            assertEquals(LocalDate(2026, 12, expected), assertIs<ParseResult.Success>(parse(reply)).workout.date, reply)
        }
    }

    @Test
    fun inventedOrBrokenReplyIsRejected() {
        listOf(
            reply(timeQuote = ""), // времени бегун не называл
            reply(timeQuote = "за 50 минут"), // и таких слов во фразе нет
            reply(phrase = ""),
            reply(phrase = "10 km in 55 sec"),
            reply(weekday = "суббота"),
            reply(weekday = "NONE", daysAgo = -1),
            "{}",
            "не JSON",
        ).forEach { assertIs<ParseResult.Failure>(parse(it), it) }
    }

    @Test
    fun missingModelOrServerIsReported() = runBlocking {
        val noModel = OllamaClient("http://ollama", "test", MockEngine { respond("model not found", HttpStatusCode.NotFound) })
        // Порт 1 никто не слушает, поэтому соединение сразу отклоняется
        listOf(noModel, OllamaClient("http://localhost:1", "test")).forEach {
            assertEquals(ParseResult.Failure(AppError.AiUnavailable), OllamaWorkoutParser(it).parse(note, Language.RUSSIAN))
        }
    }

    @Test
    fun modelIsAskedOnlyWhenRulesFail() = runBlocking {
        val parser = FallbackWorkoutParser(FakeWorkoutParser { today }, ollamaParser(reply()))

        assertNull(assertIs<ParseResult.Success>(parser.parse("10 км за 55 минут", Language.RUSSIAN)).aiNote)
        assertEquals(0, sent.size)
        assertIs<ParseResult.Success>(parser.parse(note, Language.RUSSIAN))
        assertEquals(1, sent.size)
    }

    @Test
    fun withoutOllamaRunnerSeesUsualReason() = runBlocking {
        val parser = FallbackWorkoutParser(FakeWorkoutParser { today }, OllamaWorkoutParser(OllamaClient("http://localhost:1", "test")))

        assertEquals(ParseResult.Failure(AppError.UnknownNumber("150")), parser.parse("10 км за час, пульс 150", Language.RUSSIAN))
    }

    @Test
    fun aiIsOffUntilEnabled() {
        listOf(emptyMap(), mapOf("AI_PARSER" to ""), mapOf("AI_PARSER" to "off")).forEach { assertIs<FakeWorkoutParser>(createWorkoutParser(it)) }
        assertIs<FallbackWorkoutParser>(createWorkoutParser(mapOf("AI_PARSER" to "ollama")))
        assertFailsWith<IllegalStateException> { createWorkoutParser(mapOf("AI_PARSER" to "olama")) }
    }

    private fun parse(reply: String): ParseResult = runBlocking { ollamaParser(reply).parse(note, Language.RUSSIAN) }

    private fun ollamaParser(reply: String): WorkoutParser {
        val engine = MockEngine { request ->
            sent += request.body.toByteArray().decodeToString()
            respond(
                // JsonPrimitive сам экранирует кавычки: Ollama кладёт JSON модели внутрь ответа строкой
                """{"message":{"role":"assistant","content":${JsonPrimitive(reply)}},"done":true}""",
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        return OllamaWorkoutParser(OllamaClient("http://ollama", "test", engine)) { today }
    }
}
