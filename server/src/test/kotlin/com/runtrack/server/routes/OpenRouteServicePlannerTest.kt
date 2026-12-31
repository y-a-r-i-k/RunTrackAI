package com.runtrack.server.routes

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route
import com.runtrack.domain.route.Place
import com.runtrack.domain.route.RouteRequest
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking

// Настоящий сервис в тестах не нужен: проверяем запрос и разбор ответа на подставном HTTP-движке
class OpenRouteServicePlannerTest {
    private val request = RouteRequest(GeoPoint(latitude = 55.75, longitude = 37.61), distanceMeters = 5000)

    @Test
    fun asksForLoopAndReadsRoute() = runBlocking {
        var body = ""
        val engine = MockEngine {
            assertEquals("https://api.heigit.org/openrouteservice/v2/directions/foot-walking/geojson", it.url.toString())
            assertEquals("test-key", it.headers[HttpHeaders.Authorization])
            body = it.body.toByteArray().decodeToString()
            respond(loop(distance = 5123.4, ascent = 41.6), headers = geoJson)
        }

        val route = assertIs<GatewayResult.Success<Route>>(planner(engine).plan(request.copy(avoidSteps = true))).value

        assertEquals(5123, route.distanceMeters)
        assertEquals(42, route.elevationGainMeters)
        // У сервиса сначала долгота, у нас широта
        assertEquals(GeoPoint(latitude = 55.75, longitude = 37.61), route.points.first())
        assertContains(body, """"coordinates":[[37.61,55.75]]""")
        assertContains(body, """"round_trip":{"length":5000,"points":4,"seed":0}""")
        assertContains(body, """"avoid_features":["ferries","steps"]""")
    }

    @Test
    fun picksFlattestLoopWhenHillsAreUnwanted() = runBlocking {
        val seeds = mutableListOf<String>()
        val engine = MockEngine {
            val seed = Regex(""""seed":(\d+)""").find(it.body.toByteArray().decodeToString())!!.groupValues[1]
            synchronized(seeds) { seeds += seed }
            // Один из трёх вариантов построить не удалось, это не мешает выбрать из остальных
            if (seed == "3") respond("", HttpStatusCode.InternalServerError)
            else respond(loop(distance = 5000.0, ascent = if (seed == "4") 90.0 else 20.0), headers = geoJson)
        }

        val result = planner(engine).plan(request.copy(avoidHills = true, variant = 1))

        assertEquals(listOf("3", "4", "5"), seeds.sorted())
        assertEquals(20, assertIs<GatewayResult.Success<Route>>(result).value.elevationGainMeters)
    }

    @Test
    fun missingElevationIsNotShownAsZero() = runBlocking {
        val engine = MockEngine { respond(loop(distance = 5000.0, ascent = null), headers = geoJson) }

        assertNull(assertIs<GatewayResult.Success<Route>>(planner(engine).plan(request)).value.elevationGainMeters)
    }

    @Test
    fun explainsWhyThereIsNoRoute() = runBlocking {
        val cases = listOf(
            Triple(HttpStatusCode.NotFound, """{"error":{"code":2010,"message":"no routable point"}}""", AppError.RouteNotFound),
            Triple(HttpStatusCode.TooManyRequests, "", AppError.RoutesLimitReached),
            Triple(HttpStatusCode.Forbidden, """{"error":"Access disallowed"}""", AppError.RoutesUnavailable),
            Triple(HttpStatusCode.OK, "<html>", AppError.RoutesUnavailable),
            Triple(HttpStatusCode.OK, """{"features":[]}""", AppError.RouteNotFound),
        )
        cases.forEach { (status, body, expected) ->
            assertEquals(GatewayResult.Failure(expected), planner(MockEngine { respond(body, status) }).plan(request), body)
        }
    }

    @Test
    fun unreachableServiceIsNotAnException() = runBlocking {
        // Порт 1 никто не слушает, поэтому соединение сразу отклоняется
        assertEquals(GatewayResult.Failure(AppError.RoutesUnavailable), OpenRouteServicePlanner("test-key", "http://localhost:1").plan(request))
    }

    @Test
    fun findsPlaces() = runBlocking {
        val engine = MockEngine {
            assertEquals("/pelias/v1/search", it.url.encodedPath)
            assertEquals("Парк & сад", it.url.parameters["text"])
            assertEquals("ru", it.url.parameters["lang"])
            respond("""{"features":[{"geometry":{"coordinates":[37.6,55.73]},"properties":{"label":"Парк, Москва","id":"1"}}]}""")
        }

        assertEquals(
            GatewayResult.Success(listOf(Place("Парк, Москва", GeoPoint(55.73, 37.6)))),
            planner(engine).findPlaces("Парк & сад", Language.RUSSIAN),
        )
    }

    @Test
    fun emptySearchIsExplained() = runBlocking {
        val result = planner(MockEngine { respond("""{"features":[]}""") }).findPlaces("абвгд", Language.RUSSIAN)

        assertEquals(GatewayResult.Failure(AppError.PlaceNotFound), result)
    }

    @Test
    fun plannerNeedsKey() {
        assertNull(createRoutePlanner(emptyMap()))
        // Так переменная выглядит, если .env скопировали и ничего не вписали
        assertNull(createRoutePlanner(mapOf("ORS_API_KEY" to " ")))
        assertNotNull(createRoutePlanner(mapOf("ORS_API_KEY" to "test-key")))
    }

    private fun planner(engine: MockEngine) = OpenRouteServicePlanner("test-key", engine = engine)

    private val geoJson = headersOf(HttpHeaders.ContentType, "application/geo+json;charset=UTF-8")

    private fun loop(distance: Double, ascent: Double?): String {
        val climb = ascent?.let { """"ascent":$it,""" }.orEmpty()
        return """{"type":"FeatureCollection","features":[{"properties":{$climb"summary":{"distance":$distance,"duration":3600.0}},
            "geometry":{"type":"LineString","coordinates":[[37.61,55.75,150.0],[37.62,55.76,155.0],[37.61,55.75,150.0]]}}]}"""
    }
}
