package com.runtrack.domain.gpx

import com.runtrack.domain.model.GeoPoint
import kotlin.time.Duration
import kotlin.time.Instant

/** Точка записи и сколько метров пробежали до неё от старта. */
private class TrackMark(val position: GeoPoint, val time: Instant, val meters: Double)

/** Расстояние между кусками записи не считаем: на паузе бегун мог и проехать. */
private fun List<TrackSegment>.marks(): List<TrackMark> {
    var meters = 0.0
    return flatMap { segment ->
        segment.points.mapIndexed { index, point ->
            if (index > 0) meters += distanceBetween(segment.points[index - 1].position, point.position)
            TrackMark(point.position, point.time, meters)
        }
    }
}

/**
 * Где бегун был на половине дистанции. По этой точке определяем город пробежки.
 * Старт для этого не годится: он часто у дома и выдал бы адрес.
 */
fun List<TrackSegment>.middlePoint(): GeoPoint? {
    val marks = marks()
    val half = (marks.lastOrNull() ?: return null).meters / 2
    return marks.first { it.meters >= half }.position
}

/**
 * Самое быстрое время на отрезке [distanceMeters] внутри пробежки. null, если она короче.
 *
 * Двигаем по записи «окно» нужной длины: конец переставляем на следующую точку, начало подтягиваем за ним.
 * Каждая точка проходится один раз, поэтому и марафон считается мгновенно.
 * Время на паузе входит: иначе отдых между ускорениями превращал бы их в рекорд.
 */
fun List<TrackSegment>.bestTime(distanceMeters: Int): Duration? {
    val marks = marks()
    var best: Duration? = null
    var start = 0
    marks.forEachIndexed { end, finish ->
        val startMeters = finish.meters - distanceMeters
        if (startMeters < 0) return@forEachIndexed
        while (marks[start + 1].meters <= startMeters) start++
        // Начало окна почти всегда между двумя точками. Считаем, что там бежали с одной скоростью
        val (before, after) = marks[start] to marks[start + 1]
        val share = (startMeters - before.meters) / (after.meters - before.meters)
        val time = finish.time - (before.time + (after.time - before.time) * share)
        if (best.let { it == null || time < it }) best = time
    }
    return best
}
