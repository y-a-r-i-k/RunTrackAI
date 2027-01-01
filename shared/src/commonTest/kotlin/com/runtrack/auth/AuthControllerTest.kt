package com.runtrack.auth

import com.runtrack.diary.GatewayResult
import com.runtrack.error.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlinx.coroutines.test.runTest

class AuthControllerTest {
    private val gateway = FakeAuthGateway()
    private val controller = AuthController(gateway)
    private val anna = Account("anna@example.com")

    @Test
    fun restoresPreviousSignIn() = runTest {
        gateway.current = anna
        controller.restore()

        assertEquals(AuthState.SignedIn(anna), controller.state.value)
    }

    @Test
    fun noConnectionAtStartDoesNotAskForPassword() = runTest {
        gateway.current = anna
        gateway.failure = GatewayResult.Failure(AppError.NoConnection)
        controller.restore()
        assertEquals(AuthState.CheckFailed(AppError.NoConnection), controller.state.value)

        gateway.failure = null
        controller.restore()
        assertEquals(AuthState.SignedIn(anna), controller.state.value)
    }

    @Test
    fun registrationChecksInputBeforeSending() = runTest {
        controller.restore()
        controller.register("anna@example.com", "short")
        controller.register("<script>@example.com", "correct horse")

        assertNotNull(assertIs<AuthState.SignedOut>(controller.state.value).error)
        assertEquals(0, gateway.requests)

        controller.register(" Anna@Example.com ", "correct horse")
        assertEquals(AuthState.SignedIn(anna), controller.state.value)
    }

    @Test
    fun failedSignInShowsReason() = runTest {
        controller.restore()
        gateway.failure = GatewayResult.Failure(AppError.WrongCredentials)
        controller.signIn("anna@example.com", "wrong")

        assertEquals(AuthState.SignedOut(AppError.WrongCredentials), controller.state.value)
    }

    @Test
    fun failedSignOutKeepsUserSignedIn() = runTest {
        gateway.current = anna
        controller.restore()

        gateway.failure = GatewayResult.Failure(AppError.NoConnection)
        controller.signOut()
        assertEquals(AuthState.SignedIn(anna, AppError.NoConnection), controller.state.value)

        gateway.failure = null
        controller.signOut()
        assertEquals(AuthState.SignedOut(), controller.state.value)
    }

    @Test
    fun expiredSessionReturnsToSignIn() = runTest {
        gateway.current = anna
        controller.restore()
        controller.onSessionExpired()

        assertNotNull(assertIs<AuthState.SignedOut>(controller.state.value).error)
    }

    private class FakeAuthGateway : AuthGateway {
        var current: Account? = null
        var failure: GatewayResult.Failure? = null
        var requests = 0

        override suspend fun currentAccount() = failure ?: GatewayResult.Success(current)
        override suspend fun register(credentials: Credentials) = enter(credentials)
        override suspend fun signIn(credentials: Credentials) = enter(credentials)
        override suspend fun signOut() = failure ?: GatewayResult.Success(Unit)

        private fun enter(credentials: Credentials): GatewayResult<Account> {
            requests++
            return failure ?: GatewayResult.Success(Account(credentials.email))
        }
    }
}
