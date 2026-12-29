package com.runtrack.server.repository

import com.runtrack.server.auth.Credential
import com.runtrack.server.auth.User
import com.runtrack.server.auth.UserId
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Хранит аккаунты до перезапуска сервера. */
class InMemoryAccountRepository : AccountRepository {
    private val mutex = Mutex()
    private val accounts = mutableListOf<StoredAccount>()
    private val sessions = mutableMapOf<String, StoredSession>()

    override suspend fun create(email: String, credential: Credential): User? = mutex.withLock {
        if (accounts.any { it.user.email == email }) return@withLock null
        val user = User(UserId(Uuid.random()), email)
        accounts += StoredAccount(user, credential)
        user
    }

    override suspend fun findByEmail(email: String): UserWithPassword? = mutex.withLock {
        accounts.find { it.user.email == email }
            ?.let { UserWithPassword(it.user, (it.credential as? Credential.PasswordHash)?.value) }
    }

    override suspend fun findByExternal(identity: Credential.External): User? = mutex.withLock {
        accounts.find { it.credential == identity }?.user
    }

    override suspend fun createSession(userId: UserId, tokenHash: String, expiresAt: Instant, now: Instant): Unit =
        mutex.withLock {
            sessions.values.removeAll { it.user.id == userId && it.expiresAt <= now }
            val user = accounts.first { it.user.id == userId }.user
            sessions[tokenHash] = StoredSession(user, expiresAt)
        }

    override suspend fun findBySession(tokenHash: String, now: Instant): User? = mutex.withLock {
        sessions[tokenHash]?.takeIf { it.expiresAt > now }?.user
    }

    override suspend fun deleteSession(tokenHash: String): Unit = mutex.withLock {
        sessions.remove(tokenHash)
    }

    private class StoredAccount(val user: User, val credential: Credential)
    private class StoredSession(val user: User, val expiresAt: Instant)
}
