package com.runtrack.server.repository

import com.runtrack.server.auth.Credential
import com.runtrack.server.auth.User
import com.runtrack.server.auth.UserId
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.uuid.Uuid
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.core.lessEq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.selectAll

/**
 * Аккаунты в PostgreSQL. Защита от SQL-инъекций: Exposed передаёт значения отдельно от текста запроса,
 * поэтому введённое пользователем база всегда видит как данные, а не как команду.
 */
class PostgresAccountRepository(private val database: AppDatabase) : AccountRepository {

    override suspend fun create(email: String, credential: Credential): User? = database.query {
        val user = User(UserId(Uuid.random()), email)
        // Занятость почты проверяет сама база: две одновременные регистрации не проскочат
        val created = UsersTable.insertIgnore {
            it[id] = user.id.value
            it[UsersTable.email] = email
            it[passwordHash] = (credential as? Credential.PasswordHash)?.value
        }.insertedCount > 0
        if (!created) return@query null

        if (credential is Credential.External) {
            UserIdentitiesTable.insert {
                it[provider] = credential.provider
                it[subject] = credential.subject
                it[userId] = user.id.value
            }
        }
        user
    }

    override suspend fun findByEmail(email: String): UserWithPassword? = database.query {
        UsersTable.selectAll()
            .where { UsersTable.email eq email }
            .singleOrNull()
            ?.let { UserWithPassword(it.toUser(), it[UsersTable.passwordHash]) }
    }

    override suspend fun findByExternal(identity: Credential.External): User? = database.query {
        (UserIdentitiesTable innerJoin UsersTable).selectAll()
            .where {
                (UserIdentitiesTable.provider eq identity.provider) and
                    (UserIdentitiesTable.subject eq identity.subject)
            }
            .singleOrNull()
            ?.toUser()
    }

    override suspend fun createSession(userId: UserId, tokenHash: String, expiresAt: Instant, now: Instant): Unit =
        database.query {
            SessionsTable.deleteWhere {
                (SessionsTable.userId eq userId.value) and (SessionsTable.expiresAt lessEq now.toDatabase())
            }
            SessionsTable.insert {
                it[SessionsTable.tokenHash] = tokenHash
                it[SessionsTable.userId] = userId.value
                it[SessionsTable.expiresAt] = expiresAt.toDatabase()
            }
        }

    override suspend fun findBySession(tokenHash: String, now: Instant): User? = database.query {
        (SessionsTable innerJoin UsersTable).selectAll()
            .where { (SessionsTable.tokenHash eq tokenHash) and (SessionsTable.expiresAt greater now.toDatabase()) }
            .singleOrNull()
            ?.toUser()
    }

    override suspend fun deleteSession(tokenHash: String): Unit = database.query {
        SessionsTable.deleteWhere { SessionsTable.tokenHash eq tokenHash }
    }

    private fun ResultRow.toUser() = User(UserId(this[UsersTable.id]), this[UsersTable.email])

    private fun Instant.toDatabase(): OffsetDateTime = toJavaInstant().atOffset(ZoneOffset.UTC)
}
