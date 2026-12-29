package com.runtrack.domain.gpx

/** 10 МБ: запись марафона с точкой на каждую секунду занимает около 4 МБ. Одно ограничение на клиент и сервер. */
const val MAX_GPX_BYTES = 10 * 1024 * 1024

/**
 * Файл, выбранный пользователем. Содержимое читается отдельно, по запросу:
 * сначала проверяем имя и размер, чтобы не загружать в память гигабайтный файл.
 */
class PickedFile(
    val name: String,
    val sizeBytes: Long,
    val readBytes: suspend () -> ByteArray,
)
