package com.runtrack.server.repository

import com.runtrack.domain.community.Group
import com.runtrack.domain.community.GroupMembers
import com.runtrack.domain.community.Membership
import com.runtrack.domain.community.NewGroup
import com.runtrack.domain.community.NicknameRules
import com.runtrack.server.auth.UserId
import kotlin.uuid.Uuid
import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.LikePattern
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.inSubQuery
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.notInSubQuery
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

class PostgresGroupRepository(private val database: AppDatabase) : GroupRepository {

    private val groupsWithOwners = GroupsTable.join(ProfilesTable, JoinType.INNER, GroupsTable.ownerId, ProfilesTable.userId)
    private val membersWithNames = MembersTable.join(ProfilesTable, JoinType.INNER, MembersTable.userId, ProfilesTable.userId)

    override suspend fun findGroups(viewer: UserId, query: String, limit: Int): List<Group> = database.query {
        // ofLiteral: знаки % и _ в запросе это просто буквы, а не «что угодно»
        val text = LikePattern.ofLiteral(query.lowercase())
        val matches = (GroupsTable.isHidden eq false) and
            (GroupsTable.nameKey like LikePattern("%${text.pattern}%", text.escapeChar))
        val joined = MembersTable.select(MembersTable.groupId).where { MembersTable.userId eq viewer.value }
        val mine = groupsWithOwners.selectAll()
            .where { matches and (GroupsTable.id inSubQuery joined) }
            .orderBy(GroupsTable.id, SortOrder.DESC)
            .toList()
        val others = groupsWithOwners.selectAll()
            .where { matches and (GroupsTable.id notInSubQuery joined) }
            .orderBy(GroupsTable.id, SortOrder.DESC)
            .limit(limit)
            .toList()
        toGroups(mine + others, viewer)
    }

    override suspend fun findGroup(viewer: UserId, id: Long): Group? = database.query { loadGroup(viewer, id) }

    override suspend fun countOwned(owner: UserId): Int = database.query {
        GroupsTable.selectAll().where { GroupsTable.ownerId eq owner.value }.count().toInt()
    }

    override suspend fun addGroup(owner: UserId, group: NewGroup): Group = database.query {
        val id = GroupsTable.insert {
            it[ownerId] = owner.value
            it.setContent(group)
        }[GroupsTable.id]
        MembersTable.insert {
            it[groupId] = id
            it[userId] = owner.value
            it[isAccepted] = true
        }
        checkNotNull(loadGroup(owner, id))
    }

    override suspend fun updateGroup(owner: UserId, id: Long, group: NewGroup): Group? = database.query {
        if (GroupsTable.update({ isOwn(owner, id) }) { it.setContent(group) } == 0) return@query null
        if (group.isOpen) MembersTable.update({ MembersTable.groupId eq id }) { it[isAccepted] = true }
        loadGroup(owner, id)
    }

    // Участников, темы и комментарии база удалит сама
    override suspend fun deleteGroup(owner: UserId, id: Long): Boolean = database.query {
        GroupsTable.deleteWhere { isOwn(owner, id) } > 0
    }

    override suspend fun hideGroup(id: Long): Boolean = database.query {
        GroupsTable.update({ (GroupsTable.id eq id) and (GroupsTable.isHidden eq false) }) { it[isHidden] = true } > 0
    }

    override suspend fun join(user: UserId, id: Long): Group? = database.query {
        val group = loadGroup(user, id) ?: return@query null
        MembersTable.insertIgnore {
            it[groupId] = id
            it[userId] = user.value
            it[isAccepted] = group.isOpen
        }
        loadGroup(user, id)
    }

    override suspend fun leave(user: UserId, id: Long): Boolean = database.query {
        val group = loadGroup(user, id)
        group != null && group.membership != Membership.OWNER && deleteMember(id, user.value)
    }

