package com.runtrack.server

import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.model.Workout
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

@Serializable
data class ParseRequest(val text: String)

fun Route.healthRoutes() {
    get("/health") { call.respond(HealthResponse("ok")) }
}

fun Route.workoutRoutes(parser: WorkoutParser, repository: WorkoutRepository) {
    route("/workouts") {
        get { call.respond(repository.findAll()) }

        post {
            val workout = call.receive<Workout>()
            repository.save(workout)
            call.respond(HttpStatusCode.Created, workout)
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
