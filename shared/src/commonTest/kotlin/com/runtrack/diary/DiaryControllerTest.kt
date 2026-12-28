package com.runtrack.diary

import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.model.Workout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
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

    /** Сервер в памяти: порт позволяет проверить логику без сети. */
    private class InMemoryGateway : WorkoutGateway, WorkoutParser by FakeWorkoutParser() {
        val saved = mutableListOf<Workout>()
        var isOnline = true

        override suspend fun loadAll() = GatewayResult.Success(saved.toList())

        override suspend fun save(workout: Workout): GatewayResult<Workout> {
            if (!isOnline) return GatewayResult.Failure("нет сети")
            saved += workout
            return GatewayResult.Success(workout)
        }
    }
}
