package com.runtrack.auth

import kotlinx.serialization.Serializable

/** Тело запросов на регистрацию и вход. */
@Serializable
data class Credentials(val email: String, val password: String) {
    // data class сама печатает все поля, и пароль мог бы случайно попасть в лог
    override fun toString() = "Credentials(email=$email, password=***)"
}

/** Кто вошёл. Только то, что можно показать на экране. */
@Serializable
data class Account(val email: String)
