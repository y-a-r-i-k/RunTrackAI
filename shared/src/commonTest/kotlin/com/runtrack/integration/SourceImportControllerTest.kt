package com.runtrack.integration

import com.runtrack.diary.DiaryController
import com.runtrack.diary.GatewayResult
import com.runtrack.diary.WorkoutGateway
import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.integration.RecordedRun
import com.runtrack.domain.integration.SourceProblem
import com.runtrack.domain.integration.SourceResult
import com.runtrack.domain.integration.WorkoutSource
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

class SourceImportControllerTest {
    private val now = Instant.parse("2026-12-31T12:00:00Z")
    private val gateway = Server()
    private val diary = DiaryController(gateway, language = { Language.RUSSIAN }, unit = { DistanceUnit.KILOMETERS }, timeZone = TimeZone.UTC)
    private val source = Phone()
    private val controller = SourceImportController(source, diary, "runner@example.com", TimeZone.UTC, now = { now })

    private fun run(id: String, daysAgo: Int, meters: Double = 5000.0) =
        RecordedRun(id, now - daysAgo.days, now - daysAgo.days + 30.minutes, distanceMeters = meters)

    private fun newRuns() = controller.state.value.newRuns(diary.state.value.workouts)

    @Test
    fun onlySelectedRunsAreSaved() = runTest {
        source.result = SourceResult.Success(listOf(run("a", 1), run("b", 2), run("c", 3)))
        controller.load()
        assertEquals(now - 30.days, source.lastSince)
        assertEquals(emptyList(), gateway.saved.values.toList())

        val unwanted = newRuns()[1]
        controller.toggle(unwanted.id)
        controller.addSelected()

        assertEquals(2, gateway.saved.size)
        assertEquals(2, diary.state.value.workouts.size)
        assertEquals(listOf(unwanted), newRuns())
    }

    /** Иначе повторное сохранение стёрло бы правку, сделанную на другом устройстве. */
    @Test
    fun runAlreadyInDiaryIsNotOfferedAgain() = runTest {
        source.result = SourceResult.Success(listOf(run("a", 1)))
        controller.load()
        controller.addSelected()
        val saved = gateway.saved.values.single()
        gateway.saved[saved.id] = saved.copy(type = WorkoutType.RACE, distanceMeters = 9000)

        controller.load()
        assertEquals(emptyList(), newRuns())
        controller.addSelected()
        assertEquals(WorkoutType.RACE, gateway.saved.values.single().type)
    }

    @Test
    fun nothingIsOfferedWhileDiaryIsUnknown() = runTest {
        source.result = SourceResult.Success(listOf(run("a", 1)))
        gateway.isOnline = false
        controller.load()

        assertNull(controller.state.value.found)
        assertEquals(AppError.NoConnection, diary.state.value.error)
    }

    @Test
    fun runSimilarToWrittenOneIsNotSelected() = runTest {
        gateway.saved["file"] = Workout("file", LocalDate(2026, 12, 30), WorkoutType.EASY, 5040, 1790)
        source.result = SourceResult.Success(listOf(run("a", 1), run("b", 2)))
        controller.load()

        assertEquals(2, newRuns().size)
        assertEquals(setOf(newRuns()[1].id), controller.state.value.selectedIds)
    }

    @Test
    fun failedSaveKeepsRunsInTheList() = runTest {
        source.result = SourceResult.Success(listOf(run("a", 1), run("b", 2)))
        controller.load()
        gateway.failAfter = 1
        assertFalse(controller.addSelected())

        assertEquals(1, newRuns().size)
        assertEquals(AppError.NoConnection, diary.state.value.error)

        gateway.failAfter = null
        assertTrue(controller.addSelected())
        assertEquals(emptyList(), newRuns())
        assertEquals(2, gateway.saved.size)
    }

    @Test
    fun problemIsShownAndDisappearsAfterSuccess() = runTest {
        source.result = SourceResult.Failure(SourceProblem.NO_ACCESS)
        controller.load()
        assertEquals(SourceProblem.NO_ACCESS, controller.state.value.problem)

        source.result = SourceResult.Success(emptyList())
        controller.load()
        assertNull(controller.state.value.problem)
    }

    private class Phone : WorkoutSource {
        var result: SourceResult = SourceResult.Success(emptyList())
        var lastSince: Instant? = null

        override suspend fun loadRuns(since: Instant): SourceResult {
            lastSince = since
            return result
        }
    }

    private class Server : WorkoutGateway, WorkoutParser by FakeWorkoutParser() {
        val saved = mutableMapOf<String, Workout>()
        var isOnline = true
        var failAfter: Int? = null

        override suspend fun loadAll(): GatewayResult<List<Workout>> =
            if (isOnline) GatewayResult.Success(saved.values.toList()) else GatewayResult.Failure(AppError.NoConnection)

        override suspend fun save(workout: Workout): GatewayResult<Workout> {
            if (saved.size == failAfter) return GatewayResult.Failure(AppError.NoConnection)
            saved[workout.id] = workout
            return GatewayResult.Success(workout)
        }

        override suspend fun delete(id: String): GatewayResult<Unit> = GatewayResult.Success(Unit)

        override suspend fun importTrack(format: TrackFormat, bytes: ByteArray): GpxImportResult =
            GpxImportResult.Failure(AppError.NotGpx)
    }
}
