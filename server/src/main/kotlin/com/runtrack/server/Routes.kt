package com.runtrack.server

import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.gpx.GPX_CONTENT_TYPE
import com.runtrack.domain.gpx.GPX_TOO_LARGE
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.MAX_GPX_BYTES
import com.runtrack.domain.model.Workout
import com.runtrack.network.ParseRequest
import com.runtrack.server.gpx.importGpx
import com.runtrack.server.repository.WorkoutRepository
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.contentType
import io.ktor.server.request.receive
import io.ktor.server.request.receiveChannel
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.utils.io.readBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.readByteArray
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String)

fun Route.healthRoutes() {
    get("/health") { call.respond(HealthResponse("ok")) }
}

fun Route.workoutRoutes(parser: WorkoutParser, repository: WorkoutRepository) {
    route("/workouts") {
        get { call.respond(repository.findAll()) }

        post {
            val workout = call.receive<Workout>()
            repository.save(workout)
            call.respond(HttpStatusCode.Created, workout)
        }

        // Только разбирает, но не сохраняет: бегун сначала проверяет, верно ли его поняли
        post("/parse") {
            val result = parser.parse(call.receive<ParseRequest>().text)
            val status = when (result) {
                is ParseResult.Success -> HttpStatusCode.OK
                is ParseResult.Failure -> HttpStatusCode.UnprocessableEntity
            }
            // Тип указан явно, чтобы в JSON попало поле type (success или failure)
            call.respond<ParseResult>(status, result)
        }

        // Тоже только разбирает: итоги бегун проверяет и сохраняет обычным POST /workouts
        post("/import/gpx") {
            val (status, result) = call.importGpxFile()
            call.respond<GpxImportResult>(status, result)
        }
    }
}

private suspend fun ApplicationCall.importGpxFile(): Pair<HttpStatusCode, GpxImportResult> {
    if (!request.contentType().match(ContentType.parse(GPX_CONTENT_TYPE))) {
        return HttpStatusCode.UnsupportedMediaType to GpxImportResult.Failure("Можно загрузить только файл .gpx")
    }
    // Читаем не больше предела плюс один байт: заголовку с размером верить нельзя, его пишет отправитель
    val bytes = receiveChannel().readBuffer(MAX_GPX_BYTES + 1L).readByteArray()
    if (bytes.size > MAX_GPX_BYTES) {
        return HttpStatusCode.PayloadTooLarge to GpxImportResult.Failure(GPX_TOO_LARGE)
    }
    // Разбор большого файла занимает процессор, поэтому уводим его с потоков, принимающих запросы
    return when (val result = withContext(Dispatchers.Default) { importGpx(bytes) }) {
        is GpxImportResult.Success -> HttpStatusCode.OK to result
        is GpxImportResult.Failure -> HttpStatusCode.UnprocessableEntity to result
    }
}
