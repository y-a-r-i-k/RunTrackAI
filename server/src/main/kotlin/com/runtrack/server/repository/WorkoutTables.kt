package com.runtrack.server.repository

import com.runtrack.domain.template.WorkoutTemplate
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.date
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone

// Описание таблиц для Exposed: по нему компилятор проверяет имена и типы в запросах.
// Сами таблицы создаёт миграция Flyway, здесь повторяем только нужное запросам.

internal object WorkoutsTable : Table("workouts") {
    val id = text("id")

    // null у тренировок, сохранённых до появления аккаунтов
    val ownerId = uuid("owner_id").references(UsersTable.id).nullable()
    val date = date("date")
    val type = varchar("type", 20)
    val distanceMeters = integer("distance_meters")
    val durationSec = integer("duration_sec")
    val feeling = integer("feeling").nullable()

    // null, если тренировку записали без плана. Сами серии плана лежат в WorkoutPlanSeriesTable
    val planTitle = varchar("plan_title", WorkoutTemplate.MAX_TITLE_LENGTH).nullable()

    // Значение ставит сама база при первом сохранении
    val createdAt = timestampWithTimeZone("created_at").databaseGenerated()

    override val primaryKey = PrimaryKey(id)
}

internal object SegmentsTable : Table("workout_segments") {
    val workoutId = text("workout_id") references WorkoutsTable.id
    val position = integer("position")
    val reps = integer("reps")
    val distanceMeters = integer("distance_meters")
    val timeSecMin = integer("time_sec_min")
    val timeSecMax = integer("time_sec_max")
    val restSec = integer("rest_sec")
    val repTimesSec = array<Int>("rep_times_sec")

    override val primaryKey = PrimaryKey(workoutId, position)
}

internal object WorkoutPlanSeriesTable : Table("workout_plan_series") {
    val workoutId = text("workout_id") references WorkoutsTable.id
    val position = integer("position")
    val reps = integer("reps")
    val distanceMeters = integer("distance_meters")
    val restSec = integer("rest_sec")

    override val primaryKey = PrimaryKey(workoutId, position)
}
