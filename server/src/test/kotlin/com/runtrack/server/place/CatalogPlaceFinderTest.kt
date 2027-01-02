package com.runtrack.server.place

import com.runtrack.domain.model.GeoPoint
import com.runtrack.i18n.Language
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

    private fun districtOf(latitude: Double, longitude: Double): String? =
        finder.find(GeoPoint(latitude, longitude))?.districtId?.let(DistrictCatalog.bundled::find)?.nameIn(Language.RUSSIAN)

    @Test
    fun bigCitiesHaveDistricts() {
        assertEquals("Якиманка", districtOf(55.731, 37.603), "Парк Горького")
        assertEquals("Сокольники", districtOf(55.800, 37.675), "парк Сокольники")
        assertEquals("Петроградский район", districtOf(59.971, 30.243), "Крестовский остров")
        assertEquals("Манхэттен", districtOf(40.782, -73.966), "Центральный парк")
        assertNull(districtOf(56.63, 47.89), "Йошкар-Ола меньше миллиона")
    }

    /** Круг Москвы шире самой Москвы, но с настоящими границами соседний лес в неё не попадает. */
    @Test
    fun realBordersReplaceCircle() {
        assertEquals("Moscow" to true, placeOf(55.815, 37.265), "за МКАД, в круге, но не в Москве")
        assertEquals("Moscow" to false, placeOf(55.984, 37.190), "Зеленоград за кругом, но это Москва")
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
