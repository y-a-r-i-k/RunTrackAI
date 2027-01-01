package com.runtrack.app.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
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
import com.runtrack.domain.community.Group
import com.runtrack.domain.community.Membership
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Вкладка «Группы»: мои группы, остальные и поиск по названию. */
@Composable
internal fun GroupListScreen(
    state: CommunityState,
    isWide: Boolean,
    tabs: @Composable () -> Unit,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    // Первый список загружает сама вкладка, здесь реагируем только на поиск
    var searched by remember { mutableStateOf(state.groups.query) }
    LaunchedEffect(state.groups.query) {
        if (state.groups.query == searched) return@LaunchedEffect
        delay(300.milliseconds)
        searched = state.groups.query
        controller.findGroups()
    }

    TemplatesScaffold(
        title = words.title,
        tabs = tabs,
        actions = {
            RefreshButton({ scope.launch { controller.refresh() } }, enabled = !state.isBusy)
            if (isWide && state.canWrite) {
                Button(onClick = controller::startGroup, modifier = Modifier.padding(end = 12.dp)) { Text(words.newGroup) }
            }
        },
        floatingButton = {
            if (!isWide && state.canWrite) {
                ExtendedFloatingActionButton(
                    text = { Text(words.newGroup) },
                    icon = { Icon(AppIcons.Add, contentDescription = null) },
                    onClick = controller::startGroup,
                )
            }
        },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.readableWidth(),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                OutlinedTextField(
                    value = state.groups.query,
                    onValueChange = controller::changeGroupQuery,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(words.findGroup) },
                    singleLine = true,
                )
            }
            state.error?.let { item { ErrorText(it) } }
            if (state.groups.items.isEmpty() && !state.isBusy && state.error == null) item { Text(words.noGroups) }
            items(state.groups.items, key = { it.id }) { group ->
                GroupCard(group) { if (!state.isBusy) scope.launch { controller.openGroup(group) } }
            }
        }
    }
}

