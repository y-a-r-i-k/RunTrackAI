package com.runtrack.server.routes

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route
import com.runtrack.domain.route.Place
import com.runtrack.domain.route.RoutePlanner
import com.runtrack.domain.route.RouteRequest
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory

/**
 * Адаптер порта RoutePlanner к OpenRouteService. Лежит на сервере, чтобы ключ не попал в приложение:
 * из APK или страницы его достал бы кто угодно.
 */
class OpenRouteServicePlanner(
    private val apiKey: String,
    private val baseUrl: String = DEFAULT_URL,
    engine: HttpClientEngine = CIO.create(),
) : RoutePlanner {

    private val log = LoggerFactory.getLogger(OpenRouteServicePlanner::class.java)

    // Сервис присылает много полей, нам нужны несколько
    private val json = Json { ignoreUnknownKeys = true }

    private val client = HttpClient(engine) {
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) { requestTimeoutMillis = 20_000 }
        defaultRequest { header(HttpHeaders.Authorization, apiKey) }
    }

    override suspend fun plan(request: RouteRequest): GatewayResult<Route> {
        val firstSeed = request.variant * CANDIDATES
        if (!request.avoidHills) return buildLoop(request, firstSeed)

        // Настройки «меньше подъёмов» для бега у сервиса нет. Просим несколько колец в разные стороны и берём самое пологое
        val results = coroutineScope {
            List(CANDIDATES) { async { buildLoop(request, seed = firstSeed + it) } }.awaitAll()
        }
        return results.filterIsInstance<GatewayResult.Success<Route>>().minByOrNull { it.value.climbPerMeter } ?: results.first()
    }

    override suspend fun findPlaces(query: String, language: Language): GatewayResult<List<Place>> = call {
        val response = client.get("$baseUrl/pelias/v1/search") {
            parameter("text", query)
            parameter("size", MAX_PLACES)
            parameter("lang", language.code)
        }
        if (!response.status.isSuccess()) return@call response.toFailure()
        val places = response.decode<PlacesReply>().features.map { Place(it.properties.label, it.geometry.coordinates.toGeoPoint()) }
        if (places.isEmpty()) GatewayResult.Failure(AppError.PlaceNotFound) else GatewayResult.Success(places)
    }

    private suspend fun buildLoop(request: RouteRequest, seed: Int): GatewayResult<Route> = call {
        val response = client.post("$baseUrl/openrouteservice/v2/directions/foot-walking/geojson") {
            contentType(ContentType.Application.Json)
            setBody(
                DirectionsRequest(
                    // Сервис ждёт сначала долготу, потом широту
                    coordinates = listOf(listOf(request.start.longitude, request.start.latitude)),
                    elevation = true,
                    instructions = false,
                    options = Options(
                        avoidFeatures = if (request.avoidSteps) listOf("ferries", "steps") else listOf("ferries"),
                        roundTrip = RoundTrip(length = request.distanceMeters, points = LOOP_POINTS, seed = seed),
                    ),
                ),
            )
        }
        if (!response.status.isSuccess()) return@call response.toFailure()
        val feature = response.decode<DirectionsReply>().features.firstOrNull()
            ?: return@call GatewayResult.Failure(AppError.RouteNotFound)
        GatewayResult.Success(
            Route(
                points = feature.geometry.coordinates.map { it.toGeoPoint() },
                distanceMeters = feature.properties.summary.distance.roundToInt(),
                elevationGainMeters = feature.properties.ascent?.roundToInt(),
            ),
        )
    }

    /** Сбой чужого сервиса это обычная ситуация: превращаем его в значение, а подробности пишем в лог. */
    private suspend fun <T> call(block: suspend () -> GatewayResult<T>): GatewayResult<T> =
        try {
            block()
        } catch (e: CancellationException) {
            // Отмену корутины глотать нельзя: иначе отменённый запрос продолжит работать
            throw e
        } catch (e: Exception) {
            // Только вид ошибки: в её тексте бывает адрес запроса, а в нём место, где живёт бегун
            log.warn("OpenRouteService не ответил как ожидалось: {}", e::class.simpleName)
            GatewayResult.Failure(AppError.RoutesUnavailable)
        }

    // Тип ответа у сервиса application/geo+json, его ContentNegotiation сам не разбирает
    private suspend inline fun <reified T> HttpResponse.decode(): T = json.decodeFromString(bodyAsText())

    private suspend fun HttpResponse.toFailure(): GatewayResult.Failure {
        val code = errorCode()
        return GatewayResult.Failure(
            when {
                code in NO_ROUTE_CODES -> AppError.RouteNotFound
                status == HttpStatusCode.TooManyRequests -> AppError.RoutesLimitReached
                else -> {
                    // 401 и 403 чаще всего значат неверный ключ или исчерпанный дневной лимит
                    log.warn("OpenRouteService ответил {}, код ошибки {}", status.value, code)
                    AppError.RoutesUnavailable
                }
            },
        )
    }

    /** null, если ответ не похож на ошибку движка: например, ключ отклонил шлюз перед ним. */
    private suspend fun HttpResponse.errorCode(): Int? =
        try {
            decode<ErrorReply>().error.code
        } catch (_: SerializationException) {
            null
        }

    private val Route.climbPerMeter: Double
        // Без высот сравнить нельзя, такой маршрут берём последним
        get() = elevationGainMeters?.let { it.toDouble() / distanceMeters.coerceAtLeast(1) } ?: Double.MAX_VALUE

    private fun List<Double>.toGeoPoint() = GeoPoint(latitude = this[1], longitude = this[0])

    @Serializable
    private data class DirectionsRequest(
        val coordinates: List<List<Double>>,
        val elevation: Boolean,
        val instructions: Boolean,
        val options: Options,
    )

    @Serializable
    private data class Options(
        @SerialName("avoid_features") val avoidFeatures: List<String>,
        @SerialName("round_trip") val roundTrip: RoundTrip,
    )

    @Serializable
    private data class RoundTrip(val length: Int, val points: Int, val seed: Int)

    @Serializable
    private data class DirectionsReply(val features: List<RouteFeature>)

    @Serializable
    private data class RouteFeature(val geometry: Line, val properties: RouteProperties)

    @Serializable
    private data class Line(val coordinates: List<List<Double>>)

    @Serializable
    private data class RouteProperties(
        val summary: Summary,
        @SerialName("ascent") private val ownAscent: Double? = null,
    ) {
        // В GeoJSON подъём лежит рядом с summary, а в обычном JSON внутри. Принимаем оба варианта
        val ascent: Double? get() = ownAscent ?: summary.ascent
    }

    @Serializable
    private data class Summary(val distance: Double, val ascent: Double? = null)

    @Serializable
    private data class PlacesReply(val features: List<PlaceFeature>)

    @Serializable
    private data class PlaceFeature(val geometry: Point, val properties: PlaceProperties)

    @Serializable
    private data class Point(val coordinates: List<Double>)

    @Serializable
    private data class PlaceProperties(val label: String)

    @Serializable
    private data class ErrorReply(val error: ErrorBody)

    @Serializable
    private data class ErrorBody(val code: Int)

    companion object {
        /** Прежний адрес api.openrouteservice.org отключён в ноябре 2026. */
        const val DEFAULT_URL = "https://api.heigit.org"

        /** Сколько колец сравниваем, когда просят поменьше подъёмов. */
        const val CANDIDATES = 3

        /** Чем больше точек, тем круглее кольцо и тем труднее его проложить по улицам. */
        private const val LOOP_POINTS = 4

        private const val MAX_PLACES = 5

        /** 2009: пути между точками нет, 2010: рядом с точкой нет дороги, например это озеро. */
        private val NO_ROUTE_CODES = setOf(2009, 2010)
    }
}

/** null, если ключ не задан. Приложение тогда работает без маршрутов и говорит об этом. */
fun createRoutePlanner(env: Map<String, String>): RoutePlanner? =
    env["ORS_API_KEY"]?.trim()?.takeIf { it.isNotEmpty() }?.let { key ->
        // Свой адрес нужен, если движок запущен на нашем сервере
        OpenRouteServicePlanner(key, env["ORS_URL"] ?: OpenRouteServicePlanner.DEFAULT_URL)
    }
