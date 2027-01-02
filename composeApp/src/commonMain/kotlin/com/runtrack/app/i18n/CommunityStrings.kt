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
    val otherCity: String
    val noCity: String
    val findCity: String
    val cityHint: String
    val yourCity: String
    val yourCityHint: String
    val noTopicsInCity: String

    // Чаты городов
    val chats: String
    val noMessages: String
    val yourMessage: String
    val deleteMessageQuestion: String
    val reconnecting: String

    // Подписки и группы
    val topics: String
    val groups: String
    val allTopics: String
    val follows: String
    val noFollowedTopics: String
    val follow: String
    val unfollow: String
    val nobodyFollowed: String
    val group: String
    val newGroup: String
    val editGroup: String
    val deleteGroup: String
    val deleteGroupQuestion: String
    val leaveGroup: String
    val findGroup: String
    val noGroups: String
    val groupName: String
    val groupDescription: String
    val anyoneCanJoin: String
    val anyoneCanJoinHint: String
    val openGroup: String
    val groupByRequest: String
    val groupOwner: String
    val youAreMember: String
    val youAreOwner: String
    val join: String
    val askToJoin: String
    val requestSent: String
    val cancelRequest: String
    val membersOnly: String
    val members: String
    val requests: String
    val accept: String
    val decline: String
    val exclude: String
    val excludeHint: String
    fun memberCount(count: Int): String
    fun requestCount(count: Int): String
    fun excludeQuestion(nickname: String): String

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
    val groupNotFound: String
    val groupNameNeeded: String
    fun tooManyGroups(max: Int): String
}
