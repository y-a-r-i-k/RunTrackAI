package com.runtrack.app.export

import androidx.compose.runtime.Composable

internal enum class ExportFormat(val extension: String, val mimeType: String) {
    CSV("csv", "text/csv"),
    HTML("html", "text/html"),
}

/**
 * Возвращает функцию, которая сохраняет файл с заданным именем: браузер скачивает его сам, Android сначала спрашивает место.
 *
 * [content] вызывается перед самой записью, а не при нажатии: пока открыто окно Android, приложение могут перезапустить,
 * и готовый текст пропал бы. null значит, что записывать нечего.
 */
@Composable
internal expect fun rememberFileSaver(
    format: ExportFormat,
    content: suspend () -> String?,
    onFailure: () -> Unit,
): (fileName: String) -> Unit
