package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.auth.Account
import com.runtrack.i18n.Language

/** Раздел «Профиль»: всё, что относится к приложению и аккаунту, а не к бегу. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileScreen(account: Account, onLanguageChange: (Language) -> Unit, onSignOut: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(strings.profile) }) }) { innerPadding ->
        Column(
            Modifier.padding(innerPadding).readableWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileCard(strings.email) {
                Text(account.email)
                OutlinedButton(onClick = onSignOut) { Text(strings.signOut) }
            }
            ProfileCard(strings.languageLabel) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Language.entries.forEach { language ->
                        FilterChip(
                            selected = language == strings.language,
                            onClick = { onLanguageChange(language) },
                            label = { Text(language.nativeName) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
