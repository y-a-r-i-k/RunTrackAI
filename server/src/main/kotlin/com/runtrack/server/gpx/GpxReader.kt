package com.runtrack.server.gpx

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.TrackPoint
import com.runtrack.domain.gpx.TrackSegment
import com.runtrack.domain.gpx.summarizeTrack
import com.runtrack.domain.model.GeoPoint
import com.runtrack.error.AppError
import java.io.ByteArrayInputStream
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import javax.xml.stream.XMLStreamException
import javax.xml.stream.XMLStreamReader
import kotlin.time.Instant

/**
 * Разбирает GPX. Файлу не верим: имя и Content-Type легко подделать, поэтому тип определяем
 * по содержимому. PNG или .exe, переименованный в .gpx, не пройдёт, потому что это не XML.
 * Сам файл нигде не сохраняется, из него берутся только числа.
 */
fun importGpx(bytes: ByteArray): GpxImportResult =
    try {
        summarizeTrack(readSegments(bytes))
    } catch (e: InvalidGpxException) {
        GpxImportResult.Failure(e.reason)
    } catch (_: XMLStreamException) {
        GpxImportResult.Failure(AppError.NotGpx)
    }

private val GPX_NAMESPACES = setOf("http://www.topografix.com/GPX/1/1", "http://www.topografix.com/GPX/1/0")

/** В настоящем GPX вложенность не больше десятка. Предел защищает от файла из миллиона вложенных тегов. */
private const val MAX_DEPTH = 32

/** Не выходит за пределы этого файла: наружу уходит GpxImportResult. */
private class InvalidGpxException(val reason: AppError) : Exception(reason.toString())

/**
 * XML умеет подставлять в текст другие файлы и адреса (XXE) и раздувать пару строк до гигабайтов
 * («billion laughs»). Обе атаки описываются в DTD, а GPX она не нужна, поэтому выключаем её целиком.
 */
private val xmlFactory: XMLInputFactory = XMLInputFactory.newDefaultFactory().apply {
    setProperty(XMLInputFactory.SUPPORT_DTD, false)
    setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false)
}

private fun readSegments(bytes: ByteArray): List<TrackSegment> {
    val xml = xmlFactory.createXMLStreamReader(ByteArrayInputStream(bytes))
    // Путь от корня до текущего тега: <time> есть и у точки, и у всего файла, различаем их по месту
    val path = ArrayDeque<String>()
    val segments = mutableListOf<TrackSegment>()
    var points = mutableListOf<TrackPoint>()
    var position: GeoPoint? = null
    var time: Instant? = null
    var tracks = 0

    // Читаем до самого конца: так заметим и данные, дописанные после </gpx>
    while (xml.hasNext()) {
        when (xml.next()) {
            XMLStreamConstants.DTD -> throw InvalidGpxException(AppError.NotGpx)

            XMLStreamConstants.START_ELEMENT -> {
                if (path.isEmpty()) xml.requireGpxRoot()
                // Теги расширений производителей не должны сойти за настоящие
                path.addLast(if (xml.namespaceURI in GPX_NAMESPACES) xml.localName else "?")
                if (path.size > MAX_DEPTH) throw InvalidGpxException(AppError.NotGpx)

                when (path.toList()) {
                    TRACK -> if (++tracks > 1) {
                        throw InvalidGpxException(AppError.GpxSeveralTracks)
                    }
                    SEGMENT -> points = mutableListOf()
                    POINT -> {
                        position = xml.readPosition()
                        time = null
                    }
                    POINT_TIME -> {
                        time = xml.readTime()
                        // elementText уже дочитал до закрывающего тега
                        path.removeLast()
                    }
                }
            }

            XMLStreamConstants.END_ELEMENT -> {
                when (path.toList()) {
                    POINT -> points += TrackPoint(
                        position = position ?: throw InvalidGpxException(AppError.NotGpx),
                        time = time ?: throw InvalidGpxException(AppError.GpxNoTime),
                    )
                    SEGMENT -> segments += TrackSegment(points)
                }
                path.removeLast()
            }
        }
    }
    return segments
}

private val TRACK = listOf("gpx", "trk")
private val SEGMENT = TRACK + "trkseg"
private val POINT = SEGMENT + "trkpt"
private val POINT_TIME = POINT + "time"

private fun XMLStreamReader.requireGpxRoot() {
    if (localName != "gpx" || namespaceURI !in GPX_NAMESPACES) throw InvalidGpxException(AppError.NotGpx)
}

private fun XMLStreamReader.readPosition(): GeoPoint {
    val latitude = getAttributeValue(null, "lat")?.toDoubleOrNull()
    val longitude = getAttributeValue(null, "lon")?.toDoubleOrNull()
    // NaN тоже не пройдёт: он не входит ни в какой диапазон
    if (latitude == null || longitude == null || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) {
        throw InvalidGpxException(AppError.GpxWrongPosition)
    }
    return GeoPoint(latitude, longitude)
}

private fun XMLStreamReader.readTime(): Instant =
    Instant.parseOrNull(elementText.trim()) ?: throw InvalidGpxException(AppError.GpxWrongTime)
