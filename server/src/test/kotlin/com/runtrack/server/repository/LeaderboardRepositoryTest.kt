package com.runtrack.server.repository

import com.runtrack.domain.leaderboard.Gender
import com.runtrack.domain.leaderboard.ReportedRunner
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.server.auth.UserId
import com.runtrack.server.leaderboard.RankedRun
import com.runtrack.server.place.RunPlace
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate

class InMemoryLeaderboardRepositoryTest {
    private fun user() = UserId(Uuid.random())

    @Test
    fun followsContract() = runBlocking { checkLeaderboardRepository(inMemoryStorage(), user(), user()) }
}

class PostgresLeaderboardRepositoryTest : PostgresTest() {
    @Test
    fun followsContract() = runBlocking {
        val storage = newStorage()
        checkLeaderboardRepository(storage, storage.newUser("anna@example.com"), storage.newUser("boris@example.com"))
    }

    @Test
    fun forgetsRunsThatWereNeverSaved() = runBlocking {
        val storage = newStorage()
        val anna = storage.participant(storage.newUser(), "Anna")
        storage.leaderboard.saveRun(anna, run("saved"))
        storage.leaderboard.saveRun(anna, run("dropped"))
        storage.workouts.save(anna, workout("saved"))
        execute("UPDATE imported_runs SET created_at = now() - interval '2 days'")

        storage.leaderboard.saveRun(anna, run("new"))
        listOf("dropped", "new").forEach { storage.workouts.save(anna, workout(it)) }

        assertEquals(setOf("saved", "new"), storage.leaderboard.runIds("Anna"))
    }

    @Test
    fun deletingUserDeletesResults() = runBlocking {
        val storage = newStorage()
        val anna = storage.participant(storage.newUser(), "Anna")
        storage.leaderboard.saveRun(anna, run("a"))
        storage.workouts.save(anna, workout("a"))

        execute("DELETE FROM users")

        assertEquals(emptyMap(), storage.leaderboard.findRuns(RunQuery()))
        assertNull(storage.leaderboard.findMember(anna))
    }
}

private val kazan = RunPlace(cityId = 551487, isOutside = false)

/** Вахитовский и Советский районы Казани. */
private val center = kazan.copy(districtId = 2133462)
private val soviet = kazan.copy(districtId = 2133467)
private val today = LocalDate(2026, 12, 20)

private fun run(id: String, place: RunPlace? = kazan, date: LocalDate = today) = RankedRun(
    id = id,
    startedAt = Instant.parse("2026-12-20T08:00:00Z"),
    endedAt = Instant.parse("2026-12-20T09:00:00Z"),
    date = date,
    distanceMeters = 10_500,
    place = place,
    best5kSec = 1_500,
    best10kSec = null,
)

private fun workout(id: String) = Workout(id, today, WorkoutType.EASY, distanceMeters = 1_000, durationSec = 300)

private suspend fun Storage.participant(user: UserId, nickname: String, gender: Gender? = null): UserId {
    assertTrue(community.saveNickname(user, nickname))
    assertTrue(leaderboard.saveMember(user, isParticipant = true, gender))
    return user
}

private suspend fun LeaderboardRepository.runIds(nickname: String, query: RunQuery = RunQuery()): Set<String> =
    findRuns(query)[nickname].orEmpty().map { it.id }.toSet()

/** Один набор проверок на обе реализации: память и база обязаны вести себя одинаково. */
private suspend fun checkLeaderboardRepository(storage: Storage, anna: UserId, boris: UserId) {
    checkMembership(storage, anna, boris)
    checkRuns(storage, anna, boris)
    checkModeration(storage, anna, boris)
}

private suspend fun checkMembership(storage: Storage, anna: UserId, boris: UserId) {
    val board = storage.leaderboard
    assertNull(board.findMember(anna))
    assertFalse(board.saveMember(anna, isParticipant = true, gender = null), "сначала нужен ник")

    storage.participant(anna, "Анна", Gender.FEMALE)
    assertEquals(LeaderboardMember(isParticipant = true, Gender.FEMALE), board.findMember(anna))
    storage.participant(boris, "Boris")
}

