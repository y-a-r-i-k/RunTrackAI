package com.runtrack.network

import com.runtrack.auth.Account
import com.runtrack.auth.AuthGateway
import com.runtrack.auth.Credentials
import com.runtrack.diary.GatewayResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

/** Адаптер порта AuthGateway к REST API нашего сервера. */
class KtorAuthGateway(private val baseUrl: String, httpClient: HttpClient) : AuthGateway {

    private val client = httpClient.config { install(ContentNegotiation) { json() } }

    override suspend fun currentAccount(): GatewayResult<Account?> = request {
        val response = client.get("$baseUrl/auth/me")
        if (response.status == HttpStatusCode.Unauthorized) GatewayResult.Success(null) else response.toAccount()
    }

    override suspend fun register(credentials: Credentials): GatewayResult<Account> =
        request { client.postJson("$baseUrl/auth/register", credentials).toAccount() }

    override suspend fun signIn(credentials: Credentials): GatewayResult<Account> =
        request { client.postJson("$baseUrl/auth/login", credentials).toAccount() }

    override suspend fun signOut(): GatewayResult<Unit> = request {
        val response = client.post("$baseUrl/auth/logout")
        if (response.status.isSuccess()) GatewayResult.Success(Unit) else response.toFailure()
    }

    private suspend fun HttpResponse.toAccount(): GatewayResult<Account> =
        if (status.isSuccess()) GatewayResult.Success(body()) else toFailure()
}
