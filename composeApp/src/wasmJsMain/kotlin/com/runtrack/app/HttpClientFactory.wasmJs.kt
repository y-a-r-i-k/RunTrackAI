package com.runtrack.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.toJsString

// Сервер живёт на другом порту, и без credentials = include браузер не отправит ему cookie
@OptIn(ExperimentalWasmJsInterop::class)
@Composable
internal actual fun rememberHttpClient(): HttpClient = remember {
    HttpClient(Js) { engine { configureRequest { credentials = "include".toJsString() } } }
}
