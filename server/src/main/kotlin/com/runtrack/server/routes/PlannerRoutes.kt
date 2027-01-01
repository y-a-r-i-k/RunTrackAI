package com.runtrack.server.routes

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.route.MAX_PLACE_QUERY_LENGTH
import com.runtrack.domain.route.RoutePlanner
import com.runtrack.domain.route.RouteRequest
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.network.PlaceSearch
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

internal val ROUTES_LIMIT = RateLimitName("routes")

/**
 * Подключается внутри authenticate { }: чужие не должны тратить наш лимит запросов.
 * [planner] равен null, если ключ движка не задан.
 */
fun Route.plannerRoutes(planner: RoutePlanner?) {
    route("/routes") {
        // Экран спрашивает заранее, чтобы человек не заполнял форму зря
        get("/status") {
            if (planner == null) call.respondFailure(AppError.RoutesNotConfigured) else call.respond(HttpStatusCode.NoContent)
        }

        rateLimit(ROUTES_LIMIT) {
            // POST, а не GET: точка старта это часто дом бегуна, а адреса запросов попадают в журналы серверов
            post("/plan") {
                val request = call.receive<RouteRequest>()
                if (planner == null) call.respondFailure(AppError.RoutesNotConfigured) else call.respondResult(planner.plan(request))
            }

            post("/places") {
                val request = call.receive<PlaceSearch>()
                val query = request.query.trim()
                when {
                    planner == null -> call.respondFailure(AppError.RoutesNotConfigured)
                    query.isEmpty() || query.length > MAX_PLACE_QUERY_LENGTH -> call.respondFailure(AppError.PlaceNotFound)
                    else -> call.respondResult(planner.findPlaces(query, request.language))
                }
            }
        }
    }
}

private suspend inline fun <reified T : Any> ApplicationCall.respondResult(result: GatewayResult<T>) = when (result) {
    is GatewayResult.Success -> respond(result.value)
    is GatewayResult.Failure -> respondFailure(result.reason)
}

private suspend fun ApplicationCall.respondFailure(reason: AppError) {
    val status = when (reason) {
        // Запрос верный, но ответа на него нет
        AppError.RouteNotFound, AppError.PlaceNotFound -> HttpStatusCode.UnprocessableEntity
        else -> HttpStatusCode.ServiceUnavailable
    }
    respond(status, ErrorResponse(reason))
}
