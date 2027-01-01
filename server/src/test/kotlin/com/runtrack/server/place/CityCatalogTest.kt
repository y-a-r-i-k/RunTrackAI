package com.runtrack.server.place

import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Проверяем настоящий файл: ошибка в нём не дала бы серверу запуститься. */
class CityCatalogTest {
    private val cities = CityCatalog.bundled

    private fun first(query: String): String? =
        cities.search(query, limit = 5).firstOrNull()?.titleIn(Language.RUSSIAN)

    @Test
    fun findsInAnyLanguageAndSpelling() {
        assertTrue(cities.size > 25_000)
        mapOf(
            "Казань" to "Казань, RU", "kazan" to "Казань, RU", "орел" to "Орёл, RU", "Ростов на" to "Ростов-на-Дону, RU",
            "новгород" to "Нижний Новгород, RU", "München" to "Мюнхен, DE", "munchen" to "Мюнхен, DE",
            "sao paulo" to "Сан-Паулу, BR", "łódź" to "Лодзь, PL", "lodz" to "Лодзь, PL", "istanbul" to "Стамбул, TR",
        ).forEach { (query, expected) -> assertEquals(expected, first(query), query) }
    }

    @Test
    fun exactNameGoesBeforeBiggerCity() {
        // Кировоград и другие начинаются так же, но искали именно Киров
        assertEquals("Киров", cities.search("киров", limit = 1).single().nameIn(Language.RUSSIAN))
        assertEquals(3, cities.search("а", limit = 3).size)
    }

    @Test
    fun namesakesDifferByRegion() {
        val titles = cities.search("Железногорск", limit = 5).map { it.titleIn(Language.RUSSIAN) }
        assertTrue("Железногорск (Курск), RU" in titles && "Железногорск (Красноярск), RU" in titles, "$titles")
    }

    @Test
    fun strangeQueriesFindNothing() {
        listOf("", "  ", "'; DROP TABLE users; --", "%", "_", "<>", "\u0000", "я".repeat(5_000)).forEach {
            assertEquals(emptyList(), cities.search(it, limit = 5), it.take(30))
        }
        assertNull(cities.find(1))
    }

    @Test
    fun districtsAreNotCities() {
        // Ясенево это район Москвы: в GeoNames он записан как отдельное место
        assertTrue(cities.search("Ясенево", limit = 5).isEmpty())
    }
}
