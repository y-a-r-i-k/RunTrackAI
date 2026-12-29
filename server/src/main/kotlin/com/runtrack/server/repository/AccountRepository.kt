package com.runtrack.server.repository

import com.runtrack.server.auth.Credential
import com.runtrack.server.auth.User
import com.runtrack.server.auth.UserId
import kotlin.time.Instant

/** Пользователи и их сессии. */
interface AccountRepository {
    /** null, если почта уже занята. */
    suspend fun create(email: String, credential: Credential): User?

    suspend fun findByEmail(email: String): UserWithPassword?

    /**
     * Для будущего входа через Google. Искать нужно именно по внешнему аккаунту, а не по совпавшей почте:
     * почту при регистрации мы не подтверждаем, и под чужим адресом мог заранее записаться кто угодно.
     */
    suspend fun findByExternal(identity: Credential.External): User?

    /** Заодно удаляет просроченные сессии этого пользователя, чтобы они не копились. */
    suspend fun createSession(userId: UserId, tokenHash: String, expiresAt: Instant, now: Instant)

    /** null, если сессии нет или она истекла к моменту [now]. */
    suspend fun findBySession(tokenHash: String, now: Instant): User?

    suspend fun deleteSession(tokenHash: String)
}

/** passwordHash равен null, если пользователь входит только через внешний аккаунт. */
class UserWithPassword(val user: User, val passwordHash: String?)
