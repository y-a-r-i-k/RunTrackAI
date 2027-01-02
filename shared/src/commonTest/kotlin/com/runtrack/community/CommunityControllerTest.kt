package com.runtrack.community

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.community.CityChat
import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.CommunityProfile
import com.runtrack.domain.community.Group
import com.runtrack.domain.community.GroupMembers
import com.runtrack.domain.community.GroupName
import com.runtrack.domain.community.Membership
import com.runtrack.domain.community.ModerationBoard
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewGroup
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.Page
import com.runtrack.domain.community.ReportReason
import com.runtrack.domain.community.ReportedPost
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import com.runtrack.error.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

private val now = Instant.parse("2026-12-31T10:00:00Z")
private val kazan = City(551487, "RU", "Kazan")
private val moscow = City(524901, "RU", "Moscow")
private val closedGroup = Group(7, "Марафонцы", "", isOpen = false, owner = "Boris", memberCount = 1, membership = Membership.NONE)
private fun comment(id: Long, author: String = "Boris") = Comment(id, "Текст", author, now)

class CommunityControllerTest {
    private val gateway = FakeGateway()
    private val controller = CommunityController(gateway)
    private val state get() = controller.state.value
    private val discussion get() = assertIs<CommunityPage.Discussion>(state.page)

    @Test
    fun withoutNicknameTopicsAreNotRequested() = runTest {
        gateway.profile = CommunityProfile()
        controller.refresh()

        assertEquals(CommunityProfile(), state.profile)
        assertFalse(state.canWrite)
        assertEquals(0, gateway.topicRequests)
    }

    @Test
    fun nicknameIsCheckedBeforeSending() = runTest {
        gateway.profile = CommunityProfile()
        controller.refresh()
        controller.saveNickname("a b")
        assertEquals(AppError.InvalidNickname, state.error)
        assertEquals(CommunityProfile(), gateway.profile)

        controller.saveNickname(" Anna ")
        assertEquals("Anna", state.profile?.nickname)
        assertEquals(gateway.topics, state.topics)
    }

    @Test
    fun loadsNextPageOfTopics() = runTest {
        gateway.pageSize = 2
        controller.refresh()
        assertEquals(listOf(3L, 2L), state.topics.map { it.id })
        assertTrue(state.hasMoreTopics)

        controller.loadMoreTopics()
        assertEquals(listOf(3L, 2L, 1L), state.topics.map { it.id })
        assertFalse(state.hasMoreTopics)
    }

    @Test
    fun commentsGoFromOldToNewAndEarlierComeFirst() = runTest {
        gateway.pageSize = 2
        gateway.comments = listOf(comment(12), comment(11), comment(10))
        controller.refresh()
        controller.open(state.topics.first())
        assertEquals(listOf(11L, 12L), discussion.comments.map { it.id })
        assertTrue(discussion.hasEarlier)

        controller.loadEarlierComments()
        assertEquals(listOf(10L, 11L, 12L), discussion.comments.map { it.id })
        assertFalse(discussion.hasEarlier)
    }

    @Test
    fun publishesTopicAndOpensIt() = runTest {
        controller.refresh()
        controller.startTopic()
        controller.changeTopic { it.withTitle("Зима\n") }
        controller.publishTopic()
        assertEquals(AppError.TopicIncomplete, state.error)

        controller.changeTopic { it.withText("Где бегать?\t") }
        controller.publishTopic()
        assertEquals("Зима", discussion.topic.title)
        assertEquals("Где бегать?", discussion.topic.text)
        assertEquals(discussion.topic, state.topics.first())
    }

    @Test
    fun failureKeepsWrittenText() = runTest {
        controller.refresh()
        controller.open(state.topics.first())
        controller.changeComment("Привет")
        gateway.failure = GatewayResult.Failure(AppError.NoConnection)
        controller.sendComment()

        assertEquals(AppError.NoConnection, state.error)
        assertEquals("Привет", discussion.draft)
        assertFalse(state.isBusy)
    }

    @Test
    fun sentAndDeletedCommentsChangeCounter() = runTest {
        controller.refresh()
        val topic = state.topics.first()
        controller.open(topic)
        controller.changeComment(" Привет ")
        controller.sendComment()
        assertEquals("Привет", discussion.comments.single().text)
        assertEquals("", discussion.draft)
        assertEquals(topic.commentCount + 1, state.topics.first().commentCount)

        controller.deleteComment(discussion.comments.single().id)
        assertEquals(emptyList(), discussion.comments)
        assertEquals(topic.commentCount, state.topics.first().commentCount)
    }

