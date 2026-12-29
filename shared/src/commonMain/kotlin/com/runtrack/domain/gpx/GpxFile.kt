package com.runtrack.domain.gpx

/** 10 МБ: запись марафона с точкой на каждую секунду занимает около 4 МБ. Одно ограничение на клиент и сервер. */
const val MAX_GPX_BYTES = 10 * 1024 * 1024

const val GPX_CONTENT_TYPE = "application/gpx+xml"

/**
 * Файл, выбранный пользователем. Содержимое читается отдельно, по запросу:
 * сначала проверяем имя и размер, чтобы не загружать в память гигабайтный файл.
 */
class PickedFile(
    val name: String,
    val sizeBytes: Long,
    val readBytes: suspend () -> ByteArray,
)

/**
 * Быстрая проверка до отправки. Возвращает причину отказа или null.
 * Это только удобство: переименованный файл она пропустит, поэтому содержимое проверяет сервер.
 */
fun PickedFile.rejectionReason(): String? = when {
    !name.endsWith(".gpx", ignoreCase = true) -> "Можно загрузить только файл .gpx"
    sizeBytes > MAX_GPX_BYTES -> GPX_TOO_LARGE
    else -> null
}

const val GPX_TOO_LARGE = "Файл больше 10 МБ"
