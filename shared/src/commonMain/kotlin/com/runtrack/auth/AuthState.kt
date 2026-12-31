package com.runtrack.auth

import com.runtrack.error.AppError

/** Что показать: загрузку, экран входа или само приложение. Смешать их нельзя, это разные типы. */
sealed interface AuthState {
    /** Спрашиваем сервер, действует ли прошлый вход. */
    data object Checking : AuthState

    /**
     * Сервер не ответил. Вход, возможно, ещё действует, поэтому просить пароль рано:
     * приложение часто открывают там, где нет связи.
     */
    data class CheckFailed(val error: AppError) : AuthState

    data class SignedOut(val error: AppError? = null, val isBusy: Boolean = false) : AuthState

    data class SignedIn(val account: Account, val signOutError: AppError? = null) : AuthState
}