    @Test
    fun deletedTopicLeavesList() = runTest {
        controller.refresh()
        controller.open(state.topics.first())
        controller.deleteTopic()

        assertEquals(CommunityPage.Topics, state.page)
        assertEquals(listOf(2L, 1L), state.topics.map { it.id })
    }

    @Test
    fun lateCommentsDoNotReopenClosedTopic() = runTest {
        controller.refresh()
        val gate = CompletableDeferred<Unit>()
        gateway.gate = gate
        val request = launch(start = CoroutineStart.UNDISPATCHED) { controller.open(state.topics.first()) }
        controller.close()
        gate.complete(Unit)
        request.join()

        assertEquals(CommunityPage.Topics, state.page)
        assertFalse(state.isBusy)
    }

    @Test
    fun hidingAuthorClosesTopicButHidingCommenterDoesNot() = runTest {
        controller.refresh()
        gateway.comments = listOf(comment(11, author = "Vera"), comment(10, author = "Anna"))
        controller.open(state.topics.first())

        gateway.comments = gateway.comments.drop(1)
        controller.block("Vera")
        assertEquals(listOf("Anna"), discussion.comments.map { it.author })

        controller.block("Boris")
        assertEquals(CommunityPage.Topics, state.page)

        controller.openProfile()
        assertEquals(CommunityPage.Profile(listOf("Vera", "Boris")), state.page)
        controller.unblock("Vera")
        assertEquals(CommunityPage.Profile(listOf("Boris")), state.page)
    }

    @Test
    fun remembersWhatWasReported() = runTest {
        controller.refresh()
        controller.report(2, ReportReason.SPAM)
        assertEquals(setOf(2L), state.reportedIds)

        gateway.failure = GatewayResult.Failure(AppError.PostNotFound)
        controller.report(3, ReportReason.SPAM)
        assertEquals(setOf(2L), state.reportedIds)
        assertEquals(AppError.PostNotFound, state.error)
    }

    @Test
    fun moderatorSeesUpdatedBoardAfterEachDecision() = runTest {
        controller.refresh()
        gateway.board = ModerationBoard(listOf(reported(2), reported(1)), banned = emptyList())
        controller.openModeration()

        controller.dismissReports(1)
        controller.setBanned("Boris", isBanned = true)
        controller.hideReported(2)
        assertEquals(CommunityPage.Moderation(ModerationBoard(emptyList(), listOf("Boris"))), state.page)
        assertEquals(listOf(3L, 1L), state.topics.map { it.id })
    }

    @Test
    fun cityFilterChangesListAndNewTopic() = runTest {
        gateway.topics = gateway.topics.map { if (it.id == 2L) it.copy(city = kazan) else it }
        controller.refresh()
        controller.openCityPicker()
        controller.chooseCity(kazan)
        assertEquals(null, state.cityPicker)
        assertEquals(listOf(2L), state.topics.map { it.id })

        controller.startTopic()
        assertEquals(CommunityPage.TopicEditor(city = kazan), state.page)
        controller.openCityPicker()
        controller.chooseCity(moscow)
        controller.changeTopic { it.withTitle("Зима").withText("Где?") }
        controller.publishTopic()
        assertEquals(moscow, discussion.topic.city)
        assertEquals(listOf(2L), state.topics.map { it.id }, "тема о Москве в ленту Казани не входит")
    }

    @Test
    fun failedCityFilterDoesNotShowOtherTopics() = runTest {
        controller.refresh()
        gateway.failure = GatewayResult.Failure(AppError.NoConnection)
        controller.show(Feed.InCity(kazan))
        assertEquals(kazan to emptyList(), state.city to state.topics)
        assertEquals(AppError.NoConnection, state.error)
    }

    @Test
    fun newGroupOpensAndGetsTopics() = runTest {
        controller.refresh()
        controller.openGroups()
        controller.startGroup()
        controller.saveGroup()
        assertEquals(AppError.GroupNameNeeded, state.error)
        controller.close()
        assertEquals(CommunityPage.Groups, state.page)

        controller.startGroup()
        controller.changeGroup { it.withName(" Марафонцы ") }
        controller.saveGroup()
        assertEquals("Марафонцы", state.group?.name)
        assertEquals(emptyList(), state.topics, "общих тем на странице группы нет")

        controller.startTopic()
        controller.changeTopic { it.withTitle("Сбор").withText("В 7") }
        controller.publishTopic()
        controller.close()
        assertEquals("Марафонцы", state.group?.name, "из темы возвращаемся в группу")
        assertEquals(listOf("Сбор"), state.topics.map { it.title })

        controller.editGroup()
        controller.changeGroup { it.withName("Бегуны") }
        controller.saveGroup()
        assertEquals("Бегуны", state.group?.name)
        controller.deleteGroup()
        assertEquals(CommunityPage.Groups to Feed.All, state.page to state.feed)
        assertEquals(emptyList(), state.groups.items)
    }

