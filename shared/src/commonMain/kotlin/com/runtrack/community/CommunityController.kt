package com.runtrack.community

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.community.Group
import com.runtrack.domain.community.NewComment
import com.runtrack.domain.community.NewGroup
import com.runtrack.domain.community.NicknameRules
import com.runtrack.domain.community.ReportReason
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import com.runtrack.error.AppError
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.flow.update

/** Логика «Сообщества». Как и остальные контроллеры, не знает ни о Compose, ни о HTTP. */
class CommunityController(private val gateway: CommunityGateway) {

    private val _state = MutableStateFlow(CommunityState())
    val state: StateFlow<CommunityState> = _state.asStateFlow()

    /** Перечитывает то, что открыто сейчас. */
    suspend fun refresh() = whenIdle {
        gateway.loadProfile().onSuccess { profile -> _state.update { it.copy(profile = profile) } }
        // Без ника показываем знакомство с разделом, темы для него не нужны
        if (_state.value.profile?.nickname != null) {
            loadFollowed()
            loadOpenPage()
        }
    }

    /** Первый ник или смена старого. */
    suspend fun saveNickname(input: String) = whenIdle {
        val nickname = input.trim()
        val problem = NicknameRules.problem(nickname)
        if (problem != null) {
            _state.update { it.copy(error = problem) }
            return@whenIdle
        }
        gateway.saveNickname(nickname).onSuccess { profile ->
            _state.update { it.copy(profile = profile) }
            // В списке мог остаться мой прежний ник
            loadTopics()
        }
    }

    suspend fun show(feed: Feed) = whenIdle { openFeed(feed) }

    /** Вкладка с темами. */
    suspend fun openTopics() = openPage(CommunityPage.Topics)

    // Группы

    /** Вкладка с группами. Из открытой группы тоже возвращает сюда. */
    suspend fun openGroups() = whenIdle {
        _state.update { state ->
            val isGroupOpen = state.feed is Feed.InGroup
            state.copy(
                page = CommunityPage.Groups,
                feed = if (isGroupOpen) Feed.All else state.feed,
                topics = if (isGroupOpen) emptyList() else state.topics,
                hasMoreTopics = !isGroupOpen && state.hasMoreTopics,
            )
        }
        loadOpenPage()
    }

    fun changeGroupQuery(query: String) =
        _state.update { it.copy(groups = it.groups.copy(query = query.take(NewGroup.MAX_NAME_LENGTH)), error = null) }

    /** Идёт мимо [whenIdle], как и поиск города. */
    suspend fun findGroups() {
        val query = _state.value.groups.query
        gateway.findGroups(query).onSuccess { found ->
            _state.update { if (it.groups.query == query) it.copy(groups = GroupList(query, found)) else it }
        }
    }

    suspend fun openGroup(group: Group) = whenIdle {
        _state.update { it.copy(page = CommunityPage.Topics) }
        openFeed(Feed.InGroup(group))
    }

    suspend fun joinGroup() = whenIdle {
        val group = _state.value.group ?: return@whenIdle
        gateway.joinGroup(group.id).onSuccess { openFeed(Feed.InGroup(it)) }
    }

    /** Выходит из группы или отзывает заявку. */
    suspend fun leaveGroup() = whenIdle {
        val group = _state.value.group ?: return@whenIdle
        gateway.leaveGroup(group.id).onSuccess {
            // Чужие темы убираем сразу: участникам они больше не видны
            _state.update { it.copy(topics = emptyList(), hasMoreTopics = false) }
            loadOpenPage()
        }
    }

    suspend fun deleteGroup() = whenIdle {
        val group = _state.value.group ?: return@whenIdle
        gateway.deleteGroup(group.id).onSuccess {
            _state.update {
                it.copy(page = CommunityPage.Groups, feed = Feed.All, topics = emptyList(), hasMoreTopics = false)
            }
            loadOpenPage()
        }
    }

    fun startGroup() = _state.update { it.copy(page = CommunityPage.GroupEditor(), error = null) }

    fun editGroup() = _state.update { state ->
        val group = state.group ?: return@update state
        state.copy(page = CommunityPage.GroupEditor(group.id, group.name, group.description, group.isOpen), error = null)
    }

    fun changeGroup(change: (CommunityPage.GroupEditor) -> CommunityPage.GroupEditor) = _state.update { state ->
        if (state.isBusy) state else state.updatePage(change).copy(error = null)
    }

