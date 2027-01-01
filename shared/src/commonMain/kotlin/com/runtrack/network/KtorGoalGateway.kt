package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.goals.GoalGateway
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

/** Адаптер порта GoalGateway: ходит в REST API нашего сервера. */
class KtorGoalGateway(private val baseUrl: String, httpClient: HttpClient) : GoalGateway {

    private val client = httpClient.config { install(ContentNegotiation) { json() } }

    override suspend fun loadGoals(): GatewayResult<List<Goal>> = request {
        val response = client.get("$baseUrl/goals")
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }

    override suspend fun save(goal: Goal): GatewayResult<Goal> = request {
        val response = client.putJson("$baseUrl/goals", goal)
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }

    override suspend fun delete(period: GoalPeriod): GatewayResult<Unit> = request {
        val response = client.delete("$baseUrl/goals/$period")
        if (response.status.isSuccess()) GatewayResult.Success(Unit) else response.toFailure()
    }
}
