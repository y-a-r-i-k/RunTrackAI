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
import java.time.ZoneOffset
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant
import kotlin.uuid.Uuid
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.core.innerJoin
import org.jetbrains.exposed.v1.core.isNotNull
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.core.lessEq
import org.jetbrains.exposed.v1.core.notInSubQuery
import org.jetbrains.exposed.v1.datetime.date
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.jdbc.upsert

private object ImportedRunsTable : Table("imported_runs") {
    val id = text("id")
    val ownerId = uuid("owner_id") references UsersTable.id
    val startedAt = timestampWithTimeZone("started_at")
    val endedAt = timestampWithTimeZone("ended_at")
    val date = date("date")
    val distanceMeters = integer("distance_meters")
    val cityId = integer("city_id").nullable()
    val isOutside = bool("is_outside")
    val districtId = integer("district_id").nullable()
    val best5kSec = integer("best_5k_sec").nullable()
    val best10kSec = integer("best_10k_sec").nullable()
    val createdAt = timestampWithTimeZone("created_at").databaseGenerated()

    override val primaryKey = PrimaryKey(id)
}

private object RunnersTable : Table("leaderboard_members") {
    val userId = uuid("user_id") references ProfilesTable.userId
    val isParticipant = bool("is_participant")
    val gender = varchar("gender", 10).nullable()

    // Значение по умолчанию ставит база. Иначе повторное включение участия сняло бы решение модератора
    val isExcluded = bool("is_excluded").databaseGenerated()

    override val primaryKey = PrimaryKey(userId)
}

private object RunnerReportsTable : Table("leaderboard_reports") {
    val runnerId = uuid("runner_id") references RunnersTable.userId
    val reporterId = uuid("reporter_id") references UsersTable.id

    override val primaryKey = PrimaryKey(runnerId, reporterId)
}

