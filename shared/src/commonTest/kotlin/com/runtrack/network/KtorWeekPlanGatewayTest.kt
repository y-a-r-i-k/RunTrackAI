package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.week.PlannedWorkout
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
import kotlinx.datetime.LocalDate

class KtorWeekPlanGatewayTest {
    private val json = """{"id":"p-1","date":"2026-12-31","templateId":"easy","title":"Бег","isDone":true}"""
    private val workout = PlannedWorkout("p-1", LocalDate(2026, 12, 31), "easy", "Бег", isDone = true)
    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun loadsSavesAndDeletes() = runTest {
        assertEquals(GatewayResult.Success(listOf(workout)), gateway(HttpStatusCode.OK, "[$json]").loadWeek(workout.date))
        assertEquals(GatewayResult.Success(workout), gateway(HttpStatusCode.OK, json).save(workout))
        assertEquals(GatewayResult.Success(Unit), gateway(HttpStatusCode.NoContent, "").delete("p-1"))

        assertEquals(
            listOf("GET /plan?week=2026-12-31", "PUT /plan/p-1", "DELETE /plan/p-1"),
            requests.map { "${it.method.value} ${it.url.encodedPathAndQuery}" },
        )
    }

    @Test
    fun serverErrorBecomesFailure() = runTest {
        val gateway = gateway(HttpStatusCode.Conflict, """{"error":{"type":"too_many_planned"}}""")
        val failure = GatewayResult.Failure(AppError.TooManyPlanned)

        assertEquals(failure, gateway.loadWeek(workout.date))
        assertEquals(failure, gateway.save(workout))
        assertEquals(failure, gateway.delete("p-1"))
    }

    private fun gateway(status: HttpStatusCode, body: String) = KtorWeekPlanGateway(
        baseUrl = "http://test",
        httpClient = HttpClient(
            MockEngine { request ->
                requests += request
                respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            },
        ),
    )
}
