package com.runtrack.domain.gpx

/**
 * Единственный список форматов, которые мы умеем импортировать. Им пользуются и клиент, и сервер.
 * Всё, чего здесь нет, отклоняется: перечислить разрешённое надёжнее, чем угадать всё опасное.
 */
enum class TrackFormat(val extension: String, val contentType: String) {
    GPX(extension = "gpx", contentType = "application/gpx+xml");

    companion object {
        fun fromExtension(extension: String): TrackFormat? =
            entries.find { it.extension.equals(extension, ignoreCase = true) }

        /** Смотрим только на последнее расширение: «run.gpx.exe» это .exe. */
        fun fromFileName(name: String): TrackFormat? = fromExtension(name.substringAfterLast('.', missingDelimiterValue = ""))
    }
}

/** Общий ответ и для клиента, и для сервера. */
fun unsupportedFormatReason(supported: Collection<TrackFormat> = TrackFormat.entries): String =
    if (supported.isEmpty()) "Импорт файлов отключён" else "Можно загрузить только файл ${supported.joinToString { ".${it.extension}" }}"
