package com.runtrack.network

import com.runtrack.i18n.Language
import kotlinx.serialization.Serializable

/** Тело запроса POST /routes/places. */
@Serializable
data class PlaceSearch(val query: String, val language: Language = Language.DEFAULT)
