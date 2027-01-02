package com.runtrack.app

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class MenuWidthTest {

    @Test
    fun `меню не выходит за пределы`() {
        val window = 1600.dp
        assertEquals(300.dp, fitMenuWidth(300.dp, window))
        assertEquals(minMenuWidth, fitMenuWidth((-50).dp, window))
        assertEquals(320.dp, fitMenuWidth(5000.dp, window))
    }

    @Test
    fun `предел это пятая часть окна, но не меньше минимума`() {
        assertEquals(384.dp, maxMenuWidth(window = 1920.dp))
        assertEquals(512.dp, maxMenuWidth(window = 2560.dp))
        assertEquals(minMenuWidth, maxMenuWidth(window = 1100.dp))
        assertEquals(minMenuWidth, maxMenuWidth(window = 900.dp))
    }

    @Test
    fun `ширина сохраняется и читается`() {
        val storage = MemoryStorage()
        assertEquals(defaultMenuWidth, storage.loadMenuWidth())
        storage.saveMenuWidth(317.6.dp)
        assertEquals(318.dp, storage.loadMenuWidth())
    }

    @Test
    fun `испорченная ширина заменяется обычной`() {
        val storage = MemoryStorage()
        for (width in listOf("", "широко", "-1", "0", "219", "NaN")) {
            storage.save("menu_width", width)
            assertEquals(defaultMenuWidth, storage.loadMenuWidth(), width)
        }
    }
}
