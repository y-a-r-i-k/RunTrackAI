package com.runtrack.network

import io.ktor.client.plugins.cookies.CookiesStorage
import io.ktor.client.plugins.cookies.fillDefaults
import io.ktor.client.plugins.cookies.matches
import io.ktor.http.Cookie
import io.ktor.http.Url
import io.ktor.util.date.GMTDate
import io.ktor.util.date.getTimeMillis
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/** Порт к памяти устройства для секретов. Как именно их защитить, решает платформа. */
interface SecretStore {
    /** null значит «ничего не сохранено или прочитать не удалось». */
    suspend fun load(): String?
    suspend fun save(value: String)
}

/**
 * Хранит cookie со входом между запусками приложения. В браузере это делает сам браузер,
 * а готовое хранилище Ktor помнит cookie только до закрытия приложения.
 */
class PersistentCookiesStorage(
    private val store: SecretStore,
    private val clock: () -> Long = { getTimeMillis() },
) : CookiesStorage {
    // Запросы идут параллельно. Без очереди один мог бы затереть cookie, которую сохраняет другой
    private val mutex = Mutex()
    private var loaded: List<Cookie>? = null

    override suspend fun get(requestUrl: Url): List<Cookie> = mutex.withLock {
        current().filter { it.isActive() && it.matches(requestUrl) }
    }

    override suspend fun addCookie(requestUrl: Url, cookie: Cookie) = mutex.withLock {
        val added = cookie.fillDefaults(requestUrl).withExactExpiry()
        // Сервер не может подложить cookie для чужого адреса
        if (!added.matches(requestUrl)) return@withLock

        val others = current().filterNot { it.name == added.name && it.domain == added.domain && it.path == added.path }
        // При выходе сервер присылает cookie с истёкшим сроком. Она не проходит фильтр и стирается с устройства
        val updated = (others + added).filter { it.isActive() }
        loaded = updated
        store.save(Json.encodeToString(updated))
    }

    override fun close() = Unit

    private suspend fun current(): List<Cookie> =
        loaded ?: store.load().toCookies().also { loaded = it }

    // Испорченная запись не должна ломать запуск: в худшем случае придётся войти заново
    private fun String?.toCookies(): List<Cookie> = try {
        if (this == null) emptyList() else Json.decodeFromString(this)
    } catch (_: IllegalArgumentException) {
        emptyList()
    }

    // Сервер присылает срок как «ещё 30 дней». После перезапуска было бы неясно, от какого дня считать,
    // поэтому запоминаем точную дату
    private fun Cookie.withExactExpiry(): Cookie =
        maxAge?.let { copy(maxAge = null, expires = GMTDate(clock() + it * 1000L)) } ?: this

    private fun Cookie.isActive(): Boolean = expires?.let { it.timestamp > clock() } ?: true
}
