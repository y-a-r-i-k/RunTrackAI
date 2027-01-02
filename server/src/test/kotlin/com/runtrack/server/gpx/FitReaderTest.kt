package com.runtrack.server.gpx

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.ImportedRun
import com.runtrack.domain.model.GeoPoint
import com.runtrack.error.AppError
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.measureTime

class FitReaderTest {
    private val start = Instant.parse("2026-12-20T08:00:00Z")

    /** Файлы созданы официальной библиотекой Garmin, а не нами: иначе одна ошибка сидела бы и в разборе, и в тесте. */
    @Test
    fun readsFilesMadeByGarminSdk() {
        // В записи есть десятиминутная пауза, во время она не входит
        val expected = GpxImportResult.Success(ImportedRun(start, distanceMeters = 1002, durationSec = 300))

        assertEquals(expected, importFit(fitFile("run.fit")).result)
        assertEquals(expected, importFit(fitFile("treadmill.fit")).result)
        assertEquals(GpxImportResult.Failure(AppError.NotRunning), importFit(fitFile("cycling.fit")).result)
    }

    @Test
    fun readsEveryVariantOfTheFormat() {
        val expected = GpxImportResult.Success(ImportedRun(start, distanceMeters = 10_000, durationSec = 3000))

        assertEquals(expected, importFit(fit()).result)
        assertEquals(expected, importFit(fit(headerSize = 12)).result)
        assertEquals(expected, importFit(fit(order = ByteOrder.BIG_ENDIAN)).result)
        // Короткий заголовок: старший бит и номер описания 1 в битах 5 и 6
        assertEquals(expected, importFit(fit(sessionHeader = 0x80 or (1 shl 5) or 7)).result)
        // Часть приложений вид спорта не указывает
        assertEquals(expected, importFit(fit(sport = 0)).result)
        assertEquals(expected, importFit(fit(sport = 0xFF)).result)
    }

    @Test
    fun readsPointsForLeaderboard() {
        val points = importFit(fit(withPoints = true)).segments.flatMap { it.points }

        assertEquals(listOf(0, 20, 40).map { start + it.seconds }, points.map { it.time })
        points.forEach { assertEquals(GeoPoint(45.0, -45.0), it.position) }
        assertEquals(points, importFit(fit(withPoints = true, order = ByteOrder.BIG_ENDIAN)).segments.flatMap { it.points })
        assertTrue(importFit(fitFile("treadmill.fit")).segments.all { it.points.isEmpty() })
    }

    /** Точки из файла официальной библиотеки: их длина должна сойтись с итогом, который записали часы. */
    @Test
    fun pointsAgreeWithTotalsOfWatch() {
        val track = importFit(fitFile("run.fit")).segments

        assertEquals(1002.0, track.sumOf { it.distanceMeters }, absoluteTolerance = 20.0)
    }

    @Test
    fun explainsWhatIsWrong() {
        assertReason(AppError.GpxNoRun, fit(fileType = 5)) // план тренировки, а не запись
        assertReason(AppError.GpxNoRun, fit(sessions = 0))
        assertReason(AppError.GpxSeveralTracks, fit(sessions = 2))
        assertReason(AppError.NotRunning, fit(sport = 2))
        assertReason(AppError.GpxWrongDate, fit(startTime = 100))
        assertReason(AppError.GpxWrongDate, fit(startTime = -1)) // «нет данных»
        assertReason(AppError.GpxWrongDate, fit(startTime = -2)) // 2126 год
        assertReason(AppError.GpxNoMovement, fit(distanceCm = 0))
        assertReason(AppError.GpxNoMovement, fit(distanceCm = -1))
        assertReason(AppError.GpxNoMovement, fit(timerMs = -1))
        assertReason(AppError.GpxTooLong, fit(timerMs = -2))
        assertReason(AppError.GpxTooFar, fit(distanceCm = -2))
        assertReason(AppError.GpxTooFast, fit(timerMs = 600_000))
    }

    /** Файлы переименованы в .fit, поэтому сервер судит о них только по содержимому. */
    @Test
    fun rejectsOtherFileTypes() {
        val signatures = mapOf(
            "png" to "89504E470D0A1A0A", "jpg" to "FFD8FFE000104A464946", "gif" to "474946383961",
            "exe" to "4D5A9000", "elf" to "7F454C46", "class" to "CAFEBABE", "wasm" to "0061736D",
            "zip" to "504B0304", "pdf" to "255044462D312E37", "gz" to "1F8B08", "mp4" to "0000001866747970",
            // Первые байты как у FIT, а дальше пусто
            "только заголовок fit" to "0E10D907000000002E464954",
        ).mapValues { (_, hex) -> hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray() + ByteArray(256) }
        val exe = signatures.getValue("exe")
        val others = mapOf(
            "пустой" to ByteArray(0),
            "один байт" to byteArrayOf(14),
            "gpx" to gpx().encodeToByteArray(),
            "html" to "<script>alert(1)</script>".encodeToByteArray(),
            "exe после fit" to fit() + exe,
            "fit после exe" to exe + fit(),
            "два fit подряд" to fit() + fit(),
            "без подписи" to fit().also { it[8] = 'X'.code.toByte() },
        )

        (signatures + others).forEach { (name, bytes) ->
            assertEquals(GpxImportResult.Failure(AppError.NotFit), importFit(bytes).result, name)
        }
    }

