package com.runtrack.server

import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.server.ai.createWorkoutParser
import com.runtrack.server.repository.InMemoryWorkoutRepository
import com.runtrack.server.repository.WorkoutRepository
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing

// Единственное место, где выбираются конкретные реализации. Остальной код видит только интерфейсы.
fun main() {
    val port = System.getenv("PORT")?.toInt() ?: 8080
    val parser = createWorkoutParser(System.getenv())
    // TODO(январь): заменить на реализацию с PostgreSQL
    val repository = InMemoryWorkoutRepository()

    embeddedServer(Netty, port = port) { module(parser, repository) }.start(wait = true)
}

// Зависимости приходят параметрами, поэтому в тестах их легко подменить
fun Application.module(parser: WorkoutParser, repository: WorkoutRepository) {
    install(ContentNegotiation) { json() }
    configureErrorHandling()
    routing {
        healthRoutes()
        workoutRoutes(parser, repository)
    }
}
