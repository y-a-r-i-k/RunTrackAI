package com.runtrack.auth

/** Что показать: загрузку, экран входа или само приложение. Смешать их нельзя, это разные типы. */
sealed interface AuthState {
    /** Спрашиваем сервер, действует ли прошлый вход. */
    data object Checking : AuthState

    data class SignedOut(val error: String? = null, val isBusy: Boolean = false) : AuthState

    data class SignedIn(val account: Account, val signOutError: String? = null) : AuthState
}
