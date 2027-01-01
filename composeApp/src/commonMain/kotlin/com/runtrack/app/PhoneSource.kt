package com.runtrack.app

import androidx.compose.runtime.Composable
import com.runtrack.domain.integration.WorkoutSource

/** Хранилище пробежек на самом устройстве. Кроме чтения, у него есть доступ, который выдаёт бегун. */
internal interface PhoneSource : WorkoutSource {
    /** Возвращает функцию, которая показывает запрос доступа. [onAnswer] вызывается при любом ответе. */
    @Composable
    fun rememberAccessRequest(onAnswer: () -> Unit): () -> Unit

    /** Открывает настройки доступа, а если программы нет, её страницу в магазине. */
    fun openSettings()
}

/** null, если на устройстве такого хранилища не бывает, например в браузере. */
@Composable
internal expect fun rememberPhoneSource(): PhoneSource?
