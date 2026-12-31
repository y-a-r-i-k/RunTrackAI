package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.week.PlannedWorkout
import com.runtrack.week.WeekPlanGateway
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.datetime.LocalDate

/** Адаптер порта WeekPlanGateway: ходит в REST API нашего сервера. */
class KtorWeekPlanGateway(private val baseUrl: String, httpClient: HttpClient) : WeekPlanGateway {

    private val client = httpClient.config { install(ContentNegotiation) { json() } }

    override suspend fun loadWeek(date: LocalDate): GatewayResult<List<PlannedWorkout>> = request {
        val response = client.get("$baseUrl/plan") { parameter("week", date.toString()) }
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }

    override suspend fun save(workout: PlannedWorkout): GatewayResult<PlannedWorkout> = request {
        val response = client.putJson("$baseUrl/plan/${workout.id}", workout)
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }

    override suspend fun delete(id: String): GatewayResult<Unit> = request {
        val response = client.delete("$baseUrl/plan/$id")
        if (response.status.isSuccess()) GatewayResult.Success(Unit) else response.toFailure()
    }
}
