package com.runtrack.domain.route

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route
import com.runtrack.i18n.Language
import kotlinx.serialization.Serializable

/** Меньше километра кольцо не построить, а больше 50 км за одну пробежку нужно немногим. */
val ROUTE_DISTANCE_METERS = 1_000..50_000

/** Те же границы целым числом в выбранных единицах: 1–50 км или 1–31 миля. */
fun routeDistanceLimits(unit: DistanceUnit): IntRange = 1..(unit.toThousandths(ROUTE_DISTANCE_METERS.last.toLong()) / 1000).toInt()

/**
 * Параметры маршрута. Сейчас их выбирает человек, позже ИИ переведёт в них фразу
 * «кольцо на 10 км, поменьше подъёмов». Для движка разницы нет.
 */
@Serializable
data class RouteRequest(
    val start: GeoPoint,
    val distanceMeters: Int,
    val avoidHills: Boolean = false,
    val avoidSteps: Boolean = false,
    /** Номер варианта. С тем же номером получится тот же маршрут, с другим кольцо пойдёт в другую сторону. */
    val variant: Int = 0,
) {
    // Запрос приходит и по сети, поэтому границы проверяет сама модель, а не только экран
    init {
        require(start.latitude in -90.0..90.0 && start.longitude in -180.0..180.0) { "Неверные координаты старта" }
        require(distanceMeters in ROUTE_DISTANCE_METERS) { "Неверная длина маршрута" }
        require(variant in 0..MAX_VARIANT) { "Неверный номер варианта" }
    }

    companion object {
        const val MAX_VARIANT = 1_000
    }
}

/** Место, найденное по адресу. */
@Serializable
data class Place(val name: String, val position: GeoPoint)

/** Самый длинный адрес, который есть смысл искать. */
const val MAX_PLACE_QUERY_LENGTH = 200

/** Порт движка маршрутизации. Путь строит готовый движок, а не ИИ и не наш код. */
interface RoutePlanner {
    /** Строит кольцо: старт и финиш в одной точке. */
    suspend fun plan(request: RouteRequest): GatewayResult<Route>

    /** Ищет места по адресу или названию. Названия по возможности на языке [language]. */
    suspend fun findPlaces(query: String, language: Language): GatewayResult<List<Place>>
}
