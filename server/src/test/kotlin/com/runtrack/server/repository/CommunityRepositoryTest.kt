package com.runtrack.server.repository

import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.Page
import com.runtrack.domain.community.ReportReason
import com.runtrack.server.auth.UserId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking

class InMemoryCommunityRepositoryTest {
    private fun user() = UserId(Uuid.random())

    @Test
    fun followsContract() = runBlocking { checkCommunityRepository(InMemoryCommunityRepository(), user(), user(), user()) }
}

class PostgresCommunityRepositoryTest : PostgresTest() {
    @Test
    fun followsContract() = runBlocking {
        val storage = newStorage()
        checkCommunityRepository(
            storage.community,
            storage.newUser("anna@example.com"),
            storage.newUser("boris@example.com"),
            storage.newUser("vera@example.com"),
        )
    }

    @Test
    fun onlyOneRunnerGetsNickname() = runBlocking {
        val storage = newStorage()
        val users = List(5) { storage.newUser("runner$it@example.com") }

        val saved = users.map { async { storage.community.saveNickname(it, "Быстрый") } }.awaitAll()

        assertEquals(1, saved.count { it })
    }

    @Test
    fun deletingUserDeletesEverythingWritten() = runBlocking {
        val storage = newStorage()
        val anna = storage.newUser()
        storage.community.saveNickname(anna, "Anna")
        val topic = storage.community.addTopic(anna, NewTopic("Тема", "Текст"))
        storage.community.addComment(anna, topic.id, NewComment("Комментарий"))
        storage.community.report(anna, topic.id, ReportReason.SPAM)

        execute("DELETE FROM users")

        assertNull(storage.community.findRunner(anna))
        assertEquals(Page(emptyList(), hasMore = false), storage.community.findTopics(anna, cityId = null, before = null, limit = 10))
    }
}

/** Один набор проверок на обе реализации: память и база обязаны вести себя одинаково. */
private suspend fun checkCommunityRepository(community: CommunityRepository, anna: UserId, boris: UserId, vera: UserId) {
    checkNicknames(community, anna, boris, vera)
    checkPosts(community, anna, boris)
    checkCities(community, anna, boris)
    checkBlocks(community, anna, boris)
    checkModeration(community, anna, boris, vera)
}

private suspend fun checkNicknames(community: CommunityRepository, anna: UserId, boris: UserId, vera: UserId) {
    assertNull(community.findRunner(anna))
    assertTrue(community.saveNickname(anna, "Анна"))
    assertFalse(community.saveNickname(boris, "анна"), "ник занят, большие буквы не важны")
    assertNull(community.findRunner(boris))

    assertTrue(community.saveNickname(anna, "АННА"), "свой ник можно переписать")
    assertTrue(community.saveNickname(anna, "Anna"))
    assertTrue(community.saveNickname(boris, "Анна"), "прежний ник освободился")
    assertTrue(community.saveNickname(boris, "Boris"))
    assertTrue(community.saveNickname(vera, "Vera"))
    assertEquals(Runner("Anna", isBanned = false), community.findRunner(anna))
}

