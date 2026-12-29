package com.runtrack.server.repository

import com.runtrack.domain.template.WorkoutTemplate
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone

internal object TemplatesTable : Table("workout_templates") {
    val id = varchar("id", WorkoutTemplate.MAX_ID_LENGTH)
    val ownerId = uuid("owner_id") references UsersTable.id
    val title = varchar("title", WorkoutTemplate.MAX_TITLE_LENGTH)
    val description = varchar("description", WorkoutTemplate.MAX_TEXT_LENGTH)
    val category = varchar("category", 20)
    val level = varchar("level", 20)
    val createdAt = timestampWithTimeZone("created_at").databaseGenerated()

    override val primaryKey = PrimaryKey(id)
}

internal object TemplateStepsTable : Table("workout_template_steps") {
    val templateId = varchar("template_id", WorkoutTemplate.MAX_ID_LENGTH) references TemplatesTable.id
    val position = integer("position")
    val title = varchar("title", WorkoutTemplate.MAX_TITLE_LENGTH)
    val amount = integer("amount")
    val unit = varchar("unit", 20)
    val reps = integer("reps")
    val restSec = integer("rest_sec")
    val hint = varchar("hint", WorkoutTemplate.MAX_TEXT_LENGTH)

    override val primaryKey = PrimaryKey(templateId, position)
}
