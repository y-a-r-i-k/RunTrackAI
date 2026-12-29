package com.runtrack.network

import kotlinx.serialization.Serializable

/** Тело POST /workouts/parse. Лежит в shared, чтобы клиент и сервер не разошлись в формате. */
@Serializable
data class ParseRequest(val text: String) {
    init {
        // Фраза уходит в ИИ-модель, а длинный текст надолго занял бы её
        require(text.length <= MAX_LENGTH) { "Фраза длиннее $MAX_LENGTH символов" }
    }

    companion object {
        const val MAX_LENGTH = 500
    }
}
