package com.runtrack.i18n

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Языки интерфейса. Чтобы добавить новый, достаточно строки здесь: компилятор сам укажет все места,
 * где не хватает перевода, потому что нигде в when по языкам нет else.
 *
 * В запросах к серверу язык передаётся своим кодом, поэтому имена в SerialName совпадают с [code].
 */
@Serializable
enum class Language(
    val code: String,
    /** Название на самом языке: его узнает и тот, кто не понимает текущий интерфейс. */
    val nativeName: String,
    internal val decimalSeparator: Char = ',',
    internal val dateStyle: DateStyle = DateStyle.DOTS,
) {
    // Для английского дата в порядке год-месяц-день: 03/04/2026 в США и в Британии это разные дни
    @SerialName("en") ENGLISH("en", "English", decimalSeparator = '.', dateStyle = DateStyle.ISO),
    @SerialName("ru") RUSSIAN("ru", "Русский"),
    @SerialName("es") SPANISH("es", "Español", dateStyle = DateStyle.SLASHES),
    @SerialName("pt") PORTUGUESE("pt", "Português", dateStyle = DateStyle.SLASHES),
    @SerialName("fr") FRENCH("fr", "Français", dateStyle = DateStyle.SLASHES),
    @SerialName("de") GERMAN("de", "Deutsch"),
    @SerialName("it") ITALIAN("it", "Italiano", dateStyle = DateStyle.SLASHES),
    @SerialName("pl") POLISH("pl", "Polski"),
    @SerialName("uk") UKRAINIAN("uk", "Українська"),
    @SerialName("tr") TURKISH("tr", "Türkçe"),
    @SerialName("nl") DUTCH("nl", "Nederlands", dateStyle = DateStyle.DASHES),
    @SerialName("id") INDONESIAN("id", "Bahasa Indonesia", dateStyle = DateStyle.SLASHES);

    companion object {
        /** Когда язык пользователя неизвестен или у нас его нет. */
        val DEFAULT = ENGLISH

        /** Понимает и код с регионом: «pt-BR», «en_US». null, если такого языка у нас нет. */
        fun fromCode(code: String?): Language? {
            val language = code?.substringBefore('-')?.substringBefore('_')?.lowercase()
            return entries.find { it.code == language }
        }
    }
}
