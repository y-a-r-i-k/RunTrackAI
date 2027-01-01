package com.runtrack.server.repository

import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.NicknameRules
import com.runtrack.domain.community.Page
import com.runtrack.domain.community.ReportReason
import com.runtrack.domain.community.ReportedPost
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import com.runtrack.server.auth.UserId
import com.runtrack.server.place.CityCatalog
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant
import kotlin.uuid.Uuid
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.inSubQuery
import org.jetbrains.exposed.v1.core.isNotNull
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.core.notInSubQuery
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.jdbc.upsert

/** Код PostgreSQL «такое значение уже есть». */
private const val UNIQUE_VIOLATION = "23505"

class PostgresCommunityRepository(
    private val database: AppDatabase,
    private val cities: CityCatalog = CityCatalog.bundled,
) : CommunityRepository {

    private val postsWithAuthors = PostsTable innerJoin ProfilesTable

    override suspend fun findRunner(user: UserId): Runner? = database.query {
        ProfilesTable.selectAll()
            .where { ProfilesTable.userId eq user.value }
            .singleOrNull()
            ?.let { Runner(it[ProfilesTable.nickname], it[ProfilesTable.isBanned], findCity(it[ProfilesTable.cityId])) }
    }

    override suspend fun saveNickname(user: UserId, nickname: String): Boolean =
        try {
            database.query {
                ProfilesTable.upsert {
                    it[userId] = user.value
                    it[ProfilesTable.nickname] = nickname
                    it[nicknameKey] = NicknameRules.key(nickname)
                }
            }
            true
        } catch (e: ExposedSQLException) {
            // Проверять ник отдельным запросом заранее нельзя: между проверкой и записью его мог бы занять другой
            if (e.sqlState != UNIQUE_VIOLATION) throw e
            false
        }

    override suspend fun saveHomeCity(user: UserId, cityId: Int?): Boolean = database.query {
        ProfilesTable.update({ ProfilesTable.userId eq user.value }) { it[ProfilesTable.cityId] = cityId } > 0
    }

    override suspend fun findActiveCities(viewer: UserId, limit: Int): List<City> = database.query {
        val topicCount = PostsTable.id.count()
        PostsTable.select(PostsTable.cityId, topicCount)
            .where { PostsTable.cityId.isNotNull() and visibleTo(viewer) }
            .groupBy(PostsTable.cityId)
            // При равенстве порядок задаёт id, иначе города менялись бы местами при каждом запросе
            .orderBy(topicCount to SortOrder.DESC, PostsTable.cityId to SortOrder.ASC)
            .limit(limit)
            .mapNotNull { findCity(it[PostsTable.cityId]) }
    }

    override suspend fun findTopics(viewer: UserId, cityId: Int?, before: Long?, limit: Int): Page<Topic> = database.query {
        val visible = visibleTo(viewer)
        val topics = PostsTable.topicId.isNull() and visible
        val page = findPage(if (cityId == null) topics else topics and (PostsTable.cityId eq cityId), before, limit)
        val commentCount = PostsTable.id.count()
        val counts = PostsTable.select(PostsTable.topicId, commentCount)
            .where { (PostsTable.topicId inList page.items.map { it[PostsTable.id] }) and visible }
            .groupBy(PostsTable.topicId)
            .associate { it[PostsTable.topicId] to it[commentCount].toInt() }
        Page(page.items.map { it.toTopic(counts[it[PostsTable.id]] ?: 0) }, page.hasMore)
    }

    override suspend fun findComments(viewer: UserId, topicId: Long, before: Long?, limit: Int): Page<Comment>? =
        database.query {
            if (!isOpenTopic(topicId)) return@query null
            val page = findPage((PostsTable.topicId eq topicId) and visibleTo(viewer), before, limit)
            Page(page.items.map { it.toComment() }, page.hasMore)
        }

    override suspend fun addTopic(author: UserId, topic: NewTopic): Topic = database.query {
        val id = insertPost(author, topicId = null, title = topic.title, text = topic.text, cityId = topic.cityId)
        findPost(id).toTopic(commentCount = 0)
    }

    override suspend fun addComment(author: UserId, topicId: Long, comment: NewComment): Comment? = database.query {
        if (!isOpenTopic(topicId)) return@query null
        findPost(insertPost(author, topicId, title = null, text = comment.text)).toComment()
    }

    // Комментарии темы база удалит сама: у topic_id стоит ON DELETE CASCADE.
    // Скрытое модератором автор удалить не может, иначе он стёр бы след нарушения
    override suspend fun deleteOwn(author: UserId, postId: Long): Boolean = database.query {
        PostsTable.deleteWhere { (id eq postId) and (authorId eq author.value) and (isHidden eq false) } > 0
    }

    override suspend fun hide(postId: Long): Boolean = database.query {
        PostsTable.update({ (PostsTable.id eq postId) and (PostsTable.isHidden eq false) }) { it[isHidden] = true } > 0
    }

    override suspend fun report(reporter: UserId, postId: Long, reason: ReportReason): Boolean = database.query {
        val exists = !PostsTable.selectAll().where { (PostsTable.id eq postId) and (PostsTable.isHidden eq false) }.empty()
        if (exists) {
            ReportsTable.insertIgnore {
                it[ReportsTable.postId] = postId
                it[reporterId] = reporter.value
                it[ReportsTable.reason] = reason.name
            }
        }
        exists
    }

    override suspend fun findReported(limit: Int): List<ReportedPost> = database.query {
        val reported = ReportsTable.select(ReportsTable.postId).withDistinct()
        val posts = postsWithAuthors.selectAll()
            .where { (PostsTable.isHidden eq false) and (PostsTable.id inSubQuery reported) }
            .orderBy(PostsTable.id, SortOrder.DESC)
            .limit(limit)
            .toList()
        val reasons = ReportsTable.selectAll()
            .where { ReportsTable.postId inList posts.map { it[PostsTable.id] } }
            .groupBy({ it[ReportsTable.postId] }, { ReportReason.valueOf(it[ReportsTable.reason]) })
        posts.map { row ->
            val id = row[PostsTable.id]
            ReportedPost(
                id = id,
                title = row[PostsTable.title],
                text = row[PostsTable.text],
                author = row[ProfilesTable.nickname],
                createdAt = row.createdAt(),
                reasons = reasons[id].orEmpty().sorted(),
            )
        }
    }

    override suspend fun dismissReports(postId: Long) {
        database.query { ReportsTable.deleteWhere { ReportsTable.postId eq postId } }
    }

    override suspend fun block(viewer: UserId, nickname: String): Boolean = database.query {
        val target = findUserId(nickname)
        if (target == null || target == viewer.value) return@query false
        BlocksTable.insertIgnore {
            it[blockerId] = viewer.value
            it[blockedId] = target
        }
        true
    }

    override suspend fun unblock(viewer: UserId, nickname: String) {
        database.query {
            findUserId(nickname)?.let { target ->
                BlocksTable.deleteWhere { (blockerId eq viewer.value) and (blockedId eq target) }
            }
        }
    }

    override suspend fun findBlocked(viewer: UserId): List<String> = database.query {
        (BlocksTable innerJoin ProfilesTable).select(ProfilesTable.nickname)
            .where { BlocksTable.blockerId eq viewer.value }
            .map { it[ProfilesTable.nickname] }
            .sortedBy(NicknameRules::key)
    }

    override suspend fun setBanned(nickname: String, isBanned: Boolean): Boolean = database.query {
        ProfilesTable.update({ ProfilesTable.nicknameKey eq NicknameRules.key(nickname) }) {
            it[ProfilesTable.isBanned] = isBanned
        } > 0
    }

    override suspend fun findBanned(): List<String> = database.query {
        ProfilesTable.select(ProfilesTable.nickname)
            .where { ProfilesTable.isBanned eq true }
            .map { it[ProfilesTable.nickname] }
            .sortedBy(NicknameRules::key)
    }

    // Функции ниже вызываются только внутри database.query { }

    private fun visibleTo(viewer: UserId): Op<Boolean> {
        val blocked = BlocksTable.select(BlocksTable.blockedId).where { BlocksTable.blockerId eq viewer.value }
        return (PostsTable.isHidden eq false) and (PostsTable.authorId notInSubQuery blocked)
    }

    /**
     * Страницу отсчитываем от id, а не от номера строки (OFFSET): если за это время появилась новая тема,
     * номера сдвинулись бы, и одна запись показалась бы дважды.
     */
    private fun findPage(condition: Op<Boolean>, before: Long?, limit: Int): Page<ResultRow> {
        // Берём на одну больше: так видно, есть ли продолжение, без отдельного запроса
        val rows = postsWithAuthors.selectAll()
            .where { if (before == null) condition else condition and (PostsTable.id less before) }
            .orderBy(PostsTable.id, SortOrder.DESC)
            .limit(limit + 1)
            .toList()
        return Page(rows.take(limit), hasMore = rows.size > limit)
    }

    private fun isOpenTopic(id: Long): Boolean = !PostsTable.selectAll()
        .where { (PostsTable.id eq id) and PostsTable.topicId.isNull() and (PostsTable.isHidden eq false) }
        .empty()

    private fun insertPost(
        author: UserId,
        topicId: Long?,
        title: String?,
        text: String,
        cityId: Int? = null,
    ): Long = PostsTable.insert {
        it[PostsTable.topicId] = topicId
        it[authorId] = author.value
        it[PostsTable.title] = title
        it[PostsTable.text] = text
        it[PostsTable.cityId] = cityId
        it[createdAt] = nowInMillis().toJavaInstant().atOffset(ZoneOffset.UTC)
    }[PostsTable.id]

    private fun findCity(id: Int?): City? = id?.let(cities::find)

    private fun findPost(id: Long): ResultRow = postsWithAuthors.selectAll().where { PostsTable.id eq id }.single()

    private fun findUserId(nickname: String): Uuid? = ProfilesTable.select(ProfilesTable.userId)
        .where { ProfilesTable.nicknameKey eq NicknameRules.key(nickname) }
        .singleOrNull()
        ?.get(ProfilesTable.userId)

    private fun ResultRow.toTopic(commentCount: Int) = Topic(
        id = this[PostsTable.id],
        title = this[PostsTable.title].orEmpty(),
        text = this[PostsTable.text],
        author = this[ProfilesTable.nickname],
        createdAt = createdAt(),
        commentCount = commentCount,
        city = findCity(this[PostsTable.cityId]),
    )

    private fun ResultRow.toComment() =
        Comment(this[PostsTable.id], this[PostsTable.text], this[ProfilesTable.nickname], createdAt())

    private fun ResultRow.createdAt(): Instant = this[PostsTable.createdAt].toInstant().toKotlinInstant()
}
