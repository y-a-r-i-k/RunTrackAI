package com.runtrack.routes

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route
import com.runtrack.domain.route.Place
import com.runtrack.domain.route.RouteRequest
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class RoutesControllerTest {
    private val gateway = FakeRouteGateway()
    private val controller = RoutesController(gateway, language = { Language.RUSSIAN })
    private val state get() = controller.state.value
    private val home = GeoPoint(55.75, 37.61)

    @Test
    fun missingKeyIsNotConfusedWithLostConnection() = runTest {
        gateway.failure = AppError.NoConnection
        controller.check()
        assertNull(state.isConfigured)
        assertEquals(AppError.NoConnection, state.error)

        gateway.failure = AppError.RoutesNotConfigured
        controller.check()
        assertEquals(false, state.isConfigured)

        gateway.failure = null
        controller.check()
        assertEquals(true, state.isConfigured)
        assertNull(state.error)
    }

    @Test
    fun routeNeedsStartAndSensibleDistance() = runTest {
        controller.build()
        assertTrue(gateway.requests.isEmpty())

        controller.choosePoint(home)
        listOf("", "0,9", "51", "abc", "-5").forEach {
            controller.onDistanceChange(it)
            assertNull(state.request, it)
        }
        controller.build()
        assertTrue(gateway.requests.isEmpty())

        controller.onDistanceChange("7,5")
        controller.onAvoidHillsChange(true)
        controller.build()
        assertEquals(RouteRequest(home, 7500, avoidHills = true), gateway.requests.single())
        assertNotNull(state.route)
    }

    @Test
    fun anotherVariantDiffersEvenAfterFailure() = runTest {
        controller.choosePoint(home)
        controller.build()
        gateway.failure = AppError.RouteNotFound
        controller.buildAnother()
        gateway.failure = null
        controller.buildAnother()
        controller.build()

        assertEquals(listOf(0, 1, 2, 0), gateway.requests.map { it.variant })
    }

    @Test
    fun failureKeepsPreviousRoute() = runTest {
        controller.choosePoint(home)
        controller.build()
        gateway.failure = AppError.RoutesUnavailable
        controller.buildAnother()

        assertNotNull(state.route)
        assertEquals(AppError.RoutesUnavailable, state.error)
    }

    @Test
    fun foundPlaceBecomesStartAndHidesOldRoute() = runTest {
        controller.choosePoint(home)
        controller.build()
        controller.onQueryChange("  парк ")
        controller.search()
        assertEquals(listOf("парк"), state.places.map { it.name })

        controller.choosePlace(state.places.single())
        assertEquals("парк", state.start?.name)
        assertTrue(state.places.isEmpty())
        assertNull(state.route)
    }

    @Test
    fun distanceFollowsChosenUnit() = runTest {
        controller.choosePoint(home)
        controller.onUnitChange(DistanceUnit.MILES)
        assertEquals("3,1", state.distance)

        controller.onDistanceChange("10")
        controller.build()
        assertEquals(16_093, gateway.requests.single().distanceMeters)

        listOf("0,9", "32").forEach {
            controller.onDistanceChange(it)
            assertNull(state.request, it)
        }
    }

    @Test
    fun validDistanceStaysValidInAnotherUnit() = runTest {
        controller.choosePoint(home)
        listOf("1", "50").forEach {
            controller.onUnitChange(DistanceUnit.KILOMETERS)
            controller.onDistanceChange(it)
            controller.onUnitChange(DistanceUnit.MILES)
            assertNotNull(state.request, "$it км стало ${state.distance} мили")
        }
    }

    private class FakeRouteGateway : RouteGateway {
        val requests = mutableListOf<RouteRequest>()
        var failure: AppError? = null

        override suspend fun checkAvailable(): GatewayResult<Unit> = answer(Unit)

        override suspend fun plan(request: RouteRequest): GatewayResult<Route> {
            requests += request
            return answer(Route(listOf(request.start, request.start), request.distanceMeters))
        }

        override suspend fun findPlaces(query: String, language: Language): GatewayResult<List<Place>> =
            answer(listOf(Place(query, GeoPoint(55.73, 37.6))))

        private fun <T> answer(value: T): GatewayResult<T> = failure?.let { GatewayResult.Failure(it) } ?: GatewayResult.Success(value)
    }
}
