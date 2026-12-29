package com.runtrack.server.repository

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone

internal object UsersTable : Table("users") {
    val id = uuid("id")
    val email = varchar("email", 254)
    val passwordHash = text("password_hash").nullable()

    override val primaryKey = PrimaryKey(id)
}

internal object UserIdentitiesTable : Table("user_identities") {
    val provider = varchar("provider", 20)
    val subject = varchar("subject", 255)
    val userId = uuid("user_id") references UsersTable.id

    override val primaryKey = PrimaryKey(provider, subject)
}

internal object SessionsTable : Table("sessions") {
    val tokenHash = varchar("token_hash", 64)
    val userId = uuid("user_id") references UsersTable.id
    val expiresAt = timestampWithTimeZone("expires_at")

    override val primaryKey = PrimaryKey(tokenHash)
}
