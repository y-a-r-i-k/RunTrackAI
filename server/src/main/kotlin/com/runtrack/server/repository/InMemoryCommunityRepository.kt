package com.runtrack.server.repository

import com.runtrack.domain.community.CityChat
import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.Group
import com.runtrack.domain.community.GroupMembers
import com.runtrack.domain.community.GroupName
import com.runtrack.domain.community.Membership
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewGroup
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

/** Хранит «Сообщество» вместе с группами до перезапуска сервера. Записи неизменяемые, при правке заменяем их целиком. */
class InMemoryCommunityRepository(private val cities: CityCatalog = CityCatalog.bundled) : CommunityRepository, GroupRepository {
    private val mutex = Mutex()
    private val runners = mutableMapOf<UserId, Runner>()
    private val posts = mutableListOf<Post>()
    private val reports = mutableMapOf<Pair<Long, UserId>, ReportReason>()
    private val blocks = mutableSetOf<Pair<UserId, UserId>>()
    private val follows = mutableSetOf<Pair<UserId, UserId>>()
    private val groups = mutableMapOf<Long, StoredGroup>()

    /** Участники и заявки: false, пока заявка ждёт ответа. */
    private val members = mutableMapOf<Pair<Long, UserId>, Boolean>()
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

    override suspend fun findTopics(viewer: UserId, filter: TopicFilter, before: Long?, limit: Int): Page<Topic> = mutex.withLock {
        val visible = posts.filter { it.isVisibleTo(viewer) }
        val topics = visible.filter { topic ->
            topic.title != null && when (filter) {
                TopicFilter.All -> true
                TopicFilter.Followed -> (viewer to topic.author) in follows
                is TopicFilter.InCity -> topic.cityId == filter.id
                is TopicFilter.InGroup -> topic.groupId == filter.id
            }
        }
        val page = topics.pageBefore(before, limit)
        Page(page.items.map { topic -> topic.toTopic(visible.count { it.topicId == topic.id }) }, page.hasMore)
    }

    override suspend fun findComments(viewer: UserId, topicId: Long, before: Long?, limit: Int): Page<Comment>? =
        mutex.withLock {
            if (!isOpenTopic(viewer, topicId)) return@withLock null
            val page = posts.filter { it.topicId == topicId && it.isVisibleTo(viewer) }.pageBefore(before, limit)
            Page(page.items.map { it.toComment() }, page.hasMore)
        }

    override suspend fun addTopic(author: UserId, topic: NewTopic): Topic? = mutex.withLock {
        // Копия в переменной нужна компилятору: NewTopic из другого модуля, и проверку поля на null он не запоминает
        val groupId = topic.groupId
        if (groupId != null && !isMember(author, groupId)) return@withLock null
        add(author, topicId = null, title = topic.title, text = topic.text, cityId = topic.cityId, groupId = groupId)
            .toTopic(commentCount = 0)
    }

    override suspend fun addComment(author: UserId, topicId: Long, comment: NewComment): Comment? = mutex.withLock {
        if (isOpenTopic(author, topicId)) add(author, topicId, title = null, text = comment.text).toComment() else null
    }

    override suspend fun findChats(viewer: UserId, limit: Int): List<CityChat> = mutex.withLock {
        posts.filter { it.chatCityId != null && it.isVisibleTo(viewer) }
            .sortedByDescending { it.id }
            .distinctBy { it.chatCityId }
            .take(limit)
            .mapNotNull { last -> last.chatCityId?.let(cities::find)?.let { CityChat(it, last.toComment()) } }
    }

    override suspend fun findMessages(viewer: UserId, cityId: Int, before: Long?, limit: Int): Page<Comment> = mutex.withLock {
        val page = posts.filter { it.chatCityId == cityId && it.isVisibleTo(viewer) }.pageBefore(before, limit)
        Page(page.items.map { it.toComment() }, page.hasMore)
    }

    override suspend fun addMessage(author: UserId, cityId: Int, message: NewComment): Comment = mutex.withLock {
        add(author, topicId = null, title = null, text = message.text, chatCityId = cityId).toComment()
    }

    override suspend fun findChatCity(postId: Long): Int? = mutex.withLock { posts.find { it.id == postId }?.chatCityId }

    override suspend fun deleteOwn(author: UserId, postId: Long): Boolean = mutex.withLock {
        if (posts.none { it.id == postId && it.author == author && !it.isHidden }) return@withLock false
        erase { it.id == postId || it.topicId == postId }
        true
    }

