package com.runtrack.server.gpx

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.ImportedRun
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.measureTime

class GpxReaderTest {

    @Test
    fun readsRun() {
        val expected = ImportedRun(Instant.parse("2026-12-20T08:00:00Z"), distanceMeters = 1001, durationSec = 300)

        assertEquals(GpxImportResult.Success(expected), importGpx(gpx().encodeToByteArray()))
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

    @Test
    fun rejectsOtherFileTypes() {
        val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13)
        val exe = "MZ".encodeToByteArray() + ByteArray(512)
        val zip = ByteArrayOutputStream().also { out ->
            ZipOutputStream(out).use {
                it.putNextEntry(ZipEntry("run.gpx"))
                it.write(gpx().encodeToByteArray())
            }
        }.toByteArray()
        val files = mapOf(
            "png" to png,
            "exe" to exe,
            "zip" to zip,
            "пустой" to ByteArray(0),
            "html" to "<html><script>alert(1)</script></html>".encodeToByteArray(),
            "svg" to """<svg xmlns="http://www.w3.org/2000/svg" onload="alert(1)"/>""".encodeToByteArray(),
            "только имя gpx" to "<gpx/>".encodeToByteArray(),
            "exe после gpx" to gpx().encodeToByteArray() + exe,
            "gpx после exe" to exe + gpx().encodeToByteArray(),
            "оборванный" to gpx().dropLast(20).encodeToByteArray(),
        )

        files.forEach { (name, bytes) -> assertIs<GpxImportResult.Failure>(importGpx(bytes), name) }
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
        assertReason("нет времени", gpx().replace(Regex("<time>.*?</time>"), ""))
        assertReason("неверное время", gpx().replace("2026-12-20T08:05:00Z", "вчера"))
        assertReason("координаты", gpx().replace("55.759", "NaN"))
        assertReason("координаты", gpx().replace("55.759", "95"))
        assertReason("несколько тренировок", gpx(beforeTrack = "<trk></trk>"))
        assertReason("нет записи", gpx().replace(Regex("<trk>.*</trk>", RegexOption.DOT_MATCHES_ALL), ""))
    }

    private fun assertReason(expected: String, text: String) =
        assertContains(assertIs<GpxImportResult.Failure>(import(text)).reason, expected)

    private fun import(text: String) = importGpx(text.encodeToByteArray())
}

/** Километр за пять минут. */
internal fun gpx(beforeTrack: String = "", insidePoint: String = ""): String = """
    <gpx xmlns="http://www.topografix.com/GPX/1/1" version="1.1" creator="test">$beforeTrack<trk><trkseg>
      <trkpt lat="55.750" lon="37.610"><ele>150</ele><time>2026-12-20T08:00:00Z</time>$insidePoint</trkpt>
      <trkpt lat="55.759" lon="37.610"><ele>151</ele><time>2026-12-20T08:05:00Z</time></trkpt>
    </trkseg></trk></gpx>
""".trimIndent()
