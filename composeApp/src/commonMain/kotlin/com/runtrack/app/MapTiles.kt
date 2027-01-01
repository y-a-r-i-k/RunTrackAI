package com.runtrack.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ImageBitmap
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsBytes
import io.ktor.http.isSuccess
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Клиент для картинок карты. Отдельный от [createHttpClient]: чужому серверу незачем получать cookie со входом.
 * По правилам OpenStreetMap приложение обязано назвать себя и хранить уже скачанное.
 */
@Composable
internal expect fun rememberTileClient(): HttpClient

/** Превращает PNG в картинку для рисования. */
internal expect suspend fun decodeImage(bytes: ByteArray): ImageBitmap

@Composable
internal fun rememberMapTiles(): MapTiles {
    val client = rememberTileClient()
    val scope = rememberCoroutineScope()
    return remember(client) { MapTiles(client, scope) }
}

/** Скачивает картинки карты и держит последние в памяти. Просим только видимые: скачивать впрок OpenStreetMap запрещает. */
internal class MapTiles(private val client: HttpClient, private val scope: CoroutineScope) {
    // Compose следит за этой таблицей и перерисует карту, когда появится новая картинка
    private val images = mutableStateMapOf<Tile, ImageBitmap>()
    private val loading = mutableSetOf<Tile>()

    operator fun get(tile: Tile): ImageBitmap? = images[tile]

    fun load(visible: List<Tile>) {
        if (images.size > MAX_IMAGES) images.keys.retainAll(visible.toSet())
        visible.filter { it !in images && loading.add(it) }.forEach { tile ->
            scope.launch {
                try {
                    val response = client.get("https://tile.openstreetmap.org/${tile.zoom}/${tile.x}/${tile.y}.png")
                    if (response.status.isSuccess()) images[tile] = decodeImage(response.bodyAsBytes())
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    // Без картинки карта останется серой, а маршрут будет виден. Попробуем снова, когда карту сдвинут
                } finally {
                    loading.remove(tile)
                }
            }
        }
    }

    private companion object {
        /** Картинка занимает около 256 КБ, итого до 50 МБ. */
        const val MAX_IMAGES = 200
    }
}
