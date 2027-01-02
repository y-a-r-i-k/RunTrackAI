package com.runtrack.network

import com.runtrack.analysis.AnalysisGateway
import com.runtrack.analysis.AnalysisRequest
import com.runtrack.diary.GatewayResult
import com.runtrack.domain.analysis.TrainingAnalysis
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

/** Адаптер порта AnalysisGateway: ходит в REST API нашего сервера, а не прямо в Ollama. */
class KtorAnalysisGateway(private val baseUrl: String, httpClient: HttpClient) : AnalysisGateway {

    private val client = httpClient.config {
        install(ContentNegotiation) { json() }
        // Чуть больше, чем сервер сам ждёт модель: тогда придёт его понятная ошибка, а не обрыв
        install(HttpTimeout) { requestTimeoutMillis = 130_000 }
    }

    override suspend fun checkAvailable(): GatewayResult<Unit> = request {
        val response = client.get("$baseUrl/analysis/status")
        if (response.status.isSuccess()) GatewayResult.Success(Unit) else response.toFailure()
    }

    override suspend fun explain(request: AnalysisRequest): GatewayResult<TrainingAnalysis> = request {
        val response = client.postJson("$baseUrl/analysis", request)
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }
}
