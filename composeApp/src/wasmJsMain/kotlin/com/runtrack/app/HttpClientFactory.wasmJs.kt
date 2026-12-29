package com.runtrack.app

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.toJsString

// Сервер живёт на другом порту, и без credentials = include браузер не отправит ему cookie
@OptIn(ExperimentalWasmJsInterop::class)
internal actual fun createHttpClient(): HttpClient = HttpClient(Js) {
    engine { configureRequest { credentials = "include".toJsString() } }
}
