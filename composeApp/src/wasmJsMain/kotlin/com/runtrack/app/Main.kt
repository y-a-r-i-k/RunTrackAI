package com.runtrack.app

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

/** Точка входа Web-клиента: рисует общий экран App() на странице. */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport { App() }
}
