package com.runtrack.network

import kotlinx.serialization.Serializable

/** Тело POST /workouts/parse. Лежит в shared, чтобы клиент и сервер не разошлись в формате. */
@Serializable
data class ParseRequest(val text: String)
