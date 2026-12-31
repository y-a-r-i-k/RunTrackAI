package com.runtrack.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Оттенок это угол на цветовом круге: около 25 красный, 155 зелёный, 255 синий. */
internal val HUES = 0..359

/** Как выглядит приложение. Обычный оттенок зелёный. */
internal data class Appearance(val theme: ThemeMode = ThemeMode.SYSTEM, val hue: Int = 160)

// Человек выбирает только оттенок, а светлоту каждой роли задаём мы. Поэтому нечитаемую тему выбрать нельзя.
// Контраст текста для всех оттенков проверяет ThemeTest

internal fun lightColors(hue: Int): ColorScheme = lightColorScheme(
    primary = color(hue, lightness = 0.48f, saturation = 0.17f),
    onPrimary = Color.White,
    // Плавающая кнопка: главное действие, поэтому тоже основного цвета
    primaryContainer = color(hue, lightness = 0.48f, saturation = 0.17f),
    onPrimaryContainer = Color.White,
    secondary = color(hue, lightness = 0.47f, saturation = 0.03f),
    // Выбранный пункт меню, выбранный фильтр и выбранная неделя на графике
    secondaryContainer = color(hue, lightness = 0.91f, saturation = 0.04f),
    onSecondaryContainer = color(hue, lightness = 0.31f, saturation = 0.07f),
    background = color(hue, lightness = 0.97f, saturation = 0.005f),
    onBackground = color(hue, lightness = 0.23f, saturation = 0.015f),
    surface = color(hue, lightness = 0.97f, saturation = 0.005f),
    onSurface = color(hue, lightness = 0.23f, saturation = 0.015f),
    onSurfaceVariant = color(hue, lightness = 0.45f, saturation = 0.015f),
    // Карточки, меню и окна белые, чтобы отделялись от серого фона
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White,
    outline = color(hue, lightness = 0.6f, saturation = 0.015f),
    outlineVariant = color(hue, lightness = 0.91f, saturation = 0.01f),
    // Ошибка красная при любом основном цвете: её должны узнавать сразу
    error = Color(0xFFB3261E),
)

internal fun darkColors(hue: Int): ColorScheme = darkColorScheme(
    primary = color(hue, lightness = 0.8f, saturation = 0.12f),
    onPrimary = color(hue, lightness = 0.25f, saturation = 0.06f),
    primaryContainer = color(hue, lightness = 0.8f, saturation = 0.12f),
    onPrimaryContainer = color(hue, lightness = 0.25f, saturation = 0.06f),
    secondary = color(hue, lightness = 0.8f, saturation = 0.03f),
    secondaryContainer = color(hue, lightness = 0.37f, saturation = 0.05f),
    onSecondaryContainer = color(hue, lightness = 0.93f, saturation = 0.03f),
    background = color(hue, lightness = 0.18f, saturation = 0.008f),
    onBackground = color(hue, lightness = 0.93f, saturation = 0.008f),
    surface = color(hue, lightness = 0.18f, saturation = 0.008f),
    onSurface = color(hue, lightness = 0.93f, saturation = 0.008f),
    onSurfaceVariant = color(hue, lightness = 0.77f, saturation = 0.012f),
    // В темноте тень не видна, поэтому карточки отделяем тем, что они светлее фона
    surfaceContainerLow = color(hue, lightness = 0.24f, saturation = 0.01f),
    surfaceContainer = color(hue, lightness = 0.24f, saturation = 0.01f),
    surfaceContainerHigh = color(hue, lightness = 0.28f, saturation = 0.01f),
    surfaceContainerHighest = color(hue, lightness = 0.24f, saturation = 0.01f),
    outline = color(hue, lightness = 0.62f, saturation = 0.015f),
    outlineVariant = color(hue, lightness = 0.38f, saturation = 0.012f),
    error = Color(0xFFF2B8B5),
)

/**
 * Цвет по оттенку, светлоте и насыщенности в пространстве Oklab. Оно устроено так, как видит глаз:
 * при одной светлоте жёлтый и синий и правда выглядят одинаково светлыми. В обычном RGB это не так.
 */
private fun color(hue: Int, lightness: Float, saturation: Float): Color {
    val angle = hue * PI.toFloat() / 180
    var current = saturation
    while (true) {
        val color = Color(lightness, current * cos(angle), current * sin(angle), colorSpace = ColorSpaces.Oklab)
        // Такой яркий цвет экран может не уметь показать. Тогда делаем его бледнее, а не меняем оттенок
        val onScreen = color.convert(ColorSpaces.ExtendedSrgb)
        val fits = listOf(onScreen.red, onScreen.green, onScreen.blue).all { it in -0.001f..1.001f }
        if (fits || current < 0.005f) return color.convert(ColorSpaces.Srgb)
        current -= 0.005f
    }
}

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
internal fun RunTrackTheme(appearance: Appearance, content: @Composable () -> Unit) {
    val isDark = when (appearance.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    SystemBars(isDark)
    val colors = remember(appearance.hue, isDark) { if (isDark) darkColors(appearance.hue) else lightColors(appearance.hue) }
    MaterialTheme(colorScheme = colors, shapes = shapes, typography = typography, content = content)
}

/** Подбирает цвет часов и значков вверху экрана Android. Иначе в тёмной теме они остались бы чёрными на чёрном. */
@Composable
internal expect fun SystemBars(isDark: Boolean)
