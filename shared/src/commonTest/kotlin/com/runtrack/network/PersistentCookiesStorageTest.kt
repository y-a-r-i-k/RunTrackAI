package com.runtrack.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.request.get
import io.ktor.http.Cookie
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.test.runTest

class PersistentCookiesStorageTest {
    private val store = MemoryStore()
    private val server = Url("http://test/auth/login")
    private val session = Cookie("session", "secret-token", maxAge = 60, path = "/")
    private var now = 1_000_000L

    /** Новое хранилище с той же памятью устройства: так выглядит перезапуск приложения. */
    private fun restart() = PersistentCookiesStorage(store) { now }

    private suspend fun PersistentCookiesStorage.values(url: String) = get(Url(url)).map { it.value }

    @Test
    fun sessionSurvivesRestart() = runTest {
        restart().addCookie(server, session)

        assertEquals(listOf("secret-token"), restart().values("http://test/workouts"))
    }

    @Test
    fun signOutErasesSessionFromDevice() = runTest {
        val storage = restart()
        storage.addCookie(server, session)
        storage.addCookie(server, session.copy(value = "", maxAge = 0))

        assertEquals(emptyList(), storage.values("http://test/workouts"))
        assertEquals(emptyList(), restart().values("http://test/workouts"))
        assertFalse("secret-token" in store.value.orEmpty())
    }

    @Test
    fun newSignInReplacesPrevious() = runTest {
        restart().addCookie(server, session)
        restart().addCookie(server, session.copy(value = "second"))

        assertEquals(listOf("second"), restart().values("http://test/workouts"))
    }

    @Test
    fun restartDoesNotProlongSession() = runTest {
        restart().addCookie(server, session)

        now += 59_000
        assertEquals(1, restart().values("http://test/workouts").size)
        now += 1_000
        assertEquals(emptyList(), restart().values("http://test/workouts"))
    }

    @Test
    fun sessionIsNotSentToOtherSites() = runTest {
        restart().addCookie(server, session)
        restart().addCookie(server, session.copy(name = "foreign", domain = "evil.example"))

        assertEquals(emptyList(), restart().values("http://evil.example/"))
    }

    @Test
    fun secureSessionIsNotSentWithoutHttps() = runTest {
        restart().addCookie(Url("https://test/auth/login"), session.copy(secure = true))

        assertEquals(1, restart().values("https://test/workouts").size)
        assertEquals(emptyList(), restart().values("http://test/workouts"))
    }

    @Test
    fun damagedRecordMeansSignedOut() = runTest {
        store.value = "{broken"

        assertEquals(emptyList(), restart().values("http://test/workouts"))
    }

    /** Проверяет всю цепочку: настоящий заголовок сервера, новый клиент, следующий запрос. */
    @Test
    fun newClientSendsSavedCookie() = runTest {
        var sent: String? = null
        fun client() = HttpClient(
            MockEngine { request ->
                sent = request.headers[HttpHeaders.Cookie]
                respond("", headers = headersOf(HttpHeaders.SetCookie, "session=abc; Max-Age=60; Path=/; HttpOnly; SameSite=Strict"))
            },
        ) { install(HttpCookies) { storage = restart() } }

        client().get(server)
        assertEquals(null, sent)
        client().get("http://test/workouts")
        assertEquals("session=abc", sent)
    }

    private class MemoryStore : SecretStore {
        var value: String? = null
        override suspend fun load() = value
        override suspend fun save(value: String) {
            this.value = value
        }
    }
}
