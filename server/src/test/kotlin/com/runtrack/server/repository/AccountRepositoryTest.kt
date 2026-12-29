package com.runtrack.server.repository

import com.runtrack.server.auth.Credential
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking

private val now = Instant.parse("2026-12-29T10:00:00Z")
private val password = Credential.PasswordHash("хеш")

class InMemoryAccountRepositoryTest {
    @Test
    fun followsContract() = runBlocking { checkAccountRepository(InMemoryAccountRepository()) }
}

class PostgresAccountRepositoryTest : PostgresTest() {
    @Test
    fun followsContract() = runBlocking { checkAccountRepository(newStorage().accounts) }

    @Test
    fun onlyOneOfSimultaneousRegistrationsWins() = runBlocking {
        val accounts = newStorage().accounts

        val created = List(5) { async { accounts.create("anna@example.com", password) } }.awaitAll()

        assertEquals(1, created.filterNotNull().size)
    }

    @Test
    fun sqlInTextIsJustText() = runBlocking {
        val accounts = newStorage().accounts
        accounts.create("anna@example.com", password)

        // Если бы строка попадала в текст запроса, первая нашла бы Анну, а вторая удалила бы таблицу
        assertNull(accounts.findByEmail("' OR '1'='1"))
        assertNull(accounts.findByEmail("'; DROP TABLE users CASCADE; --"))
        assertNotNull(accounts.findByEmail("anna@example.com"))
    }
}

/** Один набор проверок на обе реализации: память и база обязаны вести себя одинаково. */
private suspend fun checkAccountRepository(accounts: AccountRepository) {
    val anna = assertNotNull(accounts.create("anna@example.com", password))
    assertNull(accounts.create("anna@example.com", password), "Почта уже занята")
    assertEquals("хеш", accounts.findByEmail("anna@example.com")?.passwordHash)
    assertNull(accounts.findByEmail("nobody@example.com"))

    // Вход через внешний аккаунт: пароля нет, находим по номеру у провайдера
    val google = Credential.External("google", "1234567890")
    val boris = assertNotNull(accounts.create("boris@example.com", google))
    assertEquals(boris, accounts.findByExternal(google))
    assertNull(accounts.findByExternal(google.copy(subject = "другой")))
    assertNull(assertNotNull(accounts.findByEmail("boris@example.com")).passwordHash)

    accounts.createSession(anna.id, "token", expiresAt = now + 10.seconds, now = now)
    assertEquals(anna, accounts.findBySession("token", now))
    assertNull(accounts.findBySession("token", now + 10.seconds), "Сессия истекла")
    assertNull(accounts.findBySession("другой", now))

    accounts.deleteSession("token")
    assertNull(accounts.findBySession("token", now))
}
