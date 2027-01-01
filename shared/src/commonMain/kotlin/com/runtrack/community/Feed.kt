package com.runtrack.community

import com.runtrack.domain.community.Group
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City

/** Чьи темы в списке. Страница группы это та же лента, только с описанием группы сверху. */
sealed interface Feed {
    /** Темы без группы и темы моих групп. */
    data object All : Feed

    /** Темы тех, на кого я подписан. */
    data object Followed : Feed
    data class InCity(val city: City) : Feed
    data class InGroup(val group: Group) : Feed

    /** Должна ли только что созданная мной тема появиться в этой ленте. */
    fun contains(mine: Topic): Boolean = when (this) {
        All -> true
        // На себя подписаться нельзя
        Followed -> false
        is InCity -> mine.city == city
        is InGroup -> mine.group?.id == group.id
    }
}
