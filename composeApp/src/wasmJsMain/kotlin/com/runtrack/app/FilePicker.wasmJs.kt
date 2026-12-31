// Вызов функций JavaScript из Kotlin/Wasm пока помечен как экспериментальный
@file:OptIn(ExperimentalWasmJsInterop::class)

package com.runtrack.app

import androidx.compose.runtime.Composable
import com.runtrack.domain.gpx.PickedFile
import com.runtrack.domain.gpx.TrackFormat
import kotlin.js.Promise
import kotlinx.browser.document
import kotlinx.coroutines.await
import org.khronos.webgl.ArrayBuffer
import org.khronos.webgl.Int8Array
import org.khronos.webgl.toByteArray
import org.w3c.dom.HTMLInputElement
import org.w3c.files.File

// Compose рисует на холсте и своего выбора файла не имеет, поэтому берём обычный <input type="file">
@Composable
internal actual fun rememberFilePicker(onPick: (PickedFile) -> Unit): () -> Unit = {
    val input = document.createElement("input") as HTMLInputElement
    input.type = "file"
    // Лишь подсказка для окна выбора: пользователь может переключить её на «Все файлы»
    input.accept = TrackFormat.entries.joinToString(",") { ".${it.extension}" }
    input.addEventListener("change") { input.files?.item(0)?.let { onPick(it.toPickedFile()) } }
    input.click()
}

private fun File.toPickedFile() = PickedFile(
    name = name,
    sizeBytes = size.toDouble().toLong(),
    readBytes = { Int8Array(readArrayBuffer(this).await()).toByteArray() },
)

// В библиотеке kotlinx-browser этого метода нет, хотя браузеры его поддерживают
private fun readArrayBuffer(file: File): Promise<ArrayBuffer> = js("file.arrayBuffer()")
