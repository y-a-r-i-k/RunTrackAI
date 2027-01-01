package com.runtrack.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings

// contentDescription прочитает программа для незрячих: самого значка она не видит

@Composable
internal fun BackButton(onClick: () -> Unit, enabled: Boolean = true) {
    IconButton(onClick = onClick, enabled = enabled) { Icon(AppIcons.Back, contentDescription = strings.back) }
}

@Composable
internal fun RefreshButton(onClick: () -> Unit, enabled: Boolean) {
    IconButton(onClick = onClick, enabled = enabled) { Icon(AppIcons.Refresh, contentDescription = strings.refresh) }
}

/** Открывает «Настройки» с телефона. null на широком экране: там они есть в меню слева. */
internal val LocalOpenSettings = staticCompositionLocalOf<(() -> Unit)?> { null }

/** Стоит в углу каждого раздела. Вкладок внизу и так пять, шестая не поместилась бы. */
@Composable
internal fun SettingsButton() {
    val onClick = LocalOpenSettings.current ?: return
    IconButton(onClick = onClick) { Icon(AppIcons.Settings, contentDescription = strings.settings) }
}

/** Для текста и форм: на большом мониторе строка во всю ширину читается тяжело. На телефоне ничего не меняет. */
internal fun Modifier.readableWidth(): Modifier = fillMaxSize().wrapContentWidth(Alignment.Start).widthIn(max = 720.dp)
