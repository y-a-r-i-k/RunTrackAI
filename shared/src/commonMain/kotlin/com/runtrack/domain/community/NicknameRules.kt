package com.runtrack.domain.community

import com.runtrack.error.AppError

/** Правила для ника. Общие, как CredentialRules: клиент подсказывает сразу, сервер проверяет ещё раз. */
object NicknameRules {
    const val MIN_LENGTH = 3
    const val MAX_LENGTH = 20

    // Либо латиница, либо кириллица, но не вместе. Иначе «Аnna» с русской «А» выглядела бы как «Anna»,
    // и под чужим именем мог бы писать кто угодно. × и ÷ стоят в таблице символов среди букв, их пропускаем
    private val LATIN = Regex("[A-Za-z0-9_\u00C0-\u00D6\u00D8-\u00F6\u00F8-\u024F]{$MIN_LENGTH,$MAX_LENGTH}")
    private val CYRILLIC = Regex("[А-Яа-яЁёІіЇїЄєҐґ0-9_]{$MIN_LENGTH,$MAX_LENGTH}")

    fun isValid(nickname: String): Boolean = LATIN.matches(nickname) || CYRILLIC.matches(nickname)

    /** Причина отказа или null, если ник подходит. */
    fun problem(nickname: String): AppError? = if (isValid(nickname)) null else AppError.InvalidNickname

    /** «Anna» и «anna» это один и тот же ник: сравниваем только такие ключи. */
    fun key(nickname: String): String = nickname.lowercase()
}
