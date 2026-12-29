package com.runtrack.app

import androidx.compose.runtime.Composable

// В браузере системной кнопки «Назад» нет, хватает кнопки на экране
@Composable
internal actual fun BackHandler(onBack: () -> Unit) = Unit
