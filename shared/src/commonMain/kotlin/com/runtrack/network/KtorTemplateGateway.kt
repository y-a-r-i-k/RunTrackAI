package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.i18n.Language
import com.runtrack.templates.TemplateGateway
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

/** Адаптер порта TemplateGateway: ходит в REST API нашего сервера. */
class KtorTemplateGateway(private val baseUrl: String, httpClient: HttpClient) : TemplateGateway {

    private val client = httpClient.config { install(ContentNegotiation) { json() } }

    override suspend fun loadTemplates(language: Language): GatewayResult<TemplateLibrary> = request {
        val response = client.get("$baseUrl/templates") { parameter("language", language.code) }
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }

    override suspend fun save(template: WorkoutTemplate): GatewayResult<WorkoutTemplate> = request {
        val response = client.putJson("$baseUrl/templates/${template.id}", template)
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }

    override suspend fun delete(id: String): GatewayResult<Unit> = request {
        val response = client.delete("$baseUrl/templates/$id")
        // 404 значит, что шаблона уже нет, например его удалили в другой вкладке. Бегун этого и хотел
        if (response.status.isSuccess() || response.status == HttpStatusCode.NotFound) {
            GatewayResult.Success(Unit)
        } else {
            response.toFailure()
        }
    }
}
