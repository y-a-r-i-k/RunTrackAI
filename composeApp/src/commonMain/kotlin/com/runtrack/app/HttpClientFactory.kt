package com.runtrack.app

import io.ktor.client.HttpClient

/**
 * HTTP-клиент, который помнит cookie со входом. expect значит «у каждой платформы своя реализация»:
 * в браузере cookie хранит сам браузер, а на Android это делает Ktor.
 */
internal expect fun createHttpClient(): HttpClient
