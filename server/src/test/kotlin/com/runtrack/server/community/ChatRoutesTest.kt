package com.runtrack.server.community

import com.runtrack.community.CommunityGateway
import com.runtrack.diary.GatewayResult
import com.runtrack.domain.community.CityChat
import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.Page
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.network.KtorCommunityGateway
import com.runtrack.server.postJson
import com.runtrack.server.putJson
import com.runtrack.server.serverTest
import com.runtrack.server.signedInBrowser
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json

private const val MOSCOW = 524901
private const val KAZAN = 551487

class ChatRoutesTest {

    @Test
    fun everythingRequiresSignIn() = serverTest {
        listOf("", "/$MOSCOW/messages", "/$MOSCOW/events").forEach {
            assertEquals(HttpStatusCode.Unauthorized, client.get("/community/chats$it").status, it)
        }
        assertEquals(HttpStatusCode.Unauthorized, client.postJson("/community/chats/$MOSCOW/messages", """{"text":"a"}""").status)
    }

    @Test
    fun anyoneWritesToAnyCity() = serverTest {
        val anna = runner("Анна", "anna@example.com")
        val boris = runner("Boris")
        anna.putJson("/community/profile/city", """{"cityId":$KAZAN}""")

        val sent = Json.decodeFromString<Comment>(anna.write(MOSCOW, "Кто бежит в субботу?").bodyAsText())

        assertEquals("Анна", sent.author)
        assertEquals(Page(listOf(sent), hasMore = false), boris.read("$MOSCOW/messages"))
        assertEquals(Page(emptyList(), hasMore = false), boris.read<Page<Comment>>("$KAZAN/messages"))
        assertEquals(listOf(MOSCOW to sent), boris.read<List<CityChat>>("").map { it.city.id to it.last })
        assertEquals(false, "example.com" in boris.get("/community/chats/$MOSCOW/messages").bodyAsText(), "почту никто не видит")
    }

    @Test
    fun writingIsChecked() = serverTest(moderators = setOf("moderator@example.com")) {
        signedInBrowser("new@example.com").write(MOSCOW, "Привет").assertFails(HttpStatusCode.Forbidden, AppError.NicknameNeeded)

        val anna = runner("Anna")
        val longText = "a".repeat(NewComment.MAX_TEXT_LENGTH + 1)
        listOf("""{"text":" "}""", """{"text":"$longText"}""", """{"text":"a\u0000b"}""", "{}", "[").forEach {
            assertEquals(HttpStatusCode.BadRequest, anna.postJson("/community/chats/$MOSCOW/messages", it).status, it.take(30))
        }
        listOf("1", "0", "-1", "abc", "99999999999", "1%27%20OR%201=1").forEach {
            anna.postJson("/community/chats/$it/messages", """{"text":"a"}""")
                .assertFails(HttpStatusCode.UnprocessableEntity, AppError.CityNotFound)
            anna.get("/community/chats/$it/messages").assertFails(HttpStatusCode.UnprocessableEntity, AppError.CityNotFound)
        }
        // Опасный текст остаётся просто текстом: в SQL он идёт параметром, а на экране это не HTML
        val attack = "<script>alert(1)</script>'; DROP TABLE users;--"
        anna.write(MOSCOW, attack)
        assertEquals(attack, anna.read<Page<Comment>>("$MOSCOW/messages").items.single().text)

        runner("Moderator").put("/community/bans/Anna")
        anna.write(MOSCOW, "Ещё").assertFails(HttpStatusCode.Forbidden, AppError.WritingBanned)
        assertEquals(1, anna.read<Page<Comment>>("$MOSCOW/messages").items.size)
    }

    @Test
    fun floodIsStopped() = serverTest {
        val anna = runner("Anna")
        repeat(30) { assertEquals(HttpStatusCode.Created, anna.write(MOSCOW, "Сообщение $it").status) }
        assertEquals(HttpStatusCode.TooManyRequests, anna.write(MOSCOW, "Лишнее").status)
        assertEquals(HttpStatusCode.Created, runner("Boris").write(MOSCOW, "Другим не мешает").status)
    }

    @Test
    fun openChatLearnsAboutChanges() = serverTest(moderators = setOf("moderator@example.com")) {
        val anna = runner("Anna")
        val boris = runner("Boris")
        val moderator = runner("Moderator")
        val gateway: CommunityGateway = KtorCommunityGateway("", boris)
        coroutineScope {
            val signals = gateway.chatSignals(MOSCOW).produceIn(this)
            signals.next("сразу после подключения")
            assertEquals(emptyList(), gateway.messages())

            val sent = Json.decodeFromString<Comment>(anna.write(MOSCOW, "Привет").bodyAsText())
            signals.next("после сообщения")
            assertEquals(listOf(sent), gateway.messages())

            anna.delete("/community/posts/${sent.id}")
            signals.next("после удаления автором")
            assertEquals(emptyList(), gateway.messages())

            val spam = Json.decodeFromString<Comment>(anna.write(MOSCOW, "Реклама").bodyAsText())
            signals.next("после второго сообщения")
            moderator.delete("/community/posts/${spam.id}")
            signals.next("после скрытия модератором")
            assertEquals(emptyList(), gateway.messages())
            signals.cancel()
        }
    }

    @Test
    fun otherCityDoesNotDisturb() = serverTest {
        val anna = runner("Anna")
        coroutineScope {
            val signals = KtorCommunityGateway("", anna).chatSignals(KAZAN).produceIn(this)
            signals.next("сразу после подключения")
            anna.write(MOSCOW, "Не в Казань")
            anna.write(KAZAN, "В Казань")
            signals.next("о Казани")
            assertEquals(true, signals.isEmpty)
            signals.cancel()
        }
    }

    @Test
    fun foreignSiteCannotListen() = serverTest {
        val anna = runner("Anna")
        val response = anna.get("/community/chats/$MOSCOW/events") { header(HttpHeaders.Origin, "https://evil.example.com") }
        assertEquals(HttpStatusCode.Forbidden, response.status)
    }

    private suspend fun ReceiveChannel<Unit>.next(what: String) =
        checkNotNull(withTimeout(10.seconds) { receiveCatching() }.getOrNull()) { "Соединение закрылось: $what" }

    private suspend fun CommunityGateway.messages(): List<Comment> =
        assertIs<GatewayResult.Success<Page<Comment>>>(loadMessages(MOSCOW, before = null)).value.items

    private suspend fun ApplicationTestBuilder.runner(nickname: String, email: String = "${nickname.lowercase()}@example.com"): HttpClient =
        signedInBrowser(email).also {
            assertEquals(HttpStatusCode.OK, it.putJson("/community/profile", """{"nickname":"$nickname"}""").status)
        }

    private suspend fun HttpClient.write(city: Int, text: String): HttpResponse =
        postJson("/community/chats/$city/messages", Json.encodeToString(NewComment(text)))

    private suspend inline fun <reified T> HttpClient.read(path: String): T =
        Json.decodeFromString(get("/community/chats" + if (path.isEmpty()) "" else "/$path").bodyAsText())

    private suspend fun HttpResponse.assertFails(status: HttpStatusCode, reason: AppError) {
        assertEquals(status, this.status)
        assertEquals(ErrorResponse(reason), Json.decodeFromString(bodyAsText()))
    }
}
