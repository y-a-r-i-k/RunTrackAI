package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.templates.TemplateGateway
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

/** Адаптер порта TemplateGateway: ходит в REST API нашего сервера. */
class KtorTemplateGateway(private val baseUrl: String, httpClient: HttpClient) : TemplateGateway {

    private val client = httpClient.config { install(ContentNegotiation) { json() } }

    override suspend fun loadTemplates(): GatewayResult<List<WorkoutTemplate>> = request {
        val response = client.get("$baseUrl/templates")
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }
}
