package com.runtrack.domain.gpx

import com.runtrack.domain.model.GeoPoint
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.time.Duration
import kotlin.time.Instant

/** Точка записи: где был бегун и когда. */
data class TrackPoint(val position: GeoPoint, val time: Instant)

/**
 * Непрерывный кусок записи. Если бегун ставил часы на паузу, кусков в файле несколько,
 * и промежуток между ними не входит ни в дистанцию, ни во время.
 */
data class TrackSegment(val points: List<TrackPoint>) {
    val distanceMeters: Double
        get() = points.zipWithNext { from, to -> distanceBetween(from.position, to.position) }.sum()

    val duration: Duration
        get() = if (points.isEmpty()) Duration.ZERO else points.last().time - points.first().time
}

/** Средний радиус Земли. */
private const val EARTH_RADIUS_METERS = 6_371_000.0

/**
 * Расстояние между точками в метрах по формуле гаверсинусов: Земля считается шаром.
 * Погрешность до 0,5 %, что меньше обычной погрешности самого GPS.
 */
internal fun distanceBetween(from: GeoPoint, to: GeoPoint): Double {
    val halfLatitudeDelta = (to.latitude - from.latitude).toRadians() / 2
    val halfLongitudeDelta = (to.longitude - from.longitude).toRadians() / 2
    val a = sin(halfLatitudeDelta).pow(2) +
        cos(from.latitude.toRadians()) * cos(to.latitude.toRadians()) * sin(halfLongitudeDelta).pow(2)
    // Из-за округления a может чуть превысить 1, и тогда asin вернул бы NaN
    return 2 * EARTH_RADIUS_METERS * asin(min(1.0, sqrt(a)))
}

private fun Double.toRadians(): Double = this * PI / 180
