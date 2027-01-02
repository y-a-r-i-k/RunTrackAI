package com.runtrack.server.leaderboard

import com.runtrack.domain.community.NicknameRules
import com.runtrack.domain.leaderboard.Gender
import com.runtrack.domain.leaderboard.LeaderboardMetric
import com.runtrack.domain.leaderboard.LeaderboardModeration
import com.runtrack.domain.leaderboard.LeaderboardProfile
import com.runtrack.domain.leaderboard.NewParticipation
import com.runtrack.domain.model.WORKOUT_YEARS
import com.runtrack.domain.week.weekOf
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.server.auth.userId
import com.runtrack.server.community.isModerator
import com.runtrack.server.community.onlyModerator
import com.runtrack.server.place.CityCatalog
import com.runtrack.server.place.RunPlace
import com.runtrack.server.repository.CommunityRepository
import com.runtrack.server.repository.LeaderboardRepository
import com.runtrack.server.repository.RunQuery
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import kotlinx.datetime.LocalDate

private const val MAX_CITIES = 20

/** Подключается внутри authenticate { }. */
fun Route.leaderboardRoutes(
    repository: LeaderboardRepository,
    community: CommunityRepository,
    moderators: Set<String>,
    cities: CityCatalog = CityCatalog.bundled,
) {
    route("/leaderboard") {
        get {
            val metric = call.enumParameter<LeaderboardMetric>("metric") ?: throw BadRequestException("Нужен metric")
            val today = call.today()
            val query = RunQuery(
                place = call.place(),
                gender = call.enumParameter<Gender>("gender"),
                // Старые пробежки сумме за неделю не нужны, незачем и читать их из базы
                dates = if (metric == LeaderboardMetric.WEEK_DISTANCE) weekOf(today) else null,
            )
            val myNickname = community.findRunner(call.userId())?.nickname
            val board = leaderboard(metric, repository.findRuns(query), today, myNickname)
            call.respond(board.copy(districts = query.place?.let { repository.findActiveDistricts(it.cityId) }.orEmpty()))
        }

        get("/cities") {
            val query = call.request.queryParameters["query"].orEmpty()
            // Пока ничего не введено, подсказываем города, где таблицы не пустые
            call.respond(if (query.isBlank()) repository.findActiveCities(MAX_CITIES) else cities.search(query, MAX_CITIES))
        }

        route("/profile") {
            get { call.respond(call.profile(repository, community, moderators)) }

            put {
                val participation = call.receive<NewParticipation>()
                if (repository.saveMember(call.userId(), participation.isParticipant, participation.gender)) {
                    call.respond(call.profile(repository, community, moderators))
                } else {
                    call.respond(HttpStatusCode.Forbidden, ErrorResponse(AppError.NicknameNeeded))
                }
            }
        }

        put("/reports/{nickname}") { call.respondDone(repository.report(call.userId(), call.nickname())) }

        moderationRoutes(repository, moderators)
    }
}

private fun Route.moderationRoutes(repository: LeaderboardRepository, moderators: Set<String>) {
    get("/moderation") {
        call.onlyModerator(moderators) {
            call.respond(LeaderboardModeration(repository.findReported(), repository.findExcluded()))
        }
    }

    // Отклоняет все жалобы на бегуна
    delete("/reports/{nickname}") {
        call.onlyModerator(moderators) {
            repository.dismissReports(call.nickname())
            call.respond(HttpStatusCode.NoContent)
        }
    }

    route("/excluded/{nickname}") {
        put { call.onlyModerator(moderators) { call.respondDone(repository.setExcluded(call.nickname(), isExcluded = true)) } }
        delete { call.onlyModerator(moderators) { call.respondDone(repository.setExcluded(call.nickname(), isExcluded = false)) } }
    }
}

private suspend fun ApplicationCall.profile(
    repository: LeaderboardRepository,
    community: CommunityRepository,
    moderators: Set<String>,
): LeaderboardProfile {
    val runner = community.findRunner(userId())
    val member = repository.findMember(userId())
    return LeaderboardProfile(
        nickname = runner?.nickname,
        isParticipant = member?.isParticipant ?: false,
        gender = member?.gender,
        isExcluded = member?.isExcluded ?: false,
        isModerator = isModerator(moderators),
        city = runner?.city,
    )
}

/** «Сегодня» знает только приложение: у сервера и бегуна разные часовые пояса. На чужие результаты оно не влияет. */
private fun ApplicationCall.today(): LocalDate =
    request.queryParameters["today"]?.let(LocalDate.Formats.ISO::parseOrNull)?.takeIf { it.year in WORKOUT_YEARS }
        ?: throw BadRequestException("Неверный today")

/** null, если нужны все места. */
private fun ApplicationCall.place(): RunPlace? {
    val cityId = request.queryParameters["city"] ?: return null
    return RunPlace(
        cityId = cityId.toIntOrNull() ?: throw BadRequestException("Неверный city"),
        isOutside = request.queryParameters["outside"] == "true",
        districtId = request.queryParameters["district"]?.let { it.toIntOrNull() ?: throw BadRequestException("Неверный district") },
    )
}

private inline fun <reified T : Enum<T>> ApplicationCall.enumParameter(name: String): T? =
    request.queryParameters[name]?.let { value ->
        enumValues<T>().find { it.name == value } ?: throw BadRequestException("Неверный $name")
    }

private fun ApplicationCall.nickname(): String =
    parameters["nickname"]?.takeIf(NicknameRules::isValid) ?: throw BadRequestException("Неверный ник")

private suspend fun ApplicationCall.respondDone(isDone: Boolean) =
    if (isDone) respond(HttpStatusCode.NoContent) else respond(HttpStatusCode.NotFound, ErrorResponse(AppError.RunnerNotFound))
