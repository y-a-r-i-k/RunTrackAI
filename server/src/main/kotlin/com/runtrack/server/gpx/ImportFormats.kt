package com.runtrack.server.gpx

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.TrackFormat

/**
 * Какие форматы принимает сервер, решает переменная IMPORT_FORMATS, например «gpx,fit». Без неё разрешены все.
 * Настройка выбирает только из TrackFormat, то есть из того, что мы умеем проверять по содержимому.
 * Написать в ней «exe» и так открыть загрузку нельзя: сервер просто не запустится.
 */
fun importFormats(env: Map<String, String>): Set<TrackFormat> =
    (env["IMPORT_FORMATS"] ?: TrackFormat.entries.joinToString(",") { it.extension })
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { name ->
            TrackFormat.fromExtension(name)
                ?: error("Неизвестный формат в IMPORT_FORMATS: $name. Допустимо: ${TrackFormat.entries.joinToString { it.extension }}")
        }
        .toSet()

/** when без else: новый формат не скомпилируется, пока для него не написан разбор с проверкой содержимого. */
fun importTrack(format: TrackFormat, bytes: ByteArray): GpxImportResult = when (format) {
    TrackFormat.GPX -> importGpx(bytes)
    TrackFormat.FIT -> importFit(bytes)
}
