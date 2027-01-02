package com.runtrack.domain.community

import com.runtrack.domain.place.City
import com.runtrack.domain.template.isCleanText
import kotlin.time.Instant
import kotlinx.serialization.Serializable

/*
 * Модели «Сообщества». Автора другие видят только по нику: ни почты, ни внутреннего id
 * в этих классах нет, поэтому случайно отправить их всем нельзя.
 */

/** Кто я в «Сообществе». [nickname] равен null, пока бегун его не выбрал и не принял правила. */
@Serializable
data class CommunityProfile(
    val nickname: String? = null,
    val isModerator: Boolean = false,
    /** Модератор запретил писать. Читать по-прежнему можно. */
    val isBanned: Boolean = false,
    /** Свой город. Его знает только сам бегун: вместе с ником он помог бы узнать человека. */
    val city: City? = null,
)

@Serializable
data class Topic(
    /** Номер растёт с каждой записью, поэтому по нему и сортируем, и просим следующую страницу. */
    val id: Long,
    val title: String,
    val text: String,
    val author: String,
    val createdAt: Instant,
    val commentCount: Int = 0,
    /** null, если тема не о каком-то одном городе. */
    val city: City? = null,
    /** null, если тему видят все, а не участники одной группы. */
    val group: GroupName? = null,
)

/** Комментарий к теме или сообщение в чате города: для читателя это одно и то же. */
@Serializable
data class Comment(val id: Long, val text: String, val author: String, val createdAt: Instant)

/** Чат города в списке чатов. Отдельно чаты не создают: он есть у каждого города, где кто-то написал. */
@Serializable
data class CityChat(val city: City, val last: Comment)

/** Часть длинного списка. [hasMore] говорит, есть ли записи старше последней из [items]. */
@Serializable
data class Page<T>(val items: List<T>, val hasMore: Boolean)

/** Тело запроса на новую тему. Границы проверяет сама модель, как в WorkoutTemplate. */
@Serializable
data class NewTopic(val title: String, val text: String, val cityId: Int? = null, val groupId: Long? = null) {
    init {
        require(cityId == null || groupId == null) { "Тема относится либо к городу, либо к группе" }
        require(title.isNotBlank() && title.length <= MAX_TITLE_LENGTH) { "Заголовок: от 1 до $MAX_TITLE_LENGTH символов" }
        require(text.isNotBlank() && text.length <= MAX_TEXT_LENGTH) { "Текст: от 1 до $MAX_TEXT_LENGTH символов" }
        require(title.isCleanText() && '\n' !in title && text.isCleanText()) { "В тексте есть недопустимые символы" }
    }

    companion object {
        const val MAX_TITLE_LENGTH = 100
        const val MAX_TEXT_LENGTH = 4_000
    }
}

/** Тело запроса на новый комментарий или сообщение чата. */
@Serializable
data class NewComment(val text: String) {
    init {
        require(text.isNotBlank() && text.length <= MAX_TEXT_LENGTH) { "Комментарий: от 1 до $MAX_TEXT_LENGTH символов" }
        require(text.isCleanText()) { "В тексте есть недопустимые символы" }
    }

    companion object {
        const val MAX_TEXT_LENGTH = 1_000
    }
}

@Serializable
data class NewNickname(val nickname: String)

/** null убирает свой город. */
@Serializable
data class NewHomeCity(val cityId: Int?)

enum class ReportReason { SPAM, INSULT, DANGER, OTHER }

@Serializable
data class NewReport(val reason: ReportReason)

/** Тема, комментарий или сообщение чата, на которые пожаловались. Кто жаловался, не показываем даже модератору. */
@Serializable
data class ReportedPost(
    val id: Long,
    /** null, если это комментарий или сообщение чата. */
    val title: String?,
    val text: String,
    val author: String,
    val createdAt: Instant,
    val reasons: List<ReportReason>,
)

/** Всё, что нужно модератору на одном экране. */
@Serializable
data class ModerationBoard(val reported: List<ReportedPost>, val banned: List<String>)
