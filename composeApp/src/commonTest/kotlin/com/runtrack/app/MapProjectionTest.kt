package com.runtrack.app

import com.runtrack.domain.model.GeoPoint
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MapProjectionTest {
    private val moscow = GeoPoint(latitude = 55.7558, longitude = 37.6173)

    @Test
    fun projectionIsReversible() {
        listOf(moscow, GeoPoint(-33.87, 151.21), GeoPoint(0.0, 0.0), GeoPoint(64.15, -21.94)).forEach {
            val back = it.toWorld().toGeoPoint()
            assertTrue(abs(it.latitude - back.latitude) < 1e-9 && abs(it.longitude - back.longitude) < 1e-9, "$it стало $back")
        }
    }

    @Test
    fun findsSameTileAsOpenStreetMap() {
        // Номер посчитан по формуле из вики OpenStreetMap (Slippy map tilenames)
        val petersburg = GeoPoint(latitude = 59.9386, longitude = 30.3141)
        val view = MapView(petersburg.toWorld(), zoom = 10.0)
        assertEquals(listOf(Tile(10, 598, 297)), view.visibleTiles(1.0, 1.0))
    }

    @Test
    fun neverAsksForTilesOutsideTheWorld() {
        MapView(zoom = 1.0).visibleTiles(5000.0, 5000.0).forEach { assertTrue(it.x in 0..1 && it.y in 0..1) }
    }

    @Test
    fun zoomKeepsPointUnderFinger() {
        val view = MapView(moscow.toWorld(), zoom = 12.0)
        val before = view.pan(-100.0, -50.0).center
        val after = view.zoomBy(1.5, 100.0, 50.0).pan(-100.0, -50.0).center
        assertTrue(abs(before.x - after.x) < 1e-12 && abs(before.y - after.y) < 1e-12)
    }

    @Test
    fun wholeRouteFitsOnScreen() {
        val points = listOf(moscow, GeoPoint(55.80, 37.70), GeoPoint(55.70, 37.65))
        val view = MapView.fit(points, width = 360.0, height = 260.0)
        points.map { it.toWorld() }.forEach {
            assertTrue(abs(it.x - view.center.x) * view.worldSize <= 180 && abs(it.y - view.center.y) * view.worldSize <= 130)
        }
    }

    @Test
    fun routeWithoutLengthDoesNotBreakMap() {
        assertTrue(MapView.fit(listOf(moscow, moscow), 360.0, 260.0).zoom.isFinite())
    }
}
