package com.runtrack.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.stringsFor

/**
 * Объясняет, зачем приложению данные Health Connect. Открывается по ссылке из системного запроса доступа,
 * без такого экрана Android запрос не покажет. Вход здесь не нужен, поэтому экран отдельный от [App].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthPrivacyScreen(onClose: () -> Unit) {
    val storage = rememberSettingsStorage()
    val strings = stringsFor(storage.loadLanguage(LocalLocale.current.language), storage.loadUnit())
    RunTrackTheme(storage.loadAppearance()) {
        Scaffold(
            Modifier.fillMaxSize(),
            topBar = { TopAppBar(title = { Text(strings.healthPrivacyTitle) }, navigationIcon = { BackButton(onClose) }) },
        ) { innerPadding ->
            Text(strings.healthPrivacy(HISTORY_DAYS), Modifier.padding(innerPadding).verticalScroll(rememberScrollState()).padding(16.dp))
        }
    }
}
