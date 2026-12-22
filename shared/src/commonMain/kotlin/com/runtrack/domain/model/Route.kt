package com.runtrack.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Route(
    val id: String,
    val name: String,
    val points: List<GeoPoint>,
    val distanceMeters: Int,
    val elevationGainMeters: Int,
)

@Serializable
data class GeoPoint(val latitude: Double, val longitude: Double)
