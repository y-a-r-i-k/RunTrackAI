package com.runtrack.server.repository

import com.runtrack.domain.community.NewGroup
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.NicknameRules
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone

internal object ProfilesTable : Table("community_profiles") {
    val userId = uuid("user_id") references UsersTable.id
    val nickname = varchar("nickname", NicknameRules.MAX_LENGTH)
    val nicknameKey = varchar("nickname_key", 2 * NicknameRules.MAX_LENGTH)

    // Значение по умолчанию ставит база. Иначе смена ника записала бы сюда false и сняла запрет модератора
    val isBanned = bool("is_banned").databaseGenerated()

    // По той же причине: пустое значение база ставит сама, и смена ника не сотрёт город
    val cityId = integer("city_id").nullable().databaseGenerated()

    override val primaryKey = PrimaryKey(userId)
}

internal object PostsTable : Table("community_posts") {
    val id = long("id").autoIncrement()
    val topicId = long("topic_id").nullable()
    val authorId = uuid("author_id") references ProfilesTable.userId
    val title = varchar("title", NewTopic.MAX_TITLE_LENGTH).nullable()
    val text = varchar("text", NewTopic.MAX_TEXT_LENGTH)
    val createdAt = timestampWithTimeZone("created_at")
    val isHidden = bool("is_hidden").databaseGenerated()
    val cityId = integer("city_id").nullable()
    val groupId = (long("group_id") references GroupsTable.id).nullable()

    // Заполнен только у сообщений чата. У них, в отличие от тем, нет заголовка
    val chatCityId = integer("chat_city_id").nullable()

    override val primaryKey = PrimaryKey(id)
}

internal object GroupsTable : Table("community_groups") {
    val id = long("id").autoIncrement()
    val ownerId = uuid("owner_id") references ProfilesTable.userId
    val name = varchar("name", NewGroup.MAX_NAME_LENGTH)
    val nameKey = varchar("name_key", 3 * NewGroup.MAX_NAME_LENGTH)
    val description = varchar("description", NewGroup.MAX_DESCRIPTION_LENGTH)
    val isOpen = bool("is_open")
    val isHidden = bool("is_hidden").databaseGenerated()

    override val primaryKey = PrimaryKey(id)
}

internal object MembersTable : Table("community_members") {
    val groupId = long("group_id") references GroupsTable.id
    val userId = uuid("user_id") references ProfilesTable.userId
    val isAccepted = bool("is_accepted")

    override val primaryKey = PrimaryKey(groupId, userId)
}

internal object FollowsTable : Table("community_follows") {
    val followerId = uuid("follower_id") references ProfilesTable.userId
    val followedId = uuid("followed_id") references ProfilesTable.userId

    override val primaryKey = PrimaryKey(followerId, followedId)
}

internal object ReportsTable : Table("community_reports") {
    val postId = long("post_id") references PostsTable.id
    val reporterId = uuid("reporter_id") references UsersTable.id
    val reason = varchar("reason", 20)

    override val primaryKey = PrimaryKey(postId, reporterId)
}

internal object BlocksTable : Table("community_blocks") {
    val blockerId = uuid("blocker_id") references UsersTable.id
    val blockedId = uuid("blocked_id") references ProfilesTable.userId

    override val primaryKey = PrimaryKey(blockerId, blockedId)
}