    override suspend fun hide(postId: Long): Boolean = mutex.withLock { markHidden(postId) }

    override suspend fun hideInOwnGroup(owner: UserId, postId: Long): Boolean = mutex.withLock {
        val post = posts.find { it.id == postId } ?: return@withLock false
        val topic = posts.find { it.id == (post.topicId ?: post.id) }
        groups[topic?.groupId]?.owner == owner && markHidden(postId)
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
        follows -= viewer to target
        true
    }

    override suspend fun unblock(viewer: UserId, nickname: String): Unit = mutex.withLock {
        findUser(nickname)?.let { blocks -= viewer to it }
    }

    override suspend fun findBlocked(viewer: UserId): List<String> = mutex.withLock {
        blocks.filter { it.first == viewer }.map { nicknameOf(it.second) }.sortedBy(NicknameRules::key)
    }

    override suspend fun follow(viewer: UserId, nickname: String): Boolean = mutex.withLock {
        val target = findUser(nickname)
        if (target == null || target == viewer || viewer !in runners) return@withLock false
        follows += viewer to target
        true
    }

    override suspend fun unfollow(viewer: UserId, nickname: String): Unit = mutex.withLock {
        findUser(nickname)?.let { follows -= viewer to it }
    }

    override suspend fun findFollowed(viewer: UserId): List<String> = mutex.withLock {
        follows.filter { it.first == viewer }.map { nicknameOf(it.second) }.sortedBy(NicknameRules::key)
    }

    override suspend fun setBanned(nickname: String, isBanned: Boolean): Boolean = mutex.withLock {
        val user = findUser(nickname) ?: return@withLock false
        runners[user] = runners.getValue(user).copy(isBanned = isBanned)
        true
    }

    override suspend fun findBanned(): List<String> = mutex.withLock {
        runners.values.filter { it.isBanned }.map { it.nickname }.sortedBy(NicknameRules::key)
    }

    // Группы

    override suspend fun findGroups(viewer: UserId, query: String, limit: Int): List<Group> = mutex.withLock {
        val (mine, others) = groups.values
            .filter { !it.isHidden && query.lowercase() in it.content.name.lowercase() }
            .sortedByDescending { it.id }
            .partition { (it.id to viewer) in members }
        (mine + others.take(limit)).map { it.toGroup(viewer) }
    }

    override suspend fun findGroup(viewer: UserId, id: Long): Group? = mutex.withLock { openGroup(id)?.toGroup(viewer) }

    override suspend fun countOwned(owner: UserId): Int = mutex.withLock { groups.values.count { it.owner == owner } }

    override suspend fun addGroup(owner: UserId, group: NewGroup): Group = mutex.withLock {
        val created = StoredGroup(++lastId, owner, group)
        groups[created.id] = created
        members[created.id to owner] = true
        created.toGroup(owner)
    }

    override suspend fun updateGroup(owner: UserId, id: Long, group: NewGroup): Group? = mutex.withLock {
        val updated = ownGroup(owner, id)?.copy(content = group) ?: return@withLock null
        groups[id] = updated
        if (group.isOpen) members.keys.filter { it.first == id }.forEach { members[it] = true }
        updated.toGroup(owner)
    }

    override suspend fun deleteGroup(owner: UserId, id: Long): Boolean = mutex.withLock {
        ownGroup(owner, id) ?: return@withLock false
        groups -= id
        members.keys.removeAll { it.first == id }
        val topicIds = posts.filter { it.groupId == id }.map { it.id }
        erase { it.id in topicIds || it.topicId in topicIds }
        true
    }

    override suspend fun hideGroup(id: Long): Boolean = mutex.withLock {
        val group = openGroup(id) ?: return@withLock false
        groups[id] = group.copy(isHidden = true)
        true
    }

    override suspend fun join(user: UserId, id: Long): Group? = mutex.withLock {
        val group = openGroup(id) ?: return@withLock null
        members.putIfAbsent(id to user, group.content.isOpen)
        group.toGroup(user)
    }

    override suspend fun leave(user: UserId, id: Long): Boolean = mutex.withLock {
        val group = openGroup(id)
        group != null && group.owner != user && members.remove(id to user) != null
    }

    override suspend fun findMembers(viewer: UserId, id: Long): GroupMembers? = mutex.withLock {
        if (!isMember(viewer, id)) return@withLock null
        val (accepted, waiting) = members.entries.filter { it.key.first == id }.partition { it.value }
        GroupMembers(
            members = accepted.map { nicknameOf(it.key.second) }.sortedBy(NicknameRules::key),
            requests = if (ownGroup(viewer, id) == null) emptyList() else waiting.map { nicknameOf(it.key.second) }.sortedBy(NicknameRules::key),
        )
    }

