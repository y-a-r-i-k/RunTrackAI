package com.runtrack.app

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.cookies.AcceptAllCookiesStorage
import io.ktor.client.plugins.cookies.HttpCookies

// Один клиент на всё приложение: при повороте Android создаёт экран заново, а вход не должен потеряться.
// Cookie лежит только в памяти, поэтому после перезапуска приложения нужно войти снова
private val sharedClient by lazy {
    // Разделы получают копии клиента через config { }, и Ktor создал бы каждой копии своё хранилище:
    // после входа дневник не нашёл бы cookie. Поэтому хранилище одно и создаётся заранее
    val cookies = AcceptAllCookiesStorage()
    HttpClient(CIO) { install(HttpCookies) { storage = cookies } }
}

internal actual fun createHttpClient(): HttpClient = sharedClient
