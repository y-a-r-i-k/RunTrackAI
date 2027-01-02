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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.app.AppIcons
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
import com.runtrack.domain.community.Membership
import com.runtrack.domain.community.ReportReason
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Открытая тема с комментариями. */
@Composable
internal fun DiscussionScreen(
    page: CommunityPage.Discussion,
    state: CommunityState,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    BackHandler(controller::close)
    TemplatesScaffold(
        title = page.topic.title,
        navigation = { BackButton(controller::close) },
        actions = { RefreshButton({ scope.launch { controller.refresh() } }, enabled = !state.isBusy) },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.imePadding().readableWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PostHeader(page.topic.id, page.topic.author, page.topic.createdAt, state, controller, scope, words.deleteTopicQuestion) {
                        controller.deleteTopic()
                    }
                    // В заголовке экрана длинное название обрезается, поэтому здесь повторяем его целиком
                    Text(page.topic.title, style = MaterialTheme.typography.headlineSmall)
                    PlaceLine(page.topic)
                    Text(page.topic.text)
                }
            }
            if (page.hasEarlier) {
                item {
                    OutlinedButton(onClick = { scope.launch { controller.loadEarlierComments() } }, enabled = !state.isBusy) {
                        Text(words.showEarlier)
                    }
                }
            }
            items(page.comments, key = { it.id }) { comment ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(start = 16.dp, end = 4.dp, bottom = 16.dp)) {
                        PostHeader(comment.id, comment.author, comment.createdAt, state, controller, scope, words.deleteCommentQuestion) {
                            controller.deleteComment(comment.id)
                        }
                        Text(comment.text, Modifier.padding(end = 12.dp))
                    }
                }
            }
            if (page.comments.isEmpty() && !state.isBusy && state.error == null) item { Text(words.noComments) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.canWrite) {
                        OutlinedTextField(
                            value = page.draft,
                            onValueChange = controller::changeComment,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(words.yourComment) },
                        )
                    }
                    // Рядом с кнопкой: наверху длинного обсуждения ошибку не было бы видно
                    ErrorText(state.error)
                    if (state.canWrite) {
                        Button(
                            onClick = { scope.launch { controller.sendComment() } },
                            enabled = !state.isBusy && page.draft.isNotBlank(),
                        ) { Text(words.send) }
                    }
                }
            }
        }
    }
}

/** Что спросить, прежде чем сделать. */
private enum class PostQuestion { DELETE, REPORT, BLOCK }

/** Автор, дата и меню действий. Одинаково для темы, комментария и сообщения чата, отличается только удаление. */
@Composable
internal fun PostHeader(
    id: Long,
    author: String,
    createdAt: Instant,
    state: CommunityState,
    controller: CommunityController,
    scope: CoroutineScope,
    deleteQuestion: String,
    delete: suspend () -> Unit,
) {
    val words = strings.community
    var isMenuOpen by remember { mutableStateOf(false) }
    var question by remember { mutableStateOf<PostQuestion?>(null) }
    val isMine = state.isMine(author)
    val closeQuestion = { question = null }

    Row(verticalAlignment = Alignment.CenterVertically) {
        AuthorLine(author, createdAt, Modifier.weight(1f))
        Box {
            IconButton(onClick = { isMenuOpen = true }, enabled = !state.isBusy) { Icon(AppIcons.More, contentDescription = words.actions) }
            DropdownMenu(expanded = isMenuOpen, onDismissRequest = { isMenuOpen = false }) {
                @Composable
                fun Action(title: String, next: PostQuestion, enabled: Boolean = true) = DropdownMenuItem(
                    text = { Text(title) },
                    onClick = {
                        isMenuOpen = false
                        question = next
                    },
                    enabled = enabled,
                )
                if (isMine) {
                    Action(strings.delete, PostQuestion.DELETE)
                } else {
                    val isReported = id in state.reportedIds
                    Action(if (isReported) words.reported else words.report, PostQuestion.REPORT, enabled = !isReported)
                    val isFollowed = author in state.followed
                    DropdownMenuItem(
                        text = { Text(if (isFollowed) words.unfollow else words.follow) },
                        onClick = {
                            isMenuOpen = false
                            scope.launch { controller.setFollowed(author, !isFollowed) }
                        },
                    )
                    Action(words.block, PostQuestion.BLOCK)
                    // В своей группе основатель следит за порядком сам
                    val isGroupOwner = state.group?.membership == Membership.OWNER
                    if (isGroupOwner || state.profile?.isModerator == true) Action(words.hide, PostQuestion.DELETE)
                }
            }
        }
    }

    when (question) {
        PostQuestion.DELETE -> ConfirmDialog(
            title = if (isMine) deleteQuestion else words.hideQuestion,
            text = words.cannotBeRestored,
            confirm = if (isMine) strings.delete else words.hide,
            onConfirm = {
                closeQuestion()
                scope.launch { delete() }
            },
            onDismiss = closeQuestion,
        )
        PostQuestion.REPORT -> ReportDialog(closeQuestion) { reason ->
            closeQuestion()
            scope.launch { controller.report(id, reason) }
        }
        PostQuestion.BLOCK -> ConfirmDialog(
            title = words.blockQuestion(author),
            text = words.blockHint,
            confirm = words.block,
            onConfirm = {
                closeQuestion()
                scope.launch { controller.block(author) }
            },
            onDismiss = closeQuestion,
        )
        null -> Unit
    }
}

@Composable
private fun ReportDialog(onDismiss: () -> Unit, onReport: (ReportReason) -> Unit) {
    val words = strings.community
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(words.reportQuestion) },
        text = {
            Column { ReportReason.entries.forEach { TextButton(onClick = { onReport(it) }) { Text(words.reason(it)) } } }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
    )
}
