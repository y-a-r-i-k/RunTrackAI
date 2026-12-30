package com.runtrack.server.templates

import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import com.runtrack.network.ErrorResponse
import com.runtrack.server.auth.userId
import com.runtrack.server.repository.TemplateRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.plugins.bodylimit.RequestBodyLimit
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route

/** В самом большом шаблоне 50 шагов с подсказками по 500 символов, в общий лимит он не помещается. */
private const val MAX_TEMPLATE_BYTES = 128 * 1024L

private val builtInIds = builtInTemplates(Language.DEFAULT).map { it.id }.toSet()

/** Подключается внутри authenticate { }: вместе с готовыми шаблонами бегун получает только свои. */
fun Route.templateRoutes(repository: TemplateRepository) {
    route("/templates") {
        get {
            val language = Language.fromCode(call.request.queryParameters["language"]) ?: Language.DEFAULT
            call.respond(TemplateLibrary(builtIn = builtInTemplates(language), own = repository.findAll(call.userId())))
        }

        route("/{id}") {
            install(RequestBodyLimit) { bodyLimit { MAX_TEMPLATE_BYTES } }

            // PUT, а не POST: id выбирает клиент, и повтор запроса после обрыва связи не создаст второй такой же шаблон
            put { call.saveTemplate(repository) }

            delete {
                val id = call.parameters["id"].orEmpty()
                // Чужой и несуществующий шаблон отвечают одинаково, чтобы нельзя было узнать чужие id
                if (WorkoutTemplate.isValidId(id) && repository.delete(call.userId(), id)) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, ErrorResponse(AppError.TemplateNotFound))
                }
            }
        }
    }
}

private suspend fun ApplicationCall.saveTemplate(repository: TemplateRepository) {
    // Границы всех полей уже проверила сама модель: неверный шаблон сюда не дойдёт
    val template = receive<WorkoutTemplate>()
    if (template.id != parameters["id"]) {
        respond(HttpStatusCode.BadRequest, ErrorResponse(AppError.TemplateIdMismatch))
        return
    }
    val otherTemplates = repository.findAll(userId()).count { it.id != template.id }
    if (otherTemplates >= TemplateLibrary.MAX_OWN_TEMPLATES) {
        respond(HttpStatusCode.Conflict, ErrorResponse(AppError.TooManyTemplates))
        return
    }
    if (template.id !in builtInIds && repository.save(userId(), template)) {
        respond(template)
    } else {
        respond(HttpStatusCode.Conflict, ErrorResponse(AppError.TemplateExists))
    }
}
