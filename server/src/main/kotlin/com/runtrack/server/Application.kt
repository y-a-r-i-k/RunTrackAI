package com.runtrack.server

import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.server.ai.createWorkoutParser
import com.runtrack.server.repository.InMemoryWorkoutRepository
import com.runtrack.server.repository.WorkoutRepository
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.routing.routing

// Единственное место, где выбираются конкретные реализации. Остальной код видит только интерфейсы.
fun main() {
    val port = System.getenv("PORT")?.toInt() ?: 8080
    val parser = createWorkoutParser(System.getenv())
    val webOrigin = System.getenv("WEB_ORIGIN") ?: DEFAULT_WEB_ORIGIN
    // TODO(январь): заменить на реализацию с PostgreSQL
    val repository = InMemoryWorkoutRepository()

    embeddedServer(Netty, port = port) { module(parser, repository, webOrigin) }.start(wait = true)
}

/** Адрес Web-клиента при локальном запуске. */
const val DEFAULT_WEB_ORIGIN = "http://localhost:8081"

// Зависимости приходят параметрами, поэтому в тестах их легко подменить
fun Application.module(
    parser: WorkoutParser,
    repository: WorkoutRepository,
    webOrigin: String = DEFAULT_WEB_ORIGIN,
) {
    // Страница и API живут на разных портах, и без явного разрешения браузер не отдаст ей ответ.
    // Разрешаем один адрес, а не всех: чужие сайты не должны ходить в API от имени пользователя
    install(CORS) {
        allowOrigins { it == webOrigin }
        allowHeader(HttpHeaders.ContentType)
    }
    install(ContentNegotiation) { json() }
    configureErrorHandling()
    routing {
        healthRoutes()
        workoutRoutes(parser, repository)
    }
}
