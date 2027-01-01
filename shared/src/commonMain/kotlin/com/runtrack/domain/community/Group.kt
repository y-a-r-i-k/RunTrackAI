package com.runtrack.domain.community

import com.runtrack.domain.template.isCleanText
import kotlinx.serialization.Serializable

/** Группа такой, какой её видит спрашивающий: [membership] и [requestCount] у каждого свои. */
@Serializable
data class Group(
    val id: Long,
    val name: String,
    val description: String,
    /** true: вступить может любой. false: каждого одобряет основатель. */
    val isOpen: Boolean,
    val owner: String,
    val memberCount: Int,
    val membership: Membership,
    /** Заявки, которые ждут ответа. Остальным, кроме основателя, приходит 0. */
    val requestCount: Int = 0,
) {
    /** Темы группы видят только участники. */
    val isMember: Boolean get() = membership == Membership.MEMBER || membership == Membership.OWNER
}

enum class Membership { NONE, REQUESTED, MEMBER, OWNER }

/** Подпись под темой: из какой она группы. */
@Serializable
data class GroupName(val id: Long, val name: String)

/** Тело запроса на создание и на правку группы. */
@Serializable
data class NewGroup(val name: String, val description: String, val isOpen: Boolean) {
    init {
        require(name.isNotBlank() && name.length <= MAX_NAME_LENGTH) { "Название: от 1 до $MAX_NAME_LENGTH символов" }
        require(description.length <= MAX_DESCRIPTION_LENGTH) { "Описание: до $MAX_DESCRIPTION_LENGTH символов" }
        require(name.isCleanText() && '\n' !in name && description.isCleanText()) { "В тексте есть недопустимые символы" }
    }

    companion object {
        const val MAX_NAME_LENGTH = 50
        const val MAX_DESCRIPTION_LENGTH = 500

        /** Сколько групп может основать один бегун. Без предела список легко забить пустыми. */
        const val MAX_OWN_GROUPS = 10
    }
}

@Serializable
data class GroupMembers(
    val members: List<String>,
    /** Кто просится в группу. Заполнено только для основателя. */
    val requests: List<String> = emptyList(),
)
