package com.runtrack.app

import androidx.compose.runtime.Composable

// В браузере системных панелей нет
@Composable
internal actual fun SystemBars(isDark: Boolean) = Unit
