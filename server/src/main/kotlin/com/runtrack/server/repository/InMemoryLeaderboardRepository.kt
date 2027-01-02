package com.runtrack.server.repository

import com.runtrack.domain.community.NicknameRules
import com.runtrack.domain.leaderboard.Gender
import com.runtrack.domain.leaderboard.ReportedRunner
import com.runtrack.domain.place.City
import com.runtrack.domain.place.District
import com.runtrack.server.auth.UserId
import com.runtrack.server.leaderboard.RankedRun
import com.runtrack.server.place.CityCatalog
import com.runtrack.server.place.DistrictCatalog
import com.runtrack.server.place.RunPlace
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Хранит рейтинги до перезапуска сервера. Дневник и ники берёт у соседей, как база берёт их из других таблиц. */
class InMemoryLeaderboardRepository(
    private val workouts: WorkoutRepository,
    private val community: CommunityRepository,
    private val cities: CityCatalog = CityCatalog.bundled,
    private val districts: DistrictCatalog = DistrictCatalog.bundled,
) : LeaderboardRepository {
    private val mutex = Mutex()
    private val runs = mutableListOf<OwnedRun>()
    private val members = mutableMapOf<UserId, LeaderboardMember>()
    private val reports = mutableSetOf<Pair<UserId, UserId>>()

    override suspend fun saveRun(owner: UserId, run: RankedRun): Unit = mutex.withLock {
        val now = Clock.System.now()
        val saved = workouts.findAll(owner).map { it.id }.toSet()
        runs.removeAll { it.owner == owner && it.run.id !in saved && now - it.createdAt > LeaderboardRepository.DRAFT_LIFETIME }
        runs += OwnedRun(owner, run, now)
    }

    override suspend fun findRuns(query: RunQuery): Map<String, List<RankedRun>> = mutex.withLock {
        visibleRuns()
            .filterKeys { query.gender == null || members[it]?.gender == query.gender }
            .mapValues { (_, runs) ->
                runs.filter { (query.place == null || it.place.matches(query.place)) && (query.dates == null || it.date in query.dates) }
            }
            .filterValues { it.isNotEmpty() }
            .mapKeys { (user, _) -> nicknameOf(user) }
    }

    override suspend fun findActiveCities(limit: Int): List<City> = mutex.withLock {
        visibleRuns().values.flatten()
            .mapNotNull { it.place?.cityId }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenBy { it.key })
            .take(limit)
            .mapNotNull { cities.find(it.key) }
    }

    override suspend fun findActiveDistricts(cityId: Int): List<District> = mutex.withLock {
        visibleRuns().values.flatten()
            .mapNotNull { run -> run.place?.takeIf { it.cityId == cityId }?.districtId }
            .distinct()
            .mapNotNull(districts::find)
    }

    override suspend fun findMember(user: UserId): LeaderboardMember? = mutex.withLock { members[user] }

    override suspend fun saveMember(user: UserId, isParticipant: Boolean, gender: Gender?): Boolean = mutex.withLock {
        if (community.findRunner(user) == null) return@withLock false
        members[user] = LeaderboardMember(isParticipant, gender, isExcluded = members[user]?.isExcluded ?: false)
        true
    }

    override suspend fun report(reporter: UserId, nickname: String): Boolean = mutex.withLock {
        val runner = findUser(nickname)
        if (runner == null || runner == reporter) return@withLock false
        reports += runner to reporter
        true
    }

    override suspend fun findReported(): List<ReportedRunner> = mutex.withLock {
        reports.groupBy { it.first }
            .filterKeys { members[it]?.isExcluded == false }
            .map { (runner, own) -> ReportedRunner(nicknameOf(runner), own.size) }
            .sortedWith(compareByDescending<ReportedRunner> { it.reportCount }.thenBy { NicknameRules.key(it.nickname) })
    }

    override suspend fun dismissReports(nickname: String): Unit = mutex.withLock {
        findUser(nickname)?.let { runner -> reports.removeAll { it.first == runner } }
    }

    override suspend fun setExcluded(nickname: String, isExcluded: Boolean): Boolean = mutex.withLock {
        val user = findUser(nickname) ?: return@withLock false
        members[user] = members.getValue(user).copy(isExcluded = isExcluded)
        true
    }

    override suspend fun findExcluded(): List<String> = mutex.withLock {
        members.filterValues { it.isExcluded }.keys.map { nicknameOf(it) }.sortedBy(NicknameRules::key)
    }

    // Функции ниже вызываются только внутри mutex.withLock { }

    private suspend fun visibleRuns(): Map<UserId, List<RankedRun>> =
        members.filterValues { it.isParticipant && !it.isExcluded }.mapValues { (user, _) ->
            val saved = workouts.findAll(user).map { it.id }.toSet()
            runs.filter { it.owner == user && it.run.id in saved }.map { it.run }
        }

    private suspend fun findUser(nickname: String): UserId? =
        members.keys.firstOrNull { NicknameRules.key(nicknameOf(it)) == NicknameRules.key(nickname) }

    private suspend fun nicknameOf(user: UserId): String = checkNotNull(community.findRunner(user)).nickname

    private fun RunPlace?.matches(wanted: RunPlace): Boolean =
        this != null && cityId == wanted.cityId && isOutside == wanted.isOutside &&
            (wanted.districtId == null || districtId == wanted.districtId)

    private class OwnedRun(val owner: UserId, val run: RankedRun, val createdAt: Instant)
}
