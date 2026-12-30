package com.runtrack.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** Разделы приложения. Новый раздел добавляется сюда, и компилятор потребует дать ему экран. */
internal enum class Section(val title: String) {
    DIARY("Дневник"),
    STATISTICS("Статистика"),
    TEMPLATES("Тренировки"),
}

/** Каркас с вкладками внизу. О содержимом разделов не знает, их экраны приходят параметрами. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreen(
    diary: @Composable () -> Unit,
    statistics: @Composable () -> Unit,
    templates: @Composable () -> Unit,
) {
    var section by rememberSaveable { mutableStateOf(Section.DIARY) }

    Column {
        // Отступ под системную панель Android берут на себя вкладки, поэтому экрану он уже не нужен
        Box(Modifier.weight(1f).consumeWindowInsets(WindowInsets.navigationBars)) {
            when (section) {
                Section.DIARY -> diary()
                Section.STATISTICS -> statistics()
                Section.TEMPLATES -> templates()
            }
        }
        Surface {
            SecondaryTabRow(selectedTabIndex = section.ordinal, modifier = Modifier.navigationBarsPadding()) {
                Section.entries.forEach { item ->
                    Tab(selected = item == section, onClick = { section = item }, text = { Text(item.title) })
                }
            }
        }
    }
}
