package com.runtrack.network

import kotlinx.serialization.Serializable

/** Ответ сервера с ошибкой. Лежит в shared, чтобы клиент мог показать её причину. */
@Serializable
data class ErrorResponse(val error: String)
