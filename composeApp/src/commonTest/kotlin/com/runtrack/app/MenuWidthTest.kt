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
        assertEquals(maxMenuWidth, fitMenuWidth(5000.dp, window))
    }

    @Test
    fun `в небольшом окне меню оставляет место экрану`() {
        assertEquals(300.dp, fitMenuWidth(maxMenuWidth, window = 900.dp))
        assertEquals(defaultMenuWidth, fitMenuWidth(defaultMenuWidth, window = 900.dp))
        // Окно уже, чем рассчитано: меню остаётся читаемым, а приложение не падает
        assertEquals(minMenuWidth, fitMenuWidth(maxMenuWidth, window = 500.dp))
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
        for (width in listOf("", "широко", "-1", "0", "100000", "NaN")) {
            storage.save("menu_width", width)
            assertEquals(defaultMenuWidth, storage.loadMenuWidth(), width)
        }
    }
}