private suspend fun checkPosts(community: CommunityRepository, anna: UserId, boris: UserId) {
    // SQL и HTML в тексте намеренно: они должны сохраниться как обычные буквы
    val first = community.addTopic(anna, NewTopic("'; DROP TABLE users CASCADE; --", "<script>alert(1)</script>\nвторая строка"))
    val second = community.addTopic(boris, NewTopic("Вторая", "Текст"))
    val third = community.addTopic(anna, NewTopic("Третья", "Текст"))
    assertEquals("'; DROP TABLE users CASCADE; --", first.title)
    assertEquals("Anna", first.author)

    // Страницы: сначала новые, без пропусков и повторов
    assertEquals(Page(listOf(third, second), hasMore = true), community.findTopics(anna, cityId = null, before = null, limit = 2))
    assertEquals(Page(listOf(first), hasMore = false), community.findTopics(anna, cityId = null, before = second.id, limit = 2))

    val comments = List(3) { assertNotNull(community.addComment(boris, first.id, NewComment("Комментарий $it"))) }
    assertEquals(Page(listOf(comments[2], comments[1]), hasMore = true), community.findComments(anna, first.id, before = null, limit = 2))
    assertEquals(Page(listOf(comments[0]), hasMore = false), community.findComments(anna, first.id, before = comments[1].id, limit = 2))
    assertEquals(listOf(0, 0, 3), community.findTopics(anna, cityId = null, before = null, limit = 10).items.map { it.commentCount })

    // Комментарий это не тема: внутри него обсуждения не бывает
    assertNull(community.addComment(anna, comments[0].id, NewComment("Ответ")))
    assertNull(community.findComments(anna, comments[0].id, before = null, limit = 10))
    assertNull(community.addComment(anna, 1_000_000, NewComment("Ответ")))

    assertFalse(community.deleteOwn(anna, second.id), "чужая тема")
    assertTrue(community.deleteOwn(boris, comments[1].id))
    assertFalse(community.deleteOwn(boris, comments[1].id), "уже удалён")
    assertEquals(listOf(comments[2], comments[0]), community.findComments(anna, first.id, before = null, limit = 10)?.items)

    // Вместе с темой пропадают и комментарии
    assertTrue(community.deleteOwn(anna, first.id))
    assertNull(community.findComments(anna, first.id, before = null, limit = 10))
    assertFalse(community.report(anna, comments[0].id, ReportReason.SPAM))

    // После смены ника автор подписан новым
    community.saveNickname(boris, "Boris2")
    assertEquals(listOf("Anna", "Boris2"), community.findTopics(anna, cityId = null, before = null, limit = 10).items.map { it.author })
    community.saveNickname(boris, "Boris")
    assertTrue(community.deleteOwn(boris, second.id))
    assertTrue(community.deleteOwn(anna, third.id))
}

private suspend fun checkCities(community: CommunityRepository, anna: UserId, boris: UserId) {
    val kazan = 551487
    val moscow = 524901
    assertFalse(community.saveHomeCity(UserId(Uuid.random()), kazan), "без ника своего города нет")
    assertTrue(community.saveHomeCity(anna, kazan))
    community.saveNickname(anna, "Anna2")
    community.saveNickname(anna, "Anna")
    assertEquals(kazan, community.findRunner(anna)?.city?.id, "смена ника город не стирает")
    assertTrue(community.saveHomeCity(anna, null))
    assertEquals(Runner("Anna", isBanned = false), community.findRunner(anna))

    val aboutEverything = community.addTopic(anna, NewTopic("Обо всём", "Текст"))
    val first = community.addTopic(boris, NewTopic("Казань", "Текст", kazan))
    val second = community.addTopic(anna, NewTopic("Казань снова", "Текст", kazan))
    val third = community.addTopic(anna, NewTopic("Москва", "Текст", moscow))
    assertEquals(null, aboutEverything.city)
    assertEquals(kazan, first.city?.id)

    assertEquals(4, community.findTopics(anna, cityId = null, before = null, limit = 10).items.size)
    assertEquals(Page(listOf(second), hasMore = true), community.findTopics(anna, kazan, before = null, limit = 1))
    assertEquals(Page(listOf(first), hasMore = false), community.findTopics(anna, kazan, before = second.id, limit = 1))
    assertEquals(listOf(kazan, moscow), community.findActiveCities(anna, limit = 10).map { it.id })
    assertEquals(listOf(kazan), community.findActiveCities(anna, limit = 1).map { it.id })

    community.block(boris, "Anna")
    assertEquals(listOf(kazan), community.findActiveCities(boris, limit = 10).map { it.id }, "темы скрытых не считаем")
    community.unblock(boris, "Anna")
    listOf(aboutEverything, second, third).forEach { assertTrue(community.deleteOwn(anna, it.id)) }
    assertTrue(community.deleteOwn(boris, first.id))
}

