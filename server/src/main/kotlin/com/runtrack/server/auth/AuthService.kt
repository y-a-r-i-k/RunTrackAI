package com.runtrack.server.auth

import com.runtrack.auth.CredentialRules
import com.runtrack.auth.Credentials
import com.runtrack.error.AppError
import com.runtrack.server.repository.AccountRepository
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

/** Регистрация и вход. Не знает ни о HTTP, ни о базе. */
class AuthService(
    private val accounts: AccountRepository,
    private val hasher: PasswordHasher = PasswordHasher(),
    private val clock: Clock = Clock.System,
) {
    suspend fun register(credentials: Credentials): AuthResult {
        val email = CredentialRules.normalizeEmail(credentials.email)
        val problem = CredentialRules.emailProblem(email) ?: CredentialRules.passwordProblem(credentials.password)
        if (problem != null) return AuthResult.InvalidInput(problem)

        val hash = hasher.hash(credentials.password)
        val user = accounts.create(email, Credential.PasswordHash(hash)) ?: return AuthResult.EmailTaken
        return openSession(user)
    }

    suspend fun signIn(credentials: Credentials): AuthResult {
        if (credentials.password.length > CredentialRules.MAX_PASSWORD_LENGTH) return AuthResult.WrongCredentials

        val found = accounts.findByEmail(CredentialRules.normalizeEmail(credentials.email))
        // Нет такой почты: всё равно считаем хеш. Иначе быстрый ответ выдавал бы, кто у нас зарегистрирован
        val storedHash = found?.passwordHash
        if (storedHash == null) {
            hasher.hash(credentials.password)
            return AuthResult.WrongCredentials
        }
        return if (hasher.verify(credentials.password, storedHash)) {
            openSession(found.user)
        } else {
            AuthResult.WrongCredentials
        }
    }

    suspend fun findUser(token: SessionToken): User? = accounts.findBySession(token.hash, clock.now())

    suspend fun signOut(token: SessionToken) = accounts.deleteSession(token.hash)

    // Общий последний шаг. Вход через Google проверит пользователя по-своему и тоже закончится здесь
    private suspend fun openSession(user: User): AuthResult.Success {
        val token = SessionToken.generate()
        val now = clock.now()
        accounts.createSession(user.id, token.hash, expiresAt = now + SESSION_LIFETIME, now = now)
        return AuthResult.Success(user, token)
    }

    companion object {
        val SESSION_LIFETIME = 30.days
    }
}

sealed interface AuthResult {
    data class Success(val user: User, val token: SessionToken) : AuthResult
    data class InvalidInput(val reason: AppError) : AuthResult
    data object EmailTaken : AuthResult

    /** Одна причина на оба случая: не подсказываем, что именно неверно, почта или пароль. */
    data object WrongCredentials : AuthResult
}
