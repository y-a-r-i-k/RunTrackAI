package com.runtrack.server.gpx

import com.runtrack.domain.gpx.TrackPoint
import com.runtrack.domain.gpx.TrackSegment
import com.runtrack.domain.gpx.summarizeTotals
import com.runtrack.domain.model.GeoPoint
import com.runtrack.error.AppError
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * Разбирает FIT, двоичный формат спортивных часов. Как и с GPX, имени файла не верим:
 * проверяем подпись, длину и контрольную сумму, поэтому переименованный .exe не пройдёт.
 *
 * Итоги берём готовыми из записи session: часы сами вычли паузы, и числа совпадут с тем, что видел бегун.
 * К тому же так читаются пробежки на дорожке, где координат нет. Сами точки нужны только рейтингам.
 *
 * Формат: https://developer.garmin.com/fit/articles/fit-protocol/fit_protocol.html
 */
fun importFit(bytes: ByteArray): TrackFile {
    val content = fitRecords(bytes)?.let { readContent(it) } ?: return TrackFile.failed(AppError.NotFit)
    val messages = content.messages

    // Тот же формат используют для планов, маршрутов и настроек часов
    if (messages.none { it.number == FILE_ID && it.fields[FILE_TYPE] == ACTIVITY_FILE }) {
        return TrackFile.failed(AppError.GpxNoRun)
    }
    val sessions = messages.filter { it.number == SESSION }
    // У триатлона в одном файле несколько видов спорта
    if (sessions.size > 1) return TrackFile.failed(AppError.GpxSeveralTracks)
    val session = sessions.singleOrNull()?.fields ?: return TrackFile.failed(AppError.GpxNoRun)

    // Велосипед в горку едет со скоростью бегуна, по темпу его не отличить. Зато часы записали вид спорта
    val sport = session[SPORT]
    if (sport != null && sport != SPORT_GENERIC && sport != SPORT_RUNNING) return TrackFile.failed(AppError.NotRunning)

    val startedAt = session[START_TIME] ?: return TrackFile.failed(AppError.GpxWrongDate)
    // Маленькое число значит, что часы не знали даты и считали секунды от включения
    if (startedAt < MIN_DATE_TIME) return TrackFile.failed(AppError.GpxWrongDate)

    val totals = summarizeTotals(
        startedAt = FIT_EPOCH + startedAt.seconds,
        distanceMeters = (session[TOTAL_DISTANCE] ?: 0) / 100.0,
        duration = (session[TOTAL_TIMER_TIME] ?: 0).milliseconds,
    )
    return TrackFile(totals, listOf(TrackSegment(content.points)))
}

// Номера из таблицы Profile, которую публикует Garmin
private const val FILE_ID = 0
private const val FILE_TYPE = 0
private const val ACTIVITY_FILE = 4L

private const val SESSION = 18
private const val START_TIME = 2
private const val SPORT = 5
private const val TOTAL_TIMER_TIME = 8
private const val TOTAL_DISTANCE = 9

/** Точка записи: одна в секунду или реже. */
private const val RECORD = 20
private const val LATITUDE = 0
private const val LONGITUDE = 1

/** Есть в записях любого вида. */
private const val TIMESTAMP = 253

private const val SPORT_GENERIC = 0L
private const val SPORT_RUNNING = 1L

/** Время в FIT это секунды от этой даты. */
private val FIT_EPOCH = Instant.parse("1989-12-31T00:00:00Z")
private const val MIN_DATE_TIME = 0x10000000L

private const val CRC_SIZE = 2
private val SIGNATURE = ".FIT".encodeToByteArray()

/** Возвращает часть файла с записями или null, если это не FIT, он повреждён или к нему что-то дописано. */
private fun fitRecords(bytes: ByteArray): ByteBuffer? {
    // Заголовок бывает двух размеров: старый в 12 байт и нынешний в 14
    val headerSize = bytes.firstOrNull()?.toInt()
    if (headerSize != 12 && headerSize != 14) return null
    if (bytes.size < headerSize + CRC_SIZE) return null

    val file = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    if (!bytes.copyOfRange(8, 12).contentEquals(SIGNATURE)) return null
    // Длина обязана совпасть точно: так заметим и оборванный файл, и данные, приклеенные в конец
    val dataSize = file.getInt(4).toUInt().toLong()
    if (headerSize + dataSize + CRC_SIZE != bytes.size.toLong()) return null

    val dataEnd = bytes.size - CRC_SIZE
    if (file.getShort(dataEnd).toUShort().toInt() != fitCrc(bytes, dataEnd)) return null
    return file.position(headerSize).limit(dataEnd)
}

/** Контрольная сумма CRC-16: если в файле изменился хоть один байт, она не сойдётся. */
internal fun fitCrc(bytes: ByteArray, length: Int): Int {
    var crc = 0
    for (index in 0 until length) {
        crc = crc xor (bytes[index].toInt() and 0xFF)
        repeat(8) { crc = if (crc and 1 != 0) (crc shr 1) xor 0xA001 else crc shr 1 }
    }
    return crc
}

/** Даже в триатлоне нужных записей меньше десятка. Предел защищает от файла из миллионов пустых. */
private const val MAX_MESSAGES = 100

/** Двое суток по точке в секунду, дольше пробежку мы всё равно не примем. */
private const val MAX_POINTS = 48 * 60 * 60

/** Коды типов enum и uint8. */
private val ONE_BYTE_TYPES = setOf(0x00, 0x02)
private const val UINT32 = 0x86