private suspend fun checkBlocks(community: CommunityRepository, anna: UserId, boris: UserId) {
    val annaTopic = community.addTopic(anna, NewTopic("Тема Анны", "Текст"))
    val borisTopic = community.addTopic(boris, NewTopic("Тема Бориса", "Текст"))
    community.addComment(boris, annaTopic.id, NewComment("От Бориса"))

    assertFalse(community.block(anna, "Nobody"))
    assertFalse(community.block(anna, "anna"), "себя заблокировать нельзя")
    repeat(2) { assertTrue(community.block(anna, "boris")) }
    assertEquals(listOf("Boris"), community.findBlocked(anna))

    // Анна не видит ни темы, ни комментарии Бориса, и в счётчик они не входят
    assertEquals(listOf(annaTopic), community.findTopics(anna, cityId = null, before = null, limit = 10).items)
    assertEquals(Page(emptyList(), hasMore = false), community.findComments(anna, annaTopic.id, before = null, limit = 10))
    // Для Бориса ничего не изменилось
    assertEquals(listOf(borisTopic, annaTopic.copy(commentCount = 1)), community.findTopics(boris, cityId = null, before = null, limit = 10).items)

    community.unblock(anna, "BORIS")
    community.unblock(anna, "Nobody")
    assertEquals(emptyList(), community.findBlocked(anna))
    assertEquals(2, community.findTopics(anna, cityId = null, before = null, limit = 10).items.size)
    assertTrue(community.deleteOwn(anna, annaTopic.id))
    assertTrue(community.deleteOwn(boris, borisTopic.id))
}

private suspend fun checkModeration(community: CommunityRepository, anna: UserId, boris: UserId, vera: UserId) {
    val topic = community.addTopic(boris, NewTopic("Реклама", "Купите"))
    val comment = assertNotNull(community.addComment(boris, topic.id, NewComment("Грубость")))
    assertEquals(emptyList(), community.findReported(limit = 10))

    assertTrue(community.report(anna, topic.id, ReportReason.SPAM))
    assertTrue(community.report(anna, topic.id, ReportReason.INSULT), "повторная жалоба не ошибка, но и не считается")
    assertTrue(community.report(vera, topic.id, ReportReason.DANGER))
    assertTrue(community.report(vera, comment.id, ReportReason.INSULT))

    val reported = community.findReported(limit = 10)
    assertEquals(listOf(comment.id, topic.id), reported.map { it.id })
    assertEquals(listOf(null, "Реклама"), reported.map { it.title })
    assertEquals(listOf(listOf(ReportReason.INSULT), listOf(ReportReason.SPAM, ReportReason.DANGER)), reported.map { it.reasons })
    assertEquals("Boris", reported.first().author)
    assertEquals(1, community.findReported(limit = 1).size)

    community.dismissReports(comment.id)
    assertEquals(listOf(topic.id), community.findReported(limit = 10).map { it.id })

    assertTrue(community.hide(topic.id))
    assertFalse(community.hide(topic.id), "уже скрыта")
    assertEquals(emptyList(), community.findReported(limit = 10))
    assertEquals(emptyList(), community.findTopics(boris, cityId = null, before = null, limit = 10).items)
    assertNull(community.findComments(boris, topic.id, before = null, limit = 10))
    assertNull(community.addComment(boris, topic.id, NewComment("Ещё")))
    assertFalse(community.deleteOwn(boris, topic.id), "скрытое модератором автор не стирает")

    assertFalse(community.setBanned("Nobody", isBanned = true))
    assertTrue(community.setBanned("boris", isBanned = true))
    assertEquals(Runner("Boris", isBanned = true), community.findRunner(boris))
    assertEquals(listOf("Boris"), community.findBanned())
    assertTrue(community.saveNickname(boris, "Boris3"))
    assertEquals(Runner("Boris3", isBanned = true), community.findRunner(boris), "смена ника запрет не снимает")
    assertTrue(community.setBanned("Boris3", isBanned = false))
    assertEquals(emptyList(), community.findBanned())
}
