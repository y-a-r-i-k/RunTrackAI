package com.runtrack.server.community

import com.runtrack.domain.community.CommunityProfile
import com.runtrack.domain.community.ModerationBoard
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewHomeCity
import com.runtrack.domain.community.NewNickname
import com.runtrack.domain.community.NewReport
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.NicknameRules
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.server.auth.currentUser
import com.runtrack.server.auth.userId
import com.runtrack.server.place.CityCatalog
import com.runtrack.server.repository.CommunityRepository
import com.runtrack.server.repository.GroupRepository
import com.runtrack.server.repository.TopicFilter
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.ratelimit.RateLimitConfig
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import kotlin.time.Duration.Companion.minutes

internal const val PAGE_SIZE = 30
private const val MAX_REPORTED = 100
internal const val MAX_CITIES = 20
internal val WRITE_LIMIT = RateLimitName("community")

/** Не больше 10 тем, комментариев и жалоб в минуту от одного человека: спам-программе этого мало, живому хватит. */
fun RateLimitConfig.limitCommunityWriting() {
    register(WRITE_LIMIT) {
        rateLimiter(limit = 10, refillPeriod = 1.minutes)
        // По человеку, а не по адресу: за одним Wi-Fi могут сидеть несколько бегунов
        requestKey { call -> call.userId() }
    }
    // В чате пишут короче и чаще, чем на форуме
    register(CHAT_LIMIT) {
        rateLimiter(limit = 30, refillPeriod = 1.minutes)
        requestKey { call -> call.userId() }
    }
}

/**
 * Модераторы назначаются по почте в переменной окружения. Через API эту роль получить нельзя,
 * поэтому её не украсть подделанным запросом.
 */
fun moderatorEmails(env: Map<String, String>): Set<String> =
    env["MODERATOR_EMAILS"].orEmpty().split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()

/** Подключается внутри authenticate { }. */
fun Route.communityRoutes(
    repository: CommunityRepository,
    groups: GroupRepository,
    moderators: Set<String>,
    cities: CityCatalog = CityCatalog.bundled,
) {
    val signals = ChatSignals()
    route("/community") {
        profileRoutes(repository, moderators, cities)
        readingRoutes(repository, cities)
        rateLimit(WRITE_LIMIT) { writingRoutes(repository, cities) }
        chatRoutes(repository, cities, signals)
        blockRoutes(repository)
        followRoutes(repository)
        groupRoutes(repository, groups, moderators)
        moderationRoutes(repository, moderators)

        delete("/posts/{id}") {
            val id = call.pathId()
            // Узнаём до удаления: потом спросить будет не о чем
            val chatCity = repository.findChatCity(id)
            // Своё удаляем, чужое скрывает модератор, а в группе и её основатель. Остальным отвечаем так же, как о несуществующем
            val isDone = repository.deleteOwn(call.userId(), id) ||
                repository.hideInOwnGroup(call.userId(), id) ||
                (call.isModerator(moderators) && repository.hide(id))
            // Запись должна исчезнуть и у тех, у кого чат сейчас открыт
            if (isDone && chatCity != null) signals.markChanged(chatCity)
            call.respondDone(isDone, AppError.PostNotFound)
        }
    }
}

private fun Route.profileRoutes(repository: CommunityRepository, moderators: Set<String>, cities: CityCatalog) {
    route("/profile") {
        get { call.respond(call.profile(repository, moderators)) }

        put {
            val nickname = call.receive<NewNickname>().nickname
            val problem = NicknameRules.problem(nickname)
            when {
                problem != null -> call.respond(HttpStatusCode.UnprocessableEntity, ErrorResponse(problem))
                // Иначе после запрета можно было бы писать под чужим видом в уже опубликованных темах
                repository.findRunner(call.userId())?.isBanned == true -> call.respondForbidden(AppError.WritingBanned)
                repository.saveNickname(call.userId(), nickname) -> call.respond(call.profile(repository, moderators))
                else -> call.respond(HttpStatusCode.Conflict, ErrorResponse(AppError.NicknameTaken))
            }
        }

        put("/city") {
            val cityId = call.receive<NewHomeCity>().cityId
            when {
                !cities.knows(cityId) -> call.respondUnknownCity()
                repository.saveHomeCity(call.userId(), cityId) -> call.respond(call.profile(repository, moderators))
                else -> call.respondForbidden(AppError.NicknameNeeded)
            }
        }
    }
}

private fun Route.readingRoutes(repository: CommunityRepository, cities: CityCatalog) {
    get("/cities") {
        val query = call.request.queryParameters["query"].orEmpty()
        // Пока ничего не введено, подсказываем города, где уже есть с кем поговорить
        call.respond(
            if (query.isBlank()) repository.findActiveCities(call.userId(), MAX_CITIES) else cities.search(query, MAX_CITIES),
        )
    }

    get("/topics") { call.respond(repository.findTopics(call.userId(), call.topicFilter(), call.pageStart(), PAGE_SIZE)) }

    get("/topics/{id}/comments") {
        val page = repository.findComments(call.userId(), call.pathId(), call.pageStart(), PAGE_SIZE)
        if (page != null) call.respond(page) else call.respondNotFound(AppError.PostNotFound)
    }
}

