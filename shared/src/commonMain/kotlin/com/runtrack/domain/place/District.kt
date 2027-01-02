package com.runtrack.domain.place

import com.runtrack.i18n.Language
import kotlinx.serialization.Serializable

/** Официальный район большого города: Хамовники в Москве, Mitte в Берлине. */
@Serializable
data class District(
    /** Номер границы в OpenStreetMap. */
    val id: Int,
    /** Название для языков, которых нет в [names]. */
    val name: String,
    val names: Map<Language, String> = emptyMap(),
) {
    fun nameIn(language: Language): String = names[language] ?: name
}
