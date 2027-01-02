package com.runtrack.server.leaderboard

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.leaderboard.Gender
import com.runtrack.domain.leaderboard.Leaderboard
import com.runtrack.domain.leaderboard.LeaderboardModeration
import com.runtrack.domain.leaderboard.LeaderboardProfile
import com.runtrack.domain.leaderboard.LeaderboardRow
import com.runtrack.domain.leaderboard.ReportedRunner
import com.runtrack.domain.place.City
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import com.runtrack.network.ErrorResponse
import com.runtrack.server.postJson
import com.runtrack.server.putJson
import com.runtrack.server.serverTest
import com.runtrack.server.signedInBrowser
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.server.testing.ApplicationTestBuilder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.serialization.json.Json

private const val MOSCOW = 524901

class LeaderboardRoutesTest {

    @Test
    fun everythingRequiresSignIn() = serverTest {
        listOf("", "/cities", "/profile", "/moderation").forEach {
            assertEquals(HttpStatusCode.Unauthorized, client.get("/leaderboard$it").status, it)
        }
        assertEquals(HttpStatusCode.Unauthorized, client.putJson("/leaderboard/profile", """{"isParticipant":true}""").status)
        assertEquals(HttpStatusCode.Unauthorized, client.put("/leaderboard/reports/Anna").status)
        assertEquals(HttpStatusCode.Unauthorized, client.put("/leaderboard/excluded/Anna").status)
    }

    @Test
    fun participationIsOffUntilRunnerTurnsItOn() = serverTest {
        val anna = signedInBrowser()
        assertEquals(LeaderboardProfile(), anna.read("/profile"))
        anna.participate().assertFails(HttpStatusCode.Forbidden, AppError.NicknameNeeded)

        anna.putJson("/community/profile", """{"nickname":"Анна"}""")
        anna.saveRun()
        assertEquals(Leaderboard(emptyList()), anna.board("WEEK_DISTANCE"))

        anna.participate(gender = "FEMALE")
        assertEquals(LeaderboardProfile("Анна", isParticipant = true, gender = Gender.FEMALE), anna.read("/profile"))
        assertEquals(listOf("Анна"), anna.board("WEEK_DISTANCE").top.map { it.nickname })
    }

    /** Главная защита от подделок: рейтинг видит то, что прочитал сервер, а не то, что прислало приложение. */
    @Test
    fun editedNumbersDoNotReachLeaderboard() = serverTest {
        val anna = runner("Анна")
        anna.saveRun(distanceMeters = 42_195, durationSec = 7_200)
        // Тренировка, записанная вручную, в рейтинг не идёт совсем
        anna.saveWorkout("manual", distanceMeters = 100_000, durationSec = 36_000)

        val row = LeaderboardRow(rank = 1, nickname = "Анна", value = 6_005)
        assertEquals(Leaderboard(listOf(row), row), anna.board("WEEK_DISTANCE"))
    }

    @Test
    fun boardsByCityAndGender() = serverTest {
        val anna = runner("Анна", gender = "FEMALE").apply { saveRun(secPerKm = 300) }
        runner("Boris").saveRun(secPerKm = 280)
        runner("Vera").saveRun(secPerKm = 320, latitude = 59.95, longitude = 30.3)

        assertEquals(listOf("Boris", "Анна", "Vera"), anna.board("BEST_5K").top.map { it.nickname })
        assertEquals(listOf("Boris", "Анна"), anna.board("BEST_5K", "&city=$MOSCOW").top.map { it.nickname })
        assertEquals(emptyList(), anna.board("BEST_5K", "&city=$MOSCOW&outside=true").top)
        assertEquals(listOf("Анна"), anna.board("BEST_5K", "&gender=FEMALE").top.map { it.nickname })
        assertEquals(emptyList(), anna.board("BEST_10K").top)
        assertEquals("Moscow", anna.read<List<City>>("/cities").first().name)
        assertEquals("Kazan", anna.read<List<City>>("/cities?query=Kazan").first().name)
    }

    @Test
    fun boardsByDistrict() = serverTest {
        // Середина на 55,723: это Якиманка. У Бориса 55,773, Тверской район
        val anna = runner("Анна").apply { saveRun() }
        runner("Boris").saveRun(latitude = 55.80)

        val moscow = anna.board("BEST_5K", "&city=$MOSCOW")
        assertEquals(2, moscow.top.size)
        assertEquals(setOf("Якиманка", "Тверской район"), moscow.districts.map { it.nameIn(Language.RUSSIAN) }.toSet())

        val yakimanka = moscow.districts.first { it.nameIn(Language.RUSSIAN) == "Якиманка" }
        assertEquals(listOf("Анна"), anna.board("BEST_5K", "&city=$MOSCOW&district=${yakimanka.id}").top.map { it.nickname })
        assertEquals(emptyList(), anna.board("BEST_5K").districts, "без города районы не нужны")
    }

