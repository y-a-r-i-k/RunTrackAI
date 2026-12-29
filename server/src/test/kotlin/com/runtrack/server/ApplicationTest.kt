package com.runtrack.server

import io.ktor.client.request.get
import io.ktor.client.request.options
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class ApplicationTest {

    @Test
    fun healthReturnsOk() = serverTest {
        assertEquals("""{"status":"ok"}""", client.get("/health").bodyAsText())
    }

    @Test
    fun savedWorkoutAppearsInList() = serverTest {
        val browser = signedInBrowser()
        val body = """{"id":"1","date":"2026-12-20","type":"EASY","distanceMeters":5000,"durationSec":1500}"""

        assertEquals(HttpStatusCode.Created, browser.postJson("/workouts", body).status)
        assertContains(browser.get("/workouts").bodyAsText(), """"id":"1"""")
    }

    @Test
    fun parseReturnsWorkoutOrFailure() = serverTest {
        val browser = signedInBrowser()
        val success = browser.postJson("/workouts/parse", """{"text":"6x200 по 29, отдых 2 мин"}""")
        assertEquals(HttpStatusCode.OK, success.status)
        assertContains(success.bodyAsText(), """"type":"success"""")

        val failure = browser.postJson("/workouts/parse", """{"text":"привет"}""")
        assertEquals(HttpStatusCode.UnprocessableEntity, failure.status)
        assertContains(failure.bodyAsText(), """"type":"failure"""")
    }

    @Test
    fun invalidWorkoutIsRejected() = serverTest {
        val browser = signedInBrowser()
        fun workout(id: String = "1", date: String = "2026-12-20", distance: String = "5000", more: String = "") =
            """{"id":"$id","date":"$date","type":"EASY","distanceMeters":$distance,"durationSec":1500$more}"""

        val badBodies = listOf(
            "{",
            workout(distance = "-5"),
            workout(distance = "2000000000"),
            workout(distance = "\"много\""),
            workout(date = "+999999-01-01"),
            workout(id = "<script>alert(1)</script>"),
            workout(id = "1'; DROP TABLE workouts; --"),
            // Нулевой символ PostgreSQL хранить не умеет, без проверки был бы ответ 500
            workout(id = "\\u0000"),
            workout(more = ""","isAdmin":true"""),
        )

        badBodies.forEach { assertEquals(HttpStatusCode.BadRequest, browser.postJson("/workouts", it).status, it) }
        assertEquals("[]", browser.get("/workouts").bodyAsText())
    }

    @Test
    fun hugeAndWrongTypeBodiesAreRejected() = serverTest {
        val browser = signedInBrowser()

        val longPhrase = """{"text":"${"a".repeat(501)}"}"""
        assertEquals(HttpStatusCode.BadRequest, browser.postJson("/workouts/parse", longPhrase).status)

        val hugeBody = """{"text":"${"a".repeat(MAX_BODY_BYTES.toInt())}"}"""
        assertEquals(HttpStatusCode.PayloadTooLarge, browser.postJson("/workouts/parse", hugeBody).status)

        val notJson = browser.post("/workouts") { setBody("MZ это .exe") }
        assertEquals(HttpStatusCode.UnsupportedMediaType, notJson.status)
    }

    @Test
    fun responsesForbidGuessingTypeAndCaching() = serverTest {
        val headers = client.get("/health").headers

        assertEquals("nosniff", headers["X-Content-Type-Options"])
        assertEquals("no-store", headers[HttpHeaders.CacheControl])
    }

    @Test
    fun browserMayCallApiOnlyFromWebClient() = serverTest {
        val allowed = preflight(DEFAULT_WEB_ORIGIN).headers
        assertEquals(DEFAULT_WEB_ORIGIN, allowed[HttpHeaders.AccessControlAllowOrigin])
        assertEquals("true", allowed[HttpHeaders.AccessControlAllowCredentials])
        assertEquals(HttpStatusCode.Forbidden, preflight("http://evil.example").status)
    }

    /** Перед POST с JSON браузер сам спрашивает у сервера разрешение запросом OPTIONS. */
    private suspend fun ApplicationTestBuilder.preflight(origin: String): HttpResponse =
        client.options("/workouts") {
            header(HttpHeaders.Origin, origin)
            header(HttpHeaders.AccessControlRequestMethod, "POST")
            header(HttpHeaders.AccessControlRequestHeaders, "content-type")
        }
}
