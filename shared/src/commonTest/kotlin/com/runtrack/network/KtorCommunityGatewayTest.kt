package com.runtrack.network

import com.runtrack.community.Feed
import com.runtrack.diary.GatewayResult
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.Page
import com.runtrack.domain.community.ReportReason
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest

class KtorCommunityGatewayTest {
    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun asksForPages() = runTest {
        val gateway = gateway(HttpStatusCode.OK, """{"items":[],"hasMore":false}""")
        gateway.loadTopics(Feed.All, before = null)
        gateway.loadTopics(Feed.InCity(City(551487, "RU", "Kazan")), before = 7)
        gateway.loadTopics(Feed.Followed, before = null)
        gateway.loadComments(topicId = 3, before = 9)

        assertSent("GET /community/topics", "GET /community/topics?city=551487&before=7",
            "GET /community/topics?followed=true", "GET /community/topics/3/comments?before=9")
    }

    @Test
    fun readsTopic() = runTest {
        val topic = """{"id":5,"title":"Зима","text":"Где?","author":"Анна","createdAt":"2026-12-31T10:00:00Z","commentCount":2,
            "city":{"id":551487,"country":"RU","name":"Kazan","names":{"ru":"Казань"}}}"""
        val gateway = gateway(HttpStatusCode.OK, """{"items":[$topic],"hasMore":true}""")

        val page = assertIs<GatewayResult.Success<Page<Topic>>>(gateway.loadTopics(Feed.All, before = null)).value
        assertEquals("Анна", page.items.single().author)
        assertEquals("Казань, RU", page.items.single().city?.titleIn(Language.RUSSIAN))
    }

    @Test
    fun sendsActionsToTheirAddresses() = runTest {
        val gateway = gateway(HttpStatusCode.NoContent, "")
        gateway.deletePost(5)
        gateway.report(5, ReportReason.SPAM)
        gateway.dismissReports(5)
        gateway.setBlocked("Анна", isBlocked = true)
        gateway.setBlocked("Anna", isBlocked = false)
        gateway.setBanned("Anna", isBanned = true)
        gateway.setFollowed("Anna", isFollowed = true)
        gateway.leaveGroup(4)
        gateway.acceptMember(4, "Anna")
        gateway.removeMember(4, "Anna")

        assertSent(
            "DELETE /community/posts/5", "POST /community/posts/5/reports", "DELETE /community/posts/5/reports",
            "PUT /community/blocks/%D0%90%D0%BD%D0%BD%D0%B0", "DELETE /community/blocks/Anna", "PUT /community/bans/Anna",
            "PUT /community/follows/Anna", "DELETE /community/groups/4/membership",
            "PUT /community/groups/4/members/Anna", "DELETE /community/groups/4/members/Anna",
        )
    }

    @Test
    fun showsServerReason() = runTest {
        val gateway = gateway(HttpStatusCode.Forbidden, """{"error":{"type":"writing_banned"}}""")
        assertEquals(GatewayResult.Failure(AppError.WritingBanned), gateway.addComment(1, NewComment("Привет")))
    }

    @Test
    fun readsChatsOfCity() = runTest {
        val gateway = gateway(HttpStatusCode.OK, """{"items":[],"hasMore":false}""")
        gateway.loadMessages(524901, before = null)
        gateway.loadMessages(524901, before = 7)
        gateway.addMessage(524901, NewComment("Привет"))

        assertSent("GET /community/chats/524901/messages", "GET /community/chats/524901/messages?before=7",
            "POST /community/chats/524901/messages")
    }

    @Test
    fun brokenConnectionJustEndsSignals() = runTest {
        // Вместо потока событий пришла ошибка: экран должен подключиться снова, а не упасть
        assertEquals(emptyList(), gateway(HttpStatusCode.InternalServerError, "").chatSignals(524901).toList())
    }

    private fun assertSent(vararg expected: String) =
        assertEquals(expected.toList(), requests.map { "${it.method.value} ${it.url.encodedPathAndQuery}" })

    private fun gateway(status: HttpStatusCode, body: String): KtorCommunityGateway {
        val engine = MockEngine { request ->
            requests += request
            respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        return KtorCommunityGateway("http://localhost", HttpClient(engine))
    }
}