    /** Создаёт или правит группу и открывает её. */
    suspend fun saveGroup() = whenIdle {
        val editor = _state.value.page as? CommunityPage.GroupEditor ?: return@whenIdle
        val group = editor.toGroup()
        if (group == null) {
            _state.update { it.copy(error = AppError.GroupNameNeeded) }
            return@whenIdle
        }
        val saved = if (editor.id == null) gateway.addGroup(group) else gateway.updateGroup(editor.id, group)
        saved.onSuccess { created ->
            _state.update { it.copy(page = CommunityPage.Topics) }
            openFeed(Feed.InGroup(created))
        }
    }

    suspend fun openMembers() = openPage(CommunityPage.Members())

    suspend fun acceptMember(nickname: String) = whenIdle {
        val group = _state.value.group ?: return@whenIdle
        gateway.acceptMember(group.id, nickname).onSuccess { loadOpenPage() }
    }

    /** Исключает участника или отклоняет заявку. */
    suspend fun removeMember(nickname: String) = whenIdle {
        val group = _state.value.group ?: return@whenIdle
        gateway.removeMember(group.id, nickname).onSuccess { loadOpenPage() }
    }

    // Чаты городов

    /** Вкладка с чатами. Из открытого чата тоже возвращает сюда. */
    suspend fun openChats() = openPage(CommunityPage.Chats())

    suspend fun openChat(city: City) = openPage(CommunityPage.Chat(city))

    /**
     * Держит открытый чат свежим: по каждому сигналу сервера перечитывает последние сообщения, а при обрыве подключается снова.
     * Сама не заканчивается, её отменяет экран, когда чат закрывают. Идёт мимо [whenIdle]: новые сообщения не должны ждать кнопок.
     */
    suspend fun followChat(city: City) {
        var pause = FIRST_RETRY
        while (true) {
            gateway.chatSignals(city.id)
                .takeWhile { loadLatestMessages(city) }
                .collect { pause = FIRST_RETRY }
            updateChat(city) { it.copy(isOffline = true) }
            delay(pause)
            // Ждём всё дольше: если сервер упал, тысячи приложений не должны стучаться в него каждую секунду
            pause = (pause * 2).coerceAtMost(LAST_RETRY)
        }
    }

    /** Черновик можно править и во время отправки: следующее сообщение часто начинают сразу. */
    fun changeMessage(text: String) =
        _state.update { state -> state.updatePage<CommunityPage.Chat> { it.withDraft(text) }.copy(error = null) }

    suspend fun sendMessage() = whenIdle {
        val chat = _state.value.page as? CommunityPage.Chat ?: return@whenIdle
        val text = chat.draft.trim()
        if (text.isEmpty()) return@whenIdle
        updateChat(chat.city) { it.copy(draft = "") }
        when (val sent = gateway.addMessage(chat.city.id, NewComment(text))) {
            // Сигнал о своём же сообщении мог прийти раньше ответа, тогда оно уже на экране
            is GatewayResult.Success -> updateChat(chat.city) { page ->
                if (page.messages.any { it.id == sent.value.id }) page else page.copy(messages = page.messages + sent.value)
            }
            is GatewayResult.Failure -> {
                // Возвращаем текст в поле, перед тем, что успели набрать после него
                updateChat(chat.city) { it.withDraft(if (it.draft.isBlank()) text else "$text\n${it.draft}") }
                _state.update { it.copy(error = sent.reason) }
            }
        }
    }

    suspend fun loadEarlierMessages() = whenIdle {
        val chat = _state.value.page as? CommunityPage.Chat ?: return@whenIdle
        val first = chat.messages.firstOrNull() ?: return@whenIdle
        gateway.loadMessages(chat.city.id, before = first.id).onSuccess { page ->
            updateChat(chat.city) {
                // Если за это время список начался с другого сообщения, ответ к нему уже не подходит
                if (it.messages.firstOrNull()?.id != first.id) return@updateChat it
                it.copy(messages = page.items.reversed() + it.messages, hasEarlier = page.hasMore)
            }
        }
    }

    suspend fun deleteMessage(id: Long) = whenIdle {
        val city = (_state.value.page as? CommunityPage.Chat)?.city ?: return@whenIdle
        gateway.deletePost(id).onSuccess {
            updateChat(city) { chat -> chat.copy(messages = chat.messages.filterNot { it.id == id }) }
        }
    }

