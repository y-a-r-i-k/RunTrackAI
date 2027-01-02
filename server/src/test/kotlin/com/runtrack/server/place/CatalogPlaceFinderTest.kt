package com.runtrack.server.place

import com.runtrack.domain.model.GeoPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Известные парки и места, а не чьи-то пробежки. */
class CatalogPlaceFinderTest {
    private val finder = CatalogPlaceFinder()

    private fun placeOf(latitude: Double, longitude: Double): Pair<String, Boolean>? =
        finder.find(GeoPoint(latitude, longitude))?.let { checkNotNull(CityCatalog.bundled.find(it.cityId)).name to it.isOutside }

    @Test
    fun parksInsideCities() {
        assertEquals("Moscow" to false, placeOf(55.731, 37.603), "Парк Горького")
        assertEquals("Moscow" to false, placeOf(55.600, 37.555), "Битцевский лес")
        assertEquals("Saint Petersburg" to false, placeOf(59.971, 30.243), "Крестовский остров")
        assertEquals("New York City" to false, placeOf(40.782, -73.966), "Центральный парк")
    }

    /** Черёмушки и Манхэттен есть в списке отдельной строкой, но это часть города. */
    @Test
    fun districtBelongsToItsCity() {
        assertEquals("Moscow" to false, placeOf(55.664, 37.561))
        assertEquals("New York City" to false, placeOf(40.783, -73.966))
    }

    @Test
    fun smallCityNextToBigOneIsItself() {
        assertEquals("Khimki" to false, placeOf(55.889, 37.445))
    }

    @Test
    fun runOutsideGoesToNearestCity() {
        // Лес между Казанью и Зеленодольском
        assertEquals(true, placeOf(55.90, 48.75)?.second)
    }

    @Test
    fun noCityNearby() {
        assertNull(placeOf(0.0, -140.0), "Тихий океан")
        assertNull(placeOf(90.0, 0.0), "Северный полюс")
    }
}
