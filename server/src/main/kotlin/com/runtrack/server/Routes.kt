package com.runtrack.server

import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.MAX_GPX_BYTES
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.gpx.unsupportedFormatReason
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.isWorkoutId
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.network.ParseRequest
import com.runtrack.server.auth.userId
import com.runtrack.server.gpx.importTrack
import com.runtrack.server.leaderboard.RunRecorder
import com.runtrack.server.repository.WorkoutRepository
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.plugins.bodylimit.RequestBodyLimit
import io.ktor.server.plugins.ratelimit.RateLimitConfig
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.request.contentType
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String)

fun Route.healthRoutes() {
    get("/health") { call.respond(HealthResponse("ok")) }
}

private val PARSE_LIMIT = RateLimitName("parse")

/** Непонятую фразу разбирает ИИ, а видеокарта на сервере одна. */
fun RateLimitConfig.limitParsing() {
    register(PARSE_LIMIT) {
        rateLimiter(limit = 20, refillPeriod = 1.minutes)
        requestKey { call -> call.userId() }
    }
}

/** Подключается внутри authenticate { }: каждый работает только со своими тренировками. */
fun Route.workoutRoutes(
    parser: WorkoutParser,
    repository: WorkoutRepository,
    importFormats: Set<TrackFormat>,
    recorder: RunRecorder,
) {
    route("/workouts") {
        get { call.respond(repository.findAll(call.userId())) }

        post {
            val workout = call.receive<Workout>()
            if (repository.save(call.userId(), workout)) {
                call.respond(HttpStatusCode.Created, workout)
            } else {
                call.respond(HttpStatusCode.Conflict, ErrorResponse(AppError.WorkoutExists))
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"].orEmpty()
            // О чужой тренировке отвечаем так же, как о несуществующей: иначе ответ выдал бы, что такой id есть
            if (isWorkoutId(id) && repository.delete(call.userId(), id)) {
                call.respond(HttpStatusCode.NoContent)
            } else {
                call.respond(HttpStatusCode.NotFound, ErrorResponse(AppError.WorkoutNotFound))
            }
        }

        // Только разбирает, но не сохраняет: бегун сначала проверяет, верно ли его поняли
        rateLimit(PARSE_LIMIT) {
            post("/parse") {
                val request = call.receive<ParseRequest>()
                val result = parser.parse(request.text, request.language)
                val status = when (result) {
                    is ParseResult.Success -> HttpStatusCode.OK
                    is ParseResult.Failure -> HttpStatusCode.UnprocessableEntity
                }
                // Тип указан явно, чтобы в JSON попало поле type (success или failure)
                call.respond<ParseResult>(status, result)
            }
        }

        importRoute(importFormats, recorder)
    }
}

// Тренировку не создаёт: итоги бегун проверяет и сохраняет обычным POST /workouts.
// Для рейтинга сервер запоминает числа из файла сам, чтобы не верить присланным
private fun Route.importRoute(formats: Set<TrackFormat>, recorder: RunRecorder) {
    route("/import/{format}") {
        // Запись долгой пробежки не помещается в общий лимит. При превышении плагин сам прервёт чтение
        install(RequestBodyLimit) { bodyLimit { MAX_GPX_BYTES.toLong() } }

        post {
            val format = call.importFormat(formats)
            if (format == null) {
                call.respond(HttpStatusCode.UnsupportedMediaType, ErrorResponse(unsupportedFormatReason(formats)))
                return@post
            }
            val bytes = call.receive<ByteArray>()
            // Разбор большого файла занимает процессор, поэтому уводим его с потоков, принимающих запросы
            val result = withContext(Dispatchers.Default) { recorder.record(call.userId(), importTrack(format, bytes)) }
            val status = when (result) {
                is GpxImportResult.Success -> HttpStatusCode.OK
                is GpxImportResult.Failure -> HttpStatusCode.UnprocessableEntity
            }
            call.respond<GpxImportResult>(status, result)
        }
    }
}

/** null, если формат не включён или Content-Type ему не соответствует. */
private fun ApplicationCall.importFormat(enabled: Set<TrackFormat>): TrackFormat? =
    parameters["format"]
        ?.let { TrackFormat.fromExtension(it) }
        ?.takeIf { it in enabled && request.contentType().match(ContentType.parse(it.contentType)) }
