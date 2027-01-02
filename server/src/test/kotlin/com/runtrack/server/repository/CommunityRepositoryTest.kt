package com.runtrack.server.repository

import com.runtrack.domain.community.Group
import com.runtrack.domain.community.GroupMembers
import com.runtrack.domain.community.GroupName
import com.runtrack.domain.community.Membership
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewGroup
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
    fun followsContract() = runBlocking { 
        val storage = inMemoryStorage()
        checkCommunityRepository(storage.community, storage.groups, user(), user(), user())
    }
}

class PostgresCommunityRepositoryTest : PostgresTest() {
    @Test
    fun followsContract() = runBlocking {
        val storage = newStorage()
        checkCommunityRepository(
            storage.community,
            storage.groups,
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
        val topic = assertNotNull(storage.community.addTopic(anna, NewTopic("Тема", "Текст")))
        storage.community.addComment(anna, topic.id, NewComment("Комментарий"))
        storage.community.report(anna, topic.id, ReportReason.SPAM)

        execute("DELETE FROM users")

        assertNull(storage.community.findRunner(anna))
        assertEquals(Page(emptyList(), hasMore = false), storage.community.findTopics(anna, TopicFilter.All, before = null, limit = 10))
    }
}

/** Один набор проверок на обе реализации: память и база обязаны вести себя одинаково. */
private suspend fun checkCommunityRepository(
    community: CommunityRepository,
    groups: GroupRepository,
    anna: UserId,
    boris: UserId,
    vera: UserId,
) {
    checkNicknames(community, anna, boris, vera)
    checkPosts(community, anna, boris)
    checkCities(community, anna, boris)
    checkChats(community, anna, boris)
    checkBlocks(community, anna, boris)
    checkFollows(community, anna, boris)
    checkGroups(community, groups, anna, boris, vera)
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
    val first = assertNotNull(community.addTopic(anna, NewTopic("'; DROP TABLE users CASCADE; --", "<script>alert(1)</script>\nвторая строка")))
    val second = assertNotNull(community.addTopic(boris, NewTopic("Вторая", "Текст")))
    val third = assertNotNull(community.addTopic(anna, NewTopic("Третья", "Текст")))
    assertEquals("'; DROP TABLE users CASCADE; --", first.title)
    assertEquals("Anna", first.author)

    // Страницы: сначала новые, без пропусков и повторов
    assertEquals(Page(listOf(third, second), hasMore = true), community.findTopics(anna, TopicFilter.All, before = null, limit = 2))
    assertEquals(Page(listOf(first), hasMore = false), community.findTopics(anna, TopicFilter.All, before = second.id, limit = 2))

    val comments = List(3) { assertNotNull(community.addComment(boris, first.id, NewComment("Комментарий $it"))) }
    assertEquals(Page(listOf(comments[2], comments[1]), hasMore = true), community.findComments(anna, first.id, before = null, limit = 2))
    assertEquals(Page(listOf(comments[0]), hasMore = false), community.findComments(anna, first.id, before = comments[1].id, limit = 2))
    assertEquals(listOf(0, 0, 3), community.findTopics(anna, TopicFilter.All, before = null, limit = 10).items.map { it.commentCount })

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
    assertEquals(listOf("Anna", "Boris2"), community.findTopics(anna, TopicFilter.All, before = null, limit = 10).items.map { it.author })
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

    val aboutEverything = assertNotNull(community.addTopic(anna, NewTopic("Обо всём", "Текст")))
    val first = assertNotNull(community.addTopic(boris, NewTopic("Казань", "Текст", kazan)))
    val second = assertNotNull(community.addTopic(anna, NewTopic("Казань снова", "Текст", kazan)))
    val third = assertNotNull(community.addTopic(anna, NewTopic("Москва", "Текст", moscow)))
    assertEquals(null, aboutEverything.city)
    assertEquals(kazan, first.city?.id)

    assertEquals(4, community.findTopics(anna, TopicFilter.All, before = null, limit = 10).items.size)
    assertEquals(Page(listOf(second), hasMore = true), community.findTopics(anna, TopicFilter.InCity(kazan), before = null, limit = 1))
    assertEquals(Page(listOf(first), hasMore = false), community.findTopics(anna, TopicFilter.InCity(kazan), before = second.id, limit = 1))
    assertEquals(listOf(kazan, moscow), community.findActiveCities(anna, limit = 10).map { it.id })
    assertEquals(listOf(kazan), community.findActiveCities(anna, limit = 1).map { it.id })

    community.block(boris, "Anna")
    assertEquals(listOf(kazan), community.findActiveCities(boris, limit = 10).map { it.id }, "темы скрытых не считаем")
    community.unblock(boris, "Anna")
    listOf(aboutEverything, second, third).forEach { assertTrue(community.deleteOwn(anna, it.id)) }
    assertTrue(community.deleteOwn(boris, first.id))
}

private suspend fun checkBlocks(community: CommunityRepository, anna: UserId, boris: UserId) {
    val annaTopic = assertNotNull(community.addTopic(anna, NewTopic("Тема Анны", "Текст")))
    val borisTopic = assertNotNull(community.addTopic(boris, NewTopic("Тема Бориса", "Текст")))
    community.addComment(boris, annaTopic.id, NewComment("От Бориса"))

    assertFalse(community.block(anna, "Nobody"))
    assertFalse(community.block(anna, "anna"), "себя заблокировать нельзя")
    repeat(2) { assertTrue(community.block(anna, "boris")) }
    assertEquals(listOf("Boris"), community.findBlocked(anna))

    // Анна не видит ни темы, ни комментарии Бориса, и в счётчик они не входят
    assertEquals(listOf(annaTopic), community.findTopics(anna, TopicFilter.All, before = null, limit = 10).items)
    assertEquals(Page(emptyList(), hasMore = false), community.findComments(anna, annaTopic.id, before = null, limit = 10))
    // Для Бориса ничего не изменилось
    assertEquals(listOf(borisTopic, annaTopic.copy(commentCount = 1)), community.findTopics(boris, TopicFilter.All, before = null, limit = 10).items)

    community.unblock(anna, "BORIS")
    community.unblock(anna, "Nobody")
    assertEquals(emptyList(), community.findBlocked(anna))
    assertEquals(2, community.findTopics(anna, TopicFilter.All, before = null, limit = 10).items.size)
    assertTrue(community.deleteOwn(anna, annaTopic.id))
    assertTrue(community.deleteOwn(boris, borisTopic.id))
}

private suspend fun checkFollows(community: CommunityRepository, anna: UserId, boris: UserId) {
    val annaTopic = assertNotNull(community.addTopic(anna, NewTopic("Тема Анны", "Текст")))
    val borisTopic = assertNotNull(community.addTopic(boris, NewTopic("Тема Бориса", "Текст")))
    assertFalse(community.follow(anna, "Nobody"))
    assertFalse(community.follow(anna, "ANNA"), "на себя подписаться нельзя")
    assertFalse(community.follow(UserId(Uuid.random()), "Boris"), "без ника подписаться нельзя")
    repeat(2) { assertTrue(community.follow(anna, "boris")) }
    assertEquals(listOf("Boris"), community.findFollowed(anna))
    assertEquals(listOf(borisTopic), community.findTopics(anna, TopicFilter.Followed, before = null, limit = 10).items)
    assertEquals(emptyList(), community.findTopics(boris, TopicFilter.Followed, before = null, limit = 10).items)

    community.unfollow(anna, "Boris")
    assertEquals(emptyList(), community.findFollowed(anna))
    community.follow(anna, "Boris")
    community.block(anna, "Boris")
    community.unblock(anna, "Boris")
    assertEquals(emptyList(), community.findFollowed(anna), "блокировка снимает подписку")
    assertTrue(community.deleteOwn(anna, annaTopic.id))
    assertTrue(community.deleteOwn(boris, borisTopic.id))
}

private suspend fun checkGroups(
    community: CommunityRepository,
    groups: GroupRepository,
    anna: UserId,
    boris: UserId,
    vera: UserId,
) {
    val open = groups.addGroup(anna, NewGroup("Утренний бег 100%", "Встаём рано", isOpen = true))
    val closed = groups.addGroup(anna, NewGroup("Марафонцы", "", isOpen = false))
    assertEquals(Group(open.id, "Утренний бег 100%", "Встаём рано", true, "Anna", 1, Membership.OWNER), open)
    assertEquals(2, groups.countOwned(anna))

    // Поиск: большие буквы не важны, знаки % и _ это просто буквы
    assertEquals(listOf(closed.id, open.id), groups.findGroups(boris, "", limit = 10).map { it.id })
    assertEquals(listOf(closed.id), groups.findGroups(boris, "", limit = 1).map { it.id })
    assertEquals(listOf(open.id), groups.findGroups(boris, "УТРЕН", limit = 10).map { it.id })
    assertEquals(listOf(open.id), groups.findGroups(boris, "0%", limit = 10).map { it.id })
    assertEquals(emptyList(), groups.findGroups(boris, "_", limit = 10))

    // Открытая группа принимает сразу, в закрытую уходит заявка
    repeat(2) { assertEquals(Membership.MEMBER, groups.join(boris, open.id)?.membership) }
    assertEquals(Membership.REQUESTED, groups.join(boris, closed.id)?.membership)
    assertNull(groups.join(boris, 1_000_000))
    assertEquals(listOf(closed.id, open.id), groups.findGroups(boris, "", limit = 0).map { it.id }, "свои не зависят от предела")
    assertEquals(1 to 1, groups.findGroup(anna, closed.id)?.let { it.memberCount to it.requestCount })
    assertEquals(0, groups.findGroup(boris, closed.id)?.requestCount, "заявки видит только основатель")
    assertEquals(GroupMembers(listOf("Anna", "Boris")), groups.findMembers(boris, open.id))
    assertEquals(GroupMembers(listOf("Anna"), listOf("Boris")), groups.findMembers(anna, closed.id))
    assertNull(groups.findMembers(boris, closed.id), "заявка ещё не участие")

    // Темы группы не видны остальным ни в одной ленте, и открыть их по номеру нельзя
    val topic = assertNotNull(community.addTopic(anna, NewTopic("Сбор в 7", "У входа", groupId = closed.id)))
    assertEquals(GroupName(closed.id, "Марафонцы"), topic.group)
    assertNull(community.addTopic(boris, NewTopic("Впустите", "Текст", groupId = closed.id)))
    community.follow(boris, "Anna")
    listOf(TopicFilter.All, TopicFilter.Followed, TopicFilter.InGroup(closed.id)).forEach {
        assertEquals(emptyList(), community.findTopics(boris, it, before = null, limit = 10).items, "$it")
        if (it != TopicFilter.Followed) assertEquals(listOf(topic), community.findTopics(anna, it, before = null, limit = 10).items)
    }
    assertNull(community.findComments(boris, topic.id, before = null, limit = 10))
    assertNull(community.addComment(boris, topic.id, NewComment("Впустите")))

    // Принимает только основатель
    assertFalse(groups.accept(boris, closed.id, "Boris"))
    assertFalse(groups.accept(anna, closed.id, "Vera"), "заявки не было")
    assertTrue(groups.accept(anna, closed.id, "boris"))
    assertFalse(groups.accept(anna, closed.id, "boris"), "уже принят")
    assertEquals(listOf(topic), community.findTopics(boris, TopicFilter.All, before = null, limit = 10).items)
    val comment = assertNotNull(community.addComment(boris, topic.id, NewComment("Приду")))

    // В своей группе основатель скрывает чужое, в остальных местах нет
    val outside = assertNotNull(community.addTopic(boris, NewTopic("Не в группе", "Текст")))
    assertFalse(community.hideInOwnGroup(boris, comment.id))
    assertFalse(community.hideInOwnGroup(anna, outside.id))
    assertTrue(community.hideInOwnGroup(anna, comment.id))
    assertFalse(community.hideInOwnGroup(anna, comment.id), "уже скрыт")
    assertTrue(community.deleteOwn(boris, outside.id))

    // Исключённый и вышедший снова ничего не видят, а основатель уйти не может
    assertFalse(groups.remove(boris, closed.id, "Anna"))
    assertFalse(groups.remove(anna, closed.id, "Anna"))
    assertTrue(groups.remove(anna, closed.id, "Boris"))
    assertNull(community.findComments(boris, topic.id, before = null, limit = 10))
    assertTrue(groups.leave(boris, open.id))
    assertFalse(groups.leave(boris, open.id))
    assertFalse(groups.leave(anna, open.id))

    // Когда группа открывается, все, кто ждал, становятся участниками
    groups.join(vera, closed.id)
    assertNull(groups.updateGroup(boris, closed.id, NewGroup("Моя", "", isOpen = true)))
    val updated = assertNotNull(groups.updateGroup(anna, closed.id, NewGroup("Полумарафон", "21 км", isOpen = true)))
    assertEquals(listOf("Полумарафон", 2, 0), listOf(updated.name, updated.memberCount, updated.requestCount))
    assertEquals(Membership.MEMBER, groups.findGroup(vera, closed.id)?.membership)

    // Скрытая модератором группа пропадает вместе с темами и для основателя
    assertTrue(groups.hideGroup(closed.id))
    assertFalse(groups.hideGroup(closed.id))
    assertNull(groups.findGroup(anna, closed.id))
    assertEquals(emptyList(), community.findTopics(anna, TopicFilter.All, before = null, limit = 10).items)
    assertFalse(groups.deleteGroup(anna, closed.id), "след нарушения основатель не стирает")
    assertEquals(2, groups.countOwned(anna), "и новое место под группу не появляется")

    val last = assertNotNull(community.addTopic(anna, NewTopic("Последняя", "Текст", groupId = open.id)))
    assertFalse(groups.deleteGroup(boris, open.id))
    assertTrue(groups.deleteGroup(anna, open.id))
    assertNull(community.findComments(anna, last.id, before = null, limit = 10))
    community.unfollow(boris, "Anna")
}

private suspend fun checkChats(community: CommunityRepository, anna: UserId, boris: UserId) {
    val moscow = 524901
    val kazan = 551487
    val topics = community.findTopics(anna, TopicFilter.All, before = null, limit = 100)
    assertEquals(emptyList(), community.findChats(anna, limit = 10))
    assertEquals(Page(emptyList(), hasMore = false), community.findMessages(anna, moscow, before = null, limit = 10))

    val first = community.addMessage(anna, moscow, NewComment("Кто завтра в Лужники?"))
    val inKazan = community.addMessage(boris, kazan, NewComment("Привет, Казань"))
    val second = community.addMessage(boris, moscow, NewComment("Я"))
    assertEquals(Page(listOf(second, first), hasMore = false), community.findMessages(anna, moscow, before = null, limit = 10))
    assertEquals(Page(listOf(second), hasMore = true), community.findMessages(anna, moscow, before = null, limit = 1))
    assertEquals(Page(listOf(first), hasMore = false), community.findMessages(anna, moscow, before = second.id, limit = 1))
    assertEquals(listOf(moscow to second, kazan to inKazan), community.findChats(anna, limit = 10).map { it.city.id to it.last })
    assertEquals(listOf(moscow), community.findChats(anna, limit = 1).map { it.city.id })
    assertEquals(moscow, community.findChatCity(first.id))

    assertEquals(topics, community.findTopics(anna, TopicFilter.All, before = null, limit = 100), "сообщения чата не темы")
    assertNull(community.findComments(anna, first.id, before = null, limit = 10), "и открыть их как тему нельзя")
    assertNull(community.addComment(anna, first.id, NewComment("Ответ")))

    assertTrue(community.block(anna, "Boris"))
    assertEquals(listOf(first), community.findMessages(anna, moscow, before = null, limit = 10).items)
    assertEquals(listOf(first), community.findChats(anna, limit = 10).map { it.last })
    community.unblock(anna, "Boris")

    assertTrue(community.report(anna, second.id, ReportReason.SPAM))
    assertEquals(listOf(second.id), community.findReported(limit = 10).map { it.id })
    assertTrue(community.hide(second.id))
    assertFalse(community.deleteOwn(boris, second.id), "скрытое модератором автор не стирает")
    assertFalse(community.deleteOwn(boris, first.id), "чужое сообщение не удалить")
    assertEquals(listOf(first), community.findMessages(boris, moscow, before = null, limit = 10).items)

    assertTrue(community.deleteOwn(anna, first.id))
    assertTrue(community.deleteOwn(boris, inKazan.id))
    assertNull(community.findChatCity(first.id))
    assertEquals(emptyList(), community.findChats(anna, limit = 10))
}

private suspend fun checkModeration(community: CommunityRepository, anna: UserId, boris: UserId, vera: UserId) {
    val topic = assertNotNull(community.addTopic(boris, NewTopic("Реклама", "Купите")))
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
    assertEquals(emptyList(), community.findTopics(boris, TopicFilter.All, before = null, limit = 10).items)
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
