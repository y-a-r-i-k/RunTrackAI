package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

/** Слова личного кабинета. Отдельно от [Strings], чтобы файлы языков не разрастались. */
internal interface ProfileStrings {
    val title: String
    val hint: String
    val gender: String

    /** null, если бегун его не указал. */
    fun genderTitle(gender: Gender?): String
    val height: String
    val weight: String
    val stepLength: String
    val stepLengthHint: String

    /** Границы для неверно заполненного поля. */
    fun limits(min: Int, max: Int): String

    // Под тренировкой и в статистике
    val steps: String
    val calories: String
    val kilocalories: String
    val fillIn: String
}