    @Test
    fun cutOrChangedFileIsRejected() {
        val original = fitFile("run.fit")
        original.indices.forEach { assertIs<GpxImportResult.Failure>(importFit(original.copyOf(it)).result, "Обрезан до $it") }
        original.indices.forEach { index ->
            val damaged = original.copyOf().also { it[index] = (it[index] + 1).toByte() }
            assertIs<GpxImportResult.Failure>(importFit(damaged).result, "Изменён байт $index")
        }
    }

    /** Злоумышленник пересчитает контрольную сумму, поэтому и за ней разбор обязан не падать. */
    @Test
    fun damagedRecordsNeverCrash() {
        val random = Random(42)
        val original = fitFile("run.fit")
        repeat(5_000) {
            val damaged = original.copyOf()
            repeat(3) { damaged[random.nextInt(14, damaged.size - 2)] = random.nextInt().toByte() }
            importFit(damaged.withCrc())
        }
        repeat(2_000) {
            importFit(fitOf(random.nextBytes(random.nextInt(0, 500))))
        }
    }

    @Test
    fun hugeFileOfTinyRecordsIsRejectedQuickly() {
        // Описание session без полей и миллионы записей по одному байту
        val empty = byteArrayOf(0x40, 0, 0, 18, 0, 0) + ByteArray(10_000_000)
        // 255 полей нулевой длины: каждая запись тоже занимает один байт
        val zeroFields = byteArrayOf(0x40, 0, 0, 20, 0, 0xFF.toByte()) + ByteArray(255 * 3) + ByteArray(10_000_000)

        val elapsed = measureTime {
            assertIs<GpxImportResult.Failure>(importFit(fitOf(empty)).result)
            assertIs<GpxImportResult.Failure>(importFit(fitOf(zeroFields)).result)
        }
        assertTrue(elapsed < 5.seconds, "Разбор занял $elapsed")
    }

    private fun assertReason(expected: AppError, file: ByteArray) =
        assertEquals(GpxImportResult.Failure(expected), importFit(file).result)
}

internal fun fitFile(name: String): ByteArray =
    checkNotNull(FitReaderTest::class.java.getResourceAsStream("/fit/$name")).use { it.readBytes() }

/** Собирает маленький FIT: 10 км за 50 минут. Отрицательные числа это большие беззнаковые, -1 значит «нет данных». */
private fun fit(
    headerSize: Int = 14,
    order: ByteOrder = ByteOrder.LITTLE_ENDIAN,
    fileType: Int = 4,
    sessions: Int = 1,
    sessionHeader: Int = 1,
    sport: Int = 1,
    startTime: Int = 1_166_688_000, // 2026-12-20T08:00:00Z в секундах от 1989-12-31
    distanceCm: Int = 1_000_000,
    timerMs: Int = 3_000_000,
    withPoints: Boolean = false,
): ByteArray {
    val data = ByteBuffer.allocate(1_000).order(order)
    fun define(local: Int, message: Int, vararg fields: Int) {
        data.put((0x40 or local).toByte()).put(0).put(if (order == ByteOrder.BIG_ENDIAN) 1 else 0)
        data.putShort(message.toShort()).put((fields.size / 3).toByte())
        fields.forEach { data.put(it.toByte()) }
    }
    // Номер поля, размер, тип: 0x00 это enum, 0x86 это uint32
    define(0, 0, 0, 1, 0x00)
    data.put(0).put(fileType.toByte())
    define(1, 18, 2, 4, 0x86, 5, 1, 0x00, 8, 4, 0x86, 9, 4, 0x86)
    repeat(sessions) {
        data.put(sessionHeader.toByte()).putInt(startTime).put(sport.toByte()).putInt(timerMs).putInt(distanceCm)
    }
    if (withPoints) {
        // 0x85 это int32. 45 градусов это восьмая часть круга, то есть 2 в степени 29
        define(2, 20, 253, 4, 0x86, 0, 4, 0x85, 1, 4, 0x85)
        data.put(2).putInt(startTime).putInt(1 shl 29).putInt(-(1 shl 29))
        // Спутники потеряны: вместо координат «нет данных»
        data.put(2).putInt(startTime + 10).putInt(Int.MAX_VALUE).putInt(Int.MAX_VALUE)
        // Короткие заголовки: время только в младших пяти битах, во второй раз они прошли полный круг
        define(3, 20, 0, 4, 0x85, 1, 4, 0x85)
        listOf(20, 40).forEach { seconds ->
            data.put((0x80 or (3 shl 5) or (startTime + seconds and 0x1F)).toByte()).putInt(1 shl 29).putInt(-(1 shl 29))
        }
    }
    return fitOf(data.array().copyOf(data.position()), headerSize)
}

/** Добавляет к записям верный заголовок и контрольную сумму. */
private fun fitOf(data: ByteArray, headerSize: Int = 14): ByteArray =
    ByteBuffer.allocate(headerSize + data.size + 2).order(ByteOrder.LITTLE_ENDIAN)
        .put(headerSize.toByte()).put(0x20).putShort(2100).putInt(data.size).put(".FIT".encodeToByteArray())
        .position(headerSize).put(data)
        .array().withCrc()

private fun ByteArray.withCrc(): ByteArray = also {
    ByteBuffer.wrap(it).order(ByteOrder.LITTLE_ENDIAN).putShort(size - 2, fitCrc(it, size - 2).toShort())
}
