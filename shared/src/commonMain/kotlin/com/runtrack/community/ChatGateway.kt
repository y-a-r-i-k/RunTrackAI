package com.runtrack.community

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.community.CityChat
import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.Page
import kotlinx.coroutines.flow.Flow

/** Часть порта «Сообщества», которая отвечает за чаты городов. */
interface ChatGateway {
    /** Чаты, где уже есть сообщения. Первым идёт тот, где писали последним. */
    suspend fun loadChats(): GatewayResult<List<CityChat>>

    /** Последние сообщения перед [before], от новых к старым. */
    suspend fun loadMessages(cityId: Int, before: Long?): GatewayResult<Page<Comment>>
    suspend fun addMessage(cityId: Int, message: NewComment): GatewayResult<Comment>

    /**
     * Пока поток собирают, держит соединение с сервером и сообщает, что чат пора перечитать.
     * Первый сигнал приходит сразу после подключения. Если связь пропала, поток просто заканчивается.
     */
    fun chatSignals(cityId: Int): Flow<Unit>
}
