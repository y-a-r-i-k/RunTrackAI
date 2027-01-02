package com.runtrack.server.analysis

import com.runtrack.analysis.AnalysisRequest
import com.runtrack.analysis.AnalysisSubject
import com.runtrack.diary.GatewayResult
import com.runtrack.domain.analysis.TrainingAnalyst
import com.runtrack.domain.analysis.TrainingFacts
import com.runtrack.domain.analysis.weekFacts
import com.runtrack.domain.analysis.workoutFacts
import com.runtrack.domain.model.Workout
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.server.auth.userId
import com.runtrack.server.repository.WorkoutRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.ratelimit.RateLimitConfig
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlin.time.Duration.Companion.minutes

private val ANALYSIS_LIMIT = RateLimitName("analysis")

/** Видеокарта на сервере одна, и один человек не должен занять её надолго. */
fun RateLimitConfig.limitAnalysis() {
    register(ANALYSIS_LIMIT) {
        rateLimiter(limit = 10, refillPeriod = 1.minutes)
        requestKey { call -> call.userId() }
    }
}

/** Подключается внутри authenticate { }. [analyst] равен null, если ИИ на сервере не включён. */
fun Route.analysisRoutes(analyst: TrainingAnalyst?, workouts: WorkoutRepository) {
    route("/analysis") {
        // Экран спрашивает заранее, чтобы не показывать кнопку, которая не сработает
        get("/status") {
            if (analyst == null) call.respondFailure(AppError.AnalysisNotConfigured) else call.respond(HttpStatusCode.NoContent)
        }

        rateLimit(ANALYSIS_LIMIT) {
            post {
                val request = call.receive<AnalysisRequest>()
                if (analyst == null) return@post call.respondFailure(AppError.AnalysisNotConfigured)
                // Дневник берём из базы, а не из запроса: там только тренировки этого бегуна
                val facts = request.findFacts(workouts.findAll(call.userId()))
                    ?: return@post call.respondFailure(AppError.WorkoutNotFound)
                when (val result = analyst.explain(facts, request.language)) {
                    is GatewayResult.Success -> call.respond(result.value)
                    is GatewayResult.Failure -> call.respondFailure(result.reason)
                }
            }
        }
    }
}

/** null, если такой тренировки нет или на этой неделе не бегали. */
private fun AnalysisRequest.findFacts(diary: List<Workout>): TrainingFacts? = when (val subject = subject) {
    is AnalysisSubject.OneWorkout -> diary.find { it.id == subject.id }?.let { workoutFacts(it, diary, unit) }
    is AnalysisSubject.Week -> weekFacts(subject.day, subject.today, diary, unit)
}

private suspend fun ApplicationCall.respondFailure(reason: AppError) {
    val status = when (reason) {
        AppError.WorkoutNotFound -> HttpStatusCode.NotFound
        // Модель ответила, но показывать такой ответ нельзя
        AppError.AnalysisUnreliable -> HttpStatusCode.BadGateway
        else -> HttpStatusCode.ServiceUnavailable
    }
    respond(status, ErrorResponse(reason))
}
