package com.runtrack.network

import com.runtrack.error.AppError
import kotlinx.serialization.Serializable

/** Ответ сервера с ошибкой. Лежит в shared, чтобы клиент и сервер одинаково называли причины. */
@Serializable
data class ErrorResponse(val error: AppError)
