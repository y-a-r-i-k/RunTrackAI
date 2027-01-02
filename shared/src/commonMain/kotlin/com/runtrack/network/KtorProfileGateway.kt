package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.profile.BodyProfile
import com.runtrack.profile.ProfileGateway
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

/** Адаптер порта ProfileGateway: ходит в REST API нашего сервера. */
class KtorProfileGateway(baseUrl: String, httpClient: HttpClient) : ProfileGateway {

    private val url = "$baseUrl/profile"
    private val client = httpClient.config { install(ContentNegotiation) { json() } }

    override suspend fun load(): GatewayResult<BodyProfile> = request { client.get(url).toResult() }

    override suspend fun save(profile: BodyProfile): GatewayResult<BodyProfile> = request { client.putJson(url, profile).toResult() }

    private suspend fun HttpResponse.toResult(): GatewayResult<BodyProfile> =
        if (status.isSuccess()) GatewayResult.Success(body()) else toFailure()
}
