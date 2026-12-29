package com.runtrack.auth

import com.runtrack.diary.GatewayResult

/** Порт к серверу для входа. Токена здесь нет намеренно: он лежит в cookie, и наш код его не видит. */
interface AuthGateway {
    /** Success(null) значит «сервер ответил, но никто не вошёл». */
    suspend fun currentAccount(): GatewayResult<Account?>
    suspend fun register(credentials: Credentials): GatewayResult<Account>
    suspend fun signIn(credentials: Credentials): GatewayResult<Account>
    suspend fun signOut(): GatewayResult<Unit>
}