    /** false, если сервер не ответил. */
    private suspend fun loadLatestMessages(city: City): Boolean {
        val loaded = gateway.loadMessages(city.id, before = null)
        if (loaded !is GatewayResult.Success) return false
        updateChat(city) { it.withLatest(loaded.value).copy(isOffline = false) }
        // Связь вернулась, сообщение о её потере больше не правда
        _state.update { if (it.error == AppError.NoConnection) it.copy(error = null) else it }
        return true
    }

    /** Меняет чат, если открыт всё ещё он. */
    private fun updateChat(city: City, change: (CommunityPage.Chat) -> CommunityPage.Chat) =
        _state.update { state -> state.updatePage<CommunityPage.Chat> { if (it.city.id == city.id) change(it) else it } }

    // Подписки

    suspend fun setFollowed(nickname: String, isFollowed: Boolean) = whenIdle {
        gateway.setFollowed(nickname, isFollowed).onSuccess {
            _state.update { it.copy(followed = if (isFollowed) it.followed + nickname else it.followed - nickname) }
            // Лента подписок только что изменилась
            if (_state.value.feed == Feed.Followed) loadTopics()
        }
    }

    // Выбор города

    fun openCityPicker() = _state.update { it.copy(cityPicker = CityPicker(), error = null) }

    fun closeCityPicker() = _state.update { it.copy(cityPicker = null, error = null) }

    fun changeCityQuery(query: String) = _state.update { it.copy(cityPicker = it.cityPicker?.copy(query = query), error = null) }

    /** Идёт мимо [whenIdle]: следующая буква не должна ждать ответа на предыдущую. */
    suspend fun findCities() {
        val query = _state.value.cityPicker?.query ?: return
        gateway.findCities(query).onSuccess { cities ->
            _state.update { state ->
                // Ответ на прежний запрос мог прийти позже нового, такой пропускаем
                if (state.cityPicker?.query == query) state.copy(cityPicker = CityPicker(query, cities)) else state
            }
        }
    }

    /** Для чего выбирали город, понятно по открытой странице. */
    suspend fun chooseCity(city: City?) {
        closeCityPicker()
        when (_state.value.page) {
            CommunityPage.Topics -> show(if (city == null) Feed.All else Feed.InCity(city))
            is CommunityPage.Chats -> city?.let { openChat(it) }
            is CommunityPage.TopicEditor -> changeTopic { it.copy(city = city) }
            is CommunityPage.Profile -> whenIdle {
                gateway.saveHomeCity(city?.id).onSuccess { profile -> _state.update { it.copy(profile = profile) } }
            }
            // На остальных страницах города не выбирают
            else -> Unit
        }
    }

    suspend fun loadMoreTopics() = whenIdle {
        val last = _state.value.topics.lastOrNull() ?: return@whenIdle
        gateway.loadTopics(_state.value.feed, before = last.id).onSuccess { page ->
            _state.update { it.copy(topics = it.topics + page.items, hasMoreTopics = page.hasMore) }
        }
    }

    suspend fun open(topic: Topic) = openPage(CommunityPage.Discussion(topic))

    suspend fun openProfile() = openPage(CommunityPage.Profile())

    suspend fun openModeration() = openPage(CommunityPage.Moderation())

    /** Из ленты города или группы пишут, скорее всего, туда же. */
    fun startTopic() = _state.update { it.copy(page = CommunityPage.TopicEditor(city = it.city, group = it.group), error = null) }

    fun close() = _state.update { state ->
        val isNewGroup = (state.page as? CommunityPage.GroupEditor)?.let { it.id == null } ?: false
        state.copy(page = if (isNewGroup) CommunityPage.Groups else CommunityPage.Topics, error = null)
    }

    fun changeTopic(change: (CommunityPage.TopicEditor) -> CommunityPage.TopicEditor) = _state.update { state ->
        // Пока идёт отправка, форму не меняем: иначе новая правка молча пропала бы
        if (state.isBusy) state else state.updatePage(change).copy(error = null)
    }

    fun changeComment(text: String) = _state.update { state ->
        if (state.isBusy) state else state.updatePage<CommunityPage.Discussion> { it.withDraft(text) }.copy(error = null)
    }

