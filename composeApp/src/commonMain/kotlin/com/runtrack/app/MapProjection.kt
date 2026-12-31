package com.runtrack.app

import com.runtrack.domain.model.GeoPoint
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.floor
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

// Математика карты отдельно от рисования: её можно проверить тестами

/** Точка на плоской карте мира: 0..1 слева направо и сверху вниз. */
internal data class WorldPoint(val x: Double, val y: Double)

/** Ближе к полюсам проекция Меркатора уходит в бесконечность, поэтому карты обрезают на этой широте. */
private const val MAX_LATITUDE = 85.0511

/** Проекция Меркатора: по ней нарезаны картинки OpenStreetMap. */
internal fun GeoPoint.toWorld(): WorldPoint {
    val radians = latitude.coerceIn(-MAX_LATITUDE, MAX_LATITUDE) * PI / 180
    return WorldPoint(x = (longitude + 180) / 360, y = (1 - asinh(tan(radians)) / PI) / 2)
}

internal fun WorldPoint.toGeoPoint() = GeoPoint(
    latitude = atan(sinh(PI * (1 - 2 * y))) * 180 / PI,
    longitude = (x * 360 - 180).coerceIn(-180.0, 180.0),
)

/** Картинка карты: [zoom] это масштаб, [x] и [y] номер столбца и строки. */
internal data class Tile(val zoom: Int, val x: Int, val y: Int)

/** Размер одной картинки в dp. На масштабе 0 вся Земля помещается в одну. */
internal const val TILE_SIZE = 256.0

private const val MIN_ZOOM = 1.0
private const val MAX_ZOOM = 18.0

/** Какая часть мира видна. Каждый следующий масштаб вдвое крупнее предыдущего. */
internal data class MapView(val center: WorldPoint = WorldPoint(0.5, 0.4), val zoom: Double = MIN_ZOOM) {

    /** Ширина всего мира в dp на этом масштабе. */
    val worldSize: Double get() = TILE_SIZE * 2.0.pow(zoom)

    /** Масштаб картинок целый, а карту можно растянуть и на полшага. */
    val tileZoom: Int get() = zoom.roundToInt()

    /** Сдвигает карту вслед за пальцем, расстояния в dp. */
    fun pan(dx: Double, dy: Double) = copy(
        center = WorldPoint((center.x - dx / worldSize).coerceIn(0.0, 1.0), (center.y - dy / worldSize).coerceIn(0.0, 1.0)),
    )

    /** Точка под пальцем остаётся на месте. [dx] и [dy] это её расстояние от центра экрана в dp. */
    fun zoomBy(steps: Double, dx: Double = 0.0, dy: Double = 0.0): MapView {
        val zoomed = copy(zoom = (zoom + steps).coerceIn(MIN_ZOOM, MAX_ZOOM))
        return pan(-dx, -dy).copy(zoom = zoomed.zoom).pan(dx, dy)
    }

    fun visibleTiles(width: Double, height: Double): List<Tile> {
        val perSide = 1 shl tileZoom
        fun range(center: Double, size: Double): IntRange {
            val half = size / worldSize / 2
            val first = floor((center - half) * perSide).toInt().coerceAtLeast(0)
            val last = floor((center + half) * perSide).toInt().coerceAtMost(perSide - 1)
            return first..last
        }
        val rows = range(center.y, height)
        return range(center.x, width).flatMap { x -> rows.map { y -> Tile(tileZoom, x, y) } }
    }

    companion object {
        /** Масштаб, на котором видны отдельные улицы. */
        const val STREET_ZOOM = 15.0

        /** Показывает все точки маршрута с полями по краям. [width] и [height] в dp. */
        fun fit(points: List<GeoPoint>, width: Double, height: Double): MapView {
            val world = points.map { it.toWorld() }
            val left = world.minOf { it.x }
            val right = world.maxOf { it.x }
            val top = world.minOf { it.y }
            val bottom = world.maxOf { it.y }
            // Во сколько раз можно растянуть мир, чтобы маршрут занял 70% экрана: снизу лежит подпись карты. Очень маленький маршрут ограничит масштаб улиц
            val scale = minOf(width / (right - left).coerceAtLeast(1e-9), height / (bottom - top).coerceAtLeast(1e-9)) * 0.7
            return MapView(
                center = WorldPoint((left + right) / 2, (top + bottom) / 2),
                zoom = log2(scale / TILE_SIZE).coerceIn(MIN_ZOOM, STREET_ZOOM + 1),
            )
        }
    }
}
