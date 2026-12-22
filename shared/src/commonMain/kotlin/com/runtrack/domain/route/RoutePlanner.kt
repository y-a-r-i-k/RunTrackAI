package com.runtrack.domain.route

import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route

/** Параметры маршрута. В них ИИ переведёт фразу «кольцо на 10 км, поменьше подъёмов». */
data class RouteRequest(
    val start: GeoPoint,
    val distanceMeters: Int,
    val avoidHills: Boolean = false,
)

/**
 * Порт движка маршрутизации. Путь строит готовый движок, а не ИИ и не наш код.
 * TODO(март): адаптер к OpenRouteService или GraphHopper на сервере.
 */
interface RoutePlanner {
    suspend fun plan(request: RouteRequest): Route
}
