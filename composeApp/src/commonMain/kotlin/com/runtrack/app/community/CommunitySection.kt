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
            // В списке тем для этого есть кнопка «Все города»
            onNoCity = if (state.page == CommunityPage.Topics) null else ({ choose(null) }),
            onClose = controller::closeCityPicker,
        )
    }
    when (val page = state.page) {
        CommunityPage.Topics -> TopicList(state, isWide, listState, controller, scope)
        is CommunityPage.Discussion -> DiscussionScreen(page, state, controller, scope)
        is CommunityPage.TopicEditor -> TopicEditorScreen(page, state, controller, scope)
        is CommunityPage.Profile -> CommunityProfileScreen(page, state, controller, scope)
        is CommunityPage.Moderation -> ModerationScreen(page, state, controller, scope)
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

@Composable
private fun TopicList(
    state: CommunityState,
    isWide: Boolean,
    listState: LazyListState,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    TemplatesScaffold(
        title = words.title,
        actions = {
            if (state.profile?.isModerator == true) {
                TextButton(onClick = { scope.launch { controller.openModeration() } }, enabled = !state.isBusy) { Text(words.moderation) }
            }
            TextButton(onClick = { scope.launch { controller.openProfile() } }, enabled = !state.isBusy) { Text(words.profile) }
            RefreshButton({ scope.launch { controller.refresh() } }, enabled = !state.isBusy)
            if (isWide && state.canWrite) {
                Button(onClick = controller::startTopic, modifier = Modifier.padding(end = 12.dp)) { Text(words.newTopic) }
            }
        },
        floatingButton = {
            // На телефоне до нижнего угла легче дотянуться, а заголовку нужна вся ширина
            if (!isWide && state.canWrite) {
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
                CityFilter(state, onOther = controller::openCityPicker) { scope.launch { controller.showCity(it) } }
            }
            if (!state.canWrite) item { ErrorText(AppError.WritingBanned) }
            state.error?.let { item { ErrorText(it) } }
            // При ошибке список может быть пустым просто потому, что не загрузился
            if (state.topics.isEmpty() && !state.isBusy && state.error == null) item {
                Text(if (state.city == null) words.noTopics else words.noTopicsInCity)
            }
            items(state.topics, key = { it.id }) { topic ->
                TopicCard(topic, enabled = !state.isBusy) { scope.launch { controller.open(topic) } }
            }
            if (state.hasMoreTopics) {
                item {
                    OutlinedButton(onClick = { scope.launch { controller.loadMoreTopics() } }, enabled = !state.isBusy) { Text(words.showMore) }
                }
            }
        }
    }
}

/** Все города, свой и тот, который сейчас выбран. Остальные через поиск. */
@Composable
private fun CityFilter(state: CommunityState, onOther: () -> Unit, onChoose: (City?) -> Unit) {
    val words = strings.community
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        @Composable
        fun Chip(title: String, isSelected: Boolean, onClick: () -> Unit) =
            FilterChip(isSelected, onClick = { if (!state.isBusy) onClick() }, label = { Text(title) })

        Chip(words.allCities, isSelected = state.city == null) { onChoose(null) }
        listOfNotNull(state.profile?.city, state.city).distinct().forEach { city ->
            Chip(city.titleIn(strings.language), isSelected = city == state.city) { onChoose(city) }
        }
        Chip(words.otherCity, isSelected = false, onOther)
    }
}

@Composable
private fun TopicCard(topic: Topic, enabled: Boolean, onClick: () -> Unit) {
    // Во время запроса нажатие не сработает, но серым список не делаем: он мигал бы при каждом обновлении
    Card(onClick = { if (enabled) onClick() }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AuthorLine(topic.author, topic.createdAt)
            CityLine(topic.city)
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
            CityButton(page.city, enabled = !state.isBusy, controller::openCityPicker)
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
