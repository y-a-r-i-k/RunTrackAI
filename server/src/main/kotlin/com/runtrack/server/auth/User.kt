package com.runtrack.server.auth

import kotlin.uuid.Uuid

/** Отдельный тип, а не просто Uuid: компилятор не даст перепутать пользователя с чем-то другим. */
@JvmInline
value class UserId(val value: Uuid)

data class User(val id: UserId, val email: String)

/** Чем пользователь подтверждает, что это он. Новый способ входа добавляется сюда. */
sealed interface Credential {
    data class PasswordHash(val value: String) : Credential

    /** Аккаунт у другого сервиса. Для Google: provider = "google", subject = поле sub из его ответа. */
    data class External(val provider: String, val subject: String) : Credential
}