private fun Route.writingRoutes(repository: CommunityRepository, cities: CityCatalog) {
    post("/topics") {
        val topic = call.receive<NewTopic>()
        if (!cities.knows(topic.cityId)) return@post call.respondUnknownCity()
        if (!call.mayWrite(repository)) return@post
        val created = repository.addTopic(call.userId(), topic)
        if (created != null) call.respond(HttpStatusCode.Created, created) else call.respondNotFound(AppError.GroupNotFound)
    }

    post("/topics/{id}/comments") {
        val comment = call.receive<NewComment>()
        if (!call.mayWrite(repository)) return@post
        val created = repository.addComment(call.userId(), call.pathId(), comment)
        if (created != null) call.respond(HttpStatusCode.Created, created) else call.respondNotFound(AppError.PostNotFound)
    }

    // Пожаловаться может и тот, кому запретили писать
    post("/posts/{id}/reports") {
        val isDone = repository.report(call.userId(), call.pathId(), call.receive<NewReport>().reason)
        call.respondDone(isDone, AppError.PostNotFound)
    }
}

private fun Route.blockRoutes(repository: CommunityRepository) {
    route("/blocks") {
        get { call.respond(repository.findBlocked(call.userId())) }
        put("/{nickname}") { call.respondDone(repository.block(call.userId(), call.nickname()), AppError.RunnerNotFound) }
        delete("/{nickname}") {
            repository.unblock(call.userId(), call.nickname())
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private fun Route.followRoutes(repository: CommunityRepository) {
    route("/follows") {
        get { call.respond(repository.findFollowed(call.userId())) }
        put("/{nickname}") { call.respondDone(repository.follow(call.userId(), call.nickname()), AppError.RunnerNotFound) }
        delete("/{nickname}") {
            repository.unfollow(call.userId(), call.nickname())
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private fun Route.moderationRoutes(repository: CommunityRepository, moderators: Set<String>) {
    get("/moderation") {
        call.onlyModerator(moderators) {
            call.respond(ModerationBoard(repository.findReported(MAX_REPORTED), repository.findBanned()))
        }
    }

    delete("/posts/{id}/reports") {
        call.onlyModerator(moderators) {
            repository.dismissReports(call.pathId())
            call.respond(HttpStatusCode.NoContent)
        }
    }

    route("/bans/{nickname}") {
        put {
            call.onlyModerator(moderators) {
                call.respondDone(repository.setBanned(call.nickname(), isBanned = true), AppError.RunnerNotFound)
            }
        }
        delete {
            call.onlyModerator(moderators) {
                call.respondDone(repository.setBanned(call.nickname(), isBanned = false), AppError.RunnerNotFound)
            }
        }
    }
}

internal fun ApplicationCall.isModerator(moderators: Set<String>): Boolean = currentUser().email in moderators

/** Права модератора общие у «Сообщества» и рейтингов. */
internal suspend fun ApplicationCall.onlyModerator(moderators: Set<String>, action: suspend () -> Unit) {
    if (isModerator(moderators)) action() else respondForbidden(AppError.ModeratorOnly)
}

private suspend fun ApplicationCall.profile(repository: CommunityRepository, moderators: Set<String>): CommunityProfile {
    val runner = repository.findRunner(userId())
    return CommunityProfile(runner?.nickname, isModerator(moderators), isBanned = runner?.isBanned ?: false, city = runner?.city)
}

/** Если писать нельзя, сразу отвечает почему. */
internal suspend fun ApplicationCall.mayWrite(repository: CommunityRepository): Boolean {
    val runner = repository.findRunner(userId())
    val problem = when {
        runner == null -> AppError.NicknameNeeded
        runner.isBanned -> AppError.WritingBanned
        else -> return true
    }
    respondForbidden(problem)
    return false
}

/** Город можно и не указывать, но указанный должен быть в списке. */
private fun CityCatalog.knows(cityId: Int?): Boolean = cityId == null || find(cityId) != null

internal suspend fun ApplicationCall.respondUnknownCity() =
    respond(HttpStatusCode.UnprocessableEntity, ErrorResponse(AppError.CityNotFound))

private fun ApplicationCall.topicFilter(): TopicFilter {
    val parameters = request.queryParameters
    val city = parameters["city"]
    val group = parameters["group"]
    return when {
        city != null -> TopicFilter.InCity(city.toIntOrNull() ?: throw BadRequestException("Неверный city"))
        group != null -> TopicFilter.InGroup(group.toLongOrNull() ?: throw BadRequestException("Неверный group"))
        parameters["followed"] == "true" -> TopicFilter.Followed
        else -> TopicFilter.All
    }
}

internal fun ApplicationCall.pathId(): Long = parameters["id"]?.toLongOrNull() ?: throw BadRequestException("Неверный id")

internal fun ApplicationCall.nickname(): String =
    parameters["nickname"]?.takeIf(NicknameRules::isValid) ?: throw BadRequestException("Неверный ник")

/** null, если нужна первая страница. */
internal fun ApplicationCall.pageStart(): Long? =
    request.queryParameters["before"]?.let { it.toLongOrNull() ?: throw BadRequestException("Неверный before") }

internal suspend fun ApplicationCall.respondDone(isDone: Boolean, otherwise: AppError) =
    if (isDone) respond(HttpStatusCode.NoContent) else respondNotFound(otherwise)

internal suspend fun ApplicationCall.respondNotFound(reason: AppError) =
    respond(HttpStatusCode.NotFound, ErrorResponse(reason))

private suspend fun ApplicationCall.respondForbidden(reason: AppError) =
    respond(HttpStatusCode.Forbidden, ErrorResponse(reason))
