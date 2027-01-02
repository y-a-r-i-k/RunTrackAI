package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.leaderboard.Leaderboard
import com.runtrack.domain.leaderboard.LeaderboardFilter
import com.runtrack.domain.leaderboard.LeaderboardModeration
import com.runtrack.domain.leaderboard.LeaderboardProfile
import com.runtrack.domain.leaderboard.NewParticipation
import com.runtrack.domain.place.City
import com.runtrack.leaderboard.LeaderboardGateway
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.statement.HttpResponse
import io.ktor.http.encodeURLPathPart
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.datetime.LocalDate

/** Адаптер порта LeaderboardGateway: ходит в REST API нашего сервера. */
class KtorLeaderboardGateway(baseUrl: String, httpClient: HttpClient) : LeaderboardGateway {

    private val url = "$baseUrl/leaderboard"
    private val client = httpClient.config { install(ContentNegotiation) { json() } }

    override suspend fun loadProfile(): GatewayResult<LeaderboardProfile> = send { client.get("$url/profile") }

    override suspend fun saveParticipation(participation: NewParticipation): GatewayResult<LeaderboardProfile> =
        send { client.putJson("$url/profile", participation) }

    override suspend fun load(filter: LeaderboardFilter, today: LocalDate): GatewayResult<Leaderboard> = send {
        client.get(url) {
            // Параметры со значением null Ktor в адрес не пишет
            parameter("metric", filter.metric.name)
            parameter("today", today)
            parameter("city", filter.city?.id)
            parameter("outside", filter.city?.let { filter.isOutside })
            parameter("district", filter.district?.id)
            parameter("gender", filter.gender?.name)
        }
    }

    override suspend fun findCities(query: String): GatewayResult<List<City>> =
        send { client.get("$url/cities") { parameter("query", query) } }

    override suspend fun report(nickname: String): GatewayResult<Unit> = sendWithoutAnswer { client.put(runnerUrl("reports", nickname)) }

    override suspend fun loadModeration(): GatewayResult<LeaderboardModeration> = send { client.get("$url/moderation") }

    override suspend fun dismissReports(nickname: String): GatewayResult<Unit> =
        sendWithoutAnswer { client.delete(runnerUrl("reports", nickname)) }

    override suspend fun setExcluded(nickname: String, isExcluded: Boolean): GatewayResult<Unit> = sendWithoutAnswer {
        val address = runnerUrl("excluded", nickname)
        if (isExcluded) client.put(address) else client.delete(address)
    }

    /** Кириллицу в адресе нужно закодировать. */
    private fun runnerUrl(list: String, nickname: String) = "$url/$list/${nickname.encodeURLPathPart()}"

    private suspend inline fun <reified T> send(crossinline call: suspend () -> HttpResponse): GatewayResult<T> = request {
        val response = call()
        if (response.status.isSuccess()) GatewayResult.Success(response.body<T>()) else response.toFailure()
    }

    private suspend fun sendWithoutAnswer(call: suspend () -> HttpResponse): GatewayResult<Unit> = request {
        val response = call()
        if (response.status.isSuccess()) GatewayResult.Success(Unit) else response.toFailure()
    }
}
