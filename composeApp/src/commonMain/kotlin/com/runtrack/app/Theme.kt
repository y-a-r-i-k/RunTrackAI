package com.runtrack.app

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Цвета заданы в одном месте. Экраны берут их по роли (primary, surface), поэтому сменить палитру можно здесь
private val colors = lightColorScheme(
    primary = Color(0xFF0F6B4A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0F6B4A),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF47605A),
    // Выбранный пункт меню, выбранный фильтр и выбранная неделя на графике
    secondaryContainer = Color(0xFFD6EBE0),
    onSecondaryContainer = Color(0xFF0B3827),
    background = Color(0xFFF3F6F4),
    onBackground = Color(0xFF17201B),
    surface = Color(0xFFF3F6F4),
    onSurface = Color(0xFF17201B),
    onSurfaceVariant = Color(0xFF4E5B54),
    // Карточки, меню и окна белые, чтобы отделялись от серого фона
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White,
    outline = Color(0xFF7A877F),
    outlineVariant = Color(0xFFDCE3DE),
    error = Color(0xFFB3261E),
)

private val shapes = Shapes(medium = RoundedCornerShape(16.dp))

private val typography = Typography().run {
    copy(
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
internal fun RunTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, shapes = shapes, typography = typography, content = content)
}