    @Test
    fun acceptedRequestShowsUpAfterRefresh() = runTest {
        gateway.groups = listOf(closedGroup)
        controller.refresh()
        controller.openGroups()
        controller.openGroup(state.groups.items.single())
        controller.joinGroup()
        assertEquals(Membership.REQUESTED, state.group?.membership)

        gateway.groups = listOf(closedGroup.copy(membership = Membership.MEMBER))
        controller.refresh()
        assertEquals(Membership.MEMBER, state.group?.membership)

        controller.leaveGroup()
        assertEquals(Membership.NONE, state.group?.membership)
        controller.openGroups()
        assertEquals(Feed.All, state.feed)
    }

    @Test
    fun ownerAnswersRequests() = runTest {
        gateway.groups = listOf(closedGroup.copy(membership = Membership.OWNER))
        gateway.members = GroupMembers(listOf("Anna"), listOf("Boris", "Vera"))
        controller.refresh()
        controller.openGroup(gateway.groups.single())
        controller.openMembers()
        controller.acceptMember("Boris")
        controller.removeMember("Vera")
        assertEquals(CommunityPage.Members(GroupMembers(listOf("Anna", "Boris"))), state.page)
        controller.close()
        assertEquals(CommunityPage.Topics, state.page)
    }

    @Test
    fun followingChangesItsFeed() = runTest {
        controller.refresh()
        controller.show(Feed.Followed)
        assertEquals(emptyList(), state.topics)
        controller.setFollowed("Boris", isFollowed = true)
        assertEquals(setOf("Boris"), state.followed)
        assertEquals(3, state.topics.size)
        controller.block("Boris")
        assertEquals(emptySet(), state.followed)
    }

    @Test
    fun savesHomeCity() = runTest {
        controller.refresh()
        controller.openProfile()
        controller.openCityPicker()
        controller.chooseCity(kazan)
        assertEquals(kazan, state.profile?.city)
        controller.chooseCity(null)
        assertEquals(null, state.profile?.city)
    }

    @Test
    fun lateAnswerDoesNotReplaceNewSearch() = runTest {
        controller.refresh()
        controller.openCityPicker()
        controller.changeCityQuery("Mo")
        val gate = CompletableDeferred<Unit>()
        gateway.gate = gate
        val late = launch(start = CoroutineStart.UNDISPATCHED) { controller.findCities() }
        gateway.gate = null
        controller.changeCityQuery("Ka")
        controller.findCities()
        gate.complete(Unit)
        late.join()

        assertEquals(CityPicker("Ka", listOf(kazan)), state.cityPicker)
    }

    private fun reported(id: Long) = ReportedPost(id, "Тема", "Текст", "Boris", now, listOf(ReportReason.SPAM))
}

/** Ведёт себя как сервер, но хранит всё в списках. */
@OptIn(ExperimentalCoroutinesApi::class)
class CommunityChatTest {
    private val gateway = FakeGateway()
    private val controller = CommunityController(gateway)
    private val state get() = controller.state.value
    private val chat get() = assertIs<CommunityPage.Chat>(state.page)
    private val shownIds get() = chat.messages.map { it.id }

    @Test
    fun opensChatFromListAndFromCitySearch() = runTest {
        gateway.messages = listOf(comment(1))
        controller.refresh()
        controller.openChats()
        assertEquals(listOf(moscow), assertIs<CommunityPage.Chats>(state.page).items.map { it.city })

        controller.openCityPicker()
        controller.chooseCity(kazan)
        assertEquals(kazan, chat.city)
        assertEquals(listOf(1L), shownIds)
        controller.openChats()
        assertIs<CommunityPage.Chats>(state.page)
    }

    @Test
    fun signalBringsNewMessagesAndRemovesDeleted() = runTest {
        gateway.messages = listOf(comment(1), comment(2))
        controller.openChat(moscow)
        backgroundScope.launch { controller.followChat(moscow) }
        runCurrent()

        gateway.messages = listOf(comment(2), comment(3))
        gateway.signal()
        runCurrent()
        assertEquals(listOf(2L, 3L), shownIds)
    }

