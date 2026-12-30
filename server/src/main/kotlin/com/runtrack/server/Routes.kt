package com.runtrack.server

import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.model.Workout
import com.runtrack.network.ErrorResponse
import com.runtrack.network.ParseRequest
import com.runtrack.server.auth.userId
import com.runtrack.server.repository.WorkoutRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String)

fun Route.healthRoutes() {
    get("/health") { call.respond(HealthResponse("ok")) }
}

/** Подключается внутри authenticate { }: каждый работает только со своими тренировками. */
fun Route.workoutRoutes(parser: WorkoutParser, repository: WorkoutRepository) {
    route("/workouts") {
        get { call.respond(repository.findAll(call.userId())) }

        post {
            val workout = call.receive<Workout>()
            if (repository.save(call.userId(), workout)) {
                call.respond(HttpStatusCode.Created, workout)
            } else {
                call.respond(HttpStatusCode.Conflict, ErrorResponse("Тренировка с таким id уже существует"))
            }
        }

        // Только разбирает, но не сохраняет: бегун сначала проверяет, верно ли его поняли
        post("/parse") {
            val result = parser.parse(call.receive<ParseRequest>().text)
            val status = when (result) {
                is ParseResult.Success -> HttpStatusCode.OK
                is ParseResult.Failure -> HttpStatusCode.UnprocessableEntity
            }
            // Тип указан явно, чтобы в JSON попало поле type (success или failure)
            call.respond<ParseResult>(status, result)
        }
    }
}
