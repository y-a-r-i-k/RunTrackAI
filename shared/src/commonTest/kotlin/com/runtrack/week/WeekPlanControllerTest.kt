package com.runtrack.week

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.week.PlannedWorkout
import com.runtrack.domain.week.weekOf
import com.runtrack.error.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class WeekPlanControllerTest {
    private val today = LocalDate(2026, 12, 31)
    private val tomorrow = LocalDate(2027, 1, 1)
    private val template = WorkoutTemplate(
        "easy", "Лёгкий бег", "", TemplateCategory.EASY_RUN, TemplateLevel.ANY, listOf(TemplateStep("Бег", 1800, StepUnit.SECONDS)),
    )
    private val gateway = FakeGateway()
    private val controller = WeekPlanController(gateway, today = { today })
    private val workouts get() = controller.state.value.workouts

    @Test
    fun planIsUnknownUntilLoaded() = runTest {
        gateway.failure = AppError.NoConnection
        controller.refresh()
        assertNull(controller.state.value.plan)
        assertEquals(AppError.NoConnection, controller.state.value.error)

        gateway.failure = null
        controller.refresh()
        assertEquals(WeekPlanState(weekOf(today), emptyList()), controller.state.value)
    }

    @Test
    fun addsMarksMovesAndRemoves() = runTest {
        controller.refresh()
        controller.add(template, today)
        controller.add(template, today)
        val (first, second) = workouts.orEmpty()
        assertEquals(PlannedWorkout(first.id, today, "easy", "Лёгкий бег"), first)
        assertTrue(first.id != second.id)

        controller.setDone(first, true)
        val done = first.copy(isDone = true)
        assertEquals(listOf(done, second), workouts)

        // На завтра переезжает без отметки, и поставить её там нельзя, а место в списке прежнее
        controller.move(done, tomorrow)
        val moved = first.copy(date = tomorrow)
        assertEquals(listOf(moved, second), workouts)
        controller.setDone(moved, true)
        assertEquals(listOf(moved, second), workouts)

        controller.remove(moved)
        assertEquals(listOf(second), workouts)
    }

    @Test
    fun otherWeekReplacesPlan() = runTest {
        controller.refresh()
        controller.add(template, today)
        gateway.failure = AppError.NoConnection

        controller.showWeek(LocalDate(2027, 1, 6))

        // Тренировки прошлой недели не остаются под новыми датами, даже если новые не загрузились
        assertEquals(WeekPlanState(weekOf(LocalDate(2027, 1, 4)), null, AppError.NoConnection), controller.state.value)
        assertEquals(LocalDate(2027, 1, 4), gateway.loadedWeek)
    }

    @Test
    fun failedChangeKeepsPlan() = runTest {
        controller.refresh()
        controller.add(template, today)
        val planned = workouts.orEmpty().single()
        gateway.failure = AppError.TooManyPlanned

        controller.add(template, today)
        controller.setDone(planned, true)
        controller.remove(planned)

        assertEquals(WeekPlanState(weekOf(today), listOf(planned), AppError.TooManyPlanned), controller.state.value)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun secondTapDoesNotAddTwice() = runTest {
        val answer = CompletableDeferred<Unit>()
        gateway.wait = answer
        launch { controller.add(template, today) }
        runCurrent()

        controller.add(template, today)
        assertEquals(1, gateway.requests)
        answer.complete(Unit)
    }

    private class FakeGateway : WeekPlanGateway {
        var failure: AppError? = null
        var wait: CompletableDeferred<Unit>? = null
        var requests = 0
        var loadedWeek: LocalDate? = null

        override suspend fun loadWeek(date: LocalDate): GatewayResult<List<PlannedWorkout>> {
            loadedWeek = date
            return answer(emptyList())
        }

        override suspend fun save(workout: PlannedWorkout) = answer(workout)
        override suspend fun delete(id: String) = answer(Unit)

        private suspend fun <T> answer(value: T): GatewayResult<T> {
            requests++
            wait?.await()
            return failure?.let { GatewayResult.Failure(it) } ?: GatewayResult.Success(value)
        }
    }
}
