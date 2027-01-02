package com.runtrack.server.place

import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.place.City
import com.runtrack.i18n.Language
import java.text.Normalizer

private const val FILE = "/cities/cities.tsv"
private const val MAX_QUERY_LENGTH = 100
private val ACCENTS = Regex("\\p{M}+")
private val SEPARATORS = Regex("[^\\p{L}\\p{N}]+")

/**
 * Все города, которые знает приложение. Список читаем из файла в память: он меняется только вместе с версией
 * сервера, а 30 тысяч строк перебираются за миллисекунды, поэтому таблица в базе не нужна.
 */
class CityCatalog(lines: Sequence<String>) {

    // Порядок строк важен: в файле города идут от больших к маленьким
    private val rows: List<CityRow> = readCities(lines)
    private val entries: List<Entry> = rows.map { Entry(it.city, searchNames(it.city)) }
    private val byId: Map<Int, City> = entries.associate { it.city.id to it.city }

    val size: Int get() = entries.size

    /** Где город и насколько он большой. Клиенту это не нужно, поэтому в City этих полей нет. */
    val centers: List<CityCenter> get() = rows.map { it.center }

    fun find(id: Int): City? = byId[id]

    /**
     * Ищет по началу названия или любого слова в нём, на всех языках сразу. Сначала точные совпадения,
     * внутри каждой группы первыми идут большие города.
     */
    fun search(query: String, limit: Int): List<City> {
        val start = simplify(query.take(MAX_QUERY_LENGTH))
        if (start.isEmpty()) return emptyList()
        val found = entries.filter { entry -> entry.names.any { it.startsWith(start) || " $start" in it } }
        // Сортировка сохраняет порядок равных, поэтому города внутри групп останутся по размеру
        return found.sortedByDescending { start in it.names }.take(limit).map { it.city }
    }

    private class Entry(val city: City, val names: Set<String>)

    companion object {
        /** Список, который лежит внутри сервера. Читается один раз, при первом обращении. */
        val bundled: CityCatalog by lazy {
            val stream = checkNotNull(CityCatalog::class.java.getResourceAsStream(FILE)) { "Нет файла $FILE" }
            stream.bufferedReader().useLines(::CityCatalog)
        }
    }
}

class CityCenter(val cityId: Int, val country: String, val position: GeoPoint, val population: Int)

private class CityRow(val city: City, val center: CityCenter)

private fun readCities(lines: Sequence<String>): List<CityRow> {
    val centerIds = mutableMapOf<Int, Int>()
    val rows = lines.filterNot { it.startsWith("#") }.map { line ->
        val columns = line.split("\t")
        val (id, country, latitude, longitude, population) = columns
        val (center, name, translations) = columns.drop(5)
        center.toIntOrNull()?.let { centerIds[id.toInt()] = it }
        CityRow(
            City(id.toInt(), country, name, readNames(translations)),
            CityCenter(id.toInt(), country, GeoPoint(latitude.toDouble(), longitude.toDouble()), population.toInt()),
        )
    }.toList()
    val byId = rows.associate { it.city.id to it.city }
    return rows.map { CityRow(it.city.copy(regionCenter = byId[centerIds[it.city.id]]), it.center) }
}

/** «ru=Казань;de=Kasan». */
internal fun readNames(text: String): Map<Language, String> =
    text.split(';').filter { it.isNotEmpty() }.associate { pair ->
        val (code, name) = pair.split('=')
        checkNotNull(Language.fromCode(code)) { "Неизвестный язык $code" } to name
    }

private fun searchNames(city: City): Set<String> = (city.names.values + city.name).map(::simplify).toSet()

/** Чтобы «орел» нашёл «Орёл», а «sao paulo» нашёл «São Paulo»: без больших букв, надстрочных знаков и дефисов. */
private fun simplify(text: String): String =
    Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        .replace(ACCENTS, "")
        // Эти буквы не раскладываются на букву и знак
        .replace('ł', 'l').replace('ı', 'i')
        .replace(SEPARATORS, " ")
        .trim()
