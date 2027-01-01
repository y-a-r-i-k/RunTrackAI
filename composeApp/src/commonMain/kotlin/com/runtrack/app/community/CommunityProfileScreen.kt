package com.runtrack.app.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.app.BackButton
import com.runtrack.app.BackHandler
import com.runtrack.app.ConfirmDialog
import com.runtrack.app.RefreshButton
import com.runtrack.app.TemplatesScaffold
import com.runtrack.app.i18n.strings
import com.runtrack.app.readableWidth
import com.runtrack.community.CommunityController
import com.runtrack.community.CommunityPage
import com.runtrack.community.CommunityState
import com.runtrack.domain.community.ReportedPost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Мой ник и бегуны, которых я скрыл. */
@Composable
internal fun CommunityProfileScreen(
    page: CommunityPage.Profile,
    state: CommunityState,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    val current = state.profile?.nickname.orEmpty()
    // Ключ current: после сохранения поле показывает то, что принял сервер
    var nickname by rememberSaveable(current) { mutableStateOf(current) }
    BackHandler(controller::close)
    TemplatesScaffold(title = words.profile, navigation = { BackButton(controller::close) }) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.imePadding().readableWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NicknameField(nickname) { nickname = it }
                    // Пока открыт поиск города, ошибку показывает он
                    if (state.cityPicker == null) ErrorText(state.error)
                    Button(
                        onClick = { scope.launch { controller.saveNickname(nickname) } },
                        enabled = !state.isBusy && nickname.trim() != current,
                    ) { Text(strings.save) }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(words.yourCity, style = MaterialTheme.typography.titleMedium)
                    Text(words.yourCityHint, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    CityButton(state.profile?.city, enabled = !state.isBusy, controller::openCityPicker)
                }
            }
            item { Text(words.follows, style = MaterialTheme.typography.titleMedium) }
            if (state.followed.isEmpty()) item { Text(words.nobodyFollowed) }
            items(state.followed.toList()) {
                RunnerRow(it, words.unfollow, enabled = !state.isBusy) { scope.launch { controller.setFollowed(it, isFollowed = false) } }
            }
            item { Text(words.blockedRunners, style = MaterialTheme.typography.titleMedium) }
            if (page.blocked.isEmpty()) item { Text(words.nobodyBlocked) }
            items(page.blocked) { RunnerRow(it, words.unblock, enabled = !state.isBusy) { scope.launch { controller.unblock(it) } } }
        }
    }
}

/** Экран модератора: жалобы и те, кому запрещено писать. */
@Composable
internal fun ModerationScreen(
    page: CommunityPage.Moderation,
    state: CommunityState,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    var toBan by remember { mutableStateOf<String?>(null) }
    toBan?.let { nickname ->
        ConfirmDialog(
            title = words.banQuestion(nickname),
            text = words.banHint,
            confirm = words.ban,
            onConfirm = {
                toBan = null
                scope.launch { controller.setBanned(nickname, isBanned = true) }
            },
            onDismiss = { toBan = null },
        )
    }

    BackHandler(controller::close)
    TemplatesScaffold(
        title = words.moderation,
        navigation = { BackButton(controller::close) },
        actions = { RefreshButton({ scope.launch { controller.refresh() } }, enabled = !state.isBusy) },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.readableWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { ErrorText(state.error) }
            if (page.board.reported.isEmpty() && !state.isBusy && state.error == null) item { Text(words.noReports) }
            items(page.board.reported, key = { it.id }) { post ->
                ReportedCard(
                    post = post,
                    isBusy = state.isBusy,
                    isBanned = post.author in page.board.banned,
                    onHide = { scope.launch { controller.hideReported(post.id) } },
                    onDismiss = { scope.launch { controller.dismissReports(post.id) } },
                    onBan = { toBan = post.author },
                )
            }
            if (page.board.banned.isNotEmpty()) {
                item { Text(words.bannedRunners, style = MaterialTheme.typography.titleMedium) }
                items(page.board.banned) {
                    RunnerRow(it, words.unban, enabled = !state.isBusy) { scope.launch { controller.setBanned(it, isBanned = false) } }
                }
            }
        }
    }
}

@Composable
private fun ReportedCard(
    post: ReportedPost,
    isBusy: Boolean,
    isBanned: Boolean,
    onHide: () -> Unit,
    onDismiss: () -> Unit,
    onBan: () -> Unit,
) {
    val words = strings.community
    // «Спам или реклама: 3», а не три одинаковые строки
    val reasons = post.reasons.groupingBy { it }.eachCount()
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            reasons.forEach { (reason, count) -> Text("${words.reason(reason)}: $count", color = MaterialTheme.colorScheme.error) }
            AuthorLine(post.author, post.createdAt)
            post.title?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
            Text(post.text)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onHide, enabled = !isBusy) { Text(words.hide) }
                OutlinedButton(onClick = onDismiss, enabled = !isBusy) { Text(words.dismiss) }
                if (!isBanned) OutlinedButton(onClick = onBan, enabled = !isBusy) { Text(words.ban) }
            }
        }
    }
}

@Composable
internal fun RunnerRow(nickname: String, action: String, enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(nickname, Modifier.weight(1f))
        TextButton(onClick = onClick, enabled = enabled) { Text(action) }
    }
}
