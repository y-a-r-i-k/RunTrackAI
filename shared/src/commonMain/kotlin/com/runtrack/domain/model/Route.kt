package com.runtrack.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Route(
    val points: List<GeoPoint>,
    val distanceMeters: Int,
    /** Сколько метров вверх за весь маршрут. null, если движок не знает высот: показать ноль было бы неправдой. */
    val elevationGainMeters: Int? = null,
)

@Serializable
data class GeoPoint(val latitude: Double, val longitude: Double)
