package com.runtrack.server.community

import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.CommunityProfile
import com.runtrack.domain.community.Group
import com.runtrack.domain.community.GroupMembers
import com.runtrack.domain.community.Membership
import com.runtrack.domain.community.ModerationBoard
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewGroup
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.Page
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import com.runtrack.error.AppError
import com.runtrack.network.ErrorResponse
import com.runtrack.server.postJson
import com.runtrack.server.putJson
import com.runtrack.server.repository.inMemoryStorage
import com.runtrack.server.serverTest
import com.runtrack.server.signedInBrowser
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.encodeURLPathPart
import io.ktor.server.testing.ApplicationTestBuilder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.serialization.json.Json

private const val TOPIC = """{"title":"Где бегать зимой?","text":"Посоветуйте парк"}"""
private const val GROUP = """{"name":"Марафонцы","description":"","isOpen":true}"""

class CommunityRoutesTest {

    @Test
    fun everythingRequiresSignIn() = serverTest {
        listOf("profile", "cities", "topics", "topics/1/comments", "blocks", "follows", "groups", "groups/1/members", "moderation").forEach {
            assertEquals(HttpStatusCode.Unauthorized, client.get("/community/$it").status, it)
        }
        assertEquals(HttpStatusCode.Unauthorized, client.postJson("/community/topics", TOPIC).status)
        assertEquals(HttpStatusCode.Unauthorized, client.delete("/community/posts/1").status)
        assertEquals(HttpStatusCode.Unauthorized, client.put("/community/bans/Anna").status)
    }

    @Test
    fun writingNeedsNickname() = serverTest {
        val anna = signedInBrowser()
        assertEquals(CommunityProfile(), anna.read("profile"))
        anna.postJson("/community/topics", TOPIC).assertFails(HttpStatusCode.Forbidden, AppError.NicknameNeeded)

        assertEquals(CommunityProfile("Анна"), Json.decodeFromString(anna.saveNickname("Анна").bodyAsText()))
        assertEquals(HttpStatusCode.Created, anna.postJson("/community/topics", TOPIC).status)
    }

    @Test
    fun nicknameIsCheckedAndUnique() = serverTest {
        runner("Анна", "anna@example.com")
        val boris = signedInBrowser("boris@example.com")

        boris.saveNickname("анна").assertFails(HttpStatusCode.Conflict, AppError.NicknameTaken)
        // Последний ник написан русскими и латинскими буквами вперемешку
        listOf("", "ab", "a".repeat(21), "a b c", "<b>bold</b>", "Аnna").forEach {
            boris.saveNickname(it).assertFails(HttpStatusCode.UnprocessableEntity, AppError.InvalidNickname)
        }
    }

    @Test
    fun runnersDiscussTopic() = serverTest {
        val anna = runner("Анна", "anna@example.com")
        val boris = runner("Boris")
        val topic = anna.addTopic()

        assertEquals(HttpStatusCode.Created, boris.addComment(topic.id, "В парке у реки").status)

        assertEquals(listOf(topic.copy(commentCount = 1)), boris.read<Page<Topic>>("topics").items)
        val comment = anna.read<Page<Comment>>("topics/${topic.id}/comments").items.single()
        assertEquals("В парке у реки", comment.text)
        assertEquals("Boris", comment.author)
        // Почта не должна попасть в ответы, которые видят все
        assertFalse("example.com" in anna.get("/community/topics").bodyAsText())
        assertFalse("example.com" in anna.get("/community/topics/${topic.id}/comments").bodyAsText())
    }

    @Test
    fun runnersWriteAboutCities() = serverTest {
        val anna = runner("Анна", "anna@example.com")
        val boris = runner("Boris")
        assertEquals(emptyList(), anna.read<List<City>>("cities"))
        val kazan = anna.read<List<City>>("cities?query=${"казань".encodeURLPathPart()}").first()
        assertEquals(HttpStatusCode.OK, anna.putJson("/community/profile/city", """{"cityId":${kazan.id}}""").status)
        assertEquals(CommunityProfile("Анна", city = kazan), anna.read("profile"))

        anna.addTopic()
        val response = anna.postJson("/community/topics", """{"title":"Забег","text":"Кто бежит?","cityId":${kazan.id}}""")
        val topic = Json.decodeFromString<Topic>(response.bodyAsText())
        assertEquals(kazan, topic.city)
        assertEquals(listOf(topic), boris.read<Page<Topic>>("topics?city=${kazan.id}").items)
        assertEquals(2, boris.read<Page<Topic>>("topics").items.size)
        assertEquals(listOf(kazan), boris.read("cities"))
    }

