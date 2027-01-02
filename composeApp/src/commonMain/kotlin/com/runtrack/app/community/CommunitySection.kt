package com.runtrack.app.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.runtrack.app.AppIcons
import com.runtrack.app.BackButton
import com.runtrack.app.BackHandler
import com.runtrack.app.ConfirmDialog
import com.runtrack.app.RefreshButton
import com.runtrack.app.TemplatesScaffold
import com.runtrack.app.describe
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.app.readableWidth
import com.runtrack.community.CommunityController
import com.runtrack.community.CommunityPage
import com.runtrack.community.CommunityState
import com.runtrack.community.Feed
import com.runtrack.domain.community.NicknameRules
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import com.runtrack.error.AppError
import com.runtrack.i18n.formatDate
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime

/** Раздел «Сообщество»: выбирает, какую из его страниц показать. */
@Composable
internal fun CommunitySection(controller: CommunityController, isWide: Boolean) {
    val state by controller.state.collectAsState()
    val scope = rememberCoroutineScope()
    // Создаём здесь, а не в списке: после возврата из темы прокрутка останется на месте
    val listState = rememberLazyListState()

    // При каждом заходе в раздел: другие бегуны могли написать, пока мы были в дневнике
    LaunchedEffect(controller) { controller.refresh() }

    if (state.profile?.nickname == null) {
        Welcome(state, onRefresh = { scope.launch { controller.refresh() } }) { scope.launch { controller.saveNickname(it) } }
        return
    }
    state.cityPicker?.let { picker ->
        val choose: (City?) -> Unit = { scope.launch { controller.chooseCity(it) } }
        CityPickerDialog(
            picker = picker,
            home = state.profile?.city,
            error = state.error,
            onQueryChange = controller::changeCityQuery,
            onSearch = controller::findCities,
            onChoose = choose,
            // В списке тем для этого есть кнопка «Все темы», а чата без города не бывает
            onNoCity = if (state.page == CommunityPage.Topics || state.page is CommunityPage.Chats) null else ({ choose(null) }),
            onClose = controller::closeCityPicker,
        )
    }
    val tabs = @Composable {
        CommunityTabs(state.page) { tab ->
            if (!state.isBusy) {
                scope.launch {
                    when (tab) {
                        CommunityTab.TOPICS -> controller.openTopics()
                        CommunityTab.CHATS -> controller.openChats()
                        CommunityTab.GROUPS -> controller.openGroups()
                    }
                }
            }
        }
    }
    when (val page = state.page) {
        CommunityPage.Topics -> TopicList(state, isWide, listState, tabs, controller, scope)
        CommunityPage.Groups -> GroupListScreen(state, isWide, tabs, controller, scope)
        is CommunityPage.Chats -> ChatListScreen(page, state, tabs, controller, scope)
        is CommunityPage.Chat -> ChatScreen(page, state, controller, scope)
        is CommunityPage.GroupEditor -> GroupEditorScreen(page, state, controller, scope)
        is CommunityPage.Members -> GroupMembersScreen(page, state.group, state, controller, scope)
        is CommunityPage.Discussion -> DiscussionScreen(page, state, controller, scope)
        is CommunityPage.TopicEditor -> TopicEditorScreen(page, state, controller, scope)
        is CommunityPage.Profile -> CommunityProfileScreen(page, state, controller, scope)
        is CommunityPage.Moderation -> ModerationScreen(page, state, controller, scope)
    }
}

private enum class CommunityTab { TOPICS, CHATS, GROUPS }

@Composable
private fun CommunityTabs(page: CommunityPage, onSelect: (CommunityTab) -> Unit) {
    val words = strings.community
    val selected = when (page) {
        is CommunityPage.Chats -> CommunityTab.CHATS
        CommunityPage.Groups -> CommunityTab.GROUPS
        else -> CommunityTab.TOPICS
    }
    PrimaryScrollableTabRow(selectedTabIndex = selected.ordinal, edgePadding = 0.dp) {
        CommunityTab.entries.forEach { tab ->
            val title = when (tab) {
                CommunityTab.TOPICS -> words.topics
                CommunityTab.CHATS -> words.chats
                CommunityTab.GROUPS -> words.groups
            }
            Tab(selected = tab == selected, onClick = { onSelect(tab) }, text = { Text(title) })
        }
    }
}

