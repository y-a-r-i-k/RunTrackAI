package com.runtrack.server.routes

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route
import com.runtrack.domain.route.Place
import com.runtrack.domain.route.RoutePlanner
import com.runtrack.domain.route.RouteRequest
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

class PlannerRoutesTest {
    private val body = """{"start":{"latitude":55.75,"longitude":37.61},"distanceMeters":5000}"""

    @Test
    fun withoutKeyOtherSectionsWorkAndRoutesSayWhy() = plannerTest(planner = null) {
        val browser = signedInBrowser()

        listOf(browser.get("/routes/status"), browser.postJson("/routes/plan", body), browser.postJson("/routes/places", """{"query":"Парк"}"""))
            .forEach {
                assertEquals(HttpStatusCode.ServiceUnavailable, it.status)
                assertContains(it.bodyAsText(), "routes_not_configured")
            }
        assertEquals(HttpStatusCode.OK, browser.get("/workouts").status)
    }

    @Test
    fun buildsRouteAndFindsPlaces() = plannerTest(FakePlanner()) {
        val browser = signedInBrowser()

        assertEquals(HttpStatusCode.NoContent, browser.get("/routes/status").status)
        assertContains(browser.postJson("/routes/plan", body).bodyAsText(), """"distanceMeters":5000""")
        assertContains(browser.postJson("/routes/places", """{"query":" Парк "}""").bodyAsText(), "\"Парк\"")
    }

    @Test
    fun strangersCannotSpendOurLimit() = plannerTest(FakePlanner()) {
        assertEquals(HttpStatusCode.Unauthorized, client.get("/routes/status").status)
        assertEquals(HttpStatusCode.Unauthorized, client.postJson("/routes/plan", body).status)
        assertEquals(HttpStatusCode.Unauthorized, client.postJson("/routes/places", """{"query":"Парк"}""").status)
    }

    @Test
    fun rejectsWrongFields() = plannerTest(FakePlanner()) {
        val browser = signedInBrowser()
        listOf(
            "", "{}", "null",
            body.replace("55.75", "90.1"), body.replace("37.61", "-181"), body.replace("55.75", "\"<b>\""), body.replace("55.75", "null"),
            body.replace("5000", "999"), body.replace("5000", "50001"), body.replace("5000", "-1"), body.replace("5000", "99999999999"),
            body.replace("5000", "5000,\"variant\":-1"), body.replace("5000", "5000,\"variant\":1001"),
        ).forEach { assertEquals(HttpStatusCode.BadRequest, browser.postJson("/routes/plan", it).status, it) }

        listOf(" ", "a".repeat(201)).forEach {
            assertEquals(HttpStatusCode.UnprocessableEntity, browser.postJson("/routes/places", """{"query":"$it"}""").status)
        }
    }

    @Test
    fun limitsRequestsPerMinute() = plannerTest(FakePlanner()) {
        val browser = signedInBrowser()
        repeat(20) { assertEquals(HttpStatusCode.OK, browser.postJson("/routes/plan", body).status) }

        assertEquals(HttpStatusCode.TooManyRequests, browser.postJson("/routes/plan", body).status)
    }

    @Test
    fun missingRouteIsNotServerFailure() = plannerTest(FakePlanner(GatewayResult.Failure(AppError.RouteNotFound))) {
        val response = signedInBrowser().postJson("/routes/plan", body)

        assertEquals(HttpStatusCode.UnprocessableEntity, response.status)
        assertContains(response.bodyAsText(), "route_not_found")
    }

    private fun plannerTest(planner: RoutePlanner?, block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        val storage = inMemoryStorage()
        application { module(FakeWorkoutParser(), storage, authService = fastAuthService(storage), planner = planner) }
        block()
    }

    private class FakePlanner(private val failure: GatewayResult.Failure? = null) : RoutePlanner {
        override suspend fun plan(request: RouteRequest): GatewayResult<Route> =
            failure ?: GatewayResult.Success(Route(listOf(request.start, request.start), request.distanceMeters))

        override suspend fun findPlaces(query: String, language: Language): GatewayResult<List<Place>> =
            failure ?: GatewayResult.Success(listOf(Place(query, GeoPoint(55.75, 37.61))))
    }
}
