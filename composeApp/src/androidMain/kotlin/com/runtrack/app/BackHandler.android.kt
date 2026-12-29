package com.runtrack.app

import androidx.compose.runtime.Composable

// Без этого «Назад» на экране шаблона закрывал бы всё приложение
@Composable
internal actual fun BackHandler(onBack: () -> Unit) = androidx.activity.compose.BackHandler(onBack = onBack)
