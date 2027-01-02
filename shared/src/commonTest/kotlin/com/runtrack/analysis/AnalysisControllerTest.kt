package com.runtrack.analysis

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.analysis.TrainingAnalysis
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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlinx.datetime.LocalDate

class AnalysisControllerTest {
    private val gateway = FakeGateway()
    private val controller = AnalysisController(gateway)
    private val state get() = controller.state.value
    private val workout = Workout("1", LocalDate(2026, 12, 29), WorkoutType.EASY, 5_000, 1_500)
    private val key = AnalysisKey(
        AnalysisRequest(AnalysisSubject.OneWorkout("1"), Language.RUSSIAN, DistanceUnit.KILOMETERS),
        listOf(workout),
    )

    @Test
    fun buttonAppearsOnlyWhenServerHasAi() = runTest {
        gateway.available = GatewayResult.Failure(AppError.AnalysisNotConfigured)
        controller.check()
        assertFalse(state.isAvailable)

        gateway.available = GatewayResult.Success(Unit)
        controller.check()
        assertTrue(state.isAvailable)

        // Пропавшая связь ещё не значит, что ИИ выключили
        gateway.available = GatewayResult.Failure(AppError.NoConnection)
        controller.check()
        assertTrue(state.isAvailable)
    }

    @Test
    fun answerDisappearsWhenDiaryOrLanguageChanges() = runTest {
        controller.explain(key)
        assertEquals(AnalysisStatus.Ready(gateway.analysis), state.answers[key])

        assertNull(state.answers[key.copy(diary = listOf(workout.copy(durationSec = 1_600)))])
        assertNull(state.answers[key.copy(request = key.request.copy(language = Language.ENGLISH))])
    }

    @Test
    fun failureCanBeRetried() = runTest {
        gateway.failure = AppError.AnalysisUnreliable
        controller.explain(key)
        assertEquals(AnalysisStatus.Failed(AppError.AnalysisUnreliable), state.answers[key])

        gateway.failure = null
        controller.explain(key)
        assertEquals(AnalysisStatus.Ready(gateway.analysis), state.answers[key])
    }

    @Test
    fun secondQuestionWaitsAndCancelledOneIsForgotten() = runTest {
        gateway.gate = CompletableDeferred()
        val first = launch { controller.explain(key) }
        yield()
        assertTrue(state.isBusy)

        controller.explain(key.copy(diary = emptyList()))
        assertEquals(1, gateway.requests)

        first.cancel()
        yield()
        assertFalse(state.isBusy)
        assertNull(state.answers[key])
    }

    private class FakeGateway : AnalysisGateway {
        val analysis = TrainingAnalysis("Хорошо", "Ровно", "Ничего")
        var available: GatewayResult<Unit> = GatewayResult.Success(Unit)
        var failure: AppError? = null
        var gate: CompletableDeferred<Unit>? = null
        var requests = 0

        override suspend fun checkAvailable() = available

        override suspend fun explain(request: AnalysisRequest): GatewayResult<TrainingAnalysis> {
            requests++
            gate?.await()
            return failure?.let { GatewayResult.Failure(it) } ?: GatewayResult.Success(analysis)
        }
    }
}
