package com.runtrack.profile

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.profile.BodyProfile

/** Порт к серверу для личного кабинета. */
interface ProfileGateway {
    suspend fun load(): GatewayResult<BodyProfile>

    /** Заменяет профиль целиком: что в нём null, то стирается. */
    suspend fun save(profile: BodyProfile): GatewayResult<BodyProfile>
}
