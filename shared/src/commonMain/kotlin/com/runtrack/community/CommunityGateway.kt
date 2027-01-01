package com.runtrack.community

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.CommunityProfile
import com.runtrack.domain.community.ModerationBoard
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.Page
import com.runtrack.domain.community.ReportReason
import com.runtrack.domain.community.Topic

/** Порт к серверу для раздела «Сообщество». */
interface CommunityGateway {
    suspend fun loadProfile(): GatewayResult<CommunityProfile>

    /** Первый ник заодно означает согласие с правилами. */
    suspend fun saveNickname(nickname: String): GatewayResult<CommunityProfile>

    /** Сначала новые темы. [before] это id последней показанной, null для первой страницы. */
    suspend fun loadTopics(before: Long?): GatewayResult<Page<Topic>>

    /** Последние комментарии перед [before], тоже от новых к старым. */
    suspend fun loadComments(topicId: Long, before: Long?): GatewayResult<Page<Comment>>

    suspend fun addTopic(topic: NewTopic): GatewayResult<Topic>
    suspend fun addComment(topicId: Long, comment: NewComment): GatewayResult<Comment>

    /** Удаляет свою тему или комментарий, а модератор так скрывает чужие. */
    suspend fun deletePost(id: Long): GatewayResult<Unit>
    suspend fun report(postId: Long, reason: ReportReason): GatewayResult<Unit>

    suspend fun loadBlocked(): GatewayResult<List<String>>
    suspend fun setBlocked(nickname: String, isBlocked: Boolean): GatewayResult<Unit>

    // Только для модератора

    suspend fun loadModeration(): GatewayResult<ModerationBoard>
    suspend fun dismissReports(postId: Long): GatewayResult<Unit>
    suspend fun setBanned(nickname: String, isBanned: Boolean): GatewayResult<Unit>
}
