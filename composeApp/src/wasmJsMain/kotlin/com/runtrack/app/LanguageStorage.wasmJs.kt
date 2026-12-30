package com.runtrack.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.runtrack.i18n.Language
import kotlinx.browser.document
import kotlinx.browser.localStorage

private const val KEY = "language"

@Composable
internal actual fun rememberLanguageStorage(): LanguageStorage = remember { BrowserLanguageStorage() }

/** Браузер может запретить хранение, например в приватном окне. Тогда язык просто не запомнится. */
private class BrowserLanguageStorage : LanguageStorage {
    override fun load(): String? = try {
        localStorage.getItem(KEY)
    } catch (_: Throwable) {
        null
    }

    override fun save(language: Language) {
        try {
            localStorage.setItem(KEY, language.code)
        } catch (_: Throwable) {
            // Язык уже переключён, а терять из-за этого приложение незачем
        }
    }
}

internal actual fun announceLanguage(language: Language) {
    document.documentElement?.setAttribute("lang", language.code)
}
