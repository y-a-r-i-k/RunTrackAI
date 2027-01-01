package com.runtrack.server.repository

import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.Page
import com.runtrack.domain.community.ReportReason
import com.runtrack.domain.community.ReportedPost
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import com.runtrack.server.auth.UserId

/**
 * Ники, темы и комментарии. В отличие от дневника, записи здесь общие, поэтому почти каждый метод знает,
 * кто спрашивает (viewer): он не должен видеть скрытое модератором и тех, кого сам заблокировал.
 */
interface CommunityRepository {
    /** null, если бегун ещё не выбрал ник. */
    suspend fun findRunner(user: UserId): Runner?

    /** false, если такой ник уже у другого. */
    suspend fun saveNickname(user: UserId, nickname: String): Boolean

    /** Свой город, null убирает его. false, если ника ещё нет. */
    suspend fun saveHomeCity(user: UserId, cityId: Int?): Boolean

    /** Города, в которых больше всего видимых тем. */
    suspend fun findActiveCities(viewer: UserId, limit: Int): List<City>

    /** Темы старше [before], сначала новые. Если [cityId] равен null, то из всех городов и без города. */
    suspend fun findTopics(viewer: UserId, cityId: Int?, before: Long?, limit: Int): Page<Topic>

    /** Комментарии старше [before], сначала новые. null, если такой темы нет или она скрыта. */
    suspend fun findComments(viewer: UserId, topicId: Long, before: Long?, limit: Int): Page<Comment>?

    suspend fun addTopic(author: UserId, topic: NewTopic): Topic

    /** null, если такой темы нет или она скрыта. */
    suspend fun addComment(author: UserId, topicId: Long, comment: NewComment): Comment?

    /** Удаляет запись совсем, а тему вместе с комментариями. false, если это не запись [author]. */
    suspend fun deleteOwn(author: UserId, postId: Long): Boolean

    /** Скрывает запись от всех. false, если её нет или она уже скрыта. */
    suspend fun hide(postId: Long): Boolean

    /** Повторная жалоба того же человека ничего не меняет. false, если записи нет. */
    suspend fun report(reporter: UserId, postId: Long, reason: ReportReason): Boolean

    /** Записи с жалобами, которые модератор ещё не разобрал. */
    suspend fun findReported(limit: Int): List<ReportedPost>
    suspend fun dismissReports(postId: Long)

    /** false, если такого ника нет или он свой. */
    suspend fun block(viewer: UserId, nickname: String): Boolean
    suspend fun unblock(viewer: UserId, nickname: String)
    suspend fun findBlocked(viewer: UserId): List<String>

    /** false, если такого ника нет. */
    suspend fun setBanned(nickname: String, isBanned: Boolean): Boolean
    suspend fun findBanned(): List<String>
}

data class Runner(val nickname: String, val isBanned: Boolean, val city: City? = null)
