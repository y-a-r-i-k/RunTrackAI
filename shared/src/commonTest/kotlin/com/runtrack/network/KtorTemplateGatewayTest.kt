package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json

class KtorTemplateGatewayTest {
    private val easy = """{"id":"easy","title":"Лёгкий бег","description":"","category":"EASY_RUN","level":"ANY",
        "steps":[{"title":"Бег","amount":1200,"unit":"SECONDS"}]}"""
    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun loadsBuiltInAndOwnTemplates() = runTest {
        val gateway = gateway(HttpStatusCode.OK, """{"builtIn":[],"own":[$easy]}""")

        val result = assertIs<GatewayResult.Success<TemplateLibrary>>(gateway.loadTemplates(Language.ENGLISH))
        assertEquals(1200, result.value.own.single().steps.single().amount)
    }

    @Test
    fun savesTemplateByItsId() = runTest {
        val template = Json.decodeFromString<WorkoutTemplate>(easy)

        assertEquals(GatewayResult.Success(template), gateway(HttpStatusCode.OK, easy).save(template))
        assertEquals(HttpMethod.Put, requests.single().method)
        assertEquals("/templates/easy", requests.single().url.encodedPath)
    }

    @Test
    fun saveShowsServerReason() = runTest {
        val gateway = gateway(HttpStatusCode.Conflict, """{"error":{"type":"too_many_templates"}}""")

        assertEquals(GatewayResult.Failure(AppError.TooManyTemplates), gateway.save(Json.decodeFromString(easy)))
    }

    @Test
    fun alreadyDeletedTemplateCountsAsDeleted() = runTest {
        assertEquals(GatewayResult.Success(Unit), gateway(HttpStatusCode.NoContent, "").delete("easy"))
        assertEquals(GatewayResult.Success(Unit), gateway(HttpStatusCode.NotFound, "{}").delete("easy"))
        assertIs<GatewayResult.Failure>(gateway(HttpStatusCode.InternalServerError, "{}").delete("easy"))
    }

    @Test
    fun serverErrorBecomesFailure() = runTest {
        assertIs<GatewayResult.Failure>(gateway(HttpStatusCode.InternalServerError, "{}").loadTemplates(Language.ENGLISH))
    }

    private fun gateway(status: HttpStatusCode, body: String) = KtorTemplateGateway(
        baseUrl = "http://test",
        httpClient = HttpClient(
            MockEngine { request ->
                requests += request
                respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            },
        ),
    )
}
