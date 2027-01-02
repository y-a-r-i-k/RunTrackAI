package com.runtrack.diary

import com.runtrack.domain.ai.AiNote
import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.ImportedRun
import com.runtrack.domain.gpx.MAX_GPX_BYTES
import com.runtrack.domain.gpx.PickedFile
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.plan.PlannedSeries
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.domain.plan.comparePlan
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class DiaryControllerTest {
    private val gateway = InMemoryGateway()
    private val controller = DiaryController(gateway, language = { Language.RUSSIAN }, unit = { DistanceUnit.KILOMETERS })

    @Test
    fun parsedWorkoutIsSavedOnlyAfterConfirmation() = runTest {
        controller.onTextChange("6x200 по 29, отдых 2 мин")
        controller.parse()

        val draft = assertNotNull(controller.state.value.draft)
        assertEquals(emptyList(), gateway.saved)

        controller.saveDraft()
        assertEquals(DiaryState(workouts = listOf(draft.source)), controller.state.value)
        assertEquals(listOf(draft.source), gateway.saved)
    }

    @Test
    fun notUnderstoodPhraseShowsReason() = runTest {
        controller.onTextChange("привет")
        controller.parse()

        assertNull(controller.state.value.draft)
        assertNotNull(controller.state.value.error)
    }

    @Test
    fun draftRemembersThatAiReadThePhrase() = runTest {
        val note = AiNote(unusedNumbers = listOf("150"))
        val server = object : WorkoutGateway by gateway {
            override suspend fun parse(text: String, language: Language) =
                assertIs<ParseResult.Success>(gateway.parse(text, language)).copy(aiNote = note)
        }
        val controller = DiaryController(server, language = { Language.RUSSIAN }, unit = { DistanceUnit.KILOMETERS })
        controller.onTextChange("6x200 по 29")
        controller.parse()

        assertEquals(note, controller.state.value.draft?.aiNote)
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
        assertEquals(5000, assertNotNull(controller.state.value.draft).source.distanceMeters)
        assertEquals(emptyList(), gateway.saved)

        controller.changeDraft { it.copy(type = WorkoutType.TEMPO) }
        controller.saveDraft()
        assertEquals(WorkoutType.TEMPO, gateway.saved.single().type)
    }

    @Test
    fun fitIsSentAsFit() = runTest {
        controller.importFile(PickedFile("Morning_Run.FIT", sizeBytes = 3) { ByteArray(3) })

        assertNotNull(controller.state.value.draft)
        assertEquals(TrackFormat.FIT, gateway.lastFormat)
    }

    /** Облачный диск на Android может не назвать размер или назвать его неверно. */
    @Test
    fun tooLargeFileIsNotSentEvenIfSizeIsUnknown() = runTest {
        listOf(null, 3L).forEach { size ->
            controller.importFile(PickedFile("run.fit", size) { ByteArray(MAX_GPX_BYTES + 1) })
            assertEquals(AppError.FileTooLarge, controller.state.value.error)
        }
        assertEquals(0, gateway.importedFiles)

        controller.importFile(PickedFile("run.fit", sizeBytes = null) { ByteArray(3) })
        assertEquals(1, gateway.importedFiles)
    }

    @Test
    fun unsuitableFileIsNotEvenRead() = runTest {
        val otherNames = listOf(
            "photo.png", "photo.jpg", "virus.exe", "setup.msi", "run.bat", "script.js", "page.html", "image.svg",
            "archive.zip", "run.gpx.gz", "app.apk", "report.pdf", "table.xlsx", "track.xml", "track.tcx", "run.fit.exe", "run.fit.zip",
            "run.gpx.exe", "run.gpx ", "run.gpx.", "rungpx", "gpx", "",
        )
        val files = otherNames.map { name -> PickedFile(name, sizeBytes = 3) { error("Файл прочитан") } } +
            PickedFile("run.gpx", sizeBytes = MAX_GPX_BYTES + 1L) { error("Файл прочитан") }
        files.forEach { file ->
            controller.importFile(file)

            assertNull(controller.state.value.draft, file.name)
            // Причина именно в имени или размере, а не в сбое чтения
            assertNotEquals(AppError.FileUnreadable, assertNotNull(controller.state.value.error))
        }
        assertEquals(0, gateway.importedFiles)
    }

    @Test
    fun unreadableFileShowsReason() = runTest {
        controller.importFile(PickedFile("run.gpx", sizeBytes = 3) { error("Файл удалён") })

        assertEquals(AppError.FileUnreadable, controller.state.value.error)
        assertEquals(false, controller.state.value.isBusy)
    }

    @Test
    fun editedWorkoutKeepsIdAndPlace() = runTest {
        saveThreeWorkouts()
        val (newest, middle, oldest) = controller.state.value.workouts

        controller.onTextChange("недописанная фраза")
        controller.edit(middle)
        controller.changeDraft { it.copy(feeling = 1, distance = "7,5") }
        controller.saveDraft()

        val corrected = middle.copy(feeling = 1, distanceMeters = 7_500)
        assertEquals(listOf(newest, corrected, oldest), controller.state.value.workouts)
        assertEquals(corrected, gateway.saved.last())
        assertEquals("недописанная фраза", controller.state.value.text)

        // Новая дата переносит тренировку по списку
        controller.edit(corrected)
        controller.changeDraft { it.copy(date = "01.01.2020") }
        controller.saveDraft()
        assertEquals(listOf(newest.id, oldest.id, middle.id), controller.state.value.workouts.map { it.id })
    }

    @Test
    fun invalidFormIsNotSent() = runTest {
        controller.onTextChange("10 км за 55 минут")
        controller.parse()
        controller.changeDraft { it.copy(duration = "5:") }
        controller.saveDraft()

        assertEquals(emptyList(), gateway.saved)
        assertNotNull(controller.state.value.draft)
    }

    @Test
    fun deletedWorkoutDisappearsTogetherWithItsForm() = runTest {
        saveThreeWorkouts()
        val (first, second, third) = controller.state.value.workouts

        controller.edit(second)
        controller.delete(first)
        assertEquals(second, controller.state.value.draft?.source)

        controller.delete(second)
        assertEquals(listOf(third), controller.state.value.workouts)
        assertNull(controller.state.value.draft)
    }

    @Test
    fun failedDeleteKeepsWorkout() = runTest {
        saveThreeWorkouts()
        val before = controller.state.value.workouts
        gateway.isOnline = false
        controller.delete(before.first())

        assertEquals(before, controller.state.value.workouts)
        assertNotNull(controller.state.value.error)
    }

    @Test
    fun resultIsComparedWithPlanAndSavedWithIt() = runTest {
        val plan = WorkoutPlan("8 × 200", listOf(PlannedSeries(8, 200, 90)))
        controller.startResult(plan)
        controller.onTextChange("сделал 6 по 30, тяжело")
        controller.parse()
        assertEquals(6, controller.state.value.draft?.source?.comparePlan()?.distances?.single()?.doneReps)

        controller.saveDraft()
        val saved = gateway.saved.single()
        assertEquals(plan, saved.plan)
        assertEquals(2, saved.feeling)
        // Следующая фраза к этому плану уже не относится
        assertEquals(DiaryState(workouts = listOf(saved)), controller.state.value)

        controller.edit(saved)
        controller.changeDraft { it.copy(feeling = 3) }
        controller.saveDraft()
        assertEquals(saved.copy(feeling = 3), gateway.saved.last())
    }

    @Test
    fun resultWithoutSegmentsOrTooLongIsRefused() = runTest {
        controller.startResult(WorkoutPlan("8 × 200", listOf(PlannedSeries(8, 200))))
        listOf("10 км за 55 минут", "6 по 200", "6 по 30 " + "а".repeat(492)).forEach {
            controller.onTextChange(it)
            controller.parse()
            assertNull(controller.state.value.draft, it)
            assertNotNull(controller.state.value.error, it)
        }

        // Без плана та же фраза снова обычная пробежка
        controller.cancelResult()
        controller.onTextChange("10 км за 55 минут")
        controller.parse()
        assertNull(assertNotNull(controller.state.value.draft).source.plan)
    }

    private suspend fun saveThreeWorkouts() = listOf("5 км за 30:00", "6 км за 36:00", "7 км за 42:00").forEach {
        controller.onTextChange(it)
        controller.parse()
        controller.saveDraft()
    }

    private fun DiaryController.changeDraft(change: (WorkoutForm) -> WorkoutForm) =
        onDraftChange(change(assertNotNull(state.value.draft)))

    /** Сервер в памяти: порт позволяет проверить логику без сети. */
    private class InMemoryGateway : WorkoutGateway, WorkoutParser by FakeWorkoutParser() {
        val saved = mutableListOf<Workout>()
        var isOnline = true
        var importedFiles = 0
        var lastFormat: TrackFormat? = null

        override suspend fun importTrack(format: TrackFormat, bytes: ByteArray): GpxImportResult {
            importedFiles++
            lastFormat = format
            return GpxImportResult.Success(
                ImportedRun(Instant.parse("2026-12-20T08:00:00Z"), distanceMeters = 5000, durationSec = 1500),
            )
        }

        override suspend fun loadAll() = GatewayResult.Success(saved.toList())

        override suspend fun save(workout: Workout): GatewayResult<Workout> {
            if (!isOnline) return GatewayResult.Failure(AppError.NoConnection)
            saved += workout
            return GatewayResult.Success(workout)
        }

        override suspend fun delete(id: String): GatewayResult<Unit> =
            if (isOnline) GatewayResult.Success(Unit) else GatewayResult.Failure(AppError.NoConnection)
    }
}
