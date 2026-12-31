package com.runtrack.app.i18n

import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals

class StringsTest {
    // Забытое слово заметит компилятор, а пропущенный в списке день нет
    @Test
    fun everyLanguageHasSevenWeekdays() {
        Language.entries.forEach { assertEquals(7, stringsFor(it).weekdays.toSet().size, it.name) }
    }
}
