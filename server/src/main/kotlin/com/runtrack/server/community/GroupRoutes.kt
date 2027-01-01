package com.runtrack.server.community

import com.runtrack.domain.community.NewGroup
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.server.auth.userId
import com.runtrack.server.repository.CommunityRepository
import com.runtrack.server.repository.GroupRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

private const val MAX_GROUPS = 50

internal fun Route.groupRoutes(community: CommunityRepository, groups: GroupRepository, moderators: Set<String>) {
    route("/groups") {
        get {
            val query = call.request.queryParameters["query"].orEmpty().trim().take(NewGroup.MAX_NAME_LENGTH)
            call.respond(groups.findGroups(call.userId(), query, MAX_GROUPS))
        }

        rateLimit(WRITE_LIMIT) {
            post {
                val group = call.receive<NewGroup>()
                when {
                    !call.mayWrite(community) -> return@post
                    groups.countOwned(call.userId()) >= NewGroup.MAX_OWN_GROUPS ->
                        call.respond(HttpStatusCode.Conflict, ErrorResponse(AppError.TooManyGroups))
                    else -> call.respond(HttpStatusCode.Created, groups.addGroup(call.userId(), group))
                }
            }

            put("/{id}") {
                val group = call.receive<NewGroup>()
                if (call.mayWrite(community)) call.respondFound(groups.updateGroup(call.userId(), call.pathId(), group))
            }

            // Вступить может и тот, кому запретили писать: читать ему можно. Но ник нужен, его увидит основатель
            put("/{id}/membership") {
                if (community.findRunner(call.userId()) == null) {
                    call.respond(HttpStatusCode.Forbidden, ErrorResponse(AppError.NicknameNeeded))
                } else {
                    call.respondFound(groups.join(call.userId(), call.pathId()))
                }
            }
        }

        get("/{id}") { call.respondFound(groups.findGroup(call.userId(), call.pathId())) }

        delete("/{id}") {
            val id = call.pathId()
            val isDone = groups.deleteGroup(call.userId(), id) || (call.isModerator(moderators) && groups.hideGroup(id))
            call.respondDone(isDone, AppError.GroupNotFound)
        }

        delete("/{id}/membership") { call.respondDone(groups.leave(call.userId(), call.pathId()), AppError.GroupNotFound) }

        route("/{id}/members") {
            get { call.respondFound(groups.findMembers(call.userId(), call.pathId())) }
            put("/{nickname}") {
                call.respondDone(groups.accept(call.userId(), call.pathId(), call.nickname()), AppError.RunnerNotFound)
            }
            delete("/{nickname}") {
                call.respondDone(groups.remove(call.userId(), call.pathId(), call.nickname()), AppError.RunnerNotFound)
            }
        }
    }
}

/** null значит, что группы нет или она не для этого бегуна. Причину не уточняем. */
private suspend inline fun <reified T : Any> ApplicationCall.respondFound(found: T?) =
    if (found != null) respond(found) else respondNotFound(AppError.GroupNotFound)
