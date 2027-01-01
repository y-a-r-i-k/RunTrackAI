package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.error.AppError
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class KtorGoalGatewayTest {
    private val json = """{"period":"WEEK","distanceMeters":30000}"""
    private val goal = Goal(GoalPeriod.WEEK, 30_000)
    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun loadsSavesAndDeletes() = runTest {
        assertEquals(GatewayResult.Success(listOf(goal)), gateway(HttpStatusCode.OK, "[$json]").loadGoals())
        assertEquals(GatewayResult.Success(goal), gateway(HttpStatusCode.OK, json).save(goal))
        assertEquals(GatewayResult.Success(Unit), gateway(HttpStatusCode.NoContent, "").delete(GoalPeriod.WEEK))

        assertEquals(
            listOf("GET /goals", "PUT /goals", "DELETE /goals/WEEK"),
            requests.map { "${it.method.value} ${it.url.encodedPath}" },
        )
    }

    @Test
    fun serverErrorBecomesFailure() = runTest {
        val gateway = gateway(HttpStatusCode.BadRequest, """{"error":{"type":"invalid_request"}}""")
        val failure = GatewayResult.Failure(AppError.InvalidRequest)

        assertEquals(failure, gateway.loadGoals())
        assertEquals(failure, gateway.save(goal))
        assertEquals(failure, gateway.delete(GoalPeriod.WEEK))
    }

    private fun gateway(status: HttpStatusCode, body: String) = KtorGoalGateway(
        baseUrl = "http://test",
        httpClient = HttpClient(
            MockEngine { request ->
                requests += request
                respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            },
        ),
    )
}
