package com.runtrack.server.repository

import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.server.auth.UserId
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert

/** Собственные шаблоны в PostgreSQL. Устроено как PostgresWorkoutRepository: шаблон и его шаги в двух таблицах. */
class PostgresTemplateRepository(private val database: AppDatabase) : TemplateRepository {

    override suspend fun findAll(owner: UserId): List<WorkoutTemplate> = database.query {
        // Один запрос, а не два: между двумя шаблон могли бы изменить или удалить, и он пришёл бы без шагов
        (TemplatesTable innerJoin TemplateStepsTable).selectAll()
            .where { TemplatesTable.ownerId eq owner.value }
            .orderBy(TemplatesTable.createdAt to SortOrder.ASC, TemplateStepsTable.position to SortOrder.ASC)
            .groupBy { it[TemplatesTable.id] }
            .values
            .map { rows -> rows.first().toTemplate(rows.map { it.toStep() }) }
    }

    // Всё в одной транзакции: шаблон не может сохраниться без своих шагов
    override suspend fun save(owner: UserId, template: WorkoutTemplate): Boolean = database.query {
        // upsert = вставить или обновить. Обновляем только своё: чужой шаблон нельзя перезаписать, даже зная его id
        val savedRows = TemplatesTable.upsert(where = { TemplatesTable.ownerId eq owner.value }) {
            it[id] = template.id
            it[ownerId] = owner.value
            it[title] = template.title
            it[description] = template.description
            it[category] = template.category.name
            it[level] = template.level.name
        }.insertedCount
        if (savedRows == 0) return@query false

        // Шаги могли удалить или переставить, поэтому старые убираем и пишем заново
        TemplateStepsTable.deleteWhere { templateId eq template.id }
        TemplateStepsTable.batchInsert(template.steps.withIndex()) { (index, step) ->
            this[TemplateStepsTable.templateId] = template.id
            this[TemplateStepsTable.position] = index
            this[TemplateStepsTable.title] = step.title
            this[TemplateStepsTable.amount] = step.amount
            this[TemplateStepsTable.unit] = step.unit.name
            this[TemplateStepsTable.reps] = step.reps
            this[TemplateStepsTable.restSec] = step.restSec
            this[TemplateStepsTable.hint] = step.hint
        }
        true
    }

    // Шаги база удалит сама: у таблицы шагов ON DELETE CASCADE
    override suspend fun delete(owner: UserId, id: String): Boolean = database.query {
        TemplatesTable.deleteWhere { (TemplatesTable.id eq id) and (ownerId eq owner.value) } > 0
    }

    private fun ResultRow.toTemplate(steps: List<TemplateStep>) = WorkoutTemplate(
        id = this[TemplatesTable.id],
        title = this[TemplatesTable.title],
        description = this[TemplatesTable.description],
        category = TemplateCategory.valueOf(this[TemplatesTable.category]),
        level = TemplateLevel.valueOf(this[TemplatesTable.level]),
        steps = steps,
    )

    private fun ResultRow.toStep() = TemplateStep(
        title = this[TemplateStepsTable.title],
        amount = this[TemplateStepsTable.amount],
        unit = StepUnit.valueOf(this[TemplateStepsTable.unit]),
        reps = this[TemplateStepsTable.reps],
        restSec = this[TemplateStepsTable.restSec],
        hint = this[TemplateStepsTable.hint],
    )
}
