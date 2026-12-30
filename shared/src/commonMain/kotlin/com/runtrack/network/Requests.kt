package com.runtrack.network

import com.runtrack.diary.GatewayResult
import com.runtrack.error.AppError
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlin.coroutines.cancellation.CancellationException

/** Тот же клиент, но сообщает, когда сервер ответил «вы не вошли». */
fun HttpClient.onUnauthorized(action: () -> Unit): HttpClient = config {
    HttpResponseValidator {
        validateResponse { response -> if (response.status == HttpStatusCode.Unauthorized) action() }
    }
}

internal suspend inline fun <reified T> HttpClient.postJson(url: String, body: T): HttpResponse =
    post(url) {
        contentType(ContentType.Application.Json)
        setBody(body)
    }

internal suspend inline fun <reified T> HttpClient.putJson(url: String, body: T): HttpResponse =
    put(url) {
        contentType(ContentType.Application.Json)
        setBody(body)
    }

internal suspend fun HttpResponse.toFailure(): GatewayResult.Failure =
    if (status == HttpStatusCode.TooManyRequests) {
        GatewayResult.Failure(AppError.TooManyAttempts)
    } else {
        GatewayResult.Failure(serverReason() ?: AppError.ServerStatus(status.value))
    }

/** null, если сервер причину не прислал или она появилась позже, чем эта версия приложения. */
private suspend fun HttpResponse.serverReason(): AppError? =
    try {
        body<ErrorResponse>().error
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

internal suspend fun <T> request(block: suspend () -> GatewayResult<T>): GatewayResult<T> =
    try {
        block()
    } catch (e: CancellationException) {
        // Отмена корутины не ошибка сети, глотать её нельзя
        throw e
    } catch (_: Throwable) {
        // Throwable, а не Exception: в браузере сбой сети приходит как Error
        GatewayResult.Failure(AppError.NoConnection)
    }
