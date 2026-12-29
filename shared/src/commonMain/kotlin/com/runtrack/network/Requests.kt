package com.runtrack.network

import com.runtrack.diary.GatewayResult
import io.ktor.client.statement.HttpResponse
import kotlin.coroutines.cancellation.CancellationException

// Общее для всех адаптеров к серверу: любой сбой превращаем в значение с понятным текстом

internal fun HttpResponse.toFailure() = GatewayResult.Failure("Сервер ответил ошибкой ${status.value}")

internal suspend fun <T> request(block: suspend () -> GatewayResult<T>): GatewayResult<T> =
    try {
        block()
    } catch (e: CancellationException) {
        // Отмена корутины не ошибка сети, глотать её нельзя
        throw e
    } catch (_: Throwable) {
        // Throwable, а не Exception: в браузере сбой сети приходит как Error
        GatewayResult.Failure("Не получилось связаться с сервером")
    }
