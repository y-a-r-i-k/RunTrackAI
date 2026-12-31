package com.runtrack.server.repository

import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.server.auth.UserId
import java.util.concurrent.ConcurrentHashMap
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert

/** Цели бегунов. Владелец есть в каждом методе, поэтому забыть о нём и отдать чужое нельзя. */
interface GoalRepository {
    /** Сначала цель на неделю, потом на месяц. */
    suspend fun findAll(owner: UserId): List<Goal>

    /** Ставит цель вместо прежней на тот же срок. */
    suspend fun save(owner: UserId, goal: Goal)

    /** Если цели нет, ничего не делает. */
    suspend fun delete(owner: UserId, period: GoalPeriod)
}

/** Хранит цели до перезапуска сервера. */
class InMemoryGoalRepository : GoalRepository {
    // Запросы идут из разных потоков, обычная карта от этого сломалась бы
    private val goals = ConcurrentHashMap<Pair<UserId, GoalPeriod>, Goal>()

    override suspend fun findAll(owner: UserId): List<Goal> = GoalPeriod.entries.mapNotNull { goals[owner to it] }

    override suspend fun save(owner: UserId, goal: Goal) {
        goals[owner to goal.period] = goal
    }

    override suspend fun delete(owner: UserId, period: GoalPeriod) {
        goals.remove(owner to period)
    }
}

private object GoalsTable : Table("goals") {
    val ownerId = uuid("owner_id") references UsersTable.id
    val period = varchar("period", 20)
    val distanceMeters = integer("distance_meters")

    override val primaryKey = PrimaryKey(ownerId, period)
}

class PostgresGoalRepository(private val database: AppDatabase) : GoalRepository {

    override suspend fun findAll(owner: UserId): List<Goal> = database.query {
        GoalsTable.selectAll()
            .where { GoalsTable.ownerId eq owner.value }
            .map { Goal(GoalPeriod.valueOf(it[GoalsTable.period]), it[GoalsTable.distanceMeters]) }
            .sortedBy { it.period }
    }

    override suspend fun save(owner: UserId, goal: Goal) {
        database.query {
            // upsert = вставить или обновить. Строку ищет по первичному ключу: владелец и срок
            GoalsTable.upsert {
                it[ownerId] = owner.value
                it[period] = goal.period.name
                it[distanceMeters] = goal.distanceMeters
            }
        }
    }

    override suspend fun delete(owner: UserId, period: GoalPeriod) {
        database.query {
            GoalsTable.deleteWhere { (ownerId eq owner.value) and (GoalsTable.period eq period.name) }
        }
    }
}
