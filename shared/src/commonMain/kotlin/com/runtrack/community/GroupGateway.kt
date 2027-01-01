package com.runtrack.community

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.community.Group
import com.runtrack.domain.community.GroupMembers
import com.runtrack.domain.community.NewGroup

/** Часть порта «Сообщества», которая отвечает за группы. */
interface GroupGateway {
    /** Сначала мои, потом новые. [query] это часть названия, пустая строка значит все. */
    suspend fun findGroups(query: String): GatewayResult<List<Group>>
    suspend fun loadGroup(id: Long): GatewayResult<Group>

    suspend fun addGroup(group: NewGroup): GatewayResult<Group>
    suspend fun updateGroup(id: Long, group: NewGroup): GatewayResult<Group>

    /** Основатель удаляет группу с темами совсем, модератор скрывает её от всех. */
    suspend fun deleteGroup(id: Long): GatewayResult<Unit>

    /** В открытую группу принимают сразу, в остальные уходит заявка. Что вышло, видно по ответу. */
    suspend fun joinGroup(id: Long): GatewayResult<Group>

    /** Выйти из группы или отозвать заявку. */
    suspend fun leaveGroup(id: Long): GatewayResult<Unit>

    suspend fun loadMembers(groupId: Long): GatewayResult<GroupMembers>

    // Только для основателя

    suspend fun acceptMember(groupId: Long, nickname: String): GatewayResult<Unit>

    /** Исключить участника или отклонить заявку. */
    suspend fun removeMember(groupId: Long, nickname: String): GatewayResult<Unit>
}
