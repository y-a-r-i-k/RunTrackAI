package com.runtrack.app

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.cookies.HttpCookies

// Один клиент на всё приложение: при повороте Android создаёт экран заново, а вход не должен потеряться.
// Cookie лежит только в памяти, поэтому после перезапуска приложения нужно войти снова
private val sharedClient by lazy { HttpClient(CIO) { install(HttpCookies) } }

internal actual fun createHttpClient(): HttpClient = sharedClient
