package com.runtrack.app

import androidx.compose.runtime.Composable
import io.ktor.client.HttpClient

/**
 * HTTP-клиент, который помнит cookie со входом. expect значит «у каждой платформы своя реализация»:
 * в браузере cookie хранит сам браузер, а на Android мы сохраняем её сами, чтобы вход не терялся после перезапуска.
 */
@Composable
internal expect fun rememberHttpClient(): HttpClient
