package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

/** Слова вкладки «Рейтинги». Отдельно от [Strings], чтобы файлы языков не разрастались. */
internal interface LeaderboardStrings {
    val title: String

    // Что сравниваем
    val weekDistance: String
    val streak: String

    /** «5 нед.» в строке рейтинга по регулярности. */
    fun weeksInRow(count: Int): String
    val allCities: String
    val allDistricts: String
    val inCity: String
    val outside: String
    val everyone: String
    fun onlyGender(gender: Gender): String

    // Таблица
    val you: String
    val empty: String
    val rules: String

    // Участие
    val participate: String
    val participateHint: String
    val nicknameNeeded: String
    val chooseNickname: String
    val youAreExcluded: String
    val gender: String

    /** null, если бегун его не указал. */
    fun genderTitle(gender: Gender?): String
    val genderHint: String

    // Жалобы
    fun reportQuestion(nickname: String): String
    val reportHint: String

    // Модератор
    val reports: String
    val excluded: String
    val exclude: String
    fun excludeQuestion(nickname: String): String
    val excludeHint: String
    val restore: String
}
