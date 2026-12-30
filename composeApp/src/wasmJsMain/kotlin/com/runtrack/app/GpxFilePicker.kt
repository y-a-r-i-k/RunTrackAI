// Вызов функций JavaScript из Kotlin/Wasm пока помечен как экспериментальный
@file:OptIn(ExperimentalWasmJsInterop::class)

package com.runtrack.app

import com.runtrack.domain.gpx.PickedFile
import com.runtrack.domain.gpx.TrackFormat
import kotlin.coroutines.resume
import kotlin.js.Promise
import kotlinx.browser.document
import kotlinx.coroutines.await
import kotlinx.coroutines.suspendCancellableCoroutine
import org.khronos.webgl.ArrayBuffer
import org.khronos.webgl.Int8Array
import org.khronos.webgl.toByteArray
import org.w3c.dom.HTMLInputElement
import org.w3c.files.File

/** Открывает окно выбора файла в браузере. Возвращает null, если пользователь его закрыл. */
internal suspend fun pickGpxFile(): PickedFile? {
    val file = pickFile(accept = TrackFormat.entries.joinToString(",") { ".${it.extension}" }) ?: return null
    return PickedFile(
        name = file.name,
        sizeBytes = file.size.toDouble().toLong(),
        readBytes = { Int8Array(readArrayBuffer(file).await()).toByteArray() },
    )
}

// Compose рисует на холсте и своего выбора файла не имеет, поэтому берём обычный <input type="file">
private suspend fun pickFile(accept: String): File? = suspendCancellableCoroutine { continuation ->
    val input = document.createElement("input") as HTMLInputElement
    input.type = "file"
    // Лишь подсказка для окна выбора: пользователь может переключить её на «Все файлы»
    input.accept = accept
    input.addEventListener("change") { continuation.resume(input.files?.item(0)) }
    input.addEventListener("cancel") { continuation.resume(null) }
    input.click()
}

// В библиотеке kotlinx-browser этого метода нет, хотя браузеры его поддерживают
private fun readArrayBuffer(file: File): Promise<ArrayBuffer> = js("file.arrayBuffer()")
