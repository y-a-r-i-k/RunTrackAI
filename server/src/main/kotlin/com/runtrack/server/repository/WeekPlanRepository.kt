package com.runtrack.server.repository

import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.week.PlannedWorkout
import com.runtrack.server.auth.UserId
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDateRange
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.core.lessEq
import org.jetbrains.exposed.v1.datetime.date
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert

/** Планы бегунов. Владелец есть в каждом методе, поэтому забыть о нём и отдать чужое нельзя. */
interface WeekPlanRepository {
    /** Тренировки, поставленные на эти дни, в порядке добавления. */
    suspend fun find(owner: UserId, dates: LocalDateRange): List<PlannedWorkout>

    /** Добавляет или заменяет тренировку этого владельца с тем же id. */
    suspend fun save(owner: UserId, workout: PlannedWorkout)

    /** Если тренировки нет, ничего не делает. */
    suspend fun delete(owner: UserId, id: String)
}

/** Хранит планы до перезапуска сервера. */
class InMemoryWeekPlanRepository : WeekPlanRepository {
    private val mutex = Mutex()

    // Обычная карта Kotlin помнит порядок добавления, и замена значения его не меняет
    private val plans = mutableMapOf<Pair<UserId, String>, PlannedWorkout>()

    override suspend fun find(owner: UserId, dates: LocalDateRange): List<PlannedWorkout> = mutex.withLock {
        plans.filter { (key, workout) -> key.first == owner && workout.date in dates }.values.toList()
    }

    override suspend fun save(owner: UserId, workout: PlannedWorkout) {
        mutex.withLock { plans[owner to workout.id] = workout }
    }

    override suspend fun delete(owner: UserId, id: String) {
        mutex.withLock { plans.remove(owner to id) }
    }
}

private object PlannedWorkoutsTable : Table("planned_workouts") {
    val ownerId = uuid("owner_id") references UsersTable.id
    val id = varchar("id", WorkoutTemplate.MAX_ID_LENGTH)
    val date = date("date")
    val templateId = varchar("template_id", WorkoutTemplate.MAX_ID_LENGTH)
    val title = varchar("title", WorkoutTemplate.MAX_TITLE_LENGTH)
    val isDone = bool("is_done")

    // Ставит сама база при первом сохранении, поэтому перенос на другой день порядок не меняет
    val createdAt = timestampWithTimeZone("created_at").databaseGenerated()

    override val primaryKey = PrimaryKey(ownerId, id)
}

class PostgresWeekPlanRepository(private val database: AppDatabase) : WeekPlanRepository {

    override suspend fun find(owner: UserId, dates: LocalDateRange): List<PlannedWorkout> = database.query {
        PlannedWorkoutsTable.selectAll()
            .where {
                (PlannedWorkoutsTable.ownerId eq owner.value) and
                    (PlannedWorkoutsTable.date greaterEq dates.start) and
                    (PlannedWorkoutsTable.date lessEq dates.endInclusive)
            }
            .orderBy(PlannedWorkoutsTable.createdAt to SortOrder.ASC)
            .map {
                PlannedWorkout(
                    id = it[PlannedWorkoutsTable.id],
                    date = it[PlannedWorkoutsTable.date],
                    templateId = it[PlannedWorkoutsTable.templateId],
                    title = it[PlannedWorkoutsTable.title],
                    isDone = it[PlannedWorkoutsTable.isDone],
                )
            }
    }

    override suspend fun save(owner: UserId, workout: PlannedWorkout) {
        database.query {
            // upsert = вставить или обновить. Строку ищет по первичному ключу: владелец и id
            PlannedWorkoutsTable.upsert {
                it[ownerId] = owner.value
                it[id] = workout.id
                it[date] = workout.date
                it[templateId] = workout.templateId
                it[title] = workout.title
                it[isDone] = workout.isDone
            }
        }
    }

    override suspend fun delete(owner: UserId, id: String) {
        database.query {
            PlannedWorkoutsTable.deleteWhere { (ownerId eq owner.value) and (PlannedWorkoutsTable.id eq id) }
        }
    }
}
