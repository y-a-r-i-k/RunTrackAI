package com.runtrack.app

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.runtrack.app.i18n.strings
import com.runtrack.i18n.Language

/** Переключатель языка. На кнопке код языка: он короткий и помещается рядом с другими кнопками на узком экране. */
@Composable
internal fun LanguageMenu(onChange: (Language) -> Unit) {
    var isOpen by remember { mutableStateOf(false) }
    val current = strings.language
    val description = "${strings.languageLabel}: ${current.nativeName}"

    Box {
        // Программа для незрячих прочитает «Язык: Русский», а не две буквы
        TextButton(onClick = { isOpen = true }, modifier = Modifier.semantics { contentDescription = description }) {
            Text(current.code.uppercase())
        }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }) {
            Language.entries.forEach { language ->
                DropdownMenuItem(
                    text = {
                        Text(
                            language.nativeName,
                            color = if (language == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    onClick = {
                        isOpen = false
                        onChange(language)
                    },
                )
            }
        }
    }
}