    suspend fun publishTopic() = whenIdle {
        val editor = _state.value.page as? CommunityPage.TopicEditor ?: return@whenIdle
        val topic = editor.toTopic()
        if (topic == null) {
            _state.update { it.copy(error = AppError.TopicIncomplete) }
            return@whenIdle
        }
        // При ошибке форма остаётся открытой, и текст не пропадёт
        gateway.addTopic(topic).onSuccess { created ->
            _state.update { state ->
                state.copy(
                    topics = if (state.feed.contains(created)) listOf(created) + state.topics else state.topics,
                    page = CommunityPage.Discussion(created),
                )
            }
        }
    }

    suspend fun sendComment() = whenIdle {
        val discussion = _state.value.page as? CommunityPage.Discussion ?: return@whenIdle
        val text = discussion.draft.trim()
        if (text.isEmpty()) return@whenIdle
        gateway.addComment(discussion.topic.id, NewComment(text)).onSuccess { created ->
            _state.update { state ->
                state.updateDiscussion(discussion.topic.id) { it.copy(comments = it.comments + created, draft = "") }
                    .changeCommentCount(discussion.topic.id, by = 1)
            }
        }
    }

    suspend fun loadEarlierComments() = whenIdle {
        val discussion = _state.value.page as? CommunityPage.Discussion ?: return@whenIdle
        val first = discussion.comments.firstOrNull() ?: return@whenIdle
        gateway.loadComments(discussion.topic.id, before = first.id).onSuccess { page ->
            _state.update { state ->
                state.updateDiscussion(discussion.topic.id) {
                    it.copy(comments = page.items.reversed() + it.comments, hasEarlier = page.hasMore)
                }
            }
        }
    }

    /** Удаляет открытую тему вместе с комментариями. */
    suspend fun deleteTopic() = whenIdle {
        val topic = (_state.value.page as? CommunityPage.Discussion)?.topic ?: return@whenIdle
        gateway.deletePost(topic.id).onSuccess {
            _state.update { state ->
                state.copy(topics = state.topics.filterNot { it.id == topic.id }, page = CommunityPage.Topics)
            }
        }
    }

    suspend fun deleteComment(id: Long) = whenIdle {
        val topic = (_state.value.page as? CommunityPage.Discussion)?.topic ?: return@whenIdle
        gateway.deletePost(id).onSuccess {
            _state.update { state ->
                state.updateDiscussion(topic.id) { page -> page.copy(comments = page.comments.filterNot { it.id == id }) }
                    .changeCommentCount(topic.id, by = -1)
            }
        }
    }

    suspend fun report(postId: Long, reason: ReportReason) = whenIdle {
        gateway.report(postId, reason).onSuccess { _state.update { it.copy(reportedIds = it.reportedIds + postId) } }
    }

    /** Скрывает от меня всё, что пишет этот бегун. Ему об этом не сообщаем. */
    suspend fun block(nickname: String) = whenIdle {
        gateway.setBlocked(nickname, isBlocked = true).onSuccess {
            _state.update { state ->
                val topicAuthor = (state.page as? CommunityPage.Discussion)?.topic?.author
                // Открытую тему закрываем, только если скрыли её автора, а не одного из комментаторов
                state.copy(
                    topics = state.topics.filterNot { it.author == nickname },
                    // Сервер вместе с этим снимает и подписку
                    followed = state.followed - nickname,
                    page = if (topicAuthor == nickname) CommunityPage.Topics else state.page,
                ).updatePage<CommunityPage.Chat> { chat ->
                    // Перечитается только последняя страница чата, поэтому пролистанное чистим сами
                    chat.copy(messages = chat.messages.filterNot { it.author == nickname })
                }
            }
            loadOpenPage()
        }
    }

    suspend fun unblock(nickname: String) = whenIdle {
        gateway.setBlocked(nickname, isBlocked = false).onSuccess {
            loadOpenPage()
            loadTopics()
        }
    }

    // Модератор

    /** Скрывает запись от всех. В базе она остаётся: решение можно будет проверить. */
    suspend fun hideReported(postId: Long) = whenIdle {
        gateway.deletePost(postId).onSuccess {
            loadOpenPage()
            loadTopics()
        }
    }

    suspend fun dismissReports(postId: Long) = whenIdle {
        gateway.dismissReports(postId).onSuccess { loadOpenPage() }
    }

    suspend fun setBanned(nickname: String, isBanned: Boolean) = whenIdle {
        gateway.setBanned(nickname, isBanned).onSuccess { loadOpenPage() }
    }

