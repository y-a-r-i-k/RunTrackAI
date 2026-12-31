package com.runtrack.routes

import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route
import com.runtrack.domain.route.Place
import com.runtrack.domain.route.ROUTE_DISTANCE_METERS
import com.runtrack.domain.route.RouteRequest
import com.runtrack.error.AppError
import com.runtrack.i18n.parseKilometers

/** Откуда бежим. [name] равен null, если точку выбрали на карте. */
data class RouteStart(val position: GeoPoint, val name: String? = null)

/** Всё, что видно в разделе «Маршруты». */
data class RoutesState(
    /** null, пока сервер не ответил. */
    val isConfigured: Boolean? = null,
    val query: String = "",
    /** Найденные места, из которых нужно выбрать старт. */
    val places: List<Place> = emptyList(),
    val start: RouteStart? = null,
    /** Длина в километрах, как её ввели. */
    val distance: String = "5",
    val avoidHills: Boolean = false,
    val avoidSteps: Boolean = false,
    val variant: Int = 0,
    val route: Route? = null,
    val error: AppError? = null,
    val isBusy: Boolean = false,
) {
    val distanceMeters: Int? get() = parseKilometers(distance)?.takeIf { it in ROUTE_DISTANCE_METERS }

    /** null, если форма заполнена не до конца. */
    val request: RouteRequest?
        get() {
            val position = start?.position ?: return null
            val meters = distanceMeters ?: return null
            return RouteRequest(position, meters, avoidHills, avoidSteps, variant)
        }
}
