package com.runtrack.community

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.CommunityProfile
import com.runtrack.domain.community.ModerationBoard
import com.runtrack.domain.community.NewComment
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

private val now = Instant.parse("2026-12-31T10:00:00Z")
private val kazan = City(551487, "RU", "Kazan")
private val moscow = City(524901, "RU", "Moscow")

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
        controller.showCity(kazan)
        assertEquals(kazan to emptyList(), state.city to state.topics)
        assertEquals(AppError.NoConnection, state.error)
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

    private fun comment(id: Long, author: String = "Boris") = Comment(id, "Текст", author, now)

    private fun reported(id: Long) = ReportedPost(id, "Тема", "Текст", "Boris", now, listOf(ReportReason.SPAM))
}

/** Ведёт себя как сервер, но хранит всё в списках. */
private class FakeGateway : CommunityGateway {
    var profile = CommunityProfile("Anna")
    var topics = listOf(3L, 2L, 1L).map { Topic(it, "Тема $it", "Текст", "Boris", now) }
    var comments = emptyList<Comment>()
    var board = ModerationBoard(emptyList(), emptyList())
    var pageSize = 10
    var failure: GatewayResult.Failure? = null
    var gate: CompletableDeferred<Unit>? = null
    var topicRequests = 0
    private var blocked = emptyList<String>()

    override suspend fun loadProfile() = answer { profile }
    override suspend fun saveNickname(nickname: String) = answer { CommunityProfile(nickname).also { profile = it } }

    override suspend fun saveHomeCity(cityId: Int?) = answer {
        profile.copy(city = listOf(kazan, moscow).find { it.id == cityId }).also { profile = it }
    }

    override suspend fun findCities(query: String): GatewayResult<List<City>> {
        gate?.await()
        return answer { listOf(kazan, moscow).filter { it.name.startsWith(query) } }
    }

    override suspend fun loadTopics(cityId: Int?, before: Long?) = answer {
        topicRequests++
        page(topics.filter { (before == null || it.id < before) && (cityId == null || it.city?.id == cityId) })
    }

    override suspend fun loadComments(topicId: Long, before: Long?): GatewayResult<Page<Comment>> {
        gate?.await()
        return answer { page(comments.filter { before == null || it.id < before }) }
    }

    override suspend fun addTopic(topic: NewTopic) = answer {
        Topic(100, topic.title, topic.text, "Anna", now, city = listOf(kazan, moscow).find { it.id == topic.cityId })
    }
    override suspend fun addComment(topicId: Long, comment: NewComment) = answer { Comment(101, comment.text, "Anna", now) }

    override suspend fun deletePost(id: Long) = answer {
        topics = topics.filterNot { it.id == id }
        board = board.copy(reported = board.reported.filterNot { it.id == id })
    }

    override suspend fun report(postId: Long, reason: ReportReason) = answer { }
    override suspend fun loadBlocked() = answer { blocked }

    override suspend fun setBlocked(nickname: String, isBlocked: Boolean) = answer {
        blocked = if (isBlocked) blocked + nickname else blocked - nickname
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
