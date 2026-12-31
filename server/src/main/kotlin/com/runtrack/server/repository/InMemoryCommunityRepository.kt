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
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Хранит «Сообщество» до перезапуска сервера. Записи неизменяемые, при правке заменяем их целиком. */
class InMemoryCommunityRepository(private val cities: CityCatalog = CityCatalog.bundled) : CommunityRepository {
    private val mutex = Mutex()
    private val runners = mutableMapOf<UserId, Runner>()
    private val posts = mutableListOf<Post>()
    private val reports = mutableMapOf<Pair<Long, UserId>, ReportReason>()
    private val blocks = mutableSetOf<Pair<UserId, UserId>>()
    private var lastId = 0L

    override suspend fun findRunner(user: UserId): Runner? = mutex.withLock { runners[user] }

    override suspend fun saveNickname(user: UserId, nickname: String): Boolean = mutex.withLock {
        val owner = findUser(nickname)
        if (owner != null && owner != user) return@withLock false
        runners[user] = runners[user]?.copy(nickname = nickname) ?: Runner(nickname, isBanned = false)
        true
    }

    override suspend fun saveHomeCity(user: UserId, cityId: Int?): Boolean = mutex.withLock {
        val runner = runners[user] ?: return@withLock false
        runners[user] = runner.copy(city = cityId?.let(cities::find))
        true
    }

    override suspend fun findActiveCities(viewer: UserId, limit: Int): List<City> = mutex.withLock {
        posts.filter { it.isVisibleTo(viewer) }
            .mapNotNull { it.cityId }
            .groupingBy { it }
            .eachCount()
            .entries
            // При равенстве порядок задаёт id, иначе города менялись бы местами при каждом запросе
            .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenBy { it.key })
            .take(limit)
            .mapNotNull { cities.find(it.key) }
    }

    override suspend fun findTopics(viewer: UserId, cityId: Int?, before: Long?, limit: Int): Page<Topic> = mutex.withLock {
        val visible = posts.filter { it.isVisibleTo(viewer) }
        val page = visible.filter { it.topicId == null && (cityId == null || it.cityId == cityId) }.pageBefore(before, limit)
        Page(page.items.map { topic -> topic.toTopic(visible.count { it.topicId == topic.id }) }, page.hasMore)
    }

    override suspend fun findComments(viewer: UserId, topicId: Long, before: Long?, limit: Int): Page<Comment>? =
        mutex.withLock {
            if (!isOpenTopic(topicId)) return@withLock null
            val page = posts.filter { it.topicId == topicId && it.isVisibleTo(viewer) }.pageBefore(before, limit)
            Page(page.items.map { it.toComment() }, page.hasMore)
        }

    override suspend fun addTopic(author: UserId, topic: NewTopic): Topic = mutex.withLock {
        add(author, topicId = null, title = topic.title, text = topic.text, cityId = topic.cityId).toTopic(commentCount = 0)
    }

    override suspend fun addComment(author: UserId, topicId: Long, comment: NewComment): Comment? = mutex.withLock {
        if (isOpenTopic(topicId)) add(author, topicId, title = null, text = comment.text).toComment() else null
    }

    override suspend fun deleteOwn(author: UserId, postId: Long): Boolean = mutex.withLock {
        if (posts.none { it.id == postId && it.author == author && !it.isHidden }) return@withLock false
        val deletedIds = posts.filter { it.id == postId || it.topicId == postId }.map { it.id }.toSet()
        posts.removeAll { it.id in deletedIds }
        reports.keys.removeAll { it.first in deletedIds }
        true
    }

    override suspend fun hide(postId: Long): Boolean = mutex.withLock {
        val index = posts.indexOfFirst { it.id == postId && !it.isHidden }
        if (index < 0) return@withLock false
        posts[index] = posts[index].copy(isHidden = true)
        true
    }

    override suspend fun report(reporter: UserId, postId: Long, reason: ReportReason): Boolean = mutex.withLock {
        val exists = posts.any { it.id == postId && !it.isHidden }
        if (exists) reports.putIfAbsent(postId to reporter, reason)
        exists
    }

    override suspend fun findReported(limit: Int): List<ReportedPost> = mutex.withLock {
        val reasons = reports.entries.groupBy({ it.key.first }, { it.value })
        posts.filter { !it.isHidden && it.id in reasons }
            .sortedByDescending { it.id }
            .take(limit)
            .map { ReportedPost(it.id, it.title, it.text, nicknameOf(it.author), it.createdAt, reasons[it.id].orEmpty().sorted()) }
    }

    override suspend fun dismissReports(postId: Long): Unit = mutex.withLock {
        reports.keys.removeAll { it.first == postId }
    }

    override suspend fun block(viewer: UserId, nickname: String): Boolean = mutex.withLock {
        val target = findUser(nickname)
        if (target == null || target == viewer) return@withLock false
        blocks += viewer to target
        true
    }

    override suspend fun unblock(viewer: UserId, nickname: String): Unit = mutex.withLock {
        findUser(nickname)?.let { blocks -= viewer to it }
    }

    override suspend fun findBlocked(viewer: UserId): List<String> = mutex.withLock {
        blocks.filter { it.first == viewer }.map { nicknameOf(it.second) }.sortedBy(NicknameRules::key)
    }

    override suspend fun setBanned(nickname: String, isBanned: Boolean): Boolean = mutex.withLock {
        val user = findUser(nickname) ?: return@withLock false
        runners[user] = runners.getValue(user).copy(isBanned = isBanned)
        true
    }

    override suspend fun findBanned(): List<String> = mutex.withLock {
        runners.values.filter { it.isBanned }.map { it.nickname }.sortedBy(NicknameRules::key)
    }

    // Функции ниже вызываются только внутри mutex.withLock { }

    private fun findUser(nickname: String): UserId? =
        runners.entries.find { NicknameRules.key(it.value.nickname) == NicknameRules.key(nickname) }?.key

    private fun nicknameOf(user: UserId): String = runners.getValue(user).nickname

    private fun Post.isVisibleTo(viewer: UserId): Boolean = !isHidden && (viewer to author) !in blocks

    private fun isOpenTopic(id: Long): Boolean = posts.any { it.id == id && it.topicId == null && !it.isHidden }

    private fun add(author: UserId, topicId: Long?, title: String?, text: String, cityId: Int? = null): Post =
        Post(++lastId, topicId, author, title, text, nowInMillis(), cityId).also { posts += it }

    private fun List<Post>.pageBefore(before: Long?, limit: Int): Page<Post> {
        val older = filter { before == null || it.id < before }.sortedByDescending { it.id }
        return Page(older.take(limit), hasMore = older.size > limit)
    }

    private fun Post.toTopic(commentCount: Int) =
        Topic(id, title.orEmpty(), text, nicknameOf(author), createdAt, commentCount, cityId?.let(cities::find))

    private fun Post.toComment() = Comment(id, text, nicknameOf(author), createdAt)

    private data class Post(
        val id: Long,
        val topicId: Long?,
        val author: UserId,
        val title: String?,
        val text: String,
        val createdAt: Instant,
        val cityId: Int?,
        val isHidden: Boolean = false,
    )
}

/** База хранит время до микросекунд, а часы дают наносекунды. Округляем сразу, чтобы ответ не отличался от сохранённого. */
internal fun nowInMillis(): Instant = Instant.fromEpochMilliseconds(Clock.System.now().toEpochMilliseconds())