    @Test
    fun unknownCityIsRejected() = serverTest {
        val anna = runner("Anna")
        anna.postJson("/community/topics", """{"title":"a","text":"a","cityId":1}""")
            .assertFails(HttpStatusCode.UnprocessableEntity, AppError.CityNotFound)
        anna.putJson("/community/profile/city", """{"cityId":1}""")
            .assertFails(HttpStatusCode.UnprocessableEntity, AppError.CityNotFound)
        signedInBrowser().putJson("/community/profile/city", """{"cityId":551487}""")
            .assertFails(HttpStatusCode.Forbidden, AppError.NicknameNeeded)
        assertEquals(HttpStatusCode.BadRequest, anna.get("/community/topics?city=abc").status)
    }

    @Test
    fun closedGroupIsOnlyForMembers() = serverTest {
        val anna = runner("Анна", "anna@example.com")
        val boris = runner("Boris")
        val group = anna.addGroup(isOpen = false)
        val path = "groups/${group.id}"
        val response = anna.postJson("/community/topics", """{"title":"Сбор","text":"В 7","groupId":${group.id}}""")
        val topic = Json.decodeFromString<Topic>(response.bodyAsText())

        boris.get("/community/$path/members").assertFails(HttpStatusCode.NotFound, AppError.GroupNotFound)
        boris.postJson("/community/topics", """{"title":"a","text":"a","groupId":${group.id}}""")
            .assertFails(HttpStatusCode.NotFound, AppError.GroupNotFound)
        boris.addComment(topic.id, "Впустите").assertFails(HttpStatusCode.NotFound, AppError.PostNotFound)
        assertEquals(emptyList(), boris.read<Page<Topic>>("topics?group=${group.id}").items)

        boris.put("/community/$path/membership")
        assertEquals(Membership.REQUESTED, boris.read<Group>(path).membership)
        boris.put("/community/$path/members/Boris").assertFails(HttpStatusCode.NotFound, AppError.RunnerNotFound)
        assertEquals(HttpStatusCode.NoContent, anna.put("/community/$path/members/Boris").status)
        assertEquals(GroupMembers(listOf("Boris", "Анна")), boris.read("$path/members"))
        assertEquals(listOf(topic), boris.read<Page<Topic>>("topics?group=${group.id}").items)

        val rude = boris.postJson("/community/topics/${topic.id}/comments", """{"text":"Грубость"}""")
        val comment = Json.decodeFromString<Comment>(rude.bodyAsText())
        assertEquals(HttpStatusCode.NoContent, anna.delete("/community/posts/${comment.id}").status, "основатель следит за порядком")
        assertEquals(HttpStatusCode.NoContent, boris.delete("/community/$path/membership").status)
        boris.delete("/community/$path").assertFails(HttpStatusCode.NotFound, AppError.GroupNotFound)
        assertEquals(HttpStatusCode.NoContent, anna.delete("/community/$path").status)
    }

    @Test
    fun groupInputIsChecked() = serverTest(moderators = setOf("moderator@example.com")) {
        signedInBrowser().let {
            it.postJson("/community/groups", GROUP).assertFails(HttpStatusCode.Forbidden, AppError.NicknameNeeded)
            it.put("/community/groups/1/membership").assertFails(HttpStatusCode.Forbidden, AppError.NicknameNeeded)
        }
        val anna = runner("Anna")
        listOf(
            """{"name":" ","description":"","isOpen":true}""", """{"name":"a\nb","description":"","isOpen":true}""",
            """{"name":"a","isOpen":true}""",
            Json.encodeToString(mapOf("name" to "a".repeat(NewGroup.MAX_NAME_LENGTH + 1), "description" to "")),
        ).forEach { assertEquals(HttpStatusCode.BadRequest, anna.postJson("/community/groups", it).status, it) }
        val both = """{"title":"a","text":"a","cityId":551487,"groupId":1}"""
        assertEquals(HttpStatusCode.BadRequest, anna.postJson("/community/topics", both).status)
        assertEquals(HttpStatusCode.BadRequest, anna.get("/community/topics?group=abc").status)

        // Модератор убирает группу, в которой сам не состоит
        val group = anna.addGroup(isOpen = true)
        assertEquals(HttpStatusCode.NoContent, runner("Moderator").delete("/community/groups/${group.id}").status)
        assertEquals(emptyList(), anna.read<List<Group>>("groups"))
    }

