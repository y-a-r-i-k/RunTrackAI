package com.runtrack.server

import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.plugins.PayloadTooLargeException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

fun Application.configureErrorHandling() {
    install(StatusPages) {
        // Сюда попадает и сломанный JSON, и данные, которые отвергла проверка в модели
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(AppError.InvalidRequest))
        }
        // Без своих ответов эти две ошибки поймал бы общий обработчик ниже и ответил 500
        exception<PayloadTooLargeException> { call, _ ->
            call.respond(HttpStatusCode.PayloadTooLarge, ErrorResponse(AppError.RequestTooLarge))
        }
        exception<ContentTransformationException> { call, _ ->
            call.respond(HttpStatusCode.UnsupportedMediaType, ErrorResponse(AppError.UnsupportedContent))
        }
        exception<Throwable> { call, cause ->
            // Подробности пишем в лог, а клиенту не показываем внутреннее устройство сервера
            this@configureErrorHandling.log.error("Необработанная ошибка", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse(AppError.Internal))
        }
    }
}
