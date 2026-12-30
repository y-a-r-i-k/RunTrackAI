package com.runtrack.server.repository

import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.server.auth.UserId
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll

/** Собственные шаблоны в PostgreSQL. Устроено как PostgresWorkoutRepository: шаблон и его шаги в двух таблицах. */
class PostgresTemplateRepository(private val database: AppDatabase) : TemplateRepository {

    override suspend fun findAll(owner: UserId): List<WorkoutTemplate> = database.query {
        val steps = (TemplateStepsTable innerJoin TemplatesTable).select(TemplateStepsTable.columns)
            .where { TemplatesTable.ownerId eq owner.value }
            .orderBy(TemplateStepsTable.position)
            .groupBy({ it[TemplateStepsTable.templateId] }, { it.toStep() })

        TemplatesTable.selectAll()
            .where { TemplatesTable.ownerId eq owner.value }
            .orderBy(TemplatesTable.createdAt)
            .map { it.toTemplate(steps[it[TemplatesTable.id]].orEmpty()) }
    }

    override suspend fun add(owner: UserId, template: WorkoutTemplate): Boolean = database.query {
        // Занятость id проверяет сама база: два одновременных запроса не проскочат
        val added = TemplatesTable.insertIgnore {
            it[id] = template.id
            it[ownerId] = owner.value
            it[title] = template.title
            it[description] = template.description
            it[category] = template.category.name
            it[level] = template.level.name
        }.insertedCount
        if (added == 0) return@query false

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
