package com.runtrack.app

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.runtrack.i18n.Language

private const val KEY = "language"

@Composable
internal actual fun rememberLanguageStorage(): LanguageStorage {
    // applicationContext живёт столько же, сколько приложение, и не держит в памяти закрытый экран
    val context = LocalContext.current.applicationContext
    return remember(context) { PreferencesLanguageStorage(context) }
}

private class PreferencesLanguageStorage(context: Context) : LanguageStorage {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    override fun load(): String? = preferences.getString(KEY, null)

    override fun save(language: Language) = preferences.edit().putString(KEY, language.code).apply()
}

// На Android страницы нет
internal actual fun announceLanguage(language: Language) = Unit
