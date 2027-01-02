package com.runtrack.app.leaderboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.runtrack.app.AppIcons
import com.runtrack.app.ConfirmDialog
import com.runtrack.app.community.CityPickerDialog
import com.runtrack.app.community.ErrorText
import com.runtrack.app.formatDistance
import com.runtrack.app.formatDuration
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.app.recordTitle
import com.runtrack.domain.leaderboard.Gender
import com.runtrack.domain.leaderboard.Leaderboard
import com.runtrack.domain.leaderboard.LeaderboardFilter
import com.runtrack.domain.leaderboard.LeaderboardMetric
import com.runtrack.domain.leaderboard.LeaderboardModeration
import com.runtrack.domain.leaderboard.LeaderboardProfile
import com.runtrack.domain.leaderboard.LeaderboardRow
import com.runtrack.domain.place.City
import com.runtrack.domain.place.District
import com.runtrack.i18n.formatDate
import com.runtrack.leaderboard.LeaderboardController
import com.runtrack.leaderboard.LeaderboardState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Вкладка «Рейтинги». Возвращает содержимое для общего списка «Статистики», а диалоги показывает сама. */
@Composable
internal fun rememberLeaderboardTab(
    controller: LeaderboardController,
    isOpen: Boolean,
    onChooseNickname: () -> Unit,
): LazyListScope.() -> Unit {
    val state by controller.state.collectAsState()
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf<String?>(null) }

    // При каждом открытии: таблицу меняют другие бегуны, а ник могли выбрать только что
    LaunchedEffect(controller, isOpen) { if (isOpen) controller.refresh() }

    if (isOpen) {
        CityDialog(state, controller, scope)
        selected?.let { nickname -> RunnerDialog(nickname, state, controller, scope) { selected = null } }
    }
    return {
        item { ErrorText(state.error.takeIf { state.cityPicker == null }) }
        item { Filters(state, controller, scope) }
        state.board?.let { board ->
            item { BoardTable(board, state, onSelect = { selected = it }) }
        }
        // Таблица выше, чем условия участия: сначала интересно посмотреть, а потом решать
        state.profile?.let { profile ->
            item {
                ParticipationCard(profile, state.isBusy, onChooseNickname) { isParticipant, gender ->
                    scope.launch { controller.setParticipation(isParticipant, gender) }
                }
            }
        }
        state.moderation?.takeUnless { it.isEmpty }?.let { moderation ->
            item { ModerationCard(moderation, state.isBusy, controller, scope) }
        }
        item { Text(strings.leaderboard.rules, style = MaterialTheme.typography.bodySmall) }
        // Указать источник границ требует лицензия OpenStreetMap
        if (state.districts.isNotEmpty()) item { Text("© OpenStreetMap contributors", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun CityDialog(state: LeaderboardState, controller: LeaderboardController, scope: CoroutineScope) {
    CityPickerDialog(
        picker = state.cityPicker ?: return,
        home = state.profile?.city,
        error = state.error,
        onQueryChange = controller::changeCityQuery,
        onSearch = controller::findCities,
        onChoose = { scope.launch { controller.chooseCity(it) } },
        // Для этого в фильтре есть кнопка «Все города»
        onNoCity = null,
        onClose = controller::closeCityPicker,
    )
}

/** Что можно сделать с чужой строкой: пожаловаться, а модератору сразу убрать. */
@Composable
private fun RunnerDialog(
    nickname: String,
    state: LeaderboardState,
    controller: LeaderboardController,
    scope: CoroutineScope,
    onClose: () -> Unit,
) {
    val words = strings.leaderboard
    if (state.profile?.isModerator == true) {
        ConfirmDialog(words.excludeQuestion(nickname), words.excludeHint, words.exclude, onDismiss = onClose, onConfirm = {
            onClose()
            scope.launch { controller.setExcluded(nickname, isExcluded = true) }
        })
    } else {
        ConfirmDialog(words.reportQuestion(nickname), words.reportHint, strings.community.report, onDismiss = onClose, onConfirm = {
            onClose()
            scope.launch { controller.report(nickname) }
        })
    }
}

@Composable
private fun Filters(state: LeaderboardState, controller: LeaderboardController, scope: CoroutineScope) {
    val words = strings.leaderboard
    val filter = state.filter
    val change = { change: (LeaderboardFilter) -> LeaderboardFilter ->
        scope.launch { controller.changeFilter(change) }
        Unit
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ChipRow {
            LeaderboardMetric.entries.forEach { metric ->
                Chip(strings.metricTitle(metric), metric == filter.metric, state.isBusy) { change { it.copy(metric = metric) } }
            }
        }
        ChipRow {
            val choose = { city: City? ->
                scope.launch { controller.chooseCity(city) }
                Unit
            }
            Chip(words.allCities, filter.city == null, state.isBusy) { choose(null) }
            listOfNotNull(state.profile?.city, filter.city).distinct().forEach { city ->
                Chip(city.titleIn(strings.language), city == filter.city, state.isBusy) { choose(city) }
            }
            Chip(strings.community.otherCity, isSelected = false, state.isBusy, controller::openCityPicker)
        }
        if (filter.city != null) ChipRow {
            Chip(words.inCity, !filter.isOutside, state.isBusy) { change { it.copy(isOutside = false) } }
            Chip(words.outside, filter.isOutside, state.isBusy) { change { it.copy(district = null, isOutside = true) } }
            if (!filter.isOutside && state.districts.isNotEmpty()) {
                DistrictChip(filter.district, state.districts, state.isBusy) { district -> change { it.copy(district = district) } }
            }
        }
        ChipRow {
            Chip(words.everyone, filter.gender == null, state.isBusy) { change { it.copy(gender = null) } }
            Gender.entries.forEach { gender ->
                Chip(words.onlyGender(gender), gender == filter.gender, state.isBusy) { change { it.copy(gender = gender) } }
            }
        }
    }
}

/** Список, а не отдельные кнопки: в Москве больше сотни районов. */
@Composable
private fun DistrictChip(selected: District?, districts: List<District>, isBusy: Boolean, onChoose: (District?) -> Unit) {
    var isOpen by remember { mutableStateOf(false) }
    val words = strings.leaderboard
    val language = strings.language
    Box {
        FilterChip(
            selected = selected != null,
            onClick = { if (!isBusy) isOpen = true },
            label = { Text(selected?.nameIn(language) ?: words.allDistricts) },
            trailingIcon = { Icon(AppIcons.Expand, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) },
        )
        DropdownMenu(isOpen, onDismissRequest = { isOpen = false }) {
            (listOf(null) + districts.sortedBy { it.nameIn(language) }).forEach { district ->
                DropdownMenuItem(text = { Text(district?.nameIn(language) ?: words.allDistricts) }, onClick = {
                    isOpen = false
                    onChoose(district)
                })
            }
        }
    }
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

/** Во время запроса нажатие не сработает, но серыми кнопки не делаем: они мигали бы при каждом выборе. */
@Composable
private fun Chip(title: String, isSelected: Boolean, isBusy: Boolean, onClick: () -> Unit) {
    FilterChip(isSelected, onClick = { if (!isBusy) onClick() }, label = { Text(title) })
}

private fun Strings.metricTitle(metric: LeaderboardMetric): String = when (metric) {
    LeaderboardMetric.WEEK_DISTANCE -> leaderboard.weekDistance
    LeaderboardMetric.STREAK -> leaderboard.streak
    LeaderboardMetric.BEST_5K, LeaderboardMetric.BEST_10K -> recordTitle(checkNotNull(metric.recordMeters))
}

private fun Strings.formatValue(metric: LeaderboardMetric, value: Int): String = when (metric) {
    LeaderboardMetric.WEEK_DISTANCE -> formatDistance(value)
    LeaderboardMetric.STREAK -> leaderboard.weeksInRow(value)
    LeaderboardMetric.BEST_5K, LeaderboardMetric.BEST_10K -> formatDuration(value)
}

@Composable
private fun BoardTable(board: Leaderboard, state: LeaderboardState, onSelect: (String) -> Unit) {
    if (board.top.isEmpty()) {
        Text(strings.leaderboard.empty)
        return
    }
    val mine = board.mine
    Card(Modifier.fillMaxWidth()) {
        // Своя строка нужна, даже если до верха таблицы далеко
        (board.top + listOfNotNull(mine?.takeIf { it !in board.top })).forEach { row ->
            BoardRow(row, state.filter.metric, isMine = row == mine, isReported = row.nickname in state.reported, onSelect)
        }
    }
}

@Composable
private fun BoardRow(row: LeaderboardRow, metric: LeaderboardMetric, isMine: Boolean, isReported: Boolean, onSelect: (String) -> Unit) {
    // Свою строку подсвечиваем цветом темы и подписываем словом: цвет различают не все
    val color = if (isMine) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
    Surface(color = color) {
        Row(
            Modifier.fillMaxWidth()
                .clickable(enabled = !isMine && !isReported, role = Role.Button) { onSelect(row.nickname) }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(row.rank.toString(), Modifier.widthIn(min = 24.dp), fontWeight = FontWeight.Bold)
            Column(Modifier.weight(1f)) {
                Text(if (isMine) "${row.nickname} (${strings.leaderboard.you})" else row.nickname)
                row.date?.let { Text(strings.language.formatDate(it), style = MaterialTheme.typography.bodySmall) }
                if (isReported) Text(strings.community.reported, style = MaterialTheme.typography.bodySmall)
            }
            Text(strings.formatValue(metric, row.value), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun ParticipationCard(
    profile: LeaderboardProfile,
    isBusy: Boolean,
    onChooseNickname: () -> Unit,
    onChange: (isParticipant: Boolean, gender: Gender?) -> Unit,
) {
    val words = strings.leaderboard
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (profile.nickname == null) {
                Text(words.nicknameNeeded)
                Button(onClick = onChooseNickname) { Text(words.chooseNickname) }
                return@Column
            }
            Row(
                // Переключается вся строка: попасть в неё пальцем легче, а программа для незрячих прочитает её целиком
                Modifier.fillMaxWidth().toggleable(profile.isParticipant, enabled = !isBusy, role = Role.Switch) { onChange(it, profile.gender) },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(words.participate, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Switch(profile.isParticipant, onCheckedChange = null)
            }
            Text(words.participateHint, style = MaterialTheme.typography.bodySmall)
            if (profile.isExcluded) Text(words.youAreExcluded, color = MaterialTheme.colorScheme.error)
            if (profile.isParticipant) {
                Text(words.gender, style = MaterialTheme.typography.titleSmall)
                ChipRow {
                    (listOf(null) + Gender.entries).forEach { gender ->
                        Chip(words.genderTitle(gender), gender == profile.gender, isBusy) { onChange(true, gender) }
                    }
                }
                Text(words.genderHint, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/** Видит только модератор, и только когда есть что разбирать. */
@Composable
private fun ModerationCard(moderation: LeaderboardModeration, isBusy: Boolean, controller: LeaderboardController, scope: CoroutineScope) {
    val words = strings.leaderboard
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            if (moderation.reported.isNotEmpty()) Text(words.reports, style = MaterialTheme.typography.titleMedium)
            moderation.reported.forEach { runner ->
                Text("${runner.nickname}: ${runner.reportCount}", Modifier.padding(top = 8.dp))
                ChipRow {
                    TextButton(onClick = { scope.launch { controller.setExcluded(runner.nickname, isExcluded = true) } }, enabled = !isBusy) {
                        Text(words.exclude)
                    }
                    TextButton(onClick = { scope.launch { controller.dismissReports(runner.nickname) } }, enabled = !isBusy) {
                        Text(strings.community.dismiss)
                    }
                }
            }
            if (moderation.excluded.isNotEmpty()) Text(words.excluded, style = MaterialTheme.typography.titleMedium)
            moderation.excluded.forEach { nickname ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(nickname, Modifier.weight(1f))
                    TextButton(onClick = { scope.launch { controller.setExcluded(nickname, isExcluded = false) } }, enabled = !isBusy) {
                        Text(words.restore)
                    }
                }
            }
        }
    }
}