/** Первый заход: правила и выбор ника. */
@Composable
private fun Welcome(state: CommunityState, onRefresh: () -> Unit, onSave: (String) -> Unit) {
    var nickname by rememberSaveable { mutableStateOf("") }
    val words = strings.community
    TemplatesScaffold(
        title = words.title,
        actions = { RefreshButton(onRefresh, enabled = !state.isBusy) },
    ) { contentModifier ->
        Column(
            contentModifier.imePadding().readableWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Пока сервер не ответил, неизвестно, есть ли ник, и просить его рано
            if (state.profile != null) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(words.rulesTitle, style = MaterialTheme.typography.titleMedium)
                        words.rules.forEach { Text("• $it") }
                    }
                }
                NicknameField(nickname) { nickname = it }
                Button(onClick = { onSave(nickname) }, enabled = !state.isBusy) { Text(words.acceptRules) }
            }
            ErrorText(state.error)
        }
    }
}

@Composable
internal fun NicknameField(value: String, onChange: (String) -> Unit) {
    val words = strings.community
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(NicknameRules.MAX_LENGTH)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(words.nickname) },
        supportingText = { Text(words.nicknameHint(NicknameRules.MIN_LENGTH, NicknameRules.MAX_LENGTH)) },
        singleLine = true,
    )
}

/** Лента тем. Если открыта группа, то это её страница: те же темы, а вместо фильтров описание. */
@Composable
private fun TopicList(
    state: CommunityState,
    isWide: Boolean,
    listState: LazyListState,
    tabs: @Composable () -> Unit,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    val group = state.group
    val isModerator = state.profile?.isModerator == true
    val canStartTopic = state.canWrite && (group == null || group.isMember)
    val closeGroup: () -> Unit = { scope.launch { controller.openGroups() } }
    if (group != null) BackHandler(closeGroup)
    TemplatesScaffold(
        title = group?.name ?: words.title,
        // Именно null, а не пустая кнопка: по нему заголовок понимает, что это сам раздел, и ставит «Настройки»
        navigation = if (group == null) null else { { BackButton(closeGroup, enabled = !state.isBusy) } },
        tabs = { if (group == null) tabs() },
        actions = {
            if (group == null) {
                if (isModerator) {
                    TextButton(onClick = { scope.launch { controller.openModeration() } }, enabled = !state.isBusy) { Text(words.moderation) }
                }
                TextButton(onClick = { scope.launch { controller.openProfile() } }, enabled = !state.isBusy) { Text(words.profile) }
            }
            RefreshButton({ scope.launch { controller.refresh() } }, enabled = !state.isBusy)
            if (group != null) GroupMenu(group, isModerator, state.isBusy, controller, scope)
            if (isWide && canStartTopic) {
                Button(onClick = controller::startTopic, modifier = Modifier.padding(end = 12.dp)) { Text(words.newTopic) }
            }
        },
        floatingButton = {
            // На телефоне до нижнего угла легче дотянуться, а заголовку нужна вся ширина
            if (!isWide && canStartTopic) {
                ExtendedFloatingActionButton(
                    text = { Text(words.newTopic) },
                    icon = { Icon(AppIcons.Add, contentDescription = null) },
                    onClick = controller::startTopic,
                )
            }
        },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.readableWidth(),
            state = listState,
            // Снизу больше места, чтобы кнопка не закрывала последнюю тему
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                if (group != null) {
                    GroupHeader(group, state.isBusy, controller, scope)
                } else {
                    FeedFilter(state, onOther = controller::openCityPicker) { scope.launch { controller.show(it) } }
                }
            }
            if (!state.canWrite) item { ErrorText(AppError.WritingBanned) }
            state.error?.let { item { ErrorText(it) } }
            // При ошибке список может быть пустым просто потому, что не загрузился
            if (state.topics.isEmpty() && !state.isBusy && state.error == null) item {
                when (val feed = state.feed) {
                    Feed.All -> Text(words.noTopics)
                    Feed.Followed -> Text(words.noFollowedTopics)
                    is Feed.InCity -> Text(words.noTopicsInCity)
                    // Не участнику о темах уже сказано в описании группы
                    is Feed.InGroup -> if (feed.group.isMember) Text(words.noTopics)
                }
            }
            items(state.topics, key = { it.id }) { topic ->
                TopicCard(topic, showGroup = group == null, enabled = !state.isBusy) { scope.launch { controller.open(topic) } }
            }
            if (state.hasMoreTopics) {
                item {
                    OutlinedButton(onClick = { scope.launch { controller.loadMoreTopics() } }, enabled = !state.isBusy) { Text(words.showMore) }
                }
            }
        }
    }
}

