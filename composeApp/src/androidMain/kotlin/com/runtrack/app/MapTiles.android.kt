package com.runtrack.app

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.cache.storage.FileStorage
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.files.Path

@Composable
internal actual fun rememberTileClient(): HttpClient {
    val context = LocalContext.current.applicationContext
    val client = remember(context) {
        HttpClient(CIO) {
            install(UserAgent) { agent = "RunTrackAI/1.0 (Android)" }
            // Папку cacheDir Android сам чистит, когда на телефоне кончается место
            install(HttpCache) { publicStorage(FileStorage(Path(context.cacheDir.path, "map-tiles"))) }
        }
    }
    DisposableEffect(client) { onDispose { client.close() } }
    return client
}

internal actual suspend fun decodeImage(bytes: ByteArray): ImageBitmap = withContext(Dispatchers.Default) {
    // null значит, что пришла не картинка
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() ?: throw IOException("Это не картинка")
}
