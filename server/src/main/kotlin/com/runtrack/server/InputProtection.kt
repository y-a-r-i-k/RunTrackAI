package com.runtrack.server

import io.ktor.http.HttpHeaders
import io.ktor.server.application.Application
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.application.install
import io.ktor.server.plugins.bodylimit.RequestBodyLimit
import io.ktor.server.routing.Route

/** Больше не нужно даже самой длинной тренировке. */
const val MAX_BODY_BYTES = 64 * 1024L

/**
 * Без границы один огромный запрос занял бы всю память сервера.
 * Маршрут, которому нужно больше, ставит у себя этот же плагин со своим числом.
 * Поэтому плагин подключён к маршрутам, а не к приложению: иначе Ktor не даёт его переопределить.
 */
fun Route.limitBodySize() {
    install(RequestBodyLimit) { bodyLimit { MAX_BODY_BYTES } }
}

/** Заголовки безопасности для всех ответов. Их читает браузер. */
fun Application.configureSecurityHeaders() {
    install(
        createApplicationPlugin("SecurityHeaders") {
            onCall { call ->
                // Браузер не станет угадывать тип ответа и не выполнит JSON как страницу или скрипт
                call.response.headers.append("X-Content-Type-Options", "nosniff")
                // В ответах личные данные, на общем компьютере они не должны остаться в кеше
                call.response.headers.append(HttpHeaders.CacheControl, "no-store")
            }
        },
    )
}