    override suspend fun findMembers(viewer: UserId, id: Long): GroupMembers? = database.query {
        val group = loadGroup(viewer, id)?.takeIf { it.isMember } ?: return@query null
        val (accepted, waiting) = membersWithNames.select(ProfilesTable.nickname, MembersTable.isAccepted)
            .where { MembersTable.groupId eq id }
            .sortedBy { NicknameRules.key(it[ProfilesTable.nickname]) }
            .partition { it[MembersTable.isAccepted] }
        GroupMembers(
            members = accepted.map { it[ProfilesTable.nickname] },
            requests = if (group.membership == Membership.OWNER) waiting.map { it[ProfilesTable.nickname] } else emptyList(),
        )
    }

    override suspend fun accept(owner: UserId, id: Long, nickname: String): Boolean = database.query {
        val user = findUserId(nickname)
        if (user == null || !ownsGroup(owner, id)) return@query false
        MembersTable.update(
            { (MembersTable.groupId eq id) and (MembersTable.userId eq user) and (MembersTable.isAccepted eq false) },
        ) { it[isAccepted] = true } > 0
    }

    override suspend fun remove(owner: UserId, id: Long, nickname: String): Boolean = database.query {
        val user = findUserId(nickname)
        user != null && user != owner.value && ownsGroup(owner, id) && deleteMember(id, user)
    }

    // Функции ниже вызываются только внутри database.query { }

    private fun UpdateBuilder<*>.setContent(group: NewGroup) {
        this[GroupsTable.name] = group.name
        this[GroupsTable.nameKey] = group.name.lowercase()
        this[GroupsTable.description] = group.description
        this[GroupsTable.isOpen] = group.isOpen
    }

    private fun isOwn(owner: UserId, id: Long): Op<Boolean> =
        (GroupsTable.id eq id) and (GroupsTable.ownerId eq owner.value) and (GroupsTable.isHidden eq false)

    private fun ownsGroup(owner: UserId, id: Long): Boolean = !GroupsTable.selectAll().where { isOwn(owner, id) }.empty()

    private fun loadGroup(viewer: UserId, id: Long): Group? {
        val rows = groupsWithOwners.selectAll().where { (GroupsTable.id eq id) and (GroupsTable.isHidden eq false) }.toList()
        return toGroups(rows, viewer).singleOrNull()
    }

    /** Участников считаем одним запросом на весь список, а не отдельным на каждую группу. */
    private fun toGroups(rows: List<ResultRow>, viewer: UserId): List<Group> {
        val ids = rows.map { it[GroupsTable.id] }
        val memberCount = MembersTable.userId.count()
        val counts = MembersTable.select(MembersTable.groupId, MembersTable.isAccepted, memberCount)
            .where { MembersTable.groupId inList ids }
            .groupBy(MembersTable.groupId, MembersTable.isAccepted)
            .associate { (it[MembersTable.groupId] to it[MembersTable.isAccepted]) to it[memberCount].toInt() }
        val joined = MembersTable.selectAll()
            .where { (MembersTable.groupId inList ids) and (MembersTable.userId eq viewer.value) }
            .associate { it[MembersTable.groupId] to it[MembersTable.isAccepted] }
        return rows.map { row ->
            val id = row[GroupsTable.id]
            val isOwner = row[GroupsTable.ownerId] == viewer.value
            Group(
                id = id,
                name = row[GroupsTable.name],
                description = row[GroupsTable.description],
                isOpen = row[GroupsTable.isOpen],
                owner = row[ProfilesTable.nickname],
                memberCount = counts[id to true] ?: 0,
                membership = when {
                    isOwner -> Membership.OWNER
                    else -> when (joined[id]) {
                        null -> Membership.NONE
                        true -> Membership.MEMBER
                        false -> Membership.REQUESTED
                    }
                },
                requestCount = if (isOwner) counts[id to false] ?: 0 else 0,
            )
        }
    }

    private fun deleteMember(id: Long, user: Uuid): Boolean =
        MembersTable.deleteWhere { (groupId eq id) and (userId eq user) } > 0

    private fun findUserId(nickname: String): Uuid? = ProfilesTable.select(ProfilesTable.userId)
        .where { ProfilesTable.nicknameKey eq NicknameRules.key(nickname) }
        .singleOrNull()
        ?.get(ProfilesTable.userId)
}
