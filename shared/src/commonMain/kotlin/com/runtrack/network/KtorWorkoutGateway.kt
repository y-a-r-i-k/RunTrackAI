package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.diary.WorkoutGateway
import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.model.Workout
import com.runtrack.i18n.Language
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.ByteArrayContent
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

/** Адаптер порта WorkoutGateway: ходит в REST API нашего сервера. */
class KtorWorkoutGateway(private val baseUrl: String, httpClient: HttpClient) : WorkoutGateway {

    private val client = httpClient.config {
        install(ContentNegotiation) { json() }
        // Модель на сервере может думать долго, а стандартные 15 секунд на Android оборвали бы ответ
        install(HttpTimeout) { requestTimeoutMillis = 90_000 }
    }

    override suspend fun loadAll(): GatewayResult<List<Workout>> = request {
        val response = client.get("$baseUrl/workouts")
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }

    override suspend fun save(workout: Workout): GatewayResult<Workout> = request {
        val response = client.postJson("$baseUrl/workouts", workout)
        if (response.status.isSuccess()) GatewayResult.Success(response.body()) else response.toFailure()
    }

    override suspend fun delete(id: String): GatewayResult<Unit> = request {
        val response = client.delete("$baseUrl/workouts/$id")
        // 404 значит, что её уже нет, например удалили на другом устройстве. Именно этого мы и хотели
        if (response.status.isSuccess() || response.status == HttpStatusCode.NotFound) {
            GatewayResult.Success(Unit)
        } else {
            response.toFailure()
        }
    }

    override suspend fun parse(text: String, language: Language): ParseResult {
        val result = request {
            val response = client.postJson("$baseUrl/workouts/parse", ParseRequest(text, language))
            when (response.status) {
                // 422 значит «фразу не понял»: это тоже нормальный ParseResult с причиной внутри
                HttpStatusCode.OK, HttpStatusCode.UnprocessableEntity ->
                    GatewayResult.Success(response.body<ParseResult>())
                else -> response.toFailure()
            }
        }
        return when (result) {
            is GatewayResult.Success -> result.value
            is GatewayResult.Failure -> ParseResult.Failure(result.reason)
        }
    }

    override suspend fun importTrack(format: TrackFormat, bytes: ByteArray): GpxImportResult {
        val result = request {
            val response = client.post("$baseUrl/workouts/import/${format.extension}") {
                setBody(ByteArrayContent(bytes, ContentType.parse(format.contentType)))
            }
            when (response.status) {
                // 422 значит «файл не подошёл», причина внутри результата
                HttpStatusCode.OK, HttpStatusCode.UnprocessableEntity ->
                    GatewayResult.Success(response.body<GpxImportResult>())
                else -> response.toFailure()
            }
        }
        return when (result) {
            is GatewayResult.Success -> result.value
            is GatewayResult.Failure -> GpxImportResult.Failure(result.reason)
        }
    }
}