    private suspend fun openPage(page: CommunityPage) = whenIdle {
        _state.update { it.copy(page = page) }
        loadOpenPage()
    }

    private suspend fun loadOpenPage() {
        when (val page = _state.value.page) {
            CommunityPage.Topics -> {
                loadOpenGroup()
                loadTopics()
            }
            CommunityPage.Groups -> findGroups()
            is CommunityPage.Members -> _state.value.group?.let { group ->
                loadOpenGroup()
                gateway.loadMembers(group.id).onSuccess { list ->
                    _state.update { state -> state.updatePage<CommunityPage.Members> { it.copy(list = list) } }
                }
            }
            is CommunityPage.Discussion -> gateway.loadComments(page.topic.id, before = null).onSuccess { loaded ->
                _state.update { state ->
                    // Черновик не трогаем: его могли начать, пока шёл запрос
                    state.updateDiscussion(page.topic.id) { it.copy(comments = loaded.items.reversed(), hasEarlier = loaded.hasMore) }
                }
            }
            is CommunityPage.Chats -> gateway.loadChats().onSuccess { chats ->
                _state.update { state -> state.updatePage<CommunityPage.Chats> { it.copy(items = chats) } }
            }
            is CommunityPage.Chat -> gateway.loadMessages(page.city.id, before = null).onSuccess { loaded ->
                updateChat(page.city) { it.withLatest(loaded) }
            }
            is CommunityPage.TopicEditor, is CommunityPage.GroupEditor -> Unit
            is CommunityPage.Profile -> gateway.loadBlocked().onSuccess { blocked ->
                _state.update { state -> state.updatePage<CommunityPage.Profile> { it.copy(blocked = blocked) } }
            }
            is CommunityPage.Moderation -> gateway.loadModeration().onSuccess { board ->
                _state.update { state -> state.updatePage<CommunityPage.Moderation> { it.copy(board = board) } }
            }
        }
    }

    private suspend fun openFeed(feed: Feed) {
        // Старый список убираем сразу: при ошибке под новым названием остались бы чужие темы
        _state.update { it.copy(feed = feed, topics = emptyList(), hasMoreTopics = false) }
        loadTopics()
    }

    /** Пока группа открыта, могли принять мою заявку или прийти новые. */
    private suspend fun loadOpenGroup() {
        val group = _state.value.group ?: return
        gateway.loadGroup(group.id).onSuccess { loaded -> _state.update { it.copy(feed = Feed.InGroup(loaded)) } }
    }

    private suspend fun loadFollowed() {
        gateway.loadFollowed().onSuccess { nicknames -> _state.update { it.copy(followed = nicknames.toSet()) } }
    }

    private suspend fun loadTopics() {
        gateway.loadTopics(_state.value.feed, before = null).onSuccess { page ->
            _state.update { it.copy(topics = page.items, hasMoreTopics = page.hasMore) }
        }
    }

    /** Неудача у всех запросов одна: показать причину и ничего больше не менять. */
    private suspend fun <T> GatewayResult<T>.onSuccess(action: suspend (T) -> Unit) {
        when (this) {
            is GatewayResult.Success -> action(value)
            is GatewayResult.Failure -> _state.update { it.copy(error = reason) }
        }
    }

    /** Одновременно выполняется только один запрос. */
    private suspend fun whenIdle(action: suspend () -> Unit) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, error = null) }
        try {
            action()
        } finally {
            _state.update { it.copy(isBusy = false) }
        }
    }
}

private val FIRST_RETRY = 1.seconds
private val LAST_RETRY = 30.seconds

/** Меняет страницу, если она всё ещё открыта: пока сервер отвечал, бегун мог уйти на другую. */
private inline fun <reified P : CommunityPage> CommunityState.updatePage(change: (P) -> P): CommunityState =
    (page as? P)?.let { copy(page = change(it)) } ?: this

private fun CommunityState.updateDiscussion(
    topicId: Long,
    change: (CommunityPage.Discussion) -> CommunityPage.Discussion,
): CommunityState = updatePage<CommunityPage.Discussion> { if (it.topic.id == topicId) change(it) else it }

private fun CommunityState.changeCommentCount(topicId: Long, by: Int): CommunityState =
    copy(topics = topics.map { if (it.id == topicId) it.copy(commentCount = it.commentCount + by) else it })
