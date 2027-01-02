package com.runtrack.server.analysis

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.analysis.TrainingAnalysis
import com.runtrack.domain.analysis.TrainingAnalyst
import com.runtrack.domain.analysis.TrainingFacts
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import com.runtrack.server.fastAuthService
import com.runtrack.server.module
import com.runtrack.server.postJson
import com.runtrack.server.repository.inMemoryStorage
import com.runtrack.server.signedInBrowser
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AnalysisRoutesTest {
    private val workout = """{"id":"1","date":"2026-12-29","type":"EASY","distanceMeters":5000,"durationSec":1500}"""
    private val aboutWorkout = """{"subject":{"type":"workout","id":"1"},"language":"ru","unit":"KILOMETERS"}"""
    private val aboutWeek = """{"subject":{"type":"week","day":"2026-12-31","today":"2027-01-02"},"language":"ru","unit":"KILOMETERS"}"""
    private val analyst = FakeAnalyst()

    @Test
    fun withoutAiOtherSectionsWork() = analysisTest(analyst = null) {
        val browser = signedInBrowser()

        listOf(browser.get("/analysis/status"), browser.postJson("/analysis", aboutWorkout)).forEach {
            assertEquals(HttpStatusCode.ServiceUnavailable, it.status)
            assertContains(it.bodyAsText(), "analysis_not_configured")
        }
        assertEquals(HttpStatusCode.Created, browser.postJson("/workouts", workout).status)
    }

    @Test
    fun explainsWorkoutAndWeek() = analysisTest {
        val browser = signedInBrowser()
        browser.postJson("/workouts", workout)

        assertEquals(HttpStatusCode.NoContent, browser.get("/analysis/status").status)
        assertContains(browser.postJson("/analysis", aboutWorkout).bodyAsText(), """"summary":"Хорошо"""")
        assertEquals("1", assertIs<TrainingFacts.OneWorkout>(analyst.facts.last()).workout.id)
        assertEquals(HttpStatusCode.OK, browser.postJson("/analysis", aboutWeek).status)
        assertEquals(1, assertIs<TrainingFacts.Week>(analyst.facts.last()).totals.workoutCount)
    }

    @Test
    fun strangersWorkoutIsNotFound() = analysisTest {
        signedInBrowser("owner@example.com").postJson("/workouts", workout)
        val stranger = signedInBrowser("stranger@example.com")

        listOf(aboutWorkout, aboutWeek).forEach { assertEquals(HttpStatusCode.NotFound, stranger.postJson("/analysis", it).status) }
        assertEquals(emptyList(), analyst.facts)
        assertEquals(HttpStatusCode.Unauthorized, client.postJson("/analysis", aboutWorkout).status)
    }

    @Test
    fun rejectsWrongFields() = analysisTest {
        val browser = signedInBrowser()
        listOf(
            "", "{}", aboutWorkout.replace("\"1\"", "\"<b>\""), aboutWorkout.replace("workout", "other"), aboutWorkout.replace("\"ru\"", "\"xx\""),
            aboutWorkout.replace("KILOMETERS", "METERS"), aboutWeek.replace("2026-12-31", "0001-01-01"), aboutWeek.replace("2027-01-02", "завтра"),
        ).forEach { assertEquals(HttpStatusCode.BadRequest, browser.postJson("/analysis", it).status, it) }
    }

    @Test
    fun limitsRequestsPerRunner() = analysisTest {
        val browser = signedInBrowser()
        repeat(10) { browser.postJson("/analysis", aboutWorkout) }

        assertEquals(HttpStatusCode.TooManyRequests, browser.postJson("/analysis", aboutWorkout).status)
        assertEquals(HttpStatusCode.NotFound, signedInBrowser("other@example.com").postJson("/analysis", aboutWorkout).status)
    }

    @Test
    fun unreliableAnswerBecomesError() = analysisTest(FakeAnalyst(GatewayResult.Failure(AppError.AnalysisUnreliable))) {
        val browser = signedInBrowser()
        browser.postJson("/workouts", workout)

        val response = browser.postJson("/analysis", aboutWorkout)
        assertEquals(HttpStatusCode.BadGateway, response.status)
        assertContains(response.bodyAsText(), "analysis_unreliable")
    }

    private fun analysisTest(analyst: TrainingAnalyst? = this.analyst, block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        val storage = inMemoryStorage()
        application { module(FakeWorkoutParser(), storage, authService = fastAuthService(storage), analyst = analyst) }
        block()
    }

    private class FakeAnalyst(
        private val answer: GatewayResult<TrainingAnalysis> = GatewayResult.Success(TrainingAnalysis("Хорошо", "Ровно", "Ничего")),
    ) : TrainingAnalyst {
        val facts = mutableListOf<TrainingFacts>()

        override suspend fun explain(facts: TrainingFacts, language: Language): GatewayResult<TrainingAnalysis> {
            this.facts += facts
            return answer
        }
    }
}
