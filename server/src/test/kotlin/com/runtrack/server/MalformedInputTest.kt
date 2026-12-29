package com.runtrack.server

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals

/** Запрос можно отправить в обход экрана, поэтому сервер обязан сам отклонять неверное тело, а не падать с ошибкой 500. */
class MalformedInputTest {

    /** Подходят любому маршруту: тело сломано ещё до проверки отдельных полей. */
    private val brokenBodies = listOf("", "{", "[]", "null", "42", "\"text\"", "{}", "<xml/>")

    // На вход и регистрацию разрешено 10 запросов в минуту, поэтому у них отдельные тесты
    @Test
    fun registerRejectsBrokenBody() = serverTest {
        brokenBodies.forEach { assertBadRequest("/auth/register", it, client.postJson("/auth/register", it).status) }
    }

    @Test
    fun loginRejectsBrokenBody() = serverTest {
        brokenBodies.forEach { assertBadRequest("/auth/login", it, client.postJson("/auth/login", it).status) }
    }

    @Test
    fun credentialsRejectWrongFields() = serverTest {
        listOf(
            """{"email":"anna@example.com"}""",
            """{"email":null,"password":"correct horse"}""",
            """{"email":["anna@example.com"],"password":"correct horse"}""",
            """{"email":"anna@example.com","password":{"${'$'}ne":""}}""",
            """{"email":"anna@example.com","password":"correct horse","isAdmin":true}""",
        ).forEach { assertBadRequest("/auth/register", it, client.postJson("/auth/register", it).status) }
    }

    @Test
    fun workoutsRejectBrokenBodyAndWrongFields() = serverTest {
        val browser = signedInBrowser()
        fun workout(type: String = "\"EASY\"", feeling: String = "null", segments: String = "[]") =
            """{"id":"1","date":"2026-12-20","type":$type,"distanceMeters":5000,"durationSec":1500,"feeling":$feeling,"segments":$segments}"""
        fun segment(reps: String) = """[{"reps":$reps,"distanceMeters":200,"timeSecMin":29,"timeSecMax":29}]"""

        val bodies = brokenBodies + listOf(
            workout(type = "\"HACK\""), workout(type = "null"), workout(type = "0"),
            workout(feeling = "6"), workout(feeling = "1.5"), workout(feeling = "\"<b>\""),
            workout(segments = "null"), workout(segments = "{}"),
            workout(segments = segment("0")), workout(segments = segment("201")), workout(segments = segment("99999999999")),
            workout().replace("2026-12-20", "2026-02-30"), workout().replace("2026-12-20", "вчера"),
        )
        bodies.forEach { assertBadRequest("/workouts", it, browser.postJson("/workouts", it).status) }
        assertEquals("[]", browser.get("/workouts").bodyAsText())

        // Сам образец верный, значит отказы выше вызваны именно испорченным полем
        assertEquals(HttpStatusCode.Created, browser.postJson("/workouts", workout(segments = segment("6"))).status)
    }

    @Test
    fun phraseRejectsBrokenBodyAndTreatsCodeAsText() = serverTest {
        val browser = signedInBrowser()
        (brokenBodies + listOf("""{"text":null}""", """{"text":{}}"""))
            .forEach { assertBadRequest("/workouts/parse", it, browser.postJson("/workouts/parse", it).status) }

        listOf("", "<script>alert(1)</script>", "'; DROP TABLE workouts; --", "\\u0000").forEach {
            val status = browser.postJson("/workouts/parse", """{"text":"$it"}""").status
            assertEquals(HttpStatusCode.UnprocessableEntity, status, it)
        }
    }

    private fun assertBadRequest(path: String, body: String, status: HttpStatusCode) =
        assertEquals(HttpStatusCode.BadRequest, status, "$path: $body")
}
