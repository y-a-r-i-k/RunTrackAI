package com.runtrack.server.ai

import com.runtrack.domain.ai.ParseResult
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
import kotlin.test.assertIs
import kotlinx.coroutines.runBlocking

// Настоящая модель в тестах не нужна: проверяем запрос и обработку ответа на подставном HTTP-движке
class OllamaWorkoutParserTest {

    @Test
    fun convertsModelReplyToWorkout() = runBlocking {
        val engine = MockEngine { request ->
            assertEquals("/api/chat", request.url.encodedPath)
            assertContains(request.body.toByteArray().decodeToString(), """"stream":false""")
            respond(
                content = chatReply("""{"type":"INTERVALS","segments":[{"reps":6,"distanceMeters":200,"timeSecMin":28,"timeSecMax":29,"restSec":120}],"feeling":null}"""),
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }

        val result = OllamaWorkoutParser("http://ollama", "test", engine).parse("6x200 по 28-29")

        assertEquals(1200, assertIs<ParseResult.Success>(result).workout.distanceMeters)
    }

    @Test
    fun returnsFailureWhenModelReplyIsInvalid() = runBlocking<Unit> {
        val engine = MockEngine {
            respond(
                content = chatReply("""{"type":"EASY","segments":[],"feeling":null}"""),
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }

        assertIs<ParseResult.Failure>(OllamaWorkoutParser("http://ollama", "test", engine).parse("бегал"))
    }

    @Test
    fun returnsFailureWhenOllamaAnswersWithError() = runBlocking<Unit> {
        val engine = MockEngine { respond("model not found", HttpStatusCode.NotFound) }

        assertIs<ParseResult.Failure>(OllamaWorkoutParser("http://ollama", "test", engine).parse("6x200 по 29"))
    }

    @Test
    fun returnsFailureWhenOllamaIsDown() = runBlocking<Unit> {
        // Порт 1 никто не слушает, поэтому соединение сразу отклоняется
        assertIs<ParseResult.Failure>(OllamaWorkoutParser("http://localhost:1", "test").parse("6x200 по 29"))
    }

    /** Ollama кладёт JSON модели внутрь ответа строкой, поэтому кавычки экранированы. */
    private fun chatReply(modelJson: String): String {
        val escaped = modelJson.replace("\"", "\\\"")
        return """{"model":"test","message":{"role":"assistant","content":"$escaped"},"done":true}"""
    }
}