    @Test
    fun oneRunnerCannotFloodWithGroups() {
        val storage = inMemoryStorage()
        serverTest(storage) {
            val anna = runner("Anna")
            val group = anna.addGroup(isOpen = true)
            val owner = storage.accounts.findByEmail("Anna@example.com".lowercase())
            repeat(NewGroup.MAX_OWN_GROUPS - 1) {
                storage.groups.addGroup(checkNotNull(owner).user.id, NewGroup(group.name, "", isOpen = true))
            }
            anna.postJson("/community/groups", GROUP).assertFails(HttpStatusCode.Conflict, AppError.TooManyGroups)
        }
    }

    @Test
    fun runnerFollowsAnother() = serverTest {
        val anna = runner("Анна", "anna@example.com")
        val topic = runner("Boris").addTopic()
        anna.addTopic()
        assertEquals(HttpStatusCode.NoContent, anna.put("/community/follows/Boris").status)
        assertEquals(listOf("Boris"), anna.read("follows"))
        assertEquals(listOf(topic), anna.read<Page<Topic>>("topics?followed=true").items)
        assertEquals(HttpStatusCode.NoContent, anna.delete("/community/follows/Boris").status)
        assertEquals(emptyList(), anna.read<Page<Topic>>("topics?followed=true").items)
        anna.put("/community/follows/Nobody").assertFails(HttpStatusCode.NotFound, AppError.RunnerNotFound)
    }

    @Test
    fun strangerCannotDeletePost() = serverTest {
        val anna = runner("Анна", "anna@example.com")
        val boris = runner("Boris")
        val topic = anna.addTopic()

        boris.delete("/community/posts/${topic.id}").assertFails(HttpStatusCode.NotFound, AppError.PostNotFound)
        assertEquals(HttpStatusCode.NoContent, anna.delete("/community/posts/${topic.id}").status)
        anna.addComment(topic.id, "Поздно").assertFails(HttpStatusCode.NotFound, AppError.PostNotFound)
    }

    @Test
    fun longListComesInPages() = serverTest {
        val anna = runner("Анна", "anna@example.com")
        val topic = anna.addTopic()
        // 9 комментариев от каждого: больше десяти записей в минуту один человек не сделает
        repeat(4) { number ->
            val writer = runner("Runner$number")
            repeat(9) { assertEquals(HttpStatusCode.Created, writer.addComment(topic.id, "$number-$it").status) }
        }

        val first = anna.read<Page<Comment>>("topics/${topic.id}/comments")
        val rest = anna.read<Page<Comment>>("topics/${topic.id}/comments?before=${first.items.last().id}")
        assertEquals(listOf(30 to true, 6 to false), listOf(first, rest).map { it.items.size to it.hasMore })
        assertEquals(36, (first.items + rest.items).map { it.id }.toSet().size)
    }

    @Test
    fun writingTooOftenIsStoppedForOneRunnerOnly() = serverTest {
        val anna = runner("Анна", "anna@example.com")
        val boris = runner("Boris")
        repeat(10) { assertEquals(HttpStatusCode.Created, anna.postJson("/community/topics", TOPIC).status) }

        assertEquals(HttpStatusCode.TooManyRequests, anna.postJson("/community/topics", TOPIC).status)
        assertEquals(HttpStatusCode.OK, anna.get("/community/topics").status)
        assertEquals(HttpStatusCode.Created, boris.postJson("/community/topics", TOPIC).status)
    }

    @Test
    fun runnerHidesAnother() = serverTest {
        val anna = runner("Анна", "anna@example.com")
        val boris = runner("Борис", "boris@example.com")
        boris.addTopic()
        val path = "/community/blocks/${"Борис".encodeURLPathPart()}"

        assertEquals(HttpStatusCode.NoContent, anna.put(path).status)
        assertEquals(listOf("Борис"), anna.read("blocks"))
        assertEquals(emptyList(), anna.read<Page<Topic>>("topics").items)

        assertEquals(HttpStatusCode.NoContent, anna.delete(path).status)
        assertEquals(1, anna.read<Page<Topic>>("topics").items.size)
        anna.put("/community/blocks/Nobody").assertFails(HttpStatusCode.NotFound, AppError.RunnerNotFound)
    }

