package com.runtrack.server.auth

import com.runtrack.auth.Account
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.server.analysis.limitAnalysis
import com.runtrack.server.limitParsing
import com.runtrack.server.community.limitCommunityWriting
import com.runtrack.server.routes.ROUTES_LIMIT
import io.ktor.http.Cookie
import io.ktor.http.HttpStatusCode
import io.ktor.http.auth.HttpAuthHeader
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.bearer
import io.ktor.server.auth.principal
import io.ktor.server.plugins.origin
import io.ktor.server.plugins.ratelimit.RateLimit
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlin.time.Duration.Companion.minutes

private const val SESSION_COOKIE = "runtrack_session"
private val AUTH_LIMIT = RateLimitName("auth")

/** После этого маршруты внутри authenticate { } пускают только вошедших. */
fun Application.configureAuth(service: AuthService) {
    install(Authentication) {
        bearer {
            // Обычно bearer ищет токен в заголовке Authorization, а у нас он лежит в cookie
            authHeader { call -> call.sessionToken()?.let { HttpAuthHeader.Single("Bearer", it.value) } }
            authenticate { credential -> SessionToken.parse(credential.token)?.let { service.findUser(it) } }
        }
    }
    // Плагин подключается к приложению один раз, поэтому все ограничения перечислены здесь
    // Не больше 10 попыток в минуту с одного адреса: пароль не подобрать перебором
    install(RateLimit) {
        register(AUTH_LIMIT) {
            rateLimiter(limit = 10, refillPeriod = 1.minutes)
            requestKey { call -> call.request.origin.remoteHost }
        }
        // Запросы к движку маршрутов ограничены на весь сервер, один человек не должен потратить их все
        register(ROUTES_LIMIT) {
            rateLimiter(limit = 20, refillPeriod = 1.minutes)
            requestKey { call -> call.request.origin.remoteHost }
        }
        limitCommunityWriting()
        limitAnalysis()
        limitParsing()
    }
}

/** Кто сделал запрос. Работает только в маршрутах внутри authenticate { }. */
fun ApplicationCall.userId(): UserId = currentUser().id

internal fun ApplicationCall.currentUser(): User =
    checkNotNull(principal<User>()) { "Маршрут должен быть внутри authenticate { }" }

fun Route.authRoutes(service: AuthService, secureCookie: Boolean) {
    route("/auth") {
        rateLimit(AUTH_LIMIT) {
            post("/register") {
                call.respondAuth(service.register(call.receive()), HttpStatusCode.Created, secureCookie)
            }
            post("/login") { call.respondAuth(service.signIn(call.receive()), HttpStatusCode.OK, secureCookie) }
        }

        // Удаляем и сессию на сервере, а не только cookie: украденный токен тоже перестанет работать
        post("/logout") {
            call.sessionToken()?.let { service.signOut(it) }
            call.response.cookies.append(sessionCookie(value = "", maxAge = 0, secure = secureCookie))
            call.respond(HttpStatusCode.NoContent)
        }

        authenticate {
            get("/me") { call.respond(Account(call.currentUser().email)) }
        }
    }
}

private suspend fun ApplicationCall.respondAuth(result: AuthResult, success: HttpStatusCode, secureCookie: Boolean) {
    when (result) {
        is AuthResult.Success -> {
            val maxAge = AuthService.SESSION_LIFETIME.inWholeSeconds.toInt()
            response.cookies.append(sessionCookie(result.token.value, maxAge, secureCookie))
            respond(success, Account(result.user.email))
        }
        is AuthResult.InvalidInput -> respond(HttpStatusCode.UnprocessableEntity, ErrorResponse(result.reason))
        AuthResult.EmailTaken ->
            respond(HttpStatusCode.Conflict, ErrorResponse(AppError.EmailTaken))
        AuthResult.WrongCredentials ->
            respond(HttpStatusCode.Unauthorized, ErrorResponse(AppError.WrongCredentials))
    }
}

private fun ApplicationCall.sessionToken(): SessionToken? = SessionToken.parse(request.cookies[SESSION_COOKIE])

private fun sessionCookie(value: String, maxAge: Int, secure: Boolean) = Cookie(
    name = SESSION_COOKIE,
    value = value,
    maxAge = maxAge,
    path = "/",
    // Скрипты на странице такую cookie не видят: даже удачная XSS-атака не украдёт токен
    httpOnly = true,
    // При локальном запуске HTTPS нет, а на настоящем сайте cookie уходит только по нему
    secure = secure,
    // Запросы с чужих сайтов браузер отправит без этой cookie (защита от CSRF)
    extensions = mapOf("SameSite" to "Strict"),
)
