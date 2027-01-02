package com.runtrack.app.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.runtrack.app.AppIcons
import com.runtrack.app.BackButton
import com.runtrack.app.BackHandler
import com.runtrack.app.RefreshButton
import com.runtrack.app.TemplatesScaffold
import com.runtrack.app.i18n.strings
import com.runtrack.app.readableWidth
import com.runtrack.community.CommunityController
import com.runtrack.community.CommunityPage
import com.runtrack.community.CommunityState
import com.runtrack.domain.community.Comment
import com.runtrack.domain.place.City
import com.runtrack.error.AppError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Вкладка «Чаты»: свой город, города, где уже пишут, и поиск любого другого. */
@Composable
internal fun ChatListScreen(
    page: CommunityPage.Chats,
    state: CommunityState,
    tabs: @Composable () -> Unit,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    val open: (City) -> Unit = { if (!state.isBusy) scope.launch { controller.openChat(it) } }
    // Свой город показываем, даже если там ещё никто не писал: иначе начать разговор было бы негде
    val home = state.profile?.city?.takeIf { home -> page.items.none { it.city.id == home.id } }
    TemplatesScaffold(
        title = words.title,
        tabs = tabs,
        actions = { RefreshButton({ scope.launch { controller.refresh() } }, enabled = !state.isBusy) },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.readableWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { OutlinedButton(onClick = controller::openCityPicker, enabled = !state.isBusy) { Text(words.findCity) } }
            state.error?.let { item { ErrorText(it) } }
            home?.let { item { ChatCard(it, last = null) { open(it) } } }
            items(page.items, key = { it.city.id }) { chat -> ChatCard(chat.city, chat.last) { open(chat.city) } }
        }
    }
}

@Composable
private fun ChatCard(city: City, last: Comment?, onClick: () -> Unit) {
    Card(onClick, Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(city.titleIn(strings.language), style = MaterialTheme.typography.titleMedium)
            if (last == null) {
                Text(strings.community.noMessages)
            } else {
                AuthorLine(last.author, last.createdAt)
                Text(last.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Открытый чат города. */
@Composable
internal fun ChatScreen(
    page: CommunityPage.Chat,
    state: CommunityState,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    val close: () -> Unit = { scope.launch { controller.openChats() } }
    val listState = rememberLazyListState()
    // Соединение живёт ровно столько, сколько этот экран: при уходе с него Compose отменит корутину
    LaunchedEffect(page.city.id) { controller.followChat(page.city) }
    FollowNewest(page.messages, listState, state::isMine)

    BackHandler(close)
    TemplatesScaffold(
        title = page.city.titleIn(strings.language),
        navigation = { BackButton(close, enabled = !state.isBusy) },
        actions = { RefreshButton({ scope.launch { controller.refresh() } }, enabled = !state.isBusy) },
    ) { contentModifier ->
        Column(contentModifier.imePadding().readableWidth()) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                // Список растёт снизу вверх: последнее сообщение всегда у поля ввода
                reverseLayout = true,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(page.messages.asReversed(), key = { it.id }) { Message(it, state, controller, scope) }
                if (page.hasEarlier) {
                    item {
                        OutlinedButton(onClick = { scope.launch { controller.loadEarlierMessages() } }, enabled = !state.isBusy) {
                            Text(words.showEarlier)
                        }
                    }
                }
                if (page.messages.isEmpty() && !state.isBusy && state.error == null && !page.isOffline) item { Text(words.noMessages) }
            }
            Column(Modifier.padding(start = 16.dp, end = 8.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (page.isOffline) Text(words.reconnecting, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // Писать нельзя только из-за запрета: без ника сюда не попасть
                ErrorText(if (state.canWrite) state.error else AppError.WritingBanned)
                if (state.canWrite) {
                    MessageField(page.draft, canSend = !state.isBusy && page.draft.isNotBlank(), controller::changeMessage) {
                        scope.launch { controller.sendMessage() }
                    }
                }
            }
        }
    }
}

@Composable
private fun Message(message: Comment, state: CommunityState, controller: CommunityController, scope: CoroutineScope) {
    val isMine = state.isMine(message.author)
    Box(Modifier.fillMaxWidth(), contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart) {
        Card(
            modifier = Modifier.fillMaxWidth(0.85f),
            colors = if (isMine) {
                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            } else {
                CardDefaults.cardColors()
            },
        ) {
            Column(Modifier.padding(start = 16.dp, end = 4.dp, bottom = 12.dp)) {
                PostHeader(
                    message.id, message.author, message.createdAt, state, controller, scope,
                    strings.community.deleteMessageQuestion,
                ) { controller.deleteMessage(message.id) }
                Text(message.text, Modifier.padding(end = 12.dp))
            }
        }
    }
}

@Composable
private fun MessageField(draft: String, canSend: Boolean, onChange: (String) -> Unit, onSend: () -> Unit) {
    val words = strings.community
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = draft,
            onValueChange = onChange,
            // На клавиатуре Enter отправляет, Shift+Enter переносит строку. На телефоне для отправки есть кнопка
            modifier = Modifier.weight(1f).onPreviewKeyEvent { event ->
                val isSend = event.key == Key.Enter && !event.isShiftPressed
                if (isSend && event.type == KeyEventType.KeyDown && canSend) onSend()
                isSend
            },
            placeholder = { Text(words.yourMessage) },
            maxLines = 4,
        )
        IconButton(onClick = onSend, enabled = canSend) { Icon(AppIcons.Send, contentDescription = words.send) }
    }
}

/**
 * Прокручивает к новому сообщению, если бегун и так смотрел на последние или написал его сам.
 * Если он листает старое, список не трогаем: прыжок сбил бы с места, которое он читает.
 */
@Composable
private fun FollowNewest(messages: List<Comment>, listState: LazyListState, isMine: (String) -> Boolean) {
    var seenId by remember { mutableStateOf<Long?>(null) }
    val newest = messages.lastOrNull()
    LaunchedEffect(newest?.id) {
        // Сколько сообщений добавилось ниже того, что было последним. Список сам удерживает прежнее место
        val added = messages.asReversed().indexOfFirst { it.id == seenId }
        if (newest != null && (isMine(newest.author) || added < 0 || listState.firstVisibleItemIndex <= added)) {
            listState.scrollToItem(0)
        }
        seenId = newest?.id
    }
}
