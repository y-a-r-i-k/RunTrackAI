package com.runtrack.server.gpx

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.ImportedRun
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.error.AppError
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.measureTime

class GpxReaderTest {

    @Test
    fun readsRun() {
        val expected = ImportedRun(Instant.parse("2026-12-20T08:00:00Z"), distanceMeters = 1001, durationSec = 300)

        assertEquals(GpxImportResult.Success(expected), importGpx(gpx().encodeToByteArray()).result)
        // Старая версия формата и файл с меткой порядка байтов в начале
        assertEquals(GpxImportResult.Success(expected), import(gpx().replace("GPX/1/1", "GPX/1/0")))
        assertEquals(GpxImportResult.Success(expected), import("\uFEFF" + gpx()))
    }

    @Test
    fun ignoresTimeAndPointsOutsideTheTrack() {
        val extra = """<metadata><time>2001-01-01T00:00:00Z</time></metadata><wpt lat="1" lon="1"/>"""
        val heartRate = """<extensions><x:time xmlns:x="urn:watch">нет</x:time></extensions>"""

        assertEquals(import(gpx()), import(gpx(beforeTrack = extra, insidePoint = heartRate)))
    }

    /** Файлы переименованы в .gpx, поэтому сервер судит о них только по содержимому. */
    @Test
    fun rejectsOtherFileTypes() {
        val signatures = mapOf(
            "png" to "89504E470D0A1A0A", "jpg" to "FFD8FFE000104A464946", "gif" to "474946383961",
            "webp" to "524946460000000057454250", "bmp" to "424D", "ico" to "00000100",
            "exe" to "4D5A9000", "elf" to "7F454C46", "macho" to "CFFAEDFE", "class" to "CAFEBABE", "wasm" to "0061736D",
            "pdf" to "255044462D312E37", "doc" to "D0CF11E0A1B11AE1", "sqlite" to "53514C69746520666F726D61742033",
            "rar" to "526172211A07", "7z" to "377ABCAF271C", "gz" to "1F8B08", "bz2" to "425A68", "xz" to "FD377A585A00",
            "mp3" to "494433", "mp4" to "0000001866747970", "ogg" to "4F676753", "fit" to "0E10D907000000002E464954",
        ).mapValues { (_, hex) -> hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray() + ByteArray(256) }

        // docx, xlsx, apk и jar это тоже zip
        val zip = ByteArrayOutputStream().also { out ->
            ZipOutputStream(out).use {
                it.putNextEntry(ZipEntry("run.gpx"))
                it.write(gpx().encodeToByteArray())
            }
        }.toByteArray()
        val texts = mapOf(
            "пустой" to "",
            "txt" to "просто текст",
            "json" to """{"type":"gpx"}""",
            "csv" to "lat,lon,time",
            "sh" to "#!/bin/sh\nrm -rf /",
            "bat" to "@echo off",
            "js" to "alert(1)",
            "html" to "<html><script>alert(1)</script></html>",
            "svg" to """<svg xmlns="http://www.w3.org/2000/svg" onload="alert(1)"/>""",
            "kml" to """<kml xmlns="http://www.opengis.net/kml/2.2"/>""",
            "tcx" to """<TrainingCenterDatabase xmlns="http://www.garmin.com/xmlschemas/TrainingCenterDatabase/v2"/>""",
            "gpx без пространства имён" to "<gpx/>",
            "gpx с чужим пространством имён" to gpx().replace("http://www.topografix.com/GPX/1/1", "urn:other"),
            "оборванный gpx" to gpx().dropLast(20),
        ).mapValues { it.value.encodeToByteArray() }
        val exe = signatures.getValue("exe")
        val glued = mapOf(
            "exe после gpx" to gpx().encodeToByteArray() + exe,
            "gpx после exe" to exe + gpx().encodeToByteArray(),
        )

        (signatures + texts + glued + ("zip" to zip)).forEach { (name, bytes) ->
            assertIs<GpxImportResult.Failure>(importGpx(bytes).result, name)
        }
    }

