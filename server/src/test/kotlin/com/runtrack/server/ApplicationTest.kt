package com.runtrack.server

import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.gpx.MAX_GPX_BYTES
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.server.gpx.fitFile
import com.runtrack.server.gpx.gpx
import com.runtrack.server.repository.inMemoryStorage
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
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
import io.ktor.server.application.install
import io.ktor.server.plugins.bodylimit.RequestBodyLimit
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.post
import io.ktor.server.routing.route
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
        val browser = signedInBrowser()
        val body = """{"id":"1","date":"2026-12-20","type":"EASY","distanceMeters":5000,"durationSec":1500}"""

        assertEquals(HttpStatusCode.Created, browser.postJson("/workouts", body).status)
        assertContains(browser.get("/workouts").bodyAsText(), """"id":"1"""")
    }

    @Test
    fun onlyOwnerDeletesWorkout() = serverTest {
        val anna = signedInBrowser("anna@example.com")
        val boris = signedInBrowser("boris@example.com")
        val body = """{"id":"1","date":"2026-12-20","type":"EASY","distanceMeters":5000,"durationSec":1500}"""
        anna.postJson("/workouts", body)

        assertEquals(HttpStatusCode.Unauthorized, client.delete("/workouts/1").status)
        // Чужая, несуществующая и испорченный id: ответ одинаковый
        listOf("1", "2", "%00", "1'%20OR%20'1'='1").forEach {
            assertEquals(HttpStatusCode.NotFound, boris.delete("/workouts/$it").status, it)
        }
        assertContains(anna.get("/workouts").bodyAsText(), """"id":"1"""")

        assertEquals(HttpStatusCode.NoContent, anna.delete("/workouts/1").status)
        assertEquals("[]", anna.get("/workouts").bodyAsText())
        assertEquals(HttpStatusCode.NotFound, anna.delete("/workouts/1").status)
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
            workout(more = ""","plan":{"title":"План","series":[]}"""),
            workout(more = ""","plan":{"title":"\u0000","series":[{"reps":8,"distanceMeters":200}]}"""),
            workout(more = ""","plan":{"title":"План","series":[{"reps":0,"distanceMeters":200}]}"""),
            workout(more = ""","segments":[{"reps":2,"distanceMeters":200,"timeSecMin":29,"timeSecMax":30,"repTimesSec":[29]}]"""),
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

    // На это рассчитывает загрузка файлов: ей нужен свой лимит, больше общего
    @Test
    fun routeMayRaiseBodyLimit() = serverTest {
        routing {
            route("/big") {
                install(RequestBodyLimit) { bodyLimit { MAX_BODY_BYTES * 2 } }
                post { call.respond(HttpStatusCode.OK, call.receive<ByteArray>().size.toString()) }
            }
        }
        suspend fun send(size: Long) = client.post("/big") { setBody(ByteArray(size.toInt())) }.status

        assertEquals(HttpStatusCode.OK, send(MAX_BODY_BYTES * 2))
        assertEquals(HttpStatusCode.PayloadTooLarge, send(MAX_BODY_BYTES * 2 + 1))
    }

    @Test
    fun responsesForbidGuessingTypeAndCaching() = serverTest {
        val headers = client.get("/health").headers

        assertEquals("nosniff", headers["X-Content-Type-Options"])
        assertEquals("no-store", headers[HttpHeaders.CacheControl])
    }

    @Test
    fun gpxImportReturnsTotalsButSavesNothing() = serverTest {
        val browser = signedInBrowser()
        val response = browser.postGpx(gpx().encodeToByteArray())

        assertEquals(HttpStatusCode.OK, response.status)
        assertContains(response.bodyAsText(), """"distanceMeters":1001,"durationSec":300""")
        assertEquals("[]", browser.get("/workouts").bodyAsText())
    }

    @Test
    fun gpxImportRejectsWrongTypeContentAndSize() = serverTest {
        val browser = signedInBrowser()
        val file = gpx().encodeToByteArray()
        listOf("image/png", "application/x-msdownload", "application/zip", "text/xml", "application/octet-stream")
            .forEach { assertEquals(HttpStatusCode.UnsupportedMediaType, browser.postGpx(file, type = it).status, it) }
        // Адреса для других форматов тоже закрыты, даже если внутри настоящий GPX
        listOf("png", "exe", "tcx", "zip").forEach {
            assertEquals(HttpStatusCode.UnsupportedMediaType, browser.postGpx(file, format = it).status, it)
        }
        assertEquals(HttpStatusCode.UnsupportedMediaType, browser.post("/workouts/import/gpx").status)

        // Переименованный .exe с правильным Content-Type
        val exe = "MZ".encodeToByteArray() + ByteArray(512)
        assertEquals(HttpStatusCode.UnprocessableEntity, browser.postGpx(exe).status)

        assertEquals(HttpStatusCode.PayloadTooLarge, browser.postGpx(ByteArray(MAX_GPX_BYTES + 1)).status)
    }

    @Test
    fun fitImportChecksTypeAndContent() = serverTest {
        val browser = signedInBrowser()
        val type = TrackFormat.FIT.contentType
        val run = fitFile("run.fit")

        val response = browser.postGpx(run, type, format = "fit")
        assertEquals(HttpStatusCode.OK, response.status)
        assertContains(response.bodyAsText(), """"distanceMeters":1002,"durationSec":300""")

        assertEquals(HttpStatusCode.UnsupportedMediaType, browser.postGpx(run, format = "fit").status)
        // Каждый формат проверяется своим разбором: выдать один за другой нельзя
        assertEquals(HttpStatusCode.UnprocessableEntity, browser.postGpx(run).status)
        assertEquals(HttpStatusCode.UnprocessableEntity, browser.postGpx(gpx().encodeToByteArray(), type, "fit").status)
        assertEquals(HttpStatusCode.PayloadTooLarge, browser.postGpx(ByteArray(MAX_GPX_BYTES + 1), type, "fit").status)
    }

    @Test
    fun disabledFormatIsRejected() = testApplication {
        val storage = inMemoryStorage()
        application {
            module(FakeWorkoutParser(), storage, authService = fastAuthService(storage), importFormats = setOf(TrackFormat.GPX))
        }
        val response = signedInBrowser().postGpx(fitFile("run.fit"), TrackFormat.FIT.contentType, "fit")

        assertEquals(HttpStatusCode.UnsupportedMediaType, response.status)
        assertContains(response.bodyAsText(), """"supportedExtensions":["gpx"]""")
    }

    @Test
    fun gpxImportRequiresSignIn() = serverTest {
        assertEquals(HttpStatusCode.Unauthorized, client.postGpx(gpx().encodeToByteArray()).status)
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

    private suspend fun HttpClient.postGpx(
        bytes: ByteArray,
        type: String = TrackFormat.GPX.contentType,
        format: String = "gpx",
    ): HttpResponse = post("/workouts/import/$format") {
        contentType(ContentType.parse(type))
        setBody(bytes)
    }
}
