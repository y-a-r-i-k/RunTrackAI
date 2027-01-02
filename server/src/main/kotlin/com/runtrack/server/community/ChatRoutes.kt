package com.runtrack.server.community

import com.runtrack.domain.community.NewComment
import com.runtrack.domain.place.City
import com.runtrack.server.auth.userId
import com.runtrack.server.place.CityCatalog
import com.runtrack.server.repository.CommunityRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.sse.heartbeat
import io.ktor.server.sse.sse

internal val CHAT_LIMIT = RateLimitName("chat")

/** Чаты городов. Сообщения читают и пишут обычными запросами, а /events только сообщает, что в чате что-то изменилось. */
internal fun Route.chatRoutes(repository: CommunityRepository, cities: CityCatalog, signals: ChatSignals) {
    route("/chats") {
        get { call.respond(repository.findChats(call.userId(), MAX_CITIES)) }

        route("/{city}") {
            get("/messages") {
                val city = call.chatCity(cities) ?: return@get call.respondUnknownCity()
                call.respond(repository.findMessages(call.userId(), city.id, call.pageStart(), PAGE_SIZE))
            }

            rateLimit(CHAT_LIMIT) {
                post("/messages") {
                    val city = call.chatCity(cities) ?: return@post call.respondUnknownCity()
                    val message = call.receive<NewComment>()
                    if (!call.mayWrite(repository)) return@post
                    val created = repository.addMessage(call.userId(), city.id, message)
                    signals.markChanged(city.id)
                    call.respond(HttpStatusCode.Created, created)
                }
            }

            // Ответ, который не заканчивается: соединение открыто, пока открыт чат.
            // Самих сообщений здесь нет. Поэтому правила «кому что видно» остаются в одном месте, в findMessages
            sse("/events") {
                val city = call.chatCity(cities) ?: return@sse
                // Пустая строка раз в 30 секунд: по ней обе стороны замечают, что связь пропала
                heartbeat()
                signals.of(city.id).collect { send(data = "changed") }
            }
        }
    }
}

private fun ApplicationCall.chatCity(cities: CityCatalog): City? = parameters["city"]?.toIntOrNull()?.let(cities::find)
