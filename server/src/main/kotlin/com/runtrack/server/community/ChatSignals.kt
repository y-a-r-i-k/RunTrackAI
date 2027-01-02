package com.runtrack.server.community

import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Связывает того, кто написал в чат, с теми, у кого этот чат открыт.
 *
 * У каждого города свой счётчик изменений. StateFlow сразу отдаёт новому подписчику текущее значение,
 * а несколько быстрых изменений может склеить в одно. Нам это подходит: важно не число сообщений, а что пора перечитать чат.
 *
 * Счётчики живут в памяти одного сервера. Если серверов станет несколько, сигнал придётся передавать между ними через базу.
 */
internal class ChatSignals {
    private val changes = ConcurrentHashMap<Int, MutableStateFlow<Long>>()

    fun of(cityId: Int): StateFlow<Long> = counter(cityId)

    fun markChanged(cityId: Int) = counter(cityId).update { it + 1 }

    // Город всегда из нашего списка, поэтому счётчиков не станет больше, чем городов
    private fun counter(cityId: Int) = changes.computeIfAbsent(cityId) { MutableStateFlow(0) }
}
