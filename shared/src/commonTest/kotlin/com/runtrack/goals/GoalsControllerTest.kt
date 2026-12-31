package com.runtrack.goals

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.error.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

class GoalsControllerTest {
    private val week = Goal(GoalPeriod.WEEK, 30_000)
    private val month = Goal(GoalPeriod.MONTH, 120_000)
    private val gateway = FakeGateway()
    private val controller = GoalsController(gateway)

    @Test
    fun goalsAreUnknownUntilLoaded() = runTest {
        gateway.failure = AppError.NoConnection
        controller.refresh()
        assertNull(controller.state.value.goals)
        assertEquals(AppError.NoConnection, controller.state.value.error)

        gateway.failure = null
        controller.refresh()
        assertEquals(GoalsState(goals = emptyList()), controller.state.value)
    }

    @Test
    fun newGoalReplacesOnlyItsPeriod() = runTest {
        assertTrue(controller.save(week))
        assertTrue(controller.save(month))
        assertTrue(controller.save(week.copy(distanceMeters = 40_000)))
        assertEquals(setOf(month, week.copy(distanceMeters = 40_000)), controller.state.value.goals?.toSet())

        assertTrue(controller.delete(GoalPeriod.WEEK))
        assertEquals(listOf(month), controller.state.value.goals)
    }

    @Test
    fun failedSaveKeepsOldGoal() = runTest {
        controller.save(week)
        gateway.failure = AppError.NoConnection

        assertFalse(controller.save(week.copy(distanceMeters = 40_000)))
        assertFalse(controller.delete(GoalPeriod.WEEK))
        assertEquals(GoalsState(listOf(week), AppError.NoConnection), controller.state.value)

        controller.dismissError()
        assertNull(controller.state.value.error)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun secondTapDoesNotSendSecondRequest() = runTest {
        val answer = CompletableDeferred<Unit>()
        gateway.wait = answer
        launch { controller.save(week) }
        runCurrent()

        assertFalse(controller.save(week))
        assertEquals(1, gateway.requests)
        answer.complete(Unit)
    }

    private class FakeGateway : GoalGateway {
        var failure: AppError? = null
        var wait: CompletableDeferred<Unit>? = null
        var requests = 0

        override suspend fun loadGoals() = answer(emptyList<Goal>())
        override suspend fun save(goal: Goal) = answer(goal)
        override suspend fun delete(period: GoalPeriod) = answer(Unit)

        private suspend fun <T> answer(value: T): GatewayResult<T> {
            requests++
            wait?.await()
            return failure?.let { GatewayResult.Failure(it) } ?: GatewayResult.Success(value)
        }
    }
}
