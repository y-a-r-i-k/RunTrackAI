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

    @Test
    fun templatesRejectBrokenBodyAndWrongFields() = serverTest {
        val browser = signedInBrowser()
        fun template(title: String = "\"Бег\"", level: String = "\"ANY\"", steps: String = "[${step()}]") =
            """{"id":"1","title":$title,"description":"","category":"TEMPO","level":$level,"steps":$steps}"""
        suspend fun put(body: String) = browser.putJson("/templates/1", body).status

        val bodies = brokenBodies + listOf(
            template(title = "null"), template(title = "\" \""), template(title = "\"\\u0000\""),
            template(title = "\"${"a".repeat(101)}\""), template(level = "\"HACK\""), template(level = "0"),
            template(steps = "null"), template(steps = "{}"), template(steps = "[]"), template(steps = "[null]"),
            template(steps = List(51) { step() }.toString()),
            template(steps = "[${step(amount = "0")}]"), template(steps = "[${step(amount = "1.5")}]"),
            template(steps = "[${step(amount = "99999999999")}]"), template(steps = "[${step(unit = "MILES")}]"),
            template().replace("\"id\":\"1\"", "\"id\":\"1\",\"ownerId\":\"2\""),
        )
        bodies.forEach { assertBadRequest("/templates/1", it, put(it)) }

        // Сам образец верный, значит отказы выше вызваны именно испорченным полем. Код в тексте остаётся текстом
        assertEquals(HttpStatusCode.OK, put(template()))
        assertEquals(HttpStatusCode.OK, put(template(title = "\"<script>alert(1)</script>'; DROP TABLE users; --\"")))
    }

    private fun step(amount: String = "60", unit: String = "SECONDS") = """{"title":"Бег","amount":$amount,"unit":"$unit"}"""

    private fun assertBadRequest(path: String, body: String, status: HttpStatusCode) =
        assertEquals(HttpStatusCode.BadRequest, status, "$path: $body")
}