/** Все темы, подписки, свой город и тот, который сейчас выбран. Остальные города через поиск. */
@Composable
private fun FeedFilter(state: CommunityState, onOther: () -> Unit, onChoose: (Feed) -> Unit) {
    val words = strings.community
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        @Composable
        fun Chip(title: String, isSelected: Boolean, onClick: () -> Unit) =
            FilterChip(isSelected, onClick = { if (!state.isBusy) onClick() }, label = { Text(title) })

        @Composable
        fun Chip(title: String, feed: Feed) = Chip(title, isSelected = feed == state.feed) { onChoose(feed) }

        Chip(words.allTopics, Feed.All)
        Chip(words.follows, Feed.Followed)
        listOfNotNull(state.profile?.city, state.city).distinct().forEach { city ->
            Chip(city.titleIn(strings.language), Feed.InCity(city))
        }
        Chip(words.otherCity, isSelected = false, onOther)
    }
}

@Composable
private fun TopicCard(topic: Topic, showGroup: Boolean, enabled: Boolean, onClick: () -> Unit) {
    // Во время запроса нажатие не сработает, но серым список не делаем: он мигал бы при каждом обновлении
    Card(onClick = { if (enabled) onClick() }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AuthorLine(topic.author, topic.createdAt)
            PlaceLine(topic, isGroupShown = showGroup)
            Text(topic.title, style = MaterialTheme.typography.titleMedium)
            Text(topic.text, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text(
                strings.community.commentCount(topic.commentCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TopicEditorScreen(
    page: CommunityPage.TopicEditor,
    state: CommunityState,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    var isLeaving by remember { mutableStateOf(false) }
    // Написанное обидно потерять из-за случайного нажатия, поэтому переспрашиваем
    val leave = {
        if (!state.isBusy) {
            if (page.hasChanges) isLeaving = true else controller.close()
        }
    }
    BackHandler(leave)
    if (isLeaving) {
        ConfirmDialog(strings.leaveQuestion, strings.leaveWarning, strings.leave, onConfirm = controller::close) { isLeaving = false }
    }

    TemplatesScaffold(title = words.newTopic, navigation = { BackButton(leave, enabled = !state.isBusy) }) { contentModifier ->
        Column(
            contentModifier.imePadding().readableWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = page.title,
                onValueChange = { text -> controller.changeTopic { it.withTitle(text) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(words.topicTitle) },
                singleLine = true,
            )
            OutlinedTextField(
                value = page.text,
                onValueChange = { text -> controller.changeTopic { it.withText(text) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(words.topicText) },
                minLines = 6,
            )
            val group = page.group
            if (group == null) {
                CityButton(page.city, enabled = !state.isBusy, controller::openCityPicker)
            } else {
                Text("${words.group}: ${group.name}. ${words.membersOnly}")
            }
            // Пока открыт поиск города, ошибку показывает он
            if (state.cityPicker == null) ErrorText(state.error)
            Button(onClick = { scope.launch { controller.publishTopic() } }, enabled = !state.isBusy) { Text(words.publish) }
        }
    }
}

@Composable
internal fun AuthorLine(author: String, createdAt: Instant, modifier: Modifier = Modifier) {
    Text(
        "$author · ${strings.formatMoment(createdAt)}",
        modifier,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
internal fun ErrorText(error: AppError?) {
    if (error != null) Text(strings.describe(error), color = MaterialTheme.colorScheme.error)
}

/** Дата и время по часам читателя: сервер хранит момент, одинаковый для всех часовых поясов. */
private fun Strings.formatMoment(moment: Instant): String {
    val local = moment.toLocalDateTime(TimeZoneContext.System.currentTimeZone())
    val time = listOf(local.hour, local.minute).joinToString(":") { it.toString().padStart(2, '0') }
    return "${language.formatDate(local.date)}, $time"
}
