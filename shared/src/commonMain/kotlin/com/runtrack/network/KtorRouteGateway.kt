package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.model.Route
import com.runtrack.domain.route.Place
import com.runtrack.domain.route.RouteRequest
import com.runtrack.i18n.Language
import com.runtrack.routes.RouteGateway
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

/** Адаптер порта RouteGateway: ходит в REST API нашего сервера, а не прямо в OpenRouteService. */
class KtorRouteGateway(private val baseUrl: String, httpClient: HttpClient) : RouteGateway {

    private val client = httpClient.config { install(ContentNegotiation) { json() } }

    override suspend fun checkAvailable(): GatewayResult<Unit> = request {
        val response = client.get("$baseUrl/routes/status")
        if (response.status.isSuccess()) GatewayResult.Success(Unit) else response.toFailure()
    }

    override suspend fun plan(request: RouteRequest): GatewayResult<Route> = request {
        val response = client.postJson("$baseUrl/routes/plan", request)
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }

    override suspend fun findPlaces(query: String, language: Language): GatewayResult<List<Place>> = request {
        val response = client.postJson("$baseUrl/routes/places", PlaceSearch(query, language))
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }
}
