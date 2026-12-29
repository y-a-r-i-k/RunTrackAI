package com.runtrack.auth

import com.runtrack.error.AppError

/**
 * Правила для почты и пароля. Общие: клиент сразу подсказывает ошибку,
 * а сервер проверяет ещё раз, потому что запрос можно отправить и в обход нашего экрана.
 */
object CredentialRules {
    const val MAX_EMAIL_LENGTH = 254
    const val MIN_PASSWORD_LENGTH = 10

    // Верхняя граница нужна, чтобы сервер не тратил время на хеширование огромных строк
    const val MAX_PASSWORD_LENGTH = 128

    // Перечисляем разрешённые символы, а не запрещённые: кавычки, пробелы и <теги> не проходят сами собой
    private val EMAIL = Regex("""[a-z0-9._%+-]+@[a-z0-9-]+(\.[a-z0-9-]+)+""")

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    /** Возвращает причину отказа или null, если почта подходит. Ждёт почту после [normalizeEmail]. */
    fun emailProblem(email: String): AppError? =
        if (email.length <= MAX_EMAIL_LENGTH && EMAIL.matches(email)) null else AppError.InvalidEmail

    // Символы в пароле не ограничиваем: он нигде не показывается и в базу попадает только хешем
    fun passwordProblem(password: String): AppError? = when {
        password.length < MIN_PASSWORD_LENGTH -> AppError.PasswordTooShort
        password.length > MAX_PASSWORD_LENGTH -> AppError.PasswordTooLong
        password.isBlank() -> AppError.PasswordBlank
        else -> null
    }
}
