package com.runtrack.network

import com.runtrack.analysis.AnalysisRequest
import com.runtrack.analysis.AnalysisSubject
import com.runtrack.diary.GatewayResult
import com.runtrack.domain.analysis.TrainingAnalysis
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class KtorAnalysisGatewayTest {
    private val request = AnalysisRequest(AnalysisSubject.OneWorkout("1"), Language.RUSSIAN, DistanceUnit.KILOMETERS)

    @Test
    fun sendsOnlyPointerToWorkout() = runTest {
        var sent = ""
        val engine = MockEngine {
            sent = it.body.toByteArray().decodeToString()
            respond("""{"summary":"a","pace":"b","attention":"c"}""", headers = json)
        }

        assertEquals(GatewayResult.Success(TrainingAnalysis("a", "b", "c")), KtorAnalysisGateway("http://test", HttpClient(engine)).explain(request))
        assertEquals("""{"subject":{"type":"workout","id":"1"},"language":"ru","unit":"KILOMETERS"}""", sent)
    }

    @Test
    fun serverReasonIsKept() = runTest {
        val engine = MockEngine { respond("""{"error":{"type":"analysis_not_configured"}}""", HttpStatusCode.ServiceUnavailable, json) }

        assertEquals(GatewayResult.Failure(AppError.AnalysisNotConfigured), KtorAnalysisGateway("http://test", HttpClient(engine)).checkAvailable())
    }

    private val json = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
}
