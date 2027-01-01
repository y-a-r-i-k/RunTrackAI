// Вызов функций JavaScript из Kotlin/Wasm пока помечен как экспериментальный
@file:OptIn(ExperimentalWasmJsInterop::class)

package com.runtrack.app.export

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.launch
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.url.URL
import org.w3c.files.Blob
import org.w3c.files.BlobPropertyBag

/** Сколько ждать, прежде чем освободить память: некоторые браузеры читают файл не сразу после нажатия. */
private const val RELEASE_DELAY_MS = 60_000

@Composable
internal actual fun rememberFileSaver(
    format: ExportFormat,
    content: suspend () -> String?,
    onFailure: () -> Unit,
): (fileName: String) -> Unit {
    val scope = rememberCoroutineScope()
    return { fileName ->
        scope.launch {
            val text = content()
            if (text == null) onFailure() else download(fileName, format, text)
        }
    }
}

/** Прямой команды «скачать» у страницы нет, поэтому нажимаем на невидимую ссылку с готовым файлом. */
private fun download(fileName: String, format: ExportFormat, text: String) {
    val parts = JsArray<JsAny?>()
    parts[0] = text.toJsString()
    val url = URL.createObjectURL(Blob(parts, BlobPropertyBag(type = "${format.mimeType};charset=utf-8")))
    val link = document.createElement("a") as HTMLAnchorElement
    link.href = url
    link.download = fileName
    link.click()
    window.setTimeout({ URL.revokeObjectURL(url); null }, RELEASE_DELAY_MS)
}
