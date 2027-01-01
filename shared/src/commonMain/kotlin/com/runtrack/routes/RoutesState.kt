package com.runtrack.routes

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route
import com.runtrack.domain.route.Place
import com.runtrack.domain.route.RouteRequest
import com.runtrack.domain.route.routeDistanceLimits
import com.runtrack.error.AppError
import com.runtrack.i18n.parseDistance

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
    /** Длина кольца, как её ввели, в единицах [unit]. */
    val distance: String = "5",
    val unit: DistanceUnit = DistanceUnit.KILOMETERS,
    val avoidHills: Boolean = false,
    val avoidSteps: Boolean = false,
    val variant: Int = 0,
    val route: Route? = null,
    val error: AppError? = null,
    val isBusy: Boolean = false,
) {
    /** null, если это не число или оно вне границ. */
    val distanceMeters: Int?
        get() {
            val limits = routeDistanceLimits(unit)
            val meters = unit.toMeters(limits.first * 1000L)..unit.toMeters(limits.last * 1000L)
            return parseDistance(distance, unit)?.takeIf { it in meters }
        }

    /** null, если форма заполнена не до конца. */
    val request: RouteRequest?
        get() {
            val position = start?.position ?: return null
            val meters = distanceMeters ?: return null
            return RouteRequest(position, meters, avoidHills, avoidSteps, variant)
        }
}