    @Test
    fun reconnectsAfterLostConnection() = runTest {
        controller.openChat(moscow)
        backgroundScope.launch { controller.followChat(moscow) }
        runCurrent()
        assertFalse(chat.isOffline)

        gateway.failure = GatewayResult.Failure(AppError.NoConnection)
        gateway.disconnect()
        runCurrent()
        assertTrue(chat.isOffline)
        advanceTimeBy(60_000)
        // Ждём 1, 2, 4, 8, 16 секунд, потом по 30: за минуту выходит пять новых попыток, а не шестьдесят
        assertEquals(6, gateway.connections)

        gateway.messages = listOf(comment(1))
        gateway.failure = null
        advanceTimeBy(31_000)
        assertFalse(chat.isOffline)
        assertEquals(listOf(1L), shownIds)
    }

    @Test
    fun keepsEarlierMessagesUnlessThereIsGap() = runTest {
        gateway.pageSize = 2
        gateway.messages = (1L..4L).map(::comment)
        controller.openChat(moscow)
        assertEquals(listOf(3L, 4L), shownIds)
        controller.loadEarlierMessages()
        assertEquals(listOf(1L, 2L, 3L, 4L), shownIds)
        assertFalse(chat.hasEarlier)

        gateway.messages += comment(5)
        controller.refresh()
        assertEquals(listOf(1L, 2L, 3L, 4L, 5L), shownIds)
        assertFalse(chat.hasEarlier)

        // Пришло больше страницы: показать 5 и сразу 7 значило бы скрыть пропуск
        gateway.messages += listOf(comment(6), comment(7), comment(8))
        controller.refresh()
        assertEquals(listOf(7L, 8L), shownIds)
        assertTrue(chat.hasEarlier)

        gateway.messages = emptyList()
        controller.refresh()
        assertEquals(emptyList(), shownIds)
        assertFalse(chat.hasEarlier)
    }

    @Test
    fun sendsMessageOnce() = runTest {
        controller.openChat(moscow)
        controller.changeMessage("  ")
        controller.sendMessage()
        assertEquals(emptyList(), gateway.messages)

        controller.changeMessage(" Привет ")
        controller.sendMessage()
        assertEquals("Привет", chat.messages.single().text)
        assertEquals("", chat.draft)
        controller.refresh()
        assertEquals(1, chat.messages.size)
    }

    @Test
    fun failedMessageReturnsToField() = runTest {
        controller.openChat(moscow)
        controller.changeMessage("Привет")
        gateway.failure = GatewayResult.Failure(AppError.TooManyAttempts)
        controller.sendMessage()
        assertEquals("Привет", chat.draft)
        assertEquals(AppError.TooManyAttempts, state.error)

        gateway.gate = CompletableDeferred()
        val sending = launch(start = CoroutineStart.UNDISPATCHED) { controller.sendMessage() }
        controller.changeMessage("Вдогонку")
        gateway.gate?.complete(Unit)
        sending.join()
        assertEquals("Привет\nВдогонку", chat.draft)
    }

    @Test
    fun deletedAndBlockedDisappear() = runTest {
        gateway.pageSize = 1
        gateway.messages = listOf(comment(1), comment(2), Comment(3, "Текст", "Vera", now))
        controller.openChat(moscow)
        controller.loadEarlierMessages()
        controller.loadEarlierMessages()
        controller.deleteMessage(2)
        assertEquals(listOf(1L, 3L), shownIds)

        controller.block("Boris")
        assertEquals(listOf(3L), shownIds)
    }
}

private class FakeGateway : CommunityGateway {
    /** Один и тот же разговор в любом городе, от старых к новым. */
    var messages = emptyList<Comment>()
    var connections = 0
    private var signals = Channel<Unit>()

    suspend fun signal() = signals.send(Unit)
    fun disconnect() = signals.close()

    override suspend fun loadChats() = answer { messages.takeLast(1).map { CityChat(moscow, it) } }

    override suspend fun loadMessages(cityId: Int, before: Long?) = answer {
        page(messages.reversed().filter { before == null || it.id < before })
    }

    override suspend fun addMessage(cityId: Int, message: NewComment): GatewayResult<Comment> {
        gate?.await()
        return answer { Comment(100, message.text, "Anna", now).also { messages = messages + it } }
    }

    // Как и настоящий сервер, первый сигнал даёт сразу
    override fun chatSignals(cityId: Int): Flow<Unit> {
        connections++
        signals = Channel(Channel.UNLIMITED)
        signals.trySend(Unit)
        return signals.consumeAsFlow()
    }

    var profile = CommunityProfile("Anna")
    var topics = listOf(3L, 2L, 1L).map { Topic(it, "Тема $it", "Текст", "Boris", now) }
    var comments = emptyList<Comment>()
    var board = ModerationBoard(emptyList(), emptyList())
    var pageSize = 10
    var failure: GatewayResult.Failure? = null
    var gate: CompletableDeferred<Unit>? = null
    var topicRequests = 0
    private var blocked = emptyList<String>()
    private var followed = emptyList<String>()
    var groups = emptyList<Group>()
    var members = GroupMembers(emptyList())

