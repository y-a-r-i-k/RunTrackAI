package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

/** Слова раздела «Сообщество» и его ошибок. Отдельно от [Strings], чтобы файлы языков не разрастались. */
internal interface CommunityStrings {
    val title: String

    // Знакомство с разделом
    val rulesTitle: String
    val rules: List<String>
    val nickname: String
    fun nicknameHint(min: Int, max: Int): String
    val acceptRules: String

    // Темы и комментарии
    val noTopics: String
    val newTopic: String
    val topicTitle: String
    val topicText: String
    val publish: String
    val showMore: String
    fun commentCount(count: Int): String
    val noComments: String
    val showEarlier: String
    val yourComment: String
    val send: String
    val deleteTopicQuestion: String
    val deleteCommentQuestion: String
    val cannotBeRestored: String

    // Города
    val city: String
    val allCities: String
    val otherCity: String
    val noCity: String
    val findCity: String
    val cityHint: String
    val yourCity: String
    val yourCityHint: String
    val noTopicsInCity: String

    // Жалобы и блокировка
    val actions: String
    val report: String
    val reported: String
    val reportQuestion: String
    fun reason(reason: ReportReason): String
    val block: String
    fun blockQuestion(nickname: String): String
    val blockHint: String

    // Профиль
    val profile: String
    val blockedRunners: String
    val nobodyBlocked: String
    val unblock: String

    // Модератор
    val moderation: String
    val noReports: String
    val hide: String
    val hideQuestion: String
    val dismiss: String
    val ban: String
    fun banQuestion(nickname: String): String
    val banHint: String
    val bannedRunners: String
    val unban: String

    // Ошибки
    fun invalidNickname(min: Int, max: Int): String
    val nicknameTaken: String
    val nicknameNeeded: String
    val writingBanned: String
    val postNotFound: String
    val runnerNotFound: String
    val moderatorOnly: String
    val topicIncomplete: String
    val cityNotFound: String
}
