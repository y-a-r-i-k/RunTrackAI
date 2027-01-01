package com.runtrack.auth

import com.runtrack.diary.GatewayResult
import com.runtrack.error.AppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Логика входа. Как и DiaryController, не знает ни о Compose, ни о HTTP. */
class AuthController(private val gateway: AuthGateway) {

    private val _state = MutableStateFlow<AuthState>(AuthState.Checking)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    /** Вызывается при запуске: если прошлый вход ещё действует, пароль не нужен. */
    suspend fun restore() {
        _state.value = AuthState.Checking
        _state.value = when (val result = gateway.currentAccount()) {
            is GatewayResult.Success -> result.value?.let { AuthState.SignedIn(it) } ?: AuthState.SignedOut()
            is GatewayResult.Failure -> AuthState.CheckFailed(result.reason)
        }
    }

    suspend fun register(email: String, password: String) {
        val normalized = CredentialRules.normalizeEmail(email)
        val problem = CredentialRules.emailProblem(normalized) ?: CredentialRules.passwordProblem(password)
        if (problem != null) {
            _state.value = AuthState.SignedOut(error = problem)
        } else {
            enter { gateway.register(Credentials(normalized, password)) }
        }
    }

    suspend fun signIn(email: String, password: String) =
        enter { gateway.signIn(Credentials(CredentialRules.normalizeEmail(email), password)) }

    suspend fun signOut() {
        val current = _state.value as? AuthState.SignedIn ?: return
        _state.value = when (val result = gateway.signOut()) {
            is GatewayResult.Success -> AuthState.SignedOut()
            // Сервер не ответил, и вход всё ещё действует. Показать экран входа значило бы обмануть
            is GatewayResult.Failure -> current.copy(signOutError = result.reason)
        }
    }

    fun dismissSignOutError() {
        val current = _state.value as? AuthState.SignedIn ?: return
        _state.value = current.copy(signOutError = null)
    }

    /** Сервер больше не узнаёт нас: например, прошло 30 дней. */
    fun onSessionExpired() {
        if (_state.value is AuthState.SignedIn) {
            _state.value = AuthState.SignedOut(error = AppError.SessionExpired)
        }
    }

    private suspend fun enter(request: suspend () -> GatewayResult<Account>) {
        // Двойное нажатие не должно отправить запрос дважды
        if ((_state.value as? AuthState.SignedOut)?.isBusy != false) return
        _state.value = AuthState.SignedOut(isBusy = true)
        _state.value = when (val result = request()) {
            is GatewayResult.Success -> AuthState.SignedIn(result.value)
            is GatewayResult.Failure -> AuthState.SignedOut(error = result.reason)
        }
    }
}
