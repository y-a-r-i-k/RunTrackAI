package com.runtrack.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.runtrack.i18n.Language
import kotlinx.browser.document
import kotlinx.browser.localStorage

@Composable
internal actual fun rememberSettingsStorage(): SettingsStorage = remember { BrowserSettingsStorage() }

/** Браузер может запретить хранение, например в приватном окне. Тогда настройки просто не запомнятся. */
private class BrowserSettingsStorage : SettingsStorage {
    override fun load(key: String): String? = try {
        localStorage.getItem(key)
    } catch (_: Throwable) {
        null
    }

    override fun save(key: String, value: String) {
        try {
            localStorage.setItem(key, value)
        } catch (_: Throwable) {
            // Настройка уже применилась, а терять из-за этого приложение незачем
        }
    }
}

internal actual fun announceLanguage(language: Language) {
    document.documentElement?.setAttribute("lang", language.code)
}
