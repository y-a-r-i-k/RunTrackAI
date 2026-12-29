package com.runtrack.server.auth

import com.runtrack.server.browser
import com.runtrack.server.postJson
import com.runtrack.server.serverTest
import com.runtrack.server.signedInBrowser
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.setCookie
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class AuthRoutesTest {
    private val anna = """{"email":"anna@example.com","password":"correct horse"}"""
    private val workout =
        """{"id":"1","date":"2026-12-20","type":"EASY","distanceMeters":5000,"durationSec":1500}"""

    @Test
    fun registerThenSignOutThenSignIn() = serverTest {
        val browser = browser()

        assertEquals(HttpStatusCode.Created, browser.postJson("/auth/register", anna).status)
        assertEquals("""{"email":"anna@example.com"}""", browser.get("/auth/me").bodyAsText())

        assertEquals(HttpStatusCode.NoContent, browser.post("/auth/logout").status)
        assertEquals(HttpStatusCode.Unauthorized, browser.get("/auth/me").status)

        assertEquals(HttpStatusCode.OK, browser.postJson("/auth/login", anna).status)
        assertEquals(HttpStatusCode.OK, browser.get("/auth/me").status)
    }

    @Test
    fun signedOutTokenStopsWorking() = serverTest {
        val cookie = client.postJson("/auth/register", anna).setCookie().single()
        val header = "${cookie.name}=${cookie.value}"

        assertEquals(HttpStatusCode.OK, client.get("/auth/me") { header(HttpHeaders.Cookie, header) }.status)
        client.post("/auth/logout") { header(HttpHeaders.Cookie, header) }
        // Повторяем старую cookie, как сделал бы тот, кто её украл
        assertEquals(HttpStatusCode.Unauthorized, client.get("/auth/me") { header(HttpHeaders.Cookie, header) }.status)
    }

    @Test
    fun tokenIsHiddenFromPageScripts() = serverTest {
        val response = client.postJson("/auth/register", anna)
        val cookie = response.setCookie().single()

        assertEquals(true, cookie.httpOnly)
        assertEquals("Strict", cookie.extensions["SameSite"])
        assertFalse(cookie.value in response.bodyAsText())
    }

    @Test
    fun workoutsNeedSignIn() = serverTest {
        assertEquals(HttpStatusCode.Unauthorized, client.get("/workouts").status)
        assertEquals(HttpStatusCode.Unauthorized, client.postJson("/workouts", workout).status)
        assertEquals(HttpStatusCode.Unauthorized, client.postJson("/workouts/parse", """{"text":"a"}""").status)

        val garbage = client.get("/workouts") { header(HttpHeaders.Cookie, "runtrack_session=' OR 1=1 --") }
        assertEquals(HttpStatusCode.Unauthorized, garbage.status)
    }

    @Test
    fun everyoneSeesOnlyOwnWorkouts() = serverTest {
        val anna = signedInBrowser("anna@example.com")
        val boris = signedInBrowser("boris@example.com")

        anna.postJson("/workouts", workout)

        assertContains(anna.get("/workouts").bodyAsText(), """"id":"1"""")
        assertEquals("[]", boris.get("/workouts").bodyAsText())
        // Борис знает id чужой тренировки, но перезаписать её не может
        assertEquals(HttpStatusCode.Conflict, boris.postJson("/workouts", workout).status)
    }

    @Test
    fun wrongPasswordAndUnknownEmailLookTheSame() = serverTest {
        client.postJson("/auth/register", anna)

        val wrongPassword = client.postJson("/auth/login", anna.replace("correct", "another"))
        val unknownEmail = client.postJson("/auth/login", anna.replace("anna", "nobody"))

        assertEquals(HttpStatusCode.Unauthorized, wrongPassword.status)
        assertEquals(HttpStatusCode.Unauthorized, unknownEmail.status)
        assertEquals(wrongPassword.bodyAsText(), unknownEmail.bodyAsText())
    }

    @Test
    fun badRegistrationIsRejected() = serverTest {
        val badBodies = listOf(
            """{"email":"' OR 1=1 --","password":"correct horse"}""",
            """{"email":"<script>alert(1)</script>@example.com","password":"correct horse"}""",
            """{"email":"anna","password":"correct horse"}""",
            """{"email":"anna@example.com","password":"short"}""",
            """{"email":"anna@example.com","password":"${"a".repeat(129)}"}""",
        )
        badBodies.forEach {
            assertEquals(HttpStatusCode.UnprocessableEntity, client.postJson("/auth/register", it).status, it)
        }

        client.postJson("/auth/register", anna)
        assertEquals(HttpStatusCode.Conflict, client.postJson("/auth/register", anna).status)
    }

    @Test
    fun passwordGuessingIsStopped() = serverTest {
        val statuses = List(11) { client.postJson("/auth/login", anna).status }

        assertEquals(List(10) { HttpStatusCode.Unauthorized } + HttpStatusCode.TooManyRequests, statuses)
    }
}
