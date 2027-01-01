package com.runtrack.server.repository

import com.runtrack.domain.community.Group
import com.runtrack.domain.community.GroupMembers
import com.runtrack.domain.community.NewGroup
import com.runtrack.server.auth.UserId

/**
 * Группы и их участники. Скрытую модератором группу ни один метод не находит.
 * Где нужен основатель, запрос от другого даёт тот же ответ, что и для несуществующей группы.
 */
interface GroupRepository {
    /** Сначала группы, где [viewer] состоит или ждёт ответа, потом не больше [limit] остальных, от новых к старым. */
    suspend fun findGroups(viewer: UserId, query: String, limit: Int): List<Group>
    suspend fun findGroup(viewer: UserId, id: Long): Group?

    /** Сколько групп основал бегун. */
    suspend fun countOwned(owner: UserId): Int

    /** Основатель сразу становится участником. */
    suspend fun addGroup(owner: UserId, group: NewGroup): Group

    /** Если группа стала открытой, принимает всех, кто ждал ответа. null, если это не группа [owner]. */
    suspend fun updateGroup(owner: UserId, id: Long, group: NewGroup): Group?

    /** Удаляет группу вместе с темами. false, если это не группа [owner]. */
    suspend fun deleteGroup(owner: UserId, id: Long): Boolean

    /** Скрывает группу от всех вместе с темами. */
    suspend fun hideGroup(id: Long): Boolean

    /** null, если группы нет. Повторный запрос ничего не меняет. */
    suspend fun join(user: UserId, id: Long): Group?

    /** false, если [user] не в группе или основал её: группа не должна остаться без хозяина. */
    suspend fun leave(user: UserId, id: Long): Boolean

    /** null, если [viewer] не участник. */
    suspend fun findMembers(viewer: UserId, id: Long): GroupMembers?

    /** false, если такой заявки нет. */
    suspend fun accept(owner: UserId, id: Long, nickname: String): Boolean

    /** Исключает участника или отклоняет заявку. Себя основатель исключить не может. */
    suspend fun remove(owner: UserId, id: Long, nickname: String): Boolean
}
