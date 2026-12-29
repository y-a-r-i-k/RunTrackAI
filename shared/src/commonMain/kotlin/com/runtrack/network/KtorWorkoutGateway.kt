package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.diary.WorkoutGateway
import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.gpx.GPX_CONTENT_TYPE
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.model.Workout
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.ByteArrayContent
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlin.coroutines.cancellation.CancellationException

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

    override suspend fun parse(text: String): ParseResult {
        val result = request {
            val response = client.postJson("$baseUrl/workouts/parse", ParseRequest(text))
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

    override suspend fun importGpx(bytes: ByteArray): GpxImportResult {
        val result = request {
            val response = client.post("$baseUrl/workouts/import/gpx") {
                setBody(ByteArrayContent(bytes, ContentType.parse(GPX_CONTENT_TYPE)))
            }
            when (response.status) {
                // При отказе сервер присылает понятную причину, её и покажем
                HttpStatusCode.OK, HttpStatusCode.UnprocessableEntity,
                HttpStatusCode.PayloadTooLarge, HttpStatusCode.UnsupportedMediaType,
                -> GatewayResult.Success(response.body<GpxImportResult>())
                else -> response.toFailure()
            }
        }
        return when (result) {
            is GatewayResult.Success -> result.value
            is GatewayResult.Failure -> GpxImportResult.Failure(result.reason)
        }
    }

    private suspend inline fun <reified T> HttpClient.postJson(url: String, body: T): HttpResponse =
        post(url) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }

    private fun HttpResponse.toFailure() = GatewayResult.Failure("Сервер ответил ошибкой ${status.value}")

    private suspend fun <T> request(block: suspend () -> GatewayResult<T>): GatewayResult<T> =
        try {
            block()
        } catch (e: CancellationException) {
            // Отмена корутины не ошибка сети, глотать её нельзя
            throw e
        } catch (_: Throwable) {
            // Throwable, а не Exception: в браузере сбой сети приходит как Error
            GatewayResult.Failure("Не получилось связаться с сервером")
        }
}
