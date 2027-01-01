package com.runtrack.server.week

import com.runtrack.domain.model.WORKOUT_YEARS
import com.runtrack.domain.week.PlannedWorkout
import com.runtrack.domain.week.weekOf
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.server.auth.userId
import com.runtrack.server.repository.WeekPlanRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import kotlinx.datetime.LocalDate

/** Подключается внутри authenticate { }: каждый работает только со своим планом. */
fun Route.weekPlanRoutes(repository: WeekPlanRepository) {
    route("/plan") {
        // Подойдёт любой день недели. Весь план сразу не отдаём: за годы он вырастет, а на экране одна неделя
        get {
            val date = call.request.queryParameters["week"]?.let(LocalDate.Formats.ISO::parseOrNull)
            if (date == null || date.year !in WORKOUT_YEARS) throw BadRequestException("Неверная дата недели")
            call.respond(repository.find(call.userId(), weekOf(date)))
        }

        route("/{id}") {
            // PUT, а не POST: id выбирает клиент, и повтор запроса после обрыва связи не добавит вторую тренировку
            put { call.savePlanned(repository) }

            delete {
                val id = call.parameters["id"].orEmpty()
                if (!PlannedWorkout.isValidId(id)) throw BadRequestException("Неверный id")
                repository.delete(call.userId(), id)
                // И когда такой тренировки не было, ответ тот же: в плане её нет, этого и хотели
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}

private suspend fun ApplicationCall.savePlanned(repository: WeekPlanRepository) {
    val workout = receive<PlannedWorkout>()
    if (workout.id != parameters["id"]) throw BadRequestException("id в адресе и в запросе не совпадают")

    val others = repository.find(userId(), workout.date..workout.date).count { it.id != workout.id }
    if (others >= PlannedWorkout.MAX_PER_DAY) {
        respond(HttpStatusCode.Conflict, ErrorResponse(AppError.TooManyPlanned))
        return
    }
    repository.save(userId(), workout)
    respond(workout)
}