    @Test
    fun moderatorHandlesReport() = serverTest(moderators = setOf("moderator@example.com")) {
        val moderator = runner("Moderator")
        val boris = runner("Boris")
        val spam = boris.addTopic()
        val reports = "/community/posts/${spam.id}/reports"
        assertEquals(HttpStatusCode.NoContent, runner("Anna").postJson(reports, """{"reason":"SPAM"}""").status)

        assertEquals(CommunityProfile("Moderator", isModerator = true), moderator.read("profile"))
        assertEquals(listOf(spam.id), moderator.read<ModerationBoard>("moderation").reported.map { it.id })
        assertEquals(HttpStatusCode.NoContent, moderator.delete("/community/posts/${spam.id}").status)
        assertEquals(HttpStatusCode.NoContent, moderator.put("/community/bans/Boris").status)
        assertEquals(ModerationBoard(emptyList(), listOf("Boris")), moderator.read("moderation"))

        // Читать можно, а писать и менять ник уже нет
        assertEquals(emptyList(), boris.read<Page<Topic>>("topics").items)
        boris.postJson("/community/topics", TOPIC).assertFails(HttpStatusCode.Forbidden, AppError.WritingBanned)
        boris.saveNickname("Boris2").assertFails(HttpStatusCode.Forbidden, AppError.WritingBanned)

        assertEquals(HttpStatusCode.NoContent, moderator.delete("/community/bans/Boris").status)
        assertEquals(HttpStatusCode.Created, boris.postJson("/community/topics", TOPIC).status)
    }

    @Test
    fun onlyModeratorModerates() = serverTest(moderators = setOf("moderator@example.com")) {
        val anna = runner("Anna")
        val topic = anna.addTopic()
        listOf(
            anna.get("/community/moderation"),
            anna.delete("/community/posts/${topic.id}/reports"),
            anna.put("/community/bans/Anna"),
            anna.delete("/community/bans/Anna"),
        ).forEach { it.assertFails(HttpStatusCode.Forbidden, AppError.ModeratorOnly) }
    }

    @Test
    fun rejectsWrongInput() = serverTest {
        val anna = runner("Anna")
        listOf(
            """{"title":"","text":"a"}""", """{"title":"a","text":" "}""", """{"title":"a\nb","text":"a"}""",
            """{"title":"a","text":"\u0000"}""", """{"title":"a"}""", "не JSON",
            Json.encodeToString(mapOf("title" to "a".repeat(NewTopic.MAX_TITLE_LENGTH + 1), "text" to "a")),
        ).forEach { assertEquals(HttpStatusCode.BadRequest, anna.postJson("/community/topics", it).status, it) }

        val topic = anna.addTopic()
        assertEquals(HttpStatusCode.BadRequest, anna.postJson("/community/posts/${topic.id}/reports", """{"reason":"BORING"}""").status)
        listOf("topics?before=abc", "topics/abc/comments", "topics/1%27--/comments").forEach {
            assertEquals(HttpStatusCode.BadRequest, anna.get("/community/$it").status, it)
        }
        listOf("%3Cscript%3E", "1%27--", "ab").forEach {
            assertEquals(HttpStatusCode.BadRequest, anna.put("/community/blocks/$it").status, it)
        }
    }

    @Test
    fun readsModeratorsFromEnvironment() {
        assertEquals(emptySet(), moderatorEmails(emptyMap()))
        assertEquals(emptySet(), moderatorEmails(mapOf("MODERATOR_EMAILS" to " , ")))
        assertEquals(
            setOf("anna@example.com", "boris@example.com"),
            moderatorEmails(mapOf("MODERATOR_EMAILS" to "Anna@example.com, boris@example.com")),
        )
    }

    /** Бегун с аккаунтом и ником. */
    private suspend fun ApplicationTestBuilder.runner(nickname: String, email: String = "$nickname@example.com"): HttpClient =
        signedInBrowser(email).also { assertEquals(HttpStatusCode.OK, it.saveNickname(nickname).status) }

    private suspend fun HttpClient.saveNickname(nickname: String): HttpResponse =
        putJson("/community/profile", Json.encodeToString(mapOf("nickname" to nickname)))

    private suspend fun HttpClient.addTopic(): Topic {
        val response = postJson("/community/topics", TOPIC)
        assertEquals(HttpStatusCode.Created, response.status)
        return Json.decodeFromString(response.bodyAsText())
    }

    private suspend fun HttpClient.addGroup(isOpen: Boolean): Group {
        val response = postJson("/community/groups", """{"name":"Марафонцы","description":"","isOpen":$isOpen}""")
        assertEquals(HttpStatusCode.Created, response.status)
        return Json.decodeFromString(response.bodyAsText())
    }

    private suspend fun HttpClient.addComment(topicId: Long, text: String): HttpResponse =
        postJson("/community/topics/$topicId/comments", Json.encodeToString(NewComment(text)))

    private suspend inline fun <reified T> HttpClient.read(path: String): T =
        Json.decodeFromString(get("/community/$path").bodyAsText())

    private suspend fun HttpResponse.assertFails(status: HttpStatusCode, reason: AppError) {
        assertEquals(status, this.status)
        assertEquals(ErrorResponse(reason), Json.decodeFromString(bodyAsText()))
    }
}