private suspend fun checkRuns(storage: Storage, anna: UserId, boris: UserId) {
    val board = storage.leaderboard
    val outside = kazan.copy(isOutside = true)
    val old = LocalDate(2026, 1, 5)
    board.saveRun(anna, run("city"))
    assertEquals(emptyMap(), board.findRuns(RunQuery()), "тренировки ещё нет в дневнике")

    board.saveRun(anna, run("forest", outside))
    board.saveRun(anna, run("nowhere", place = null, date = old))
    board.saveRun(boris, run("boris"))
    listOf("city", "forest", "nowhere").forEach { storage.workouts.save(anna, workout(it)) }
    // Чужой id не поможет присвоить чужой результат
    storage.workouts.save(boris, workout("boris"))
    storage.workouts.save(boris, workout("typed-by-hand"))

    assertEquals(listOf(run("city")), board.findRuns(RunQuery(kazan))["Анна"], "числа из файла, а не из дневника")
    assertEquals(setOf("city", "forest", "nowhere"), board.runIds("Анна"))
    assertEquals(setOf("boris"), board.runIds("Boris"))
    assertEquals(setOf("forest"), board.runIds("Анна", RunQuery(outside)))
    assertEquals(setOf("nowhere"), board.runIds("Анна", RunQuery(dates = old..old)))
    assertEquals(setOf("Анна"), board.findRuns(RunQuery(gender = Gender.FEMALE)).keys)
    assertEquals(emptySet(), board.findRuns(RunQuery(gender = Gender.MALE)).keys, "пол Бориса неизвестен")
    assertEquals(listOf(kazan.cityId), board.findActiveCities(limit = 5).map { it.id })

    assertEquals(emptyList(), board.findActiveDistricts(kazan.cityId), "у этих пробежек района нет")

    board.saveRun(anna, run("center", center))
    board.saveRun(boris, run("soviet", soviet))
    storage.workouts.save(anna, workout("center"))
    storage.workouts.save(boris, workout("soviet"))
    assertEquals(listOf(run("center", center)), board.findRuns(RunQuery(center))["Анна"])
    assertEquals(setOf("Анна"), board.findRuns(RunQuery(center)).keys)
    assertEquals(setOf("city", "center"), board.runIds("Анна", RunQuery(kazan)), "город включает свои районы")
    assertEquals(setOf(center.districtId, soviet.districtId), board.findActiveDistricts(kazan.cityId).map { it.id }.toSet())
    assertEquals(emptyList(), board.findActiveDistricts(cityId = 524901))
    storage.workouts.delete(anna, "center")

    storage.workouts.delete(anna, "city")
    assertEquals(setOf("forest", "nowhere"), board.runIds("Анна"))

    board.saveMember(anna, isParticipant = false, Gender.FEMALE)
    assertEquals(setOf("Boris"), board.findRuns(RunQuery()).keys)
    board.saveMember(anna, isParticipant = true, Gender.FEMALE)
}

private suspend fun checkModeration(storage: Storage, anna: UserId, boris: UserId) {
    val board = storage.leaderboard
    assertFalse(board.report(anna, "Анна"), "на себя")
    assertFalse(board.report(anna, "Nobody"))
    repeat(2) { assertTrue(board.report(anna, "boris")) }
    assertEquals(listOf(ReportedRunner("Boris", reportCount = 1)), board.findReported())

    board.dismissReports("Boris")
    assertEquals(emptyList(), board.findReported())

    board.report(boris, "Анна")
    assertTrue(board.setExcluded("Анна", isExcluded = true))
    assertEquals(emptyList(), board.findReported(), "уже разобрали")
    assertEquals(listOf("Анна"), board.findExcluded())
    assertEquals(setOf("Boris"), board.findRuns(RunQuery()).keys)

    // Выйти и войти снова, чтобы вернуться в таблицу, нельзя
    board.saveMember(anna, isParticipant = false, gender = null)
    board.saveMember(anna, isParticipant = true, gender = null)
    assertEquals(true, board.findMember(anna)?.isExcluded)

    assertTrue(board.setExcluded("Анна", isExcluded = false))
    assertEquals(setOf("Анна", "Boris"), board.findRuns(RunQuery()).keys)
    assertFalse(board.setExcluded("Nobody", isExcluded = true))
}
