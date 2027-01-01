package com.runtrack.app

import androidx.compose.runtime.Composable
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.i18n.Language

/** Помнит настройки на устройстве. Работает и до входа в аккаунт, поэтому сервер о них не знает. */
internal interface SettingsStorage {
    /** null, если настройку ещё не меняли. */
    fun load(key: String): String?
    fun save(key: String, value: String)
}

/** expect значит «у каждой платформы своя реализация»: в браузере это localStorage, на Android настройки приложения. */
@Composable
internal expect fun rememberSettingsStorage(): SettingsStorage

/** Сообщает платформе язык страницы. Нужен браузеру: по нему он выбирает голос для чтения и предлагает перевод. */
internal expect fun announceLanguage(language: Language)

private const val LANGUAGE = "language"
private const val UNIT = "distance_unit"
private const val THEME = "theme"
private const val HUE = "hue"

/** Сначала выбор пользователя, потом язык системы. */
internal fun SettingsStorage.loadLanguage(system: String): Language =
    Language.fromCode(load(LANGUAGE)) ?: Language.fromCode(system) ?: Language.DEFAULT

internal fun SettingsStorage.saveLanguage(language: Language) = save(LANGUAGE, language.code)

/** По языку системы не угадываем: английский выбирают и там, где бегают в километрах. */
internal fun SettingsStorage.loadUnit(): DistanceUnit =
    DistanceUnit.entries.find { it.name == load(UNIT) } ?: DistanceUnit.KILOMETERS

internal fun SettingsStorage.saveUnit(unit: DistanceUnit) = save(UNIT, unit.name)

/** Непонятное сохранённое значение заменяем обычным: из-за настройки приложение падать не должно. */
internal fun SettingsStorage.loadAppearance(): Appearance {
    val default = Appearance()
    return Appearance(
        theme = ThemeMode.entries.find { it.name == load(THEME) } ?: default.theme,
        hue = load(HUE)?.toIntOrNull()?.takeIf { it in HUES } ?: default.hue,
    )
}

internal fun SettingsStorage.saveAppearance(appearance: Appearance) {
    save(THEME, appearance.theme.name)
    save(HUE, appearance.hue.toString())
}
