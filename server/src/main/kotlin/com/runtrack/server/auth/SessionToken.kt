package com.runtrack.server.auth

import java.security.MessageDigest
import java.security.SecureRandom

/** Временный пропуск, который сервер выдаёт после входа. */
class SessionToken private constructor(val value: String) {

    // Хватает быстрого SHA-256: токен это 256 случайных бит, его, в отличие от пароля, не подобрать
    val hash: String
        get() = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).toHexString()

    companion object {
        private const val BYTES = 32
        private val FORMAT = Regex("[0-9a-f]{${BYTES * 2}}")
        private val random = SecureRandom()

        fun generate() = SessionToken(ByteArray(BYTES).also(random::nextBytes).toHexString())

        /** Токен из запроса. null, если его нет или на его месте мусор. */
        fun parse(text: String?): SessionToken? = text?.takeIf(FORMAT::matches)?.let(::SessionToken)
    }
}
