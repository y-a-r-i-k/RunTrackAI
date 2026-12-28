package com.runtrack.server.repository

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import javax.sql.DataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.upsert

/** Хранит тренировки в PostgreSQL, поэтому они переживают перезапуск сервера. */
class PostgresWorkoutRepository(dataSource: DataSource) : WorkoutRepository {

    private val database: Database

    init {
        // Сначала миграции: к первому запросу таблицы уже должны существовать
        Flyway.configure().dataSource(dataSource).load().migrate()
        database = Database.connect(dataSource)
    }

    override suspend fun findAll(): List<Workout> = query {
        val segments = SegmentsTable.selectAll()
            .orderBy(SegmentsTable.position)
            .groupBy({ it[SegmentsTable.workoutId] }, { it.toSegment() })

        WorkoutsTable.selectAll()
            .orderBy(WorkoutsTable.date to SortOrder.DESC, WorkoutsTable.createdAt to SortOrder.DESC)
            .map { it.toWorkout(segments[it[WorkoutsTable.id]].orEmpty()) }
    }

    // Всё в одной транзакции: тренировка не может сохраниться без своих отрезков
    override suspend fun save(workout: Workout): Unit = query {
        // upsert = вставить или обновить: повторное сохранение не создаёт дубль
        WorkoutsTable.upsert {
            it[id] = workout.id
            it[date] = workout.date
            it[type] = workout.type.name
            it[distanceMeters] = workout.distanceMeters
            it[durationSec] = workout.durationSec
            it[feeling] = workout.feeling
        }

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
    }

    // Драйвер PostgreSQL блокирует поток, пока ждёт базу. Уводим ожидание на Dispatchers.IO,
    // чтобы не занимать потоки, на которых Ktor принимает запросы
    private suspend fun <T> query(block: () -> T): T =
        withContext(Dispatchers.IO) { transaction(database) { block() } }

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
