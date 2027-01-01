package com.runtrack.server.gpx

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.gpx.TrackSegment
import com.runtrack.error.AppError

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
fun importTrack(format: TrackFormat, bytes: ByteArray): TrackFile = when (format) {
    TrackFormat.GPX -> importGpx(bytes)
    TrackFormat.FIT -> importFit(bytes)
}

/** Что прочитали из файла. [segments] не покидают сервер: клиенту уходят только итоги. */
class TrackFile(
    val result: GpxImportResult,
    /** Пусто, если в записи нет координат, например после бега на дорожке. */
    val segments: List<TrackSegment> = emptyList(),
) {
    companion object {
        fun failed(reason: AppError) = TrackFile(GpxImportResult.Failure(reason))
    }
}
