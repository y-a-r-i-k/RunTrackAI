package com.runtrack.diary

import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.ImportedRun
import com.runtrack.domain.gpx.MAX_GPX_BYTES
import com.runtrack.domain.gpx.PickedFile
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class DiaryControllerTest {
    private val gateway = InMemoryGateway()
    private val controller = DiaryController(gateway)

    @Test
    fun parsedWorkoutIsSavedOnlyAfterConfirmation() = runTest {
        controller.onTextChange("6x200 по 29, отдых 2 мин")
        controller.parse()

        val draft = assertNotNull(controller.state.value.draft)
        assertEquals(emptyList(), gateway.saved)

        controller.saveDraft()
        assertEquals(DiaryState(workouts = listOf(draft)), controller.state.value)
        assertEquals(listOf(draft), gateway.saved)
    }

    @Test
    fun notUnderstoodPhraseShowsReason() = runTest {
        controller.onTextChange("привет")
        controller.parse()

        assertNull(controller.state.value.draft)
        assertNotNull(controller.state.value.error)
    }

    @Test
    fun failedSaveKeepsDraft() = runTest {
        controller.onTextChange("6x200 по 29")
        controller.parse()
        gateway.isOnline = false
        controller.saveDraft()

        assertNotNull(controller.state.value.draft)
        assertNotNull(controller.state.value.error)
    }

    @Test
    fun editingTextRemovesOldDraft() = runTest {
        controller.onTextChange("6x200 по 29")
        controller.parse()
        controller.onTextChange("6x200 по 30")

        assertNull(controller.state.value.draft)
    }

    @Test
    fun newestWorkoutOfTheDayIsFirst() = runTest {
        listOf("6x200 по 29", "5x400 по 80").forEach { phrase ->
            controller.onTextChange(phrase)
            controller.parse()
            controller.saveDraft()
        }

        assertEquals(listOf(2000, 1200), controller.state.value.workouts.map { it.distanceMeters })
    }

    @Test
    fun importedRunIsSavedWithChosenType() = runTest {
        controller.importFile(PickedFile("Run.GPX", sizeBytes = 3) { ByteArray(3) })
        assertEquals(5000, assertNotNull(controller.state.value.draft).distanceMeters)
        assertEquals(emptyList(), gateway.saved)

        controller.onDraftTypeChange(WorkoutType.TEMPO)
        controller.saveDraft()
        assertEquals(WorkoutType.TEMPO, gateway.saved.single().type)
    }

    @Test
    fun unsuitableFileIsNotEvenRead() = runTest {
        val otherNames = listOf(
            "photo.png", "photo.jpg", "virus.exe", "setup.msi", "run.bat", "script.js", "page.html", "image.svg",
            "archive.zip", "run.gpx.gz", "app.apk", "report.pdf", "table.xlsx", "track.xml", "track.fit", "track.tcx",
            "run.gpx.exe", "run.gpx ", "run.gpx.", "rungpx", "gpx", "",
        )
        val files = otherNames.map { name -> PickedFile(name, sizeBytes = 3) { error("Файл прочитан") } } +
            PickedFile("run.gpx", sizeBytes = MAX_GPX_BYTES + 1L) { error("Файл прочитан") }
        files.forEach { file ->
            controller.importFile(file)

            assertNull(controller.state.value.draft, file.name)
            // Причина именно в имени или размере, а не в сбое чтения
            assertNotEquals("Не получилось прочитать файл", assertNotNull(controller.state.value.error))
        }
        assertEquals(0, gateway.importedFiles)
    }

    @Test
    fun unreadableFileShowsReason() = runTest {
        controller.importFile(PickedFile("run.gpx", sizeBytes = 3) { error("Файл удалён") })

        assertEquals("Не получилось прочитать файл", controller.state.value.error)
        assertEquals(false, controller.state.value.isBusy)
    }

    /** Сервер в памяти: порт позволяет проверить логику без сети. */
    private class InMemoryGateway : WorkoutGateway, WorkoutParser by FakeWorkoutParser() {
        val saved = mutableListOf<Workout>()
        var isOnline = true
        var importedFiles = 0

        override suspend fun importTrack(format: TrackFormat, bytes: ByteArray): GpxImportResult {
            importedFiles++
            return GpxImportResult.Success(
                ImportedRun(Instant.parse("2026-12-20T08:00:00Z"), distanceMeters = 5000, durationSec = 1500),
            )
        }

        override suspend fun loadAll() = GatewayResult.Success(saved.toList())

        override suspend fun save(workout: Workout): GatewayResult<Workout> {
            if (!isOnline) return GatewayResult.Failure("нет сети")
            saved += workout
            return GatewayResult.Success(workout)
        }
    }
}
