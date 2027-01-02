package com.runtrack.server

import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.server.auth.AuthService
import com.runtrack.server.auth.PasswordHasher
import com.runtrack.server.repository.Storage
import com.runtrack.server.repository.inMemoryStorage
import io.ktor.client.HttpClient
import io.ktor.client.plugins.cookies.AcceptAllCookiesStorage
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.assertEquals

/** Настоящие 600 000 повторов замедлили бы тесты, а логика от их числа не зависит. */
fun fastAuthService(storage: Storage) = AuthService(storage.accounts, PasswordHasher(iterations = 1))

fun serverTest(
    storage: Storage = inMemoryStorage(),
    moderators: Set<String> = emptySet(),
    block: suspend ApplicationTestBuilder.() -> Unit,
) = testApplication {
    application { module(FakeWorkoutParser(), storage, authService = fastAuthService(storage), moderators = moderators) }
    block()
}

/** Клиент, который хранит cookie, как браузер. У каждого пользователя в тесте свой. */
fun ApplicationTestBuilder.browser(): HttpClient {
    // Общее хранилище, как на Android: иначе копия клиента внутри Ktor...Gateway осталась бы без входа
    val cookies = AcceptAllCookiesStorage()
    return createClient { install(HttpCookies) { storage = cookies } }
}

suspend fun ApplicationTestBuilder.signedInBrowser(email: String = "runner@example.com"): HttpClient =
    browser().also {
        val response = it.postJson("/auth/register", """{"email":"$email","password":"correct horse"}""")
        assertEquals(HttpStatusCode.Created, response.status)
    }

suspend fun HttpClient.postJson(path: String, json: String): HttpResponse = post(path) {
    contentType(ContentType.Application.Json)
    setBody(json)
}

suspend fun HttpClient.putJson(path: String, json: String): HttpResponse = put(path) {
    contentType(ContentType.Application.Json)
    setBody(json)
}
