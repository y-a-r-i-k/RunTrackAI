package com.runtrack.server

import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.analysis.TrainingAnalyst
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.route.RoutePlanner
import com.runtrack.server.ai.createTrainingAnalyst
import com.runtrack.server.ai.createWorkoutParser
import com.runtrack.server.analysis.analysisRoutes
import com.runtrack.server.auth.AuthService
import com.runtrack.server.auth.authRoutes
import com.runtrack.server.auth.configureAuth
import com.runtrack.server.community.communityRoutes
import com.runtrack.server.community.moderatorEmails
import com.runtrack.server.goals.goalRoutes
import com.runtrack.server.gpx.importFormats
import com.runtrack.server.leaderboard.RunRecorder
import com.runtrack.server.leaderboard.leaderboardRoutes
import com.runtrack.server.place.CatalogPlaceFinder
import com.runtrack.server.place.PlaceFinder
import com.runtrack.server.profile.profileRoutes
import com.runtrack.server.repository.Storage
import com.runtrack.server.repository.createStorage
import com.runtrack.server.routes.createRoutePlanner
import com.runtrack.server.routes.plannerRoutes
import com.runtrack.server.templates.templateRoutes
import com.runtrack.server.week.weekPlanRoutes
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.authenticate
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.routing.routing
import io.ktor.server.sse.SSE

// Единственное место, где выбираются конкретные реализации. Остальной код видит только интерфейсы.
fun main() {
    val port = System.getenv("PORT")?.toInt() ?: 8080
    val parser = createWorkoutParser(System.getenv())
    val webOrigin = System.getenv("WEB_ORIGIN") ?: DEFAULT_WEB_ORIGIN
    val storage = createStorage(System.getenv())
    val importFormats = importFormats(System.getenv())

    val planner = createRoutePlanner(System.getenv())
    val moderators = moderatorEmails(System.getenv())
    val analyst = createTrainingAnalyst(System.getenv())

    embeddedServer(Netty, port = port) {
        module(
            parser, storage, webOrigin,
            importFormats = importFormats, moderators = moderators, planner = planner, analyst = analyst,
        )
    }.start(wait = true)
}

/** Адрес Web-клиента при локальном запуске. */
const val DEFAULT_WEB_ORIGIN = "http://localhost:8081"

// Зависимости приходят параметрами, поэтому в тестах их легко подменить
fun Application.module(
    parser: WorkoutParser,
    storage: Storage,
    webOrigin: String = DEFAULT_WEB_ORIGIN,
    authService: AuthService = AuthService(storage.accounts),
    importFormats: Set<TrackFormat> = TrackFormat.entries.toSet(),
    moderators: Set<String> = emptySet(),
    /** null, если ключа нет: остальное приложение должно работать и без маршрутов. */
    planner: RoutePlanner? = null,
    places: PlaceFinder = CatalogPlaceFinder(),
    /** null, если ИИ не включён: кнопок анализа тогда просто нет. */
    analyst: TrainingAnalyst? = null,
) {
    // Страница и API живут на разных портах, и без явного разрешения браузер не отдаст ей ответ.
    // Разрешаем один адрес, а не всех: чужие сайты не должны ходить в API от имени пользователя
    install(CORS) {
        allowOrigins { it == webOrigin }
        allowHeader(HttpHeaders.ContentType)
        // Его добавляет Ktor-клиент, когда подключается к чату
        allowHeader(HttpHeaders.CacheControl)
        // GET и POST разрешены и так, а изменение и удаление нужно разрешить явно
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        // Без этого браузер не отправит серверу cookie со входом
        allowCredentials = true
    }
    install(ContentNegotiation) { json() }
    install(SSE)
    configureErrorHandling()
    configureSecurityHeaders()
    configureAuth(authService)
    routing {
        limitBodySize()
        healthRoutes()
        authRoutes(authService, secureCookie = webOrigin.startsWith("https://"))
        // Всё, что внутри, доступно только после входа
        authenticate {
            communityRoutes(storage.community, storage.groups, moderators)
            leaderboardRoutes(storage.leaderboard, storage.community, moderators)
            workoutRoutes(parser, storage.workouts, importFormats, RunRecorder(storage.leaderboard, places))
            templateRoutes(storage.templates)
            plannerRoutes(planner)
            analysisRoutes(analyst, storage.workouts)
            goalRoutes(storage.goals)
            profileRoutes(storage.bodies)
            weekPlanRoutes(storage.weekPlans)
        }
    }
}
