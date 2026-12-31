package com.runtrack.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import org.jetbrains.skia.Image

// Назвать себя и хранить скачанное браузер умеет сам
@Composable
internal actual fun rememberTileClient(): HttpClient {
    val client = remember { HttpClient(Js) }
    DisposableEffect(client) { onDispose { client.close() } }
    return client
}

internal actual suspend fun decodeImage(bytes: ByteArray): ImageBitmap = Image.makeFromEncoded(bytes).toComposeImageBitmap()
