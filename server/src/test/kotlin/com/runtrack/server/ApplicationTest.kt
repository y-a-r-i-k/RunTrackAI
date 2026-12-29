package com.runtrack.server

import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.gpx.GPX_CONTENT_TYPE
import com.runtrack.domain.gpx.MAX_GPX_BYTES
import com.runtrack.server.gpx.gpx
import com.runtrack.server.repository.InMemoryWorkoutRepository
import io.ktor.client.request.get
import io.ktor.client.request.options
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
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
        val body = """{"id":"1","date":"2026-12-20","type":"EASY","distanceMeters":5000,"durationSec":1500}"""

        assertEquals(HttpStatusCode.Created, postJson("/workouts", body).status)
        assertContains(client.get("/workouts").bodyAsText(), """"id":"1"""")
    }

    @Test
    fun parseReturnsWorkoutOrFailure() = serverTest {
        val success = postJson("/workouts/parse", """{"text":"6x200 по 29, отдых 2 мин"}""")
        assertEquals(HttpStatusCode.OK, success.status)
        assertContains(success.bodyAsText(), """"type":"success"""")

        val failure = postJson("/workouts/parse", """{"text":"привет"}""")
        assertEquals(HttpStatusCode.UnprocessableEntity, failure.status)
        assertContains(failure.bodyAsText(), """"type":"failure"""")
    }

    @Test
    fun invalidBodyReturnsBadRequest() = serverTest {
        assertEquals(HttpStatusCode.BadRequest, postJson("/workouts", "{").status)

        val negativeDistance = """{"id":"1","date":"2026-12-20","type":"EASY","distanceMeters":-5,"durationSec":1500}"""
        assertEquals(HttpStatusCode.BadRequest, postJson("/workouts", negativeDistance).status)
    }

    @Test
    fun gpxImportReturnsTotalsButSavesNothing() = serverTest {
        val response = postGpx(gpx().encodeToByteArray())

        assertEquals(HttpStatusCode.OK, response.status)
        assertContains(response.bodyAsText(), """"distanceMeters":1001,"durationSec":300""")
        assertEquals("[]", client.get("/workouts").bodyAsText())
    }

    @Test
    fun gpxImportRejectsWrongTypeContentAndSize() = serverTest {
        val file = gpx().encodeToByteArray()
        assertEquals(HttpStatusCode.UnsupportedMediaType, postGpx(file, type = "image/png").status)
        assertEquals(HttpStatusCode.UnsupportedMediaType, client.post("/workouts/import/gpx").status)

        // Переименованный .exe с правильным Content-Type
        val exe = "MZ".encodeToByteArray() + ByteArray(512)
        assertEquals(HttpStatusCode.UnprocessableEntity, postGpx(exe).status)

        assertEquals(HttpStatusCode.PayloadTooLarge, postGpx(ByteArray(MAX_GPX_BYTES + 1)).status)
    }

    @Test
    fun browserMayCallApiOnlyFromWebClient() = serverTest {
        assertEquals(DEFAULT_WEB_ORIGIN, preflight(DEFAULT_WEB_ORIGIN).headers[HttpHeaders.AccessControlAllowOrigin])
        assertEquals(HttpStatusCode.Forbidden, preflight("http://evil.example").status)
    }

    /** Перед POST с JSON браузер сам спрашивает у сервера разрешение запросом OPTIONS. */
    private suspend fun ApplicationTestBuilder.preflight(origin: String): HttpResponse =
        client.options("/workouts") {
            header(HttpHeaders.Origin, origin)
            header(HttpHeaders.AccessControlRequestMethod, "POST")
            header(HttpHeaders.AccessControlRequestHeaders, "content-type")
        }

    private fun serverTest(block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        application { module(FakeWorkoutParser(), InMemoryWorkoutRepository()) }
        block()
    }

    private suspend fun ApplicationTestBuilder.postGpx(
        bytes: ByteArray,
        type: String = GPX_CONTENT_TYPE,
    ): HttpResponse = client.post("/workouts/import/gpx") {
        contentType(ContentType.parse(type))
        setBody(bytes)
    }

    private suspend fun ApplicationTestBuilder.postJson(path: String, json: String): HttpResponse =
        client.post(path) {
            contentType(ContentType.Application.Json)
            setBody(json)
        }
}
