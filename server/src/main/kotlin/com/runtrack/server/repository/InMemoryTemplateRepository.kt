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

    override suspend fun save(owner: UserId, template: WorkoutTemplate): Boolean = mutex.withLock {
        val index = templates.indexOfFirst { it.template.id == template.id }
        when {
            index < 0 -> templates += OwnedTemplate(owner, template)
            templates[index].owner != owner -> return@withLock false
            // Заменяем на том же месте: после правки шаблон не должен прыгать по списку
            else -> templates[index] = OwnedTemplate(owner, template)
        }
        true
    }

    override suspend fun delete(owner: UserId, id: String): Boolean = mutex.withLock {
        templates.removeAll { it.owner == owner && it.template.id == id }
    }

    private class OwnedTemplate(val owner: UserId, val template: WorkoutTemplate)
}
