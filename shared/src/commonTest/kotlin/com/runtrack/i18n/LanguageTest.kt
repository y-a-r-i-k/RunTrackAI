package com.runtrack.i18n

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json

class LanguageTest {
    private val date = LocalDate(2026, 3, 4)

    @Test
    fun codeInRequestIsTheSameAsLanguageCode() {
        Language.entries.forEach { assertEquals("\"${it.code}\"", Json.encodeToString(it)) }
    }

    @Test
    fun findsLanguageByCodeWithRegion() {
        assertEquals(Language.PORTUGUESE, Language.fromCode("pt-BR"))
        assertEquals(Language.ENGLISH, Language.fromCode("EN_us"))
        listOf(null, "", "ja", "english", "<script>").forEach { assertNull(Language.fromCode(it), it) }
    }

    @Test
    fun formattedDateAndDistanceAreReadBack() {
        Language.entries.forEach { language ->
            assertEquals(date, language.parseDate(language.formatDate(date)), language.code)
            assertEquals(10_250, parseKilometers(language.formatKilometers(10_250)), language.code)
        }
    }

    @Test
    fun formatsDependOnLanguage() {
        assertEquals(listOf("04.03.2026", "04.03", "8,2"), Language.RUSSIAN.formats())
        assertEquals(listOf("2026-03-04", "Mar 4", "8.2"), Language.ENGLISH.formats())
        assertEquals(listOf("04/03/2026", "04/03", "8,2"), Language.FRENCH.formats())
    }

    private fun Language.formats() = listOf(formatDate(date), formatDayAndMonth(date), formatRoundedKilometers(8_240))
}
