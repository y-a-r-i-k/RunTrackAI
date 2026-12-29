package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.WorkoutTemplate
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest

class KtorTemplateGatewayTest {

    @Test
    fun loadsTemplates() = runTest {
        val body = """[{"id":"easy","title":"Лёгкий бег","description":"","category":"EASY_RUN","level":"ANY",
            "steps":[{"title":"Бег","amount":1200,"unit":"SECONDS"}]}]"""

        val result = assertIs<GatewayResult.Success<List<WorkoutTemplate>>>(gateway(HttpStatusCode.OK, body).loadTemplates())
        assertEquals(1200, result.value.single().steps.single().amount)
    }

    @Test
    fun serverErrorBecomesFailure() = runTest {
        assertIs<GatewayResult.Failure>(gateway(HttpStatusCode.InternalServerError, "{}").loadTemplates())
    }

    private fun gateway(status: HttpStatusCode, body: String) = KtorTemplateGateway(
        baseUrl = "http://test",
        httpClient = HttpClient(
            MockEngine { respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())) },
        ),
    )
}