    override suspend fun accept(owner: UserId, id: Long, nickname: String): Boolean = mutex.withLock {
        val user = findUser(nickname)
        if (ownGroup(owner, id) == null || user == null || members[id to user] != false) return@withLock false
        members[id to user] = true
        true
    }

    override suspend fun remove(owner: UserId, id: Long, nickname: String): Boolean = mutex.withLock {
        val user = findUser(nickname)
        ownGroup(owner, id) != null && user != null && user != owner && members.remove(id to user) != null
    }

    // Функции ниже вызываются только внутри mutex.withLock { }

    private fun openGroup(id: Long): StoredGroup? = groups[id]?.takeIf { !it.isHidden }

    private fun ownGroup(owner: UserId, id: Long): StoredGroup? = openGroup(id)?.takeIf { it.owner == owner }

    private fun isMember(user: UserId, groupId: Long): Boolean = openGroup(groupId) != null && members[groupId to user] == true

    private fun StoredGroup.toGroup(viewer: UserId): Group {
        val (accepted, waiting) = members.entries.filter { it.key.first == id }.partition { it.value }
        return Group(
            id, content.name, content.description, content.isOpen, nicknameOf(owner), accepted.size,
            membership = when {
                viewer == owner -> Membership.OWNER
                else -> when (members[id to viewer]) {
                    null -> Membership.NONE
                    true -> Membership.MEMBER
                    false -> Membership.REQUESTED
                }
            },
            requestCount = if (viewer == owner) waiting.size else 0,
        )
    }

    private fun erase(condition: (Post) -> Boolean) {
        val deletedIds = posts.filter(condition).map { it.id }.toSet()
        posts.removeAll { it.id in deletedIds }
        reports.keys.removeAll { it.first in deletedIds }
    }

    private fun markHidden(postId: Long): Boolean {
        val index = posts.indexOfFirst { it.id == postId && !it.isHidden }
        if (index < 0) return false
        posts[index] = posts[index].copy(isHidden = true)
        return true
    }

    private fun findUser(nickname: String): UserId? =
        runners.entries.find { NicknameRules.key(it.value.nickname) == NicknameRules.key(nickname) }?.key

    private fun nicknameOf(user: UserId): String = runners.getValue(user).nickname

    private fun Post.isVisibleTo(viewer: UserId): Boolean =
        !isHidden && (viewer to author) !in blocks && (groupId == null || isMember(viewer, groupId))

    private fun isOpenTopic(viewer: UserId, id: Long): Boolean =
        posts.any { it.id == id && it.title != null && !it.isHidden && (it.groupId == null || isMember(viewer, it.groupId)) }

    private fun add(
        author: UserId,
        topicId: Long?,
        title: String?,
        text: String,
        cityId: Int? = null,
        groupId: Long? = null,
        chatCityId: Int? = null,
    ): Post =
        Post(++lastId, topicId, author, title, text, nowInMillis(), cityId, groupId, chatCityId).also { posts += it }

    private fun List<Post>.pageBefore(before: Long?, limit: Int): Page<Post> {
        val older = filter { before == null || it.id < before }.sortedByDescending { it.id }
        return Page(older.take(limit), hasMore = older.size > limit)
    }

    private fun Post.toTopic(commentCount: Int) =
        Topic(
            id, title.orEmpty(), text, nicknameOf(author), createdAt, commentCount,
            city = cityId?.let(cities::find),
            group = groups[groupId]?.let { GroupName(it.id, it.content.name) },
        )

    private fun Post.toComment() = Comment(id, text, nicknameOf(author), createdAt)

    private data class Post(
        val id: Long,
        val topicId: Long?,
        val author: UserId,
        val title: String?,
        val text: String,
        val createdAt: Instant,
        val cityId: Int?,
        val groupId: Long?,
        val chatCityId: Int?,
        val isHidden: Boolean = false,
    )

    private data class StoredGroup(val id: Long, val owner: UserId, val content: NewGroup, val isHidden: Boolean = false)
}

/** База хранит время до микросекунд, а часы дают наносекунды. Округляем сразу, чтобы ответ не отличался от сохранённого. */
internal fun nowInMillis(): Instant = Instant.fromEpochMilliseconds(Clock.System.now().toEpochMilliseconds())