class PostgresLeaderboardRepository(
    private val database: AppDatabase,
    private val cities: CityCatalog = CityCatalog.bundled,
    private val districts: DistrictCatalog = DistrictCatalog.bundled,
) : LeaderboardRepository {

    private val membersWithNicknames = RunnersTable.innerJoin(ProfilesTable, { userId }, { userId })

    /** Итоги файла считаются, только пока у того же бегуна есть тренировка с этим id. */
    private val visibleRuns = ImportedRunsTable
        .innerJoin(WorkoutsTable, { id }, { id }) { WorkoutsTable.ownerId eq ImportedRunsTable.ownerId }
        .innerJoin(RunnersTable, { ImportedRunsTable.ownerId }, { userId }) {
            (RunnersTable.isParticipant eq true) and (RunnersTable.isExcluded eq false)
        }

    override suspend fun saveRun(owner: UserId, run: RankedRun) {
        database.query {
            val oldest = (Clock.System.now() - LeaderboardRepository.DRAFT_LIFETIME).toOffsetDateTime()
            ImportedRunsTable.deleteWhere {
                (ownerId eq owner.value) and (createdAt less oldest) and
                    (id notInSubQuery WorkoutsTable.select(WorkoutsTable.id).where { WorkoutsTable.ownerId eq owner.value })
            }
            ImportedRunsTable.insert {
                it[id] = run.id
                it[ownerId] = owner.value
                it[startedAt] = run.startedAt.toOffsetDateTime()
                it[endedAt] = run.endedAt.toOffsetDateTime()
                it[date] = run.date
                it[distanceMeters] = run.distanceMeters
                it[cityId] = run.place?.cityId
                it[isOutside] = run.place?.isOutside ?: false
                it[districtId] = run.place?.districtId
                it[best5kSec] = run.best5kSec
                it[best10kSec] = run.best10kSec
            }
        }
    }

    override suspend fun findRuns(query: RunQuery): Map<String, List<RankedRun>> = database.query {
        val runs = visibleRuns.innerJoin(ProfilesTable, { RunnersTable.userId }, { userId })
            .select(ImportedRunsTable.columns + ProfilesTable.nickname)
        query.place?.let { place ->
            runs.andWhere { (ImportedRunsTable.cityId eq place.cityId) and (ImportedRunsTable.isOutside eq place.isOutside) }
            place.districtId?.let { district -> runs.andWhere { ImportedRunsTable.districtId eq district } }
        }
        query.gender?.let { gender -> runs.andWhere { RunnersTable.gender eq gender.name } }
        query.dates?.let { dates ->
            runs.andWhere { (ImportedRunsTable.date greaterEq dates.start) and (ImportedRunsTable.date lessEq dates.endInclusive) }
        }
        runs.groupBy({ it[ProfilesTable.nickname] }, { it.toRun() })
    }

    override suspend fun findActiveCities(limit: Int): List<City> = database.query {
        val runCount = ImportedRunsTable.id.count()
        visibleRuns.select(ImportedRunsTable.cityId, runCount)
            .where { ImportedRunsTable.cityId.isNotNull() }
            .groupBy(ImportedRunsTable.cityId)
            .orderBy(runCount to SortOrder.DESC, ImportedRunsTable.cityId to SortOrder.ASC)
            .limit(limit)
            .mapNotNull { row -> row[ImportedRunsTable.cityId]?.let(cities::find) }
    }

    override suspend fun findActiveDistricts(cityId: Int): List<District> = database.query {
        visibleRuns.select(ImportedRunsTable.districtId)
            .where { ImportedRunsTable.cityId eq cityId }
            .withDistinct()
            .mapNotNull { row -> row[ImportedRunsTable.districtId]?.let(districts::find) }
    }

    override suspend fun findMember(user: UserId): LeaderboardMember? = database.query {
        RunnersTable.selectAll().where { RunnersTable.userId eq user.value }.singleOrNull()?.let {
            LeaderboardMember(it[RunnersTable.isParticipant], it[RunnersTable.gender]?.let(Gender::valueOf), it[RunnersTable.isExcluded])
        }
    }

    override suspend fun saveMember(user: UserId, isParticipant: Boolean, gender: Gender?): Boolean = database.query {
        val hasNickname = ProfilesTable.select(ProfilesTable.userId).where { ProfilesTable.userId eq user.value }.any()
        if (hasNickname) {
            RunnersTable.upsert {
                it[userId] = user.value
                it[RunnersTable.isParticipant] = isParticipant
                it[RunnersTable.gender] = gender?.name
            }
        }
        hasNickname
    }

    override suspend fun report(reporter: UserId, nickname: String): Boolean = database.query {
        val runner = findUser(nickname)
        if (runner == null || runner == reporter.value) return@query false
        RunnerReportsTable.insertIgnore {
            it[runnerId] = runner
            it[reporterId] = reporter.value
        }
        true
    }

    override suspend fun findReported(): List<ReportedRunner> = database.query {
        val reportCount = RunnerReportsTable.reporterId.count()
        membersWithNicknames.innerJoin(RunnerReportsTable, { RunnersTable.userId }, { runnerId })
            .select(ProfilesTable.nickname, reportCount)
            .where { RunnersTable.isExcluded eq false }
            .groupBy(ProfilesTable.nickname)
            .map { ReportedRunner(it[ProfilesTable.nickname], it[reportCount].toInt()) }
            // Сортирует код, а не база: порядок букв в ней зависит от языка, с которым её создали
            .sortedWith(compareByDescending<ReportedRunner> { it.reportCount }.thenBy { NicknameRules.key(it.nickname) })
    }

    override suspend fun dismissReports(nickname: String) {
        database.query {
            findUser(nickname)?.let { runner -> RunnerReportsTable.deleteWhere { runnerId eq runner } }
        }
    }

    override suspend fun setExcluded(nickname: String, isExcluded: Boolean): Boolean = database.query {
        val runner = findUser(nickname) ?: return@query false
        RunnersTable.update({ RunnersTable.userId eq runner }) { it[RunnersTable.isExcluded] = isExcluded } > 0
    }

    override suspend fun findExcluded(): List<String> = database.query {
        membersWithNicknames.select(ProfilesTable.nickname)
            .where { RunnersTable.isExcluded eq true }
            .map { it[ProfilesTable.nickname] }
            .sortedBy(NicknameRules::key)
    }

    /** Только среди тех, кто хоть раз участвовал. */
    private fun findUser(nickname: String): Uuid? =
        membersWithNicknames.select(RunnersTable.userId)
            .where { ProfilesTable.nicknameKey eq NicknameRules.key(nickname) }
            .singleOrNull()
            ?.get(RunnersTable.userId)

    private fun ResultRow.toRun() = RankedRun(
        id = this[ImportedRunsTable.id],
        startedAt = this[ImportedRunsTable.startedAt].toInstant().toKotlinInstant(),
        endedAt = this[ImportedRunsTable.endedAt].toInstant().toKotlinInstant(),
        date = this[ImportedRunsTable.date],
        distanceMeters = this[ImportedRunsTable.distanceMeters],
        place = this[ImportedRunsTable.cityId]?.let { RunPlace(it, this[ImportedRunsTable.isOutside], this[ImportedRunsTable.districtId]) },
        best5kSec = this[ImportedRunsTable.best5kSec],
        best10kSec = this[ImportedRunsTable.best10kSec],
    )
}

private fun Instant.toOffsetDateTime() = toJavaInstant().atOffset(ZoneOffset.UTC)
