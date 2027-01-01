package com.runtrack.community

import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.CommunityProfile
import com.runtrack.domain.community.Group
import com.runtrack.domain.community.GroupMembers
import com.runtrack.domain.community.ModerationBoard
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewGroup
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import com.runtrack.error.AppError
import com.runtrack.templates.cleanLine
import com.runtrack.templates.cleanText

/** Всё, что видно в разделе «Сообщество». */
data class CommunityState(
    /** null, пока сервер не ответил. */
    val profile: CommunityProfile? = null,
    val feed: Feed = Feed.All,
    val topics: List<Topic> = emptyList(),
    val hasMoreTopics: Boolean = false,
    val groups: GroupList = GroupList(),
    /** Ники тех, на кого я подписан. */
    val followed: Set<String> = emptySet(),
    val page: CommunityPage = CommunityPage.Topics,
    /** Поиск города поверх страницы. null, если он закрыт. */
    val cityPicker: CityPicker? = null,
    /** На что уже пожаловались: повторная жалоба ничего не добавит, поэтому кнопку отключаем. */
    val reportedIds: Set<Long> = emptySet(),
    val error: AppError? = null,
    val isBusy: Boolean = false,
) {
    val canWrite: Boolean get() = profile?.nickname != null && !profile.isBanned

    /** Город открытой ленты. null, если она не о городе. */
    val city: City? get() = (feed as? Feed.InCity)?.city

    /** Открытая группа. */
    val group: Group? get() = (feed as? Feed.InGroup)?.group

    fun isMine(author: String): Boolean = author == profile?.nickname
}

/** [cities] это найденное, а пока [query] пустой, города, где больше всего тем. */
data class CityPicker(val query: String = "", val cities: List<City> = emptyList())

/** Список групп: все или найденные по [query]. */
data class GroupList(val query: String = "", val items: List<Group> = emptyList())

/** Что открыто. Sealed-тип, а не набор флагов: две страницы сразу открыться не могут. */
sealed interface CommunityPage {
    /** Темы из [CommunityState.feed]. Если это лента группы, то страница группы. */
    data object Topics : CommunityPage

    data object Groups : CommunityPage

    /** Комментарии идут от старых к новым, как в переписке. */
    data class Discussion(
        val topic: Topic,
        val comments: List<Comment> = emptyList(),
        val hasEarlier: Boolean = false,
        val draft: String = "",
    ) : CommunityPage {
        fun withDraft(text: String) = copy(draft = text.cleanText(NewComment.MAX_TEXT_LENGTH))
    }

    data class TopicEditor(val title: String = "", val text: String = "", val city: City? = null, val group: Group? = null) :
        CommunityPage {
        val hasChanges: Boolean get() = title.isNotBlank() || text.isNotBlank()

        fun withTitle(value: String) = copy(title = value.cleanLine(NewTopic.MAX_TITLE_LENGTH))
        fun withText(value: String) = copy(text = value.cleanText(NewTopic.MAX_TEXT_LENGTH))

        /** null, если что-то не заполнено. */
        fun toTopic(): NewTopic? =
            if (title.isBlank() || text.isBlank()) null else NewTopic(title.trim(), text.trim(), city?.id, group?.id)
    }

    /** [id] равен null у новой группы. */
    data class GroupEditor(
        val id: Long? = null,
        val name: String = "",
        val description: String = "",
        val isOpen: Boolean = true,
    ) : CommunityPage {
        fun withName(value: String) = copy(name = value.cleanLine(NewGroup.MAX_NAME_LENGTH))
        fun withDescription(value: String) = copy(description = value.cleanText(NewGroup.MAX_DESCRIPTION_LENGTH))

        /** null, если нет названия. */
        fun toGroup(): NewGroup? = if (name.isBlank()) null else NewGroup(name.trim(), description.trim(), isOpen)
    }

    /** Участники открытой группы. */
    data class Members(val list: GroupMembers = GroupMembers(emptyList())) : CommunityPage

    /** Мой ник и те, кого я скрыл. */
    data class Profile(val blocked: List<String> = emptyList()) : CommunityPage

    data class Moderation(val board: ModerationBoard = ModerationBoard(emptyList(), emptyList())) : CommunityPage
}
