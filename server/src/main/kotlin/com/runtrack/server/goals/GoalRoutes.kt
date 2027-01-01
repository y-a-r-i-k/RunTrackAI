package com.runtrack.server.goals

import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.server.auth.userId
import com.runtrack.server.repository.GoalRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route

/** Подключается внутри authenticate { }: каждый работает только со своими целями. */
fun Route.goalRoutes(repository: GoalRepository) {
    route("/goals") {
        get { call.respond(repository.findAll(call.userId())) }

        // PUT, а не POST: цель на срок одна, и повтор запроса после обрыва связи ничего не испортит
        put {
            val goal = call.receive<Goal>()
            repository.save(call.userId(), goal)
            call.respond(goal)
        }

        delete("/{period}") {
            val period = GoalPeriod.entries.find { it.name == call.parameters["period"] }
                ?: throw BadRequestException("Неизвестный срок цели")
            repository.delete(call.userId(), period)
            // И когда цели не было, ответ тот же: бегун хотел остаться без неё, так и вышло
            call.respond(HttpStatusCode.NoContent)
        }
    }
}