    /** Все форматы в мире не перечислить, поэтому проверяем и случайные байты. Зерно постоянное: тест повторяем. */
    @Test
    fun randomBytesAreRejectedWithoutCrash() {
        val random = Random(42)
        repeat(1_000) { attempt ->
            assertIs<GpxImportResult.Failure>(importGpx(random.nextBytes(random.nextInt(1, 2_000))).result, "Файл $attempt")
        }
    }

    /** Портим настоящий файл: разбор обязан ответить успехом или отказом, но не упасть. */
    @Test
    fun damagedGpxNeverCrashes() {
        val random = Random(42)
        val original = gpx().encodeToByteArray()
        repeat(1_000) {
            val damaged = original.copyOf()
            repeat(3) { damaged[random.nextInt(damaged.size)] = random.nextInt().toByte() }
            importGpx(damaged)
        }
    }

    @Test
    fun settingChoosesOnlyFromFormatsWeCanCheck() {
        assertEquals(setOf(TrackFormat.GPX, TrackFormat.FIT), importFormats(emptyMap()))
        assertEquals(setOf(TrackFormat.GPX), importFormats(mapOf("IMPORT_FORMATS" to " GPX, ")))
        assertEquals(emptySet(), importFormats(mapOf("IMPORT_FORMATS" to "")))
        listOf("exe", "gpx,png", "*", ".gpx").forEach {
            assertFailsWith<IllegalStateException>(it) { importFormats(mapOf("IMPORT_FORMATS" to it)) }
        }
    }

    @Test
    fun externalEntityIsNotRead() {
        val secret = File.createTempFile("secret", ".txt").apply {
            writeText("2026-12-20T08:00:00Z")
            deleteOnExit()
        }
        // Если бы сервер подставил файл вместо &x;, время прочиталось бы и импорт прошёл бы
        val attack = """<!DOCTYPE gpx [<!ENTITY x SYSTEM "${secret.toURI()}">]>""" +
            gpx().replaceFirst("2026-12-20T08:00:00Z", "&x;")

        assertIs<GpxImportResult.Failure>(import(attack))
    }

    @Test
    fun entityBombIsRejectedQuickly() {
        val entities = (1..30).joinToString("") { """<!ENTITY a$it "${"&a${it - 1};".repeat(10)}">""" }
        val bomb = """<!DOCTYPE gpx [<!ENTITY a0 "ha">$entities]>""" + gpx(beforeTrack = "<name>&a30;</name>")

        val elapsed = measureTime { assertIs<GpxImportResult.Failure>(import(bomb)) }
        assertTrue(elapsed < 5.seconds, "Разбор занял $elapsed")
    }

    @Test
    fun rejectsDeepNesting() {
        assertIs<GpxImportResult.Failure>(import(gpx(beforeTrack = "<a>".repeat(100_000) + "</a>".repeat(100_000))))
    }

    @Test
    fun explainsWhatIsWrong() {
        assertReason(AppError.GpxNoTime, gpx().replace(Regex("<time>.*?</time>"), ""))
        assertReason(AppError.GpxWrongTime, gpx().replace("2026-12-20T08:05:00Z", "вчера"))
        assertReason(AppError.GpxWrongPosition, gpx().replace("55.759", "NaN"))
        assertReason(AppError.GpxWrongPosition, gpx().replace("55.759", "95"))
        assertReason(AppError.GpxSeveralTracks, gpx(beforeTrack = "<trk></trk>"))
        assertReason(AppError.GpxNoRun, gpx().replace(Regex("<trk>.*</trk>", RegexOption.DOT_MATCHES_ALL), ""))
    }

    private fun assertReason(expected: AppError, text: String) =
        assertEquals(GpxImportResult.Failure(expected), import(text))

    private fun import(text: String) = importGpx(text.encodeToByteArray()).result
}

/** Километр за пять минут. */
internal fun gpx(beforeTrack: String = "", insidePoint: String = ""): String = """
    <gpx xmlns="http://www.topografix.com/GPX/1/1" version="1.1" creator="test">$beforeTrack<trk><trkseg>
      <trkpt lat="55.750" lon="37.610"><ele>150</ele><time>2026-12-20T08:00:00Z</time>$insidePoint</trkpt>
      <trkpt lat="55.759" lon="37.610"><ele>151</ele><time>2026-12-20T08:05:00Z</time></trkpt>
    </trkseg></trk></gpx>
""".trimIndent()