/** Координаты: целое число, в котором весь круг это 2 в степени 32. */
private const val SINT32 = 0x85
private const val DEGREES_PER_UNIT = 360.0 / (1L shl 32)

private class FitField(val number: Int, val size: Int, val baseType: Int)

/** Описание записи: какие в ней поля и сколько байт занимают. В FIT оно идёт раньше самих данных. */
private class FitDefinition(val message: Int, val order: ByteOrder, val fields: List<FitField>, developerBytes: Int) {
    val size = fields.sumOf { it.size } + developerBytes
}

private class FitMessage(val number: Int, val fields: Map<Int, Long>)

private class FitContent(val messages: List<FitMessage>, val points: List<TrackPoint>)

/**
 * Собирает записи file_id и session и точки с координатами, остальное пропускает.
 * null, если записи не сходятся с описаниями.
 */
private fun readContent(data: ByteBuffer): FitContent? {
    // Номер описания занимает 4 бита, поэтому их не больше 16 и память файл не раздует
    val definitions = arrayOfNulls<FitDefinition>(16)
    val messages = mutableListOf<FitMessage>()
    val points = mutableListOf<TrackPoint>()
    var pointCount = 0
    var lastTime: Long? = null

    while (data.hasRemaining()) {
        val header = data.readByte()
        val isCompressed = header and 0x80 != 0
        if (!isCompressed && header and 0x40 != 0) {
            definitions[header and 0x0F] = data.readDefinition(hasDeveloperFields = header and 0x20 != 0) ?: return null
            continue
        }
        // Короткий заголовок хранит ещё и время, поэтому на номер описания в нём осталось 2 бита
        val definition = definitions[if (isCompressed) header shr 5 and 0x03 else header and 0x0F] ?: return null
        if (data.remaining() < definition.size) return null

        val end = data.position() + definition.size
        when (definition.message) {
            FILE_ID, SESSION -> {
                if (messages.size == MAX_MESSAGES) return null
                messages += FitMessage(definition.message, data.readFields(definition))
            }
            RECORD -> {
                if (++pointCount > MAX_POINTS) return null
                val fields = data.readFields(definition)
                lastTime = fields[TIMESTAMP] ?: if (isCompressed) lastTime?.withLowBits(header and 0x1F) else null
                trackPoint(fields, lastTime)?.let { points += it }
            }
        }
        data.position(end)
    }
    return FitContent(messages, points)
}

/** Короткий заголовок хранит только 5 младших битов времени. Если они стали меньше прежних, счётчик прошёл полный круг. */
private fun Long.withLowBits(bits: Int): Long {
    val time = (this and 0x1FL.inv()) + bits
    return if (time < this) time + 0x20 else time
}

/** null, если часы в этот момент ещё не нашли спутники. */
private fun trackPoint(fields: Map<Int, Long>, time: Long?): TrackPoint? {
    val latitude = (fields[LATITUDE] ?: return null) * DEGREES_PER_UNIT
    val longitude = (fields[LONGITUDE] ?: return null) * DEGREES_PER_UNIT
    if (time == null || latitude !in -90.0..90.0) return null
    return TrackPoint(GeoPoint(latitude, longitude), FIT_EPOCH + time.seconds)
}

private fun ByteBuffer.readDefinition(hasDeveloperFields: Boolean): FitDefinition? {
    if (remaining() < 5) return null
    readByte() // зарезервирован
    val order = if (readByte() == 1) ByteOrder.BIG_ENDIAN else ByteOrder.LITTLE_ENDIAN
    val message = order(order).short.toUShort().toInt()

    val fieldCount = readByte()
    if (remaining() < fieldCount * 3) return null
    val fields = List(fieldCount) { FitField(number = readByte(), size = readByte(), baseType = readByte()) }

    // Поля сторонних приложений для часов. Нам они не нужны, но их длину надо знать, чтобы пропустить
    var developerBytes = 0
    if (hasDeveloperFields) {
        if (!hasRemaining()) return null
        val developerFieldCount = readByte()
        if (remaining() < developerFieldCount * 3) return null
        repeat(developerFieldCount) {
            readByte() // номер поля
            developerBytes += readByte()
            readByte() // номер приложения
        }
    }
    return FitDefinition(message, order, fields, developerBytes)
}

/** Все нужные нам поля занимают 1 байт (enum, а библиотека Garmin пишет uint8) или 4. Остальные пропускаем. */
private fun ByteBuffer.readFields(definition: FitDefinition): Map<Int, Long> = buildMap {
    order(definition.order)
    definition.fields.forEach { field ->
        val next = position() + field.size
        when {
            // Самое большое число своего типа в FIT значит «нет данных»
            field.baseType in ONE_BYTE_TYPES && field.size == 1 -> readByte().takeIf { it != 0xFF }?.let { put(field.number, it.toLong()) }
            field.baseType == UINT32 && field.size == 4 -> int.toUInt().takeIf { it != UInt.MAX_VALUE }?.let { put(field.number, it.toLong()) }
            field.baseType == SINT32 && field.size == 4 -> int.takeIf { it != Int.MAX_VALUE }?.let { put(field.number, it.toLong()) }
        }
        position(next)
    }
}

/** В Kotlin байт со знаком, а в FIT без: 0xFF должно быть 255, а не -1. */
private fun ByteBuffer.readByte(): Int = get().toInt() and 0xFF
