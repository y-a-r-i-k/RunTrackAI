package com.runtrack.app

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.runtrack.i18n.Language

@Composable
internal actual fun rememberSettingsStorage(): SettingsStorage {
    // applicationContext живёт столько же, сколько приложение, и не держит в памяти закрытый экран
    val context = LocalContext.current.applicationContext
    return remember(context) { PreferencesSettingsStorage(context) }
}

private class PreferencesSettingsStorage(context: Context) : SettingsStorage {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    override fun load(key: String): String? = preferences.getString(key, null)

    override fun save(key: String, value: String) = preferences.edit().putString(key, value).apply()
}

// На Android страницы нет
internal actual fun announceLanguage(language: Language) = Unit