    override suspend fun loadProfile() = answer { profile }
    override suspend fun saveNickname(nickname: String) = answer { CommunityProfile(nickname).also { profile = it } }

    override suspend fun saveHomeCity(cityId: Int?) = answer {
        profile.copy(city = listOf(kazan, moscow).find { it.id == cityId }).also { profile = it }
    }

    override suspend fun findCities(query: String): GatewayResult<List<City>> {
        gate?.await()
        return answer { listOf(kazan, moscow).filter { it.name.startsWith(query) } }
    }

    override suspend fun loadTopics(feed: Feed, before: Long?) = answer {
        topicRequests++
        val found = topics.filter {
            when (feed) {
                Feed.All -> true
                Feed.Followed -> it.author in followed
                is Feed.InCity -> it.city == feed.city
                is Feed.InGroup -> it.group?.id == feed.group.id
            }
        }
        page(found.filter { before == null || it.id < before })
    }

    override suspend fun loadComments(topicId: Long, before: Long?): GatewayResult<Page<Comment>> {
        gate?.await()
        return answer { page(comments.filter { before == null || it.id < before }) }
    }

    override suspend fun addTopic(topic: NewTopic) = answer {
        Topic(100, topic.title, topic.text, "Anna", now, city = listOf(kazan, moscow).find { it.id == topic.cityId }, group = topic.groupId?.let { GroupName(it, "Группа") })
            .also { topics = listOf(it) + topics }
    }
    override suspend fun addComment(topicId: Long, comment: NewComment) = answer { Comment(101, comment.text, "Anna", now) }

    override suspend fun deletePost(id: Long) = answer {
        topics = topics.filterNot { it.id == id }
        messages = messages.filterNot { it.id == id }
        board = board.copy(reported = board.reported.filterNot { it.id == id })
    }

    override suspend fun report(postId: Long, reason: ReportReason) = answer { }
    override suspend fun loadBlocked() = answer { blocked }

    override suspend fun setBlocked(nickname: String, isBlocked: Boolean) = answer {
        blocked = if (isBlocked) blocked + nickname else blocked - nickname
    }

    override suspend fun loadFollowed() = answer { followed }

    override suspend fun setFollowed(nickname: String, isFollowed: Boolean) = answer {
        followed = if (isFollowed) followed + nickname else followed - nickname
    }

    override suspend fun findGroups(query: String) = answer { groups.filter { query in it.name } }
    override suspend fun loadGroup(id: Long) = answer { groups.first { it.id == id } }

    override suspend fun addGroup(group: NewGroup) = answer {
        Group(8, group.name, group.description, group.isOpen, "Anna", memberCount = 1, membership = Membership.OWNER).also { groups = groups + it }
    }

    override suspend fun updateGroup(id: Long, group: NewGroup) = answer { change(id) { it.copy(name = group.name) } }
    override suspend fun deleteGroup(id: Long) = answer { groups = groups.filterNot { it.id == id } }

    override suspend fun joinGroup(id: Long) = answer {
        change(id) { it.copy(membership = if (it.isOpen) Membership.MEMBER else Membership.REQUESTED) }
    }

    override suspend fun leaveGroup(id: Long) = answer {
        change(id) { it.copy(membership = Membership.NONE) }
        Unit
    }

    override suspend fun loadMembers(groupId: Long) = answer { members }

    override suspend fun acceptMember(groupId: Long, nickname: String) = answer {
        members = GroupMembers(members.members + nickname, members.requests - nickname)
    }

    override suspend fun removeMember(groupId: Long, nickname: String) = answer {
        members = GroupMembers(members.members - nickname, members.requests - nickname)
    }

    private fun change(id: Long, change: (Group) -> Group): Group {
        groups = groups.map { if (it.id == id) change(it) else it }
        return groups.first { it.id == id }
    }

    override suspend fun loadModeration() = answer { board }

    override suspend fun dismissReports(postId: Long) = answer {
        board = board.copy(reported = board.reported.filterNot { it.id == postId })
    }

    override suspend fun setBanned(nickname: String, isBanned: Boolean) = answer {
        board = board.copy(banned = if (isBanned) board.banned + nickname else board.banned - nickname)
    }

    private fun <T> page(items: List<T>) = Page(items.take(pageSize), hasMore = items.size > pageSize)

    private fun <T> answer(value: () -> T): GatewayResult<T> = failure ?: GatewayResult.Success(value())
}
