package com.runtrack.server.ai

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.analysis.TrainingAnalysis
import com.runtrack.domain.analysis.workoutFacts
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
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

class OllamaTrainingAnalystTest {
    private val workout = Workout("1", LocalDate(2026, 12, 29), WorkoutType.EASY, 10_000, 3_300)
    private val facts = workoutFacts(workout, listOf(workout), DistanceUnit.KILOMETERS)
    private val good = """{"summary":"Вы пробежали 10 км","pace":"Темп 5:30 мин/км","attention":"Ничего особенного"}"""
    private val invented = good.replace("5:30", "5:20")

    private val sent = mutableListOf<String>()

    @Test
    fun sendsFactsAndReturnsAnswer() {
        assertEquals(
            GatewayResult.Success(TrainingAnalysis("Вы пробежали 10 км", "Темп 5:30 мин/км", "Ничего особенного")),
            explain(good),
        )
        val request = sent.single()
        listOf(""""think":false""", """"stream":false""", "Average pace: 5:30 min/km", "Write only in Russian").forEach { assertContains(request, it) }
    }

    @Test
    fun inventedNumberIsCorrectedOnSecondAttempt() {
        assertIs<GatewayResult.Success<*>>(explain(invented, good))
        assertContains(sent.last(), "These numbers are not in the facts: 5:20.")
    }

    @Test
    fun unreliableAnswerIsNotShown() {
        listOf(invented, "не JSON", "{}", good.replace("Ничего особенного", " "), good.replace("Ничего", "а".repeat(700))).forEach {
            assertEquals(GatewayResult.Failure(AppError.AnalysisUnreliable), explain(it, it), it)
        }
    }

    @Test
    fun missingModelOrServerIsReported() = runBlocking {
        val noModel = OllamaClient("http://ollama", "test", MockEngine { respond("model not found", HttpStatusCode.NotFound) })
        // Порт 1 никто не слушает, поэтому соединение сразу отклоняется
        listOf(noModel, OllamaClient("http://localhost:1", "test")).forEach {
            assertEquals(GatewayResult.Failure(AppError.AiUnavailable), OllamaTrainingAnalyst(it).explain(facts, Language.RUSSIAN))
        }
    }

    @Test
    fun aiIsOffUntilEnabled() {
        assertNull(createTrainingAnalyst(emptyMap()))
        assertNull(createTrainingAnalyst(mapOf("AI_ANALYST" to "")))
        assertIs<OllamaTrainingAnalyst>(createTrainingAnalyst(mapOf("AI_ANALYST" to "ollama")))
        assertFailsWith<IllegalStateException> { createTrainingAnalyst(mapOf("AI_ANALYST" to "olama")) }
    }

    /** Модель по очереди отвечает [replies]. */
    private fun explain(vararg replies: String): GatewayResult<TrainingAnalysis> = runBlocking {
        val queue = ArrayDeque(replies.toList())
        val engine = MockEngine { request ->
            sent += request.body.toByteArray().decodeToString()
            respond(
                // JsonPrimitive сам экранирует кавычки: Ollama кладёт JSON модели внутрь ответа строкой
                """{"message":{"role":"assistant","content":${JsonPrimitive(queue.removeFirst())}},"done":true}""",
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        OllamaTrainingAnalyst(OllamaClient("http://ollama", "test", engine)).explain(facts, Language.RUSSIAN)
    }
}
