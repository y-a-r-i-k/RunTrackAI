package com.runtrack.app

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

/** Точка входа Web-клиента: рисует общий экран App() на странице. */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    // TODO: при публикации брать адрес из настроек сборки
    ComposeViewport { App(serverUrl = "http://localhost:8080", pickGpxFile = ::pickGpxFile) }
}
