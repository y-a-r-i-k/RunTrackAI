package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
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

class KtorWorkoutGatewayTest {

    @Test
    fun loadsWorkouts() = runTest {
        val body = """[{"id":"1","date":"2026-12-20","type":"EASY","distanceMeters":5000,"durationSec":1500}]"""

        val result = assertIs<GatewayResult.Success<*>>(gateway(HttpStatusCode.OK, body).loadAll())
        assertEquals(1, (result.value as List<*>).size)
    }

    @Test
    fun notUnderstoodPhraseKeepsServerReason() = runTest {
        val gateway = gateway(HttpStatusCode.UnprocessableEntity, """{"type":"failure","reason":{"type":"unknown_number","number":"150"}}""")

        assertEquals(ParseResult.Failure(AppError.UnknownNumber("150")), gateway.parse("привет", Language.RUSSIAN))
    }

    @Test
    fun serverErrorAndLostConnectionBecomeFailure() = runTest {
        assertIs<GatewayResult.Failure>(gateway(HttpStatusCode.InternalServerError, "{}").loadAll())

        val offline = KtorWorkoutGateway("http://test", HttpClient(MockEngine { error("нет сети") }))
        assertIs<GatewayResult.Failure>(offline.loadAll())
        assertIs<ParseResult.Failure>(offline.parse("6x200 по 29", Language.RUSSIAN))
        assertIs<GpxImportResult.Failure>(offline.importTrack(TrackFormat.GPX, ByteArray(1)))
    }

    @Test
    fun alreadyDeletedWorkoutIsNotAnError() = runTest {
        assertIs<GatewayResult.Success<Unit>>(gateway(HttpStatusCode.NoContent, "").delete("1"))
        assertIs<GatewayResult.Success<Unit>>(gateway(HttpStatusCode.NotFound, "{}").delete("1"))
        assertIs<GatewayResult.Failure>(gateway(HttpStatusCode.InternalServerError, "{}").delete("1"))
    }

    @Test
    fun rejectedGpxKeepsServerReason() = runTest {
        val gateway = gateway(HttpStatusCode.UnprocessableEntity, """{"type":"failure","reason":{"type":"not_gpx"}}""")

        assertEquals(GpxImportResult.Failure(AppError.NotGpx), gateway.importTrack(TrackFormat.GPX, ByteArray(1)))
    }

    private fun gateway(status: HttpStatusCode, body: String) = KtorWorkoutGateway(
        baseUrl = "http://test",
        httpClient = HttpClient(
            MockEngine { respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())) },
        ),
    )
}
