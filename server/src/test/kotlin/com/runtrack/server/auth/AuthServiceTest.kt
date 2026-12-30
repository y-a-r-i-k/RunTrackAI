package com.runtrack.server.auth

import com.runtrack.auth.Credentials
import com.runtrack.server.repository.InMemoryAccountRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.coroutines.runBlocking

class AuthServiceTest {
    private val accounts = InMemoryAccountRepository()
    private val hasher = PasswordHasher(iterations = 1)
    private var now = Instant.parse("2026-12-29T10:00:00Z")
    private val service = AuthService(accounts, hasher, object : Clock { override fun now() = now })
    private val credentials = Credentials("anna@example.com", "correct horse")

    @Test
    fun storesHashesInsteadOfPasswordAndToken() = runBlocking {
        val token = assertIs<AuthResult.Success>(service.register(credentials)).token

        val stored = accounts.findByEmail("anna@example.com")?.passwordHash.orEmpty()
        assertFalse("correct horse" in stored)
        // По самому токену в хранилище ничего не найти, только по его хешу
        assertNull(accounts.findBySession(token.value, now))
        assertEquals("anna@example.com", accounts.findBySession(token.hash, now)?.email)
    }

    @Test
    fun samePasswordsHaveDifferentHashes() = runBlocking {
        val first = hasher.hash("correct horse")
        val second = hasher.hash("correct horse")

        assertNotEquals(first, second)
        assertTrue(hasher.verify("correct horse", first))
        assertFalse(hasher.verify("Correct horse", first))
        // Увеличили число повторов: старые хеши продолжают подходить
        assertTrue(PasswordHasher(iterations = 2).verify("correct horse", first))
    }

    @Test
    fun emailCaseDoesNotCreateSecondAccount() = runBlocking {
        service.register(credentials)

        assertEquals(AuthResult.EmailTaken, service.register(credentials.copy(email = " Anna@Example.com ")))
        assertIs<AuthResult.Success>(service.signIn(credentials.copy(email = "ANNA@example.com")))
        Unit
    }

    @Test
    fun sessionExpires() = runBlocking {
        val token = assertIs<AuthResult.Success>(service.register(credentials)).token

        now += 29.days
        assertEquals("anna@example.com", service.findUser(token)?.email)
        now += 1.days
        assertNull(service.findUser(token))
    }

    @Test
    fun accountWithoutPasswordCannotSignInWithPassword() = runBlocking {
        accounts.create("anna@example.com", Credential.External("google", "123"))

        assertEquals(AuthResult.WrongCredentials, service.signIn(credentials))
    }

    @Test
    fun passwordIsNotPrinted() {
        assertFalse("correct horse" in credentials.toString())
    }
}
