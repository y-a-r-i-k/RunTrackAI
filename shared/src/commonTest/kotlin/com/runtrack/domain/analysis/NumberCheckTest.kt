package com.runtrack.domain.analysis

import kotlin.test.Test
import kotlin.test.assertEquals

class NumberCheckTest {
    private val facts = "Distance: 10,0 km. Time 1:35:00. Pace 5:25 min/km, faster by 0:18 min/km. 44:00. Repeats 6 and 7"

    @Test
    fun acceptsNumbersFromFactsInAnySpelling() {
        listOf(
            "10 км, 10.0 км, 10,0 км", "темп 5:25.", "5 минут 25 секунд", "1 час 35 минут", "1 h 35 min 00 s",
            "на 18 секунд быстрее", "за 44 минуты", "повторы 6 и 7", "без чисел",
        ).forEach { assertEquals(emptySet(), inventedNumbers(it, facts), it) }
    }

    @Test
    fun findsInventedNumbers() {
        assertEquals(setOf("12"), inventedNumbers("В следующий раз пробегите 12 км", facts))
        assertEquals(setOf("5:20"), inventedNumbers("Темп 5:20 вместо 5:25", facts))
        // Оба числа по отдельности похожи на настоящие, а время другое
        assertEquals(setOf("5", "35"), inventedNumbers("5 минут 35 секунд", facts))
        assertEquals(setOf("180"), inventedNumbers("пульс 180", facts))
    }
}
