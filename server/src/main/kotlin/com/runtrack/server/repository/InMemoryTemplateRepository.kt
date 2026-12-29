package com.runtrack.server.repository

import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.server.auth.UserId
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Хранит собственные шаблоны до перезапуска сервера. */
class InMemoryTemplateRepository : TemplateRepository {
    private val mutex = Mutex()
    private val templates = mutableListOf<OwnedTemplate>()

    override suspend fun findAll(owner: UserId): List<WorkoutTemplate> = mutex.withLock {
        templates.filter { it.owner == owner }.map { it.template }
    }

    override suspend fun add(owner: UserId, template: WorkoutTemplate): Boolean = mutex.withLock {
        if (templates.any { it.template.id == template.id }) return@withLock false
        templates += OwnedTemplate(owner, template)
        true
    }

    private class OwnedTemplate(val owner: UserId, val template: WorkoutTemplate)
}
