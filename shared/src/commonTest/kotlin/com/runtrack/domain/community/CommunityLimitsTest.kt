package com.runtrack.domain.community

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Обе стороны каждой границы: крайнее значение проходит, следующее за ним уже нет. */
class CommunityLimitsTest {

    @Test
    fun nickname() {
        listOf("abc", "a".repeat(20), "Runner_42", "Анна", "Їжак_7", "José", "Łukasz").forEach {
            assertTrue(NicknameRules.isValid(it), it)
        }
        listOf(
            "", "ab", "a".repeat(21), "два слова", "anna@mail", "<b>", "a-b-c", "anna\n", "😀😀😀",
            // Кириллическая «А» рядом с латиницей: так подделывают чужой ник
            "Аnna",
        ).forEach { assertFalse(NicknameRules.isValid(it), it) }
        assertEquals(NicknameRules.key("анна"), NicknameRules.key("АННА"))
    }

    @Test
    fun topic() {
        NewTopic("a".repeat(100), "a".repeat(4_000))
        NewTopic("<b>", "две\nстроки")
        rejects(
            { NewTopic(" ", "a") }, { NewTopic("a".repeat(101), "a") }, { NewTopic("a\nb", "a") }, { NewTopic("a\u0000", "a") },
            { NewTopic("a", "\n") }, { NewTopic("a", "a".repeat(4_001)) }, { NewTopic("a", "\u001B[31m") },
        )
    }

    @Test
    fun comment() {
        NewComment("a".repeat(1_000))
        rejects({ NewComment("") }, { NewComment("a".repeat(1_001)) }, { NewComment("a\u0000") })
    }

    @Test
    fun group() {
        NewGroup("a".repeat(50), "a".repeat(500), isOpen = true)
        NewGroup("a", "", isOpen = false)
        rejects(
            { NewGroup(" ", "", true) }, { NewGroup("a".repeat(51), "", true) }, { NewGroup("a\nb", "", true) },
            { NewGroup("a", "a".repeat(501), true) }, { NewGroup("a", "\u0000", true) },
            { NewTopic("a", "a", cityId = 1, groupId = 1) },
        )
    }

    private fun rejects(vararg inputs: () -> Any) = inputs.forEachIndexed { index, input ->
        assertFailsWith<IllegalArgumentException>("Прошло неверное значение номер ${index + 1}") { input() }
    }
}
