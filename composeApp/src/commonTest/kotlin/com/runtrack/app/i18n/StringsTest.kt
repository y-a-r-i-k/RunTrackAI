package com.runtrack.app.i18n

import com.runtrack.app.describe
import com.runtrack.app.phraseExamplesText
import com.runtrack.app.repLength
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class StringsTest {
    // Забытое слово заметит компилятор, а пропущенный в списке день нет
    @Test
    fun everyLanguageHasSevenWeekdays() {
        Language.entries.forEach { assertEquals(7, stringsFor(it, DistanceUnit.KILOMETERS).weekdays.toSet().size, it.name) }
    }

    /** Слово, написанное прямо в переводе, переключатель не заметит. */
    @Test
    fun unitWordsFollowSetting() {
        Language.entries.forEach { language ->
            val kilometers = stringsFor(language, DistanceUnit.KILOMETERS).unitTexts()
            val miles = stringsFor(language, DistanceUnit.MILES).unitTexts()
            kilometers.zip(miles).forEach { (inKilometers, inMiles) -> assertNotEquals(inKilometers, inMiles, language.name) }
        }
    }

    private fun Strings.unitTexts() = listOf(
        distanceUnit, paceUnit, volumeByWeek, paceByWeek, paceFasterPerUnit("0:10"), paceSlowerPerUnit("0:10"),
        goalLimits(1, 2), paceIsNotAveraged, minusMeansFaster, describe(AppError.GpxTooFar), phraseExamplesText(),
    )

    @Test
    fun repsStayInMetersExceptWholeMiles() {
        val miles = stringsFor(Language.ENGLISH, DistanceUnit.MILES)
        assertEquals(listOf("400 m", "1000 m", "1 mi", "2 mi"), listOf(400, 1_000, 1_609, 3_219).map(miles::repLength))
        assertEquals("1609 m", stringsFor(Language.ENGLISH, DistanceUnit.KILOMETERS).repLength(1_609))
    }
}
