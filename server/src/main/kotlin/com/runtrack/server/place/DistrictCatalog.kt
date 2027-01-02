package com.runtrack.server.place

import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.place.District

private const val FILE = "/cities/districts.tsv"

/** Районы больших городов с настоящими границами. Как и города, читаются из файла в память. */
class DistrictCatalog(lines: Sequence<String>) {

    private val areas: List<DistrictArea> = lines.filterNot { it.startsWith("#") }.map(::readArea).toList()
    private val byId: Map<Int, District> = areas.associate { it.district.id to it.district }

    /** Города, у которых границы известны точно. */
    val cityIds: Set<Int> = areas.map { it.cityId }.toSet()

    fun find(id: Int): District? = byId[id]

    /** null, если точка не в большом городе или его границ у нас нет. */
    fun find(point: GeoPoint): RunPlace? =
        areas.find { point in it }?.let { RunPlace(it.cityId, isOutside = false, districtId = it.district.id) }

    companion object {
        /** Список, который лежит внутри сервера. Читается один раз, при первом обращении. */
        val bundled: DistrictCatalog by lazy {
            val stream = checkNotNull(DistrictCatalog::class.java.getResourceAsStream(FILE)) { "Нет файла $FILE" }
            stream.bufferedReader().useLines(::DistrictCatalog)
        }
    }
}

/** Контуров бывает несколько: у района могут быть острова и дырки. */
private class DistrictArea(val cityId: Int, val district: District, private val rings: List<List<GeoPoint>>) {

    // Сначала дешёвая проверка по широте: она сразу отсеивает районы других городов
    private val latitudes = rings.flatten().let { points -> points.minOf { it.latitude }..points.maxOf { it.latitude } }

    /**
     * Проводим из точки луч на восток и считаем, сколько раз он пересёк границу. Нечётное число значит, что точка
     * внутри. Дырки отдельно не разбираем: их граница добавляет ещё одно пересечение, и счёт сходится сам.
     */
    operator fun contains(point: GeoPoint): Boolean =
        point.latitude in latitudes && rings.sumOf { ring -> ring.zipWithNext().count { (a, b) -> point.isLeftOf(a, b) } } % 2 == 1
}

/** Пересекает ли отрезок луч, который идёт из точки на восток. */
private fun GeoPoint.isLeftOf(a: GeoPoint, b: GeoPoint): Boolean {
    // Строгое сравнение только с одной стороны, иначе общая вершина двух отрезков посчиталась бы дважды
    if ((a.latitude > latitude) == (b.latitude > latitude)) return false
    return longitude < a.longitude + (latitude - a.latitude) / (b.latitude - a.latitude) * (b.longitude - a.longitude)
}

private fun readArea(line: String): DistrictArea {
    val (id, cityId, name, translations, rings) = line.split("\t")
    return DistrictArea(cityId.toInt(), District(id.toInt(), name, readNames(translations)), rings.split('|').map(::readRing))
}

/** «37.6012 55.7312,37.6050 55.7330». */
private fun readRing(text: String): List<GeoPoint> = text.split(',').map { pair ->
    val (longitude, latitude) = pair.split(' ')
    GeoPoint(latitude.toDouble(), longitude.toDouble())
}
