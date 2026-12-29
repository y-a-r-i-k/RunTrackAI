package com.runtrack.app

import androidx.compose.runtime.Composable

/**
 * Системная кнопка «Назад». Есть только на Android, поэтому expect: общий код объявляет функцию,
 * а каждая платформа даёт свою реализацию (actual).
 */
@Composable
internal expect fun BackHandler(onBack: () -> Unit)
