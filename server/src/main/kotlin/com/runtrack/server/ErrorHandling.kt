package com.runtrack.server

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(val error: String)

fun Application.configureErrorHandling() {
    install(StatusPages) {
        // Сюда попадает и сломанный JSON, и данные, которые отвергла проверка в модели
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Некорректное тело запроса"))
        }
        exception<Throwable> { call, cause ->
            // Подробности пишем в лог, а клиенту не показываем внутреннее устройство сервера
            this@configureErrorHandling.log.error("Необработанная ошибка", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Внутренняя ошибка сервера"))
        }
    }
}