    @Test
    fun moderatorRemovesAndReturnsRunner() = serverTest(moderators = setOf("boss@example.com")) {
        val anna = runner("Анна").apply { saveRun() }
        val boris = runner("Boris")
        val boss = signedInBrowser("boss@example.com")
        val annaInUrl = "Анна".encodeURLPathPart()

        assertEquals(HttpStatusCode.NoContent, boris.put("/leaderboard/reports/$annaInUrl").status)
        boris.put("/leaderboard/reports/Nobody").assertFails(HttpStatusCode.NotFound, AppError.RunnerNotFound)
        assertEquals(LeaderboardModeration(listOf(ReportedRunner("Анна", 1)), emptyList()), boss.read("/moderation"))

        boris.get("/leaderboard/moderation").assertFails(HttpStatusCode.Forbidden, AppError.ModeratorOnly)
        boris.put("/leaderboard/excluded/$annaInUrl").assertFails(HttpStatusCode.Forbidden, AppError.ModeratorOnly)
        boris.delete("/leaderboard/reports/$annaInUrl").assertFails(HttpStatusCode.Forbidden, AppError.ModeratorOnly)

        assertEquals(HttpStatusCode.NoContent, boss.put("/leaderboard/excluded/$annaInUrl").status)
        assertEquals(emptyList(), boris.board("WEEK_DISTANCE").top)
        assertEquals(true, anna.read<LeaderboardProfile>("/profile").isExcluded)

        boss.delete("/leaderboard/excluded/$annaInUrl")
        assertEquals(listOf("Анна"), boris.board("WEEK_DISTANCE").top.map { it.nickname })
    }

    @Test
    fun wrongParametersAreRejected() = serverTest {
        val anna = signedInBrowser()
        listOf(
            "", "?metric=STREAK", "?metric=SPEED&today=2026-12-20", "?metric=STREAK&today=вчера", "?metric=STREAK&today=9999-01-01",
            "?metric=STREAK&today=2026-12-20&city=Moscow",
            "?metric=STREAK&today=2026-12-20&city=$MOSCOW&district=Arbat", "?metric=STREAK&today=2026-12-20&gender=' OR 1=1 --",
        ).forEach { query ->
            val address = query.replace(" ", "%20").replace("'", "%27")
            assertEquals(HttpStatusCode.BadRequest, anna.get("/leaderboard$address").status, query)
        }
        assertEquals(HttpStatusCode.BadRequest, anna.put("/leaderboard/reports/%3Cscript%3E").status)
    }

    private suspend fun ApplicationTestBuilder.runner(nickname: String, gender: String? = null): HttpClient =
        signedInBrowser("user${nickname.hashCode()}@example.com").also {
            it.putJson("/community/profile", """{"nickname":"$nickname"}""")
            assertEquals(HttpStatusCode.OK, it.participate(gender).status)
        }

    private suspend fun HttpClient.participate(gender: String? = null) =
        putJson("/leaderboard/profile", """{"isParticipant":true,"gender":${gender?.let { "\"$it\"" }}}""")

    /** Весь путь бегуна: файл, проверка итогов, сохранение. Приложение может прислать и другие числа. */
    private suspend fun HttpClient.saveRun(
        secPerKm: Int = 300,
        latitude: Double = 55.75,
        longitude: Double = 37.61,
        distanceMeters: Int = 6_005,
        durationSec: Int = 1_800,
    ) {
        val response = post("/workouts/import/gpx") {
            contentType(ContentType("application", "gpx+xml"))
            setBody(longGpx(6, secPerKm, latitude = latitude, longitude = longitude).encodeToByteArray())
        }
        val result = Json.decodeFromString<GpxImportResult>(response.bodyAsText()) as GpxImportResult.Success
        saveWorkout(assertNotNull(result.run.workoutId), distanceMeters, durationSec)
    }

    private suspend fun HttpClient.saveWorkout(id: String, distanceMeters: Int, durationSec: Int) {
        val json = """{"id":"$id","date":"2026-12-20","type":"EASY","distanceMeters":$distanceMeters,"durationSec":$durationSec}"""
        assertEquals(HttpStatusCode.Created, postJson("/workouts", json).status)
    }

    private suspend fun HttpClient.board(metric: String, more: String = ""): Leaderboard =
        read("?metric=$metric&today=2026-12-20$more")

    private suspend inline fun <reified T> HttpClient.read(path: String): T =
        Json.decodeFromString(get("/leaderboard$path").bodyAsText())

    private suspend fun HttpResponse.assertFails(status: HttpStatusCode, reason: AppError) {
        assertEquals(status, this.status)
        assertEquals(ErrorResponse(reason), Json.decodeFromString(bodyAsText()))
    }
}
