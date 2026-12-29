package com.runtrack.server.templates

import com.runtrack.server.auth.userId
import com.runtrack.server.repository.TemplateRepository
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

/** Подключается внутри authenticate { }: вместе с готовыми шаблонами бегун получает только свои. */
fun Route.templateRoutes(repository: TemplateRepository) {
    get("/templates") { call.respond(builtInTemplates + repository.findAll(call.userId())) }
}