@Composable
private fun GroupCard(group: Group, onClick: () -> Unit) {
    Card(onClick, Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(group.name, style = MaterialTheme.typography.titleMedium)
            if (group.description.isNotBlank()) Text(group.description, maxLines = 2, overflow = TextOverflow.Ellipsis)
            GroupFacts(group)
            val words = strings.community
            val status = when (group.membership) {
                Membership.NONE -> null
                Membership.REQUESTED -> words.requestSent
                Membership.MEMBER -> words.youAreMember
                Membership.OWNER -> if (group.requestCount > 0) words.requestCount(group.requestCount) else words.youAreOwner
            }
            if (status != null) Text(status, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun GroupFacts(group: Group) {
    val words = strings.community
    Text(
        listOf(words.memberCount(group.memberCount), if (group.isOpen) words.openGroup else words.groupByRequest).joinToString(" · "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Описание группы над её темами и всё, что с ней можно сделать. */
@Composable
internal fun GroupHeader(group: Group, isBusy: Boolean, controller: CommunityController, scope: CoroutineScope) {
    val words = strings.community
    Column(Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (group.description.isNotBlank()) Text(group.description)
        Text("${words.groupOwner}: ${group.owner}", style = MaterialTheme.typography.bodyMedium)
        GroupFacts(group)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when (group.membership) {
                Membership.NONE -> Button(onClick = { scope.launch { controller.joinGroup() } }, enabled = !isBusy) {
                    Text(if (group.isOpen) words.join else words.askToJoin)
                }
                Membership.REQUESTED -> OutlinedButton(onClick = { scope.launch { controller.leaveGroup() } }, enabled = !isBusy) {
                    Text(words.cancelRequest)
                }
                Membership.MEMBER, Membership.OWNER ->
                    OutlinedButton(onClick = { scope.launch { controller.openMembers() } }, enabled = !isBusy) {
                        // Основатель должен заметить, что кто-то ждёт ответа
                        Text(if (group.requestCount > 0) words.requestCount(group.requestCount) else words.members)
                    }
            }
        }
        if (group.membership == Membership.REQUESTED) Text(words.requestSent)
        if (!group.isMember) Text(words.membersOnly)
    }
}

/** Редкие действия с группой. У того, кому ничего не доступно, меню нет. */
@Composable
internal fun GroupMenu(group: Group, isModerator: Boolean, isBusy: Boolean, controller: CommunityController, scope: CoroutineScope) {
    val words = strings.community
    val isOwner = group.membership == Membership.OWNER
    var isOpen by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    if (isDeleting) {
        ConfirmDialog(
            title = if (isOwner) words.deleteGroupQuestion else words.hideQuestion,
            text = words.cannotBeRestored,
            confirm = if (isOwner) strings.delete else words.hide,
            onConfirm = {
                isDeleting = false
                scope.launch { controller.deleteGroup() }
            },
            onDismiss = { isDeleting = false },
        )
    }
    if (!isOwner && !isModerator && group.membership != Membership.MEMBER) return

    Box {
        IconButton(onClick = { isOpen = true }, enabled = !isBusy) { Icon(AppIcons.More, contentDescription = words.actions) }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }) {
            @Composable
            fun Action(title: String, onClick: () -> Unit) = DropdownMenuItem(
                text = { Text(title) },
                onClick = {
                    isOpen = false
                    onClick()
                },
            )
            if (isOwner) Action(words.editGroup, controller::editGroup)
            if (group.membership == Membership.MEMBER) Action(words.leaveGroup) { scope.launch { controller.leaveGroup() } }
            if (isOwner) Action(words.deleteGroup) { isDeleting = true }
            if (!isOwner && isModerator) Action(words.hide) { isDeleting = true }
        }
    }
}

@Composable
internal fun GroupEditorScreen(
    page: CommunityPage.GroupEditor,
    state: CommunityState,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    val original = remember { page }
    var isLeaving by remember { mutableStateOf(false) }
    val leave = {
        if (!state.isBusy) {
            if (page != original) isLeaving = true else controller.close()
        }
    }
    BackHandler(leave)
    if (isLeaving) {
        ConfirmDialog(strings.leaveQuestion, strings.leaveWarning, strings.leave, onConfirm = controller::close) { isLeaving = false }
    }

    TemplatesScaffold(
        title = if (page.id == null) words.newGroup else words.editGroup,
        navigation = { BackButton(leave, enabled = !state.isBusy) },
    ) { contentModifier ->
        Column(
            contentModifier.imePadding().readableWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = page.name,
                onValueChange = { text -> controller.changeGroup { it.withName(text) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(words.groupName) },
                singleLine = true,
            )
            OutlinedTextField(
                value = page.description,
                onValueChange = { text -> controller.changeGroup { it.withDescription(text) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(words.groupDescription) },
                minLines = 3,
            )
            // Нажимается вся строка: так проще попасть пальцем, и программа чтения экрана называет переключатель
            Row(
                Modifier.fillMaxWidth().toggleable(page.isOpen, role = Role.Switch) { isOn ->
                    controller.changeGroup { it.copy(isOpen = isOn) }
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(words.anyoneCanJoin)
                    Text(
                        words.anyoneCanJoinHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = page.isOpen, onCheckedChange = null)
            }
            ErrorText(state.error)
            Button(onClick = { scope.launch { controller.saveGroup() } }, enabled = !state.isBusy) { Text(strings.save) }
        }
    }
}

/** Участники группы. Основатель видит ещё и заявки. */
@Composable
internal fun GroupMembersScreen(
    page: CommunityPage.Members,
    group: Group?,
    state: CommunityState,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    val isOwner = group?.membership == Membership.OWNER
    var toExclude by remember { mutableStateOf<String?>(null) }
    toExclude?.let { nickname ->
        ConfirmDialog(
            title = words.excludeQuestion(nickname),
            text = words.excludeHint,
            confirm = words.exclude,
            onConfirm = {
                toExclude = null
                scope.launch { controller.removeMember(nickname) }
            },
            onDismiss = { toExclude = null },
        )
    }

    BackHandler(controller::close)
    TemplatesScaffold(
        title = words.members,
        navigation = { BackButton(controller::close) },
        actions = { RefreshButton({ scope.launch { controller.refresh() } }, enabled = !state.isBusy) },
    ) { contentModifier ->
        LazyColumn(
            modifier = contentModifier.readableWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.error?.let { item { ErrorText(it) } }
            if (page.list.requests.isNotEmpty()) {
                item { Text(words.requests, style = MaterialTheme.typography.titleMedium) }
                items(page.list.requests, key = { "request $it" }) { nickname ->
                    Column {
                        Text(nickname)
                        Row {
                            TextButton(onClick = { scope.launch { controller.acceptMember(nickname) } }, enabled = !state.isBusy) {
                                Text(words.accept)
                            }
                            TextButton(onClick = { scope.launch { controller.removeMember(nickname) } }, enabled = !state.isBusy) {
                                Text(words.decline)
                            }
                        }
                    }
                }
                item { Text(words.members, style = MaterialTheme.typography.titleMedium) }
            }
            items(page.list.members, key = { it }) { nickname ->
                if (isOwner && nickname != group?.owner) {
                    RunnerRow(nickname, words.exclude, enabled = !state.isBusy) { toExclude = nickname }
                } else {
                    Text(nickname, Modifier.padding(vertical = 12.dp))
                }
            }
        }
    }
}
