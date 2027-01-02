package com.runtrack.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.auth.Account
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.i18n.Language
import kotlin.math.roundToInt

/** Готовые оттенки: красный, оранжевый, жёлтый, зелёный, бирюзовый, синий, фиолетовый, розовый. */
private val readyHues = listOf(25, 55, 95, 160, 200, 255, 295, 350)

private fun Strings.themeTitle(theme: ThemeMode): String = when (theme) {
    ThemeMode.SYSTEM -> themeSystem
    ThemeMode.LIGHT -> themeLight
    ThemeMode.DARK -> themeDark
}

/** Раздел «Настройки»: всё, что относится к приложению и аккаунту, а не к бегу. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(
    account: Account,
    appearance: Appearance,
    onAppearanceChange: (Appearance) -> Unit,
    onUnitChange: (DistanceUnit) -> Unit,
    onLanguageChange: (Language) -> Unit,
    onSignOut: () -> Unit,
    /** Личный кабинет. Хранится на сервере, а не на устройстве, поэтому карточка живёт отдельно от остальных. */
    profile: @Composable () -> Unit,
    /** null на широком экране: там возвращает меню слева. */
    onClose: (() -> Unit)?,
) {
    if (onClose != null) BackHandler(onClose)
    Scaffold(topBar = { TopAppBar(title = { Text(strings.settings) }, navigationIcon = { if (onClose != null) BackButton(onClose) }) }) { innerPadding ->
        Column(
            Modifier.padding(innerPadding).readableWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            profile()
            SettingsCard(strings.theme) {
                Choice(ThemeMode.entries, appearance.theme, { strings.themeTitle(it) }) { onAppearanceChange(appearance.copy(theme = it)) }
            }
            SettingsCard(strings.mainColor) {
                HuePicker(appearance.hue) { onAppearanceChange(appearance.copy(hue = it)) }
            }
            SettingsCard(strings.unitLabel) {
                Choice(DistanceUnit.entries, strings.unit, { strings.unitTitle(it) }, onUnitChange)
            }
            SettingsCard(strings.languageLabel) {
                Choice(Language.entries, strings.language, { it.nativeName }, onLanguageChange)
            }
            SettingsCard(strings.account) {
                Text(account.email)
                OutlinedButton(onClick = onSignOut) { Text(strings.signOut) }
            }
        }
    }
}

@Composable
internal fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
internal fun <T> Choice(options: List<T>, selected: T, title: @Composable (T) -> String, onSelect: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(selected = option == selected, onClick = { onSelect(option) }, label = { Text(title(option)) })
        }
    }
}

/** Готовые оттенки кружками, а под ними полоса, на которой можно выбрать любой другой. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HuePicker(selected: Int, onSelect: (Int) -> Unit) {
    Text(strings.mainColorHint, color = MaterialTheme.colorScheme.onSurfaceVariant)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        readyHues.forEachIndexed { index, hue -> HueCircle(hue, number = index + 1, isSelected = hue == selected) { onSelect(hue) } }
    }
    val description = strings.anyHue
    val rainbow = remember { Brush.horizontalGradient((HUES step 15).map { lightColors(it).primary }) }
    Text(description, style = MaterialTheme.typography.labelLarge)
    val slider = rememberSliderState(value = selected.toFloat(), trackRange = HUES.first.toFloat()..HUES.last.toFloat())
    // Когда нажали на кружок, ползунок должен переехать к тому же оттенку
    LaunchedEffect(selected) { slider.value = selected.toFloat() }
    Slider(
        state = slider,
        onValueChange = {
            slider.value = it
            onSelect(it.roundToInt())
        },
        modifier = Modifier.semantics { contentDescription = description },
        track = { Box(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape).background(rainbow)) },
    )
}

@Composable
private fun HueCircle(hue: Int, number: Int, isSelected: Boolean, onClick: () -> Unit) {
    // Кружки одинаковы в обеих темах, иначе один и тот же оттенок выглядел бы как два разных
    val colors = remember(hue) { lightColors(hue) }
    val description = "${strings.mainColor} $number"
    Box(
        Modifier.size(44.dp).clip(CircleShape).background(colors.primary)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        // Галочка, а не только рамка: выбор должен быть виден и тем, кто плохо различает цвета
        if (isSelected) Icon(AppIcons.Check, contentDescription = null, tint = colors.onPrimary)
    }
}
