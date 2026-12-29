package com.runtrack.network

import com.runtrack.auth.Credentials
import com.runtrack.diary.GatewayResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class KtorAuthGatewayTest {
    private val credentials = Credentials("anna@example.com", "correct horse")

    @Test
    fun notSignedInIsNotAnError() = runTest {
        val gateway = KtorAuthGateway("http://test", server(HttpStatusCode.Unauthorized, ""))

        assertEquals(GatewayResult.Success(null), gateway.currentAccount())
    }

    @Test
    fun showsReasonFromServer() = runTest {
        val taken = KtorAuthGateway("http://test", server(HttpStatusCode.Conflict, """{"error":"Почта занята"}"""))
        assertEquals(GatewayResult.Failure("Почта занята"), taken.register(credentials))

        val broken = KtorAuthGateway("http://test", server(HttpStatusCode.BadGateway, "<html>"))
        assertEquals(GatewayResult.Failure("Сервер ответил ошибкой 502"), broken.signIn(credentials))

        val limited = KtorAuthGateway("http://test", server(HttpStatusCode.TooManyRequests, ""))
        assertEquals(GatewayResult.Failure("Слишком много попыток. Подождите минуту"), limited.signIn(credentials))
    }

    @Test
    fun expiredSessionIsReported() = runTest {
        var expired = false
        val client = server(HttpStatusCode.Unauthorized, "").onUnauthorized { expired = true }

        KtorWorkoutGateway("http://test", client).loadAll()

        assertEquals(true, expired)
    }

    private fun server(status: HttpStatusCode, body: String) = HttpClient(
        MockEngine { respond(body, status, headersOf(HttpHeaders.ContentType, "application/json")) },
    )
}
