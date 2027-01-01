package com.runtrack.domain.place

import com.runtrack.i18n.Language
import kotlinx.serialization.Serializable

/**
 * Город из списка сервера. Названия приходят сразу на всех языках интерфейса, поэтому при смене языка
 * переводятся и города, которые уже на экране.
 */
@Serializable
data class City(
    /** Номер в открытом справочнике GeoNames. Он не меняется, даже если город переименуют. */
    val id: Int,
    /** Код страны из двух букв: RU, DE. */
    val country: String,
    /** Название для языков, которых нет в [names]. */
    val name: String,
    val names: Map<Language, String> = emptyMap(),
    /** Главный город региона. Есть, только если в стране несколько городов с таким названием. */
    val regionCenter: City? = null,
) {
    fun nameIn(language: Language): String = names[language] ?: name

    /** «Казань, RU», а для тёзок «Железногорск (Курск), RU». */
    fun titleIn(language: Language): String {
        val region = regionCenter?.let { " (${it.nameIn(language)})" }.orEmpty()
        return "${nameIn(language)}$region, $country"
    }
}
