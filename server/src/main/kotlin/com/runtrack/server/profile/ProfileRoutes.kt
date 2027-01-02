package com.runtrack.server.profile

import com.runtrack.domain.profile.BodyProfile
import com.runtrack.server.auth.userId
import com.runtrack.server.repository.BodyRepository
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route

/** Подключается внутри authenticate { }. Рост и вес видит только сам бегун, поэтому чужой профиль запросить нечем. */
fun Route.profileRoutes(repository: BodyRepository) {
    route("/profile") {
        get { call.respond(repository.find(call.userId())) }

        put {
            val profile = call.receive<BodyProfile>()
            repository.save(call.userId(), profile)
            call.respond(profile)
        }
    }
}
