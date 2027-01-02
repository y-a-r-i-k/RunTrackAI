package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings

/** Разделы приложения. Новый раздел добавляется сюда, и компилятор потребует дать ему экран. */
internal enum class Section(val icon: ImageVector) {
    DIARY(AppIcons.Diary),
    STATISTICS(AppIcons.Statistics),
    TEMPLATES(AppIcons.Workouts),
    ROUTES(AppIcons.Routes),
    COMMUNITY(AppIcons.Community),
    SETTINGS(AppIcons.Settings),
}

private fun Strings.sectionTitle(section: Section): String = when (section) {
    Section.DIARY -> diary
    Section.STATISTICS -> statistics
    Section.TEMPLATES -> workouts
    Section.ROUTES -> routes
    Section.COMMUNITY -> community.title
    Section.SETTINGS -> settings
}

/** С этой ширины рядом помещаются меню и две колонки. Смотрим на ширину окна, а не на платформу: узкое окно браузера это тот же телефон. */
private val wideScreen = 900.dp

/**
 * Каркас приложения: на широком экране меню слева, на узком вкладки внизу.
 * О содержимом разделов не знает, [content] получает только ответ, широкий ли экран.
 *
 * [selected] равен null, когда открыт экран записи: он не относится ни к одному разделу.
 */
@Composable
internal fun MainScreen(
    selected: Section?,
    onSelect: (Section) -> Unit,
    onRecord: () -> Unit,
    content: @Composable (isWide: Boolean) -> Unit,
) {
    val storage = rememberSettingsStorage()
    var chosenMenuWidth by remember { mutableStateOf(storage.loadMenuWidth()) }
    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints {
            if (maxWidth >= wideScreen) {
                val window = maxWidth
                val menuWidth = fitMenuWidth(chosenMenuWidth, window)
                Row {
                    // Край меню немного заходит на соседний экран, поэтому меню лежит выше него
                    Box(Modifier.zIndex(1f)) {
                        Row {
                            SideMenu(menuWidth, selected, onSelect, onRecord)
                            VerticalDivider()
                        }
                        // Когда менять ширину некуда, курсор со стрелками только обманывал бы
                        if (maxMenuWidth(window) > minMenuWidth) {
                            MenuEdge(
                                onStart = { chosenMenuWidth = menuWidth },
                                // Здесь не ограничиваем: если увести курсор за предел и вернуть, край снова окажется под ним
                                onDrag = { chosenMenuWidth += it },
                                onStop = {
                                    chosenMenuWidth = fitMenuWidth(chosenMenuWidth, window)
                                    storage.saveMenuWidth(chosenMenuWidth)
                                },
                                modifier = Modifier.align(Alignment.CenterEnd).offset(x = 6.dp),
                            )
                        }
                    }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                        Box(Modifier.widthIn(max = 1200.dp)) { content(true) }
                    }
                }
            } else {
                Column {
                    // Отступ под системную панель Android берут на себя вкладки, поэтому экрану он уже не нужен
                    Box(Modifier.weight(1f).consumeWindowInsets(WindowInsets.navigationBars)) {
                        CompositionLocalProvider(LocalOpenSettings provides { onSelect(Section.SETTINGS) }) { content(false) }
                    }
                    BottomTabs(selected, onSelect)
                }
            }
        }
    }
}

@Composable
private fun SideMenu(width: Dp, selected: Section?, onSelect: (Section) -> Unit, onRecord: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(
            Modifier.fillMaxHeight().safeDrawingPadding().width(width).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("RunTrack AI", Modifier.padding(12.dp), style = MaterialTheme.typography.titleLarge)
            Button(onClick = onRecord, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Icon(AppIcons.Add, contentDescription = null)
                Text(strings.recordWorkout, Modifier.padding(start = 8.dp))
            }
            Section.entries.forEach { section ->
                // Настройки не про бег, поэтому стоят отдельно, внизу
                if (section == Section.SETTINGS) Spacer(Modifier.weight(1f))
                NavigationDrawerItem(
                    label = { Text(strings.sectionTitle(section)) },
                    icon = { Icon(section.icon, contentDescription = null) },
                    selected = section == selected,
                    onClick = { onSelect(section) },
                )
            }
        }
    }
}

@Composable
private fun BottomTabs(selected: Section?, onSelect: (Section) -> Unit) {
    // «Настройки» на телефоне открывает кнопка в верхнем углу
    NavigationBar {
        Section.entries.filter { it != Section.SETTINGS }.forEach { section ->
            NavigationBarItem(
                selected = section == selected,
                onClick = { onSelect(section) },
                icon = { Icon(section.icon, contentDescription = null) },
                label = { TabLabel(strings.sectionTitle(section)) },
            )
        }
    }
}

/** На узком телефоне пять подписей не помещаются, поэтому длинную чуть уменьшаем, а не обрезаем. */
@Composable
private fun TabLabel(title: String) {
    Text(
        title,
        autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 12.sp, stepSize = 0.5.sp),
        letterSpacing = 0.sp,
        maxLines = 1,
        softWrap = false,
    )
}
