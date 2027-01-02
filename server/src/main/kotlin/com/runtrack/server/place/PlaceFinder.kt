package com.runtrack.server.place

import com.runtrack.domain.gpx.distanceBetween
import com.runtrack.domain.model.GeoPoint
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt

/** Где прошла пробежка. [isOutside]: не в самом городе, а рядом с ним, например в лесу. */
data class RunPlace(
    val cityId: Int,
    val isOutside: Boolean,
    /** null, если границ районов этого города у нас нет. */
    val districtId: Int? = null,
)

/**
 * Порт: по точке называет место. Откуда берутся города и границы, остальной код не знает.
 */
fun interface PlaceFinder {
    /** null, если поблизости нет ни одного города. */
    fun find(point: GeoPoint): RunPlace?
}

/** Сколько человек в среднем живёт на квадратном километре города. */
private const val PEOPLE_PER_KM2 = 3_000.0

// Посёлок занимает больше, чем следует из числа жителей, а самые большие города застроены плотнее среднего
private const val MIN_RADIUS_METERS = 3_000.0
private const val MAX_RADIUS_METERS = 25_000.0

/** Ближе к центру, чем эта доля радиуса, самостоятельных городов почти не бывает. */
private const val DISTRICT_SHARE = 0.6

/** Чуть меньше настоящего градуса широты, чтобы быстрая проверка не отсеяла лишнего. */
private const val METERS_PER_DEGREE = 111_000.0

/** Дальше от края города это уже не его окрестности. */
private const val MAX_OUTSIDE_METERS = 100_000.0

/**
 * У самых больших городов есть настоящие границы районов. Для остальных известны только центр и число жителей,
 * поэтому считаем город кругом: чем больше жителей, тем шире круг. У границы такого города возможна ошибка,
 * зато координаты пробежки никуда не отправляются.
 */
class CatalogPlaceFinder(
    cities: CityCatalog = CityCatalog.bundled,
    private val districts: DistrictCatalog = DistrictCatalog.bundled,
) : PlaceFinder {

    private class Circle(val cityId: Int, val center: GeoPoint, val radius: Double)

    // lazy: пока никто не загрузил пробежку, считать незачем
    private val circles by lazy { cities.centers.groupBy { it.country }.values.flatMap { withoutDistricts(it) } }

    /**
     * В открытом списке встречаются и районы: Черёмушки, Манхэттен. Рейтинг у нас по городам целиком,
     * поэтому место, которое лежит глубоко внутри более крупного города той же страны, считаем его частью.
     */
    private fun withoutDistricts(sameCountry: List<CityCenter>): List<Circle> {
        val kept = mutableListOf<Circle>()
        sameCountry.sortedByDescending { it.population }.forEach { city ->
            if (kept.none { city.isDeepInside(it) }) kept += Circle(city.cityId, city.position, radiusOf(city.population))
        }
        return kept
    }

    private fun CityCenter.isDeepInside(circle: Circle): Boolean {
        val depth = circle.radius * DISTRICT_SHARE
        // Сначала дешёвая проверка по широте: пар городов миллионы, а близких среди них единицы
        return abs(position.latitude - circle.center.latitude) * METERS_PER_DEGREE <= depth &&
            distanceBetween(position, circle.center) <= depth
    }

    override fun find(point: GeoPoint): RunPlace? = districts.find(point) ?: findByCircle(point)

    private fun findByCircle(point: GeoPoint): RunPlace? {
        // 30 тысяч расстояний считаются за миллисекунды, поэтому искать хитрее незачем
        val distances = circles.map { it to distanceBetween(it.center, point) }
        // Химки внутри круга Москвы, но к центру Химок точка ближе в долях радиуса. Значит, это Химки
        // Городу с настоящими границами круг не нужен: раз точка не попала в его районы, она не в городе
        distances.filter { (circle, distance) -> distance <= circle.radius && circle.cityId !in districts.cityIds }
            .minByOrNull { (circle, distance) -> distance / circle.radius }
            ?.let { (circle, _) -> return RunPlace(circle.cityId, isOutside = false) }
        // Вне городов место называем по ближайшему краю: лес у посёлка это его окрестности, а не мегаполиса
        return distances.minByOrNull { (circle, distance) -> distance - circle.radius }
            ?.takeIf { (circle, distance) -> distance - circle.radius <= MAX_OUTSIDE_METERS }
            ?.let { (circle, _) -> RunPlace(circle.cityId, isOutside = true) }
    }
}

/** Радиус круга, площадь которого равна площади города. */
private fun radiusOf(population: Int): Double =
    (sqrt(population / PEOPLE_PER_KM2 / PI) * 1_000).coerceIn(MIN_RADIUS_METERS, MAX_RADIUS_METERS)
