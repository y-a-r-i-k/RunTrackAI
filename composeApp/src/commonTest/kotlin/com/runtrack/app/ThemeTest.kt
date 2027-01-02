package com.runtrack.app

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThemeTest {

    @Test
    fun `текст читается при любом оттенке`() {
        for (hue in HUES) {
            for ((theme, colors) in listOf("светлая" to lightColors(hue), "тёмная" to darkColors(hue))) {
                for ((name, pair) in colors.textPairs()) {
                    val contrast = contrast(pair.first, pair.second)
                    // 4.5 это минимум для обычного текста по стандарту доступности WCAG
                    assertTrue(contrast >= 4.5f, "$theme, оттенок $hue, $name: контраст $contrast")
                }
            }
        }
    }

    @Test
    fun `настройки сохраняются и читаются`() {
        val storage = MemoryStorage()
        val chosen = Appearance(ThemeMode.DARK, hue = 255)
        storage.saveAppearance(chosen)
        assertEquals(chosen, storage.loadAppearance())
    }

    @Test
    fun `испорченные настройки заменяются обычными`() {
        val storage = MemoryStorage()
        storage.save("theme", "PINK")
        for (hue in listOf("400", "-1", "зелёный")) {
            storage.save("hue", hue)
            assertEquals(Appearance(), storage.loadAppearance())
        }
    }
}

private fun ColorScheme.textPairs(): Map<String, Pair<Color, Color>> = mapOf(
    "текст на фоне" to (onSurface to surface),
    "текст на карточке" to (onSurface to surfaceContainer),
    "подпись на фоне" to (onSurfaceVariant to surface),
    "подпись на карточке" to (onSurfaceVariant to surfaceContainer),
    "подпись на выбранной карточке" to (onSurfaceVariant to secondaryContainer),
    "текст на кнопке" to (onPrimary to primary),
    "ссылка на фоне" to (primary to surface),
    "ссылка на карточке" to (primary to surfaceContainer),
    "ссылка в окне" to (primary to surfaceContainerHigh),
    "выбранный пункт" to (onSecondaryContainer to secondaryContainer),
    "ошибка на фоне" to (error to surface),
    "ошибка на карточке" to (error to surfaceContainer),
)

/** Отношение яркостей по формуле WCAG: от 1 (не видно) до 21 (чёрное на белом). */
private fun contrast(first: Color, second: Color): Float {
    val (dark, light) = listOf(first.luminance(), second.luminance()).sorted()
    return (light + 0.05f) / (dark + 0.05f)
}

internal class MemoryStorage : SettingsStorage {
    private val values = mutableMapOf<String, String>()
    override fun load(key: String): String? = values[key]
    override fun save(key: String, value: String) {
        values[key] = value
    }
}
