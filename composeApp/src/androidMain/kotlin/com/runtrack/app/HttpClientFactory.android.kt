package com.runtrack.app

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.runtrack.network.PersistentCookiesStorage
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.cookies.HttpCookies

// Один клиент на всё приложение: при повороте Android создаёт экран заново, а соединения и вход остаются прежними
private var sharedClient: HttpClient? = null

@Composable
internal actual fun rememberHttpClient(): HttpClient {
    val context = LocalContext.current.applicationContext
    return remember { sharedClient ?: newClient(context).also { sharedClient = it } }
}

private fun newClient(context: Context): HttpClient {
    // Разделы получают копии клиента через config { }, и Ktor создал бы каждой копии своё хранилище:
    // после входа дневник не нашёл бы cookie. Поэтому хранилище одно и создаётся заранее
    val cookies = PersistentCookiesStorage(KeystoreSecretStore(context))
    return HttpClient(CIO) { install(HttpCookies) { storage = cookies } }
}
