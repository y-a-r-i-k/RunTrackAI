package com.runtrack.server

import io.ktor.http.HttpHeaders
import io.ktor.server.application.Application
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.application.install
import io.ktor.server.plugins.bodylimit.RequestBodyLimit

/** Больше не нужно даже самой длинной тренировке. */
const val MAX_BODY_BYTES = 64 * 1024L

/** Защита, общая для всех маршрутов: размер запроса и заголовки, которые понимает браузер. */
fun Application.configureInputProtection() {
    // Без границы один огромный запрос занял бы всю память сервера.
    // Маршрут, которому нужно больше, ставит у себя этот же плагин со своим числом
    install(RequestBodyLimit) { bodyLimit { MAX_BODY_BYTES } }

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
