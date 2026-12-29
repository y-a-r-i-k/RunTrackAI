package com.runtrack.server.repository

import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.server.auth.UserId

/**
 * Собственные шаблоны бегунов. add пока не вызывает ни один маршрут: это основа под создание своих шаблонов.
 * Владелец есть в каждом методе, поэтому забыть о нём и отдать чужое нельзя.
 */
interface TemplateRepository {
    suspend fun findAll(owner: UserId): List<WorkoutTemplate>

    /** Только добавляет. false, если id занят: иначе, зная id, можно было бы затереть чужой шаблон. */
    suspend fun add(owner: UserId, template: WorkoutTemplate): Boolean
}
