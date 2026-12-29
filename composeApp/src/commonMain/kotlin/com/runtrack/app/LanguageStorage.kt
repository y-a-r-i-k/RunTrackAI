package com.runtrack.app

import androidx.compose.runtime.Composable
import com.runtrack.i18n.Language

/** Помнит выбранный язык на устройстве. Работает и до входа в аккаунт, поэтому сервер о нём не знает. */
internal interface LanguageStorage {
    /** Код языка или null, если его ещё не выбирали. */
    fun load(): String?
    fun save(language: Language)
}

/** expect значит «у каждой платформы своя реализация»: в браузере это localStorage, на Android настройки приложения. */
@Composable
internal expect fun rememberLanguageStorage(): LanguageStorage

/** Сообщает платформе язык страницы. Нужен браузеру: по нему он выбирает голос для чтения и предлагает перевод. */
internal expect fun announceLanguage(language: Language)

/** Сначала выбор пользователя, потом язык системы. */
internal fun initialLanguage(saved: String?, system: String): Language =
    Language.fromCode(saved) ?: Language.fromCode(system) ?: Language.DEFAULT
