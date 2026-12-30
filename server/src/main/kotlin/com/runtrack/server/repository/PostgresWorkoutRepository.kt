package com.runtrack.server.repository

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.server.auth.UserId
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert

/** Хранит тренировки в PostgreSQL, поэтому они переживают перезапуск сервера. */
class PostgresWorkoutRepository(private val database: AppDatabase) : WorkoutRepository {

    override suspend fun findAll(owner: UserId): List<Workout> = database.query {
        val segments = (SegmentsTable innerJoin WorkoutsTable).select(SegmentsTable.columns)
            .where { WorkoutsTable.ownerId eq owner.value }
            .orderBy(SegmentsTable.position)
            .groupBy({ it[SegmentsTable.workoutId] }, { it.toSegment() })

        WorkoutsTable.selectAll()
            .where { WorkoutsTable.ownerId eq owner.value }
            .orderBy(WorkoutsTable.date to SortOrder.DESC, WorkoutsTable.createdAt to SortOrder.DESC)
            .map { it.toWorkout(segments[it[WorkoutsTable.id]].orEmpty()) }
    }

    // Всё в одной транзакции: тренировка не может сохраниться без своих отрезков
    override suspend fun save(owner: UserId, workout: Workout): Boolean = database.query {
        // upsert = вставить или обновить: повторное сохранение не создаёт дубль.
        // Обновляем только своё: чужую тренировку нельзя перезаписать, даже зная её id
        val savedRows = WorkoutsTable.upsert(where = { WorkoutsTable.ownerId eq owner.value }) {
            it[id] = workout.id
            it[ownerId] = owner.value
            it[date] = workout.date
            it[type] = workout.type.name
            it[distanceMeters] = workout.distanceMeters
            it[durationSec] = workout.durationSec
            it[feeling] = workout.feeling
        }.insertedCount
        if (savedRows == 0) return@query false

        // Число отрезков могло измениться, поэтому старые удаляем и пишем заново
        SegmentsTable.deleteWhere { workoutId eq workout.id }
        SegmentsTable.batchInsert(workout.segments.withIndex()) { (index, segment) ->
            this[SegmentsTable.workoutId] = workout.id
            this[SegmentsTable.position] = index
            this[SegmentsTable.reps] = segment.reps
            this[SegmentsTable.distanceMeters] = segment.distanceMeters
            this[SegmentsTable.timeSecMin] = segment.timeSecMin
            this[SegmentsTable.timeSecMax] = segment.timeSecMax
            this[SegmentsTable.restSec] = segment.restSec
        }
        true
    }

    // Отрезки база удалит сама: в V1 у них стоит ON DELETE CASCADE
    override suspend fun delete(owner: UserId, id: String): Boolean = database.query {
        WorkoutsTable.deleteWhere { (WorkoutsTable.id eq id) and (ownerId eq owner.value) } > 0
    }

    private fun ResultRow.toWorkout(segments: List<Segment>) = Workout(
        id = this[WorkoutsTable.id],
        date = this[WorkoutsTable.date],
        type = WorkoutType.valueOf(this[WorkoutsTable.type]),
        distanceMeters = this[WorkoutsTable.distanceMeters],
        durationSec = this[WorkoutsTable.durationSec],
        segments = segments,
        feeling = this[WorkoutsTable.feeling],
    )

    private fun ResultRow.toSegment() = Segment(
        reps = this[SegmentsTable.reps],
        distanceMeters = this[SegmentsTable.distanceMeters],
        timeSecMin = this[SegmentsTable.timeSecMin],
        timeSecMax = this[SegmentsTable.timeSecMax],
        restSec = this[SegmentsTable.restSec],
    )
}
