package com.runtrack.network

import com.runtrack.community.CommunityGateway
import com.runtrack.community.Feed
import com.runtrack.diary.GatewayResult
import com.runtrack.domain.community.Comment
import com.runtrack.domain.community.CommunityProfile
import com.runtrack.domain.community.Group
import com.runtrack.domain.community.GroupMembers
import com.runtrack.domain.community.ModerationBoard
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewGroup
import com.runtrack.domain.community.NewHomeCity
import com.runtrack.domain.community.NewNickname
import com.runtrack.domain.community.NewReport
import com.runtrack.domain.community.NewTopic
import com.runtrack.domain.community.Page
import com.runtrack.domain.community.ReportReason
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.statement.HttpResponse
import io.ktor.http.encodeURLPathPart
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

/** Адаптер порта CommunityGateway: ходит в REST API нашего сервера. */
class KtorCommunityGateway(baseUrl: String, httpClient: HttpClient) : CommunityGateway {

    private val url = "$baseUrl/community"
    private val client = httpClient.config { install(ContentNegotiation) { json() } }

    override suspend fun loadProfile(): GatewayResult<CommunityProfile> = send { client.get("$url/profile") }

    override suspend fun saveNickname(nickname: String): GatewayResult<CommunityProfile> =
        send { client.putJson("$url/profile", NewNickname(nickname)) }

    override suspend fun saveHomeCity(cityId: Int?): GatewayResult<CommunityProfile> =
        send { client.putJson("$url/profile/city", NewHomeCity(cityId)) }

    override suspend fun findCities(query: String): GatewayResult<List<City>> =
        send { client.get("$url/cities") { parameter("query", query) } }

    override suspend fun loadTopics(feed: Feed, before: Long?): GatewayResult<Page<Topic>> = send {
        client.get("$url/topics") {
            when (feed) {
                Feed.All -> Unit
                Feed.Followed -> parameter("followed", true)
                is Feed.InCity -> parameter("city", feed.city.id)
                is Feed.InGroup -> parameter("group", feed.group.id)
            }
            parameter("before", before)
        }
    }

    override suspend fun loadComments(topicId: Long, before: Long?): GatewayResult<Page<Comment>> =
        send { client.get("$url/topics/$topicId/comments") { parameter("before", before) } }

    override suspend fun addTopic(topic: NewTopic): GatewayResult<Topic> = send { client.postJson("$url/topics", topic) }

    override suspend fun addComment(topicId: Long, comment: NewComment): GatewayResult<Comment> =
        send { client.postJson("$url/topics/$topicId/comments", comment) }

    override suspend fun deletePost(id: Long): GatewayResult<Unit> = sendWithoutAnswer { client.delete("$url/posts/$id") }

    override suspend fun report(postId: Long, reason: ReportReason): GatewayResult<Unit> =
        sendWithoutAnswer { client.postJson("$url/posts/$postId/reports", NewReport(reason)) }

    override suspend fun loadBlocked(): GatewayResult<List<String>> = send { client.get("$url/blocks") }

    override suspend fun setBlocked(nickname: String, isBlocked: Boolean): GatewayResult<Unit> =
        switch("$url/blocks", nickname, isBlocked)

    override suspend fun loadFollowed(): GatewayResult<List<String>> = send { client.get("$url/follows") }

    override suspend fun setFollowed(nickname: String, isFollowed: Boolean): GatewayResult<Unit> =
        switch("$url/follows", nickname, isFollowed)

    override suspend fun findGroups(query: String): GatewayResult<List<Group>> =
        send { client.get("$url/groups") { parameter("query", query) } }

    override suspend fun loadGroup(id: Long): GatewayResult<Group> = send { client.get("$url/groups/$id") }

    override suspend fun addGroup(group: NewGroup): GatewayResult<Group> = send { client.postJson("$url/groups", group) }

    override suspend fun updateGroup(id: Long, group: NewGroup): GatewayResult<Group> =
        send { client.putJson("$url/groups/$id", group) }

    override suspend fun deleteGroup(id: Long): GatewayResult<Unit> = sendWithoutAnswer { client.delete("$url/groups/$id") }

    override suspend fun joinGroup(id: Long): GatewayResult<Group> = send { client.put("$url/groups/$id/membership") }

    override suspend fun leaveGroup(id: Long): GatewayResult<Unit> =
        sendWithoutAnswer { client.delete("$url/groups/$id/membership") }

    override suspend fun loadMembers(groupId: Long): GatewayResult<GroupMembers> =
        send { client.get("$url/groups/$groupId/members") }

    override suspend fun acceptMember(groupId: Long, nickname: String): GatewayResult<Unit> =
        switch("$url/groups/$groupId/members", nickname, isOn = true)

    override suspend fun removeMember(groupId: Long, nickname: String): GatewayResult<Unit> =
        switch("$url/groups/$groupId/members", nickname, isOn = false)

    override suspend fun loadModeration(): GatewayResult<ModerationBoard> = send { client.get("$url/moderation") }

    override suspend fun dismissReports(postId: Long): GatewayResult<Unit> =
        sendWithoutAnswer { client.delete("$url/posts/$postId/reports") }

    override suspend fun setBanned(nickname: String, isBanned: Boolean): GatewayResult<Unit> =
        switch("$url/bans", nickname, isBanned)

    /** Блокировка, подписка, запрет и участие в группе устроены одинаково: PUT включает, DELETE снимает. Кириллицу в адресе нужно закодировать. */
    private suspend fun switch(listUrl: String, nickname: String, isOn: Boolean): GatewayResult<Unit> = sendWithoutAnswer {
        val itemUrl = "$listUrl/${nickname.encodeURLPathPart()}"
        if (isOn) client.put(itemUrl) else client.delete(itemUrl)
    }

    private suspend inline fun <reified T> send(crossinline call: suspend () -> HttpResponse): GatewayResult<T> = request {
        val response = call()
        if (response.status.isSuccess()) GatewayResult.Success(response.body<T>()) else response.toFailure()
    }

    private suspend fun sendWithoutAnswer(call: suspend () -> HttpResponse): GatewayResult<Unit> = request {
        val response = call()
        if (response.status.isSuccess()) GatewayResult.Success(Unit) else response.toFailure()
    }
}
