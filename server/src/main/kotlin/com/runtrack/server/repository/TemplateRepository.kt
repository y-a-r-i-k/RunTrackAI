package com.runtrack.server.repository

import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.server.auth.UserId

/** Собственные шаблоны бегунов. Владелец есть в каждом методе, поэтому забыть о нём и отдать чужое нельзя. */
interface TemplateRepository {
    /** В порядке создания. */
    suspend fun findAll(owner: UserId): List<WorkoutTemplate>

    /** Создаёт шаблон или заменяет свой с тем же id. false, если id занят чужим: перезаписать его нельзя. */
    suspend fun save(owner: UserId, template: WorkoutTemplate): Boolean

    /** false, если у этого владельца такого шаблона нет. */
    suspend fun delete(owner: UserId, id: String): Boolean
}
