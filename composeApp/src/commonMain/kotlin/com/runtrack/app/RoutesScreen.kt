package com.runtrack.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route
import com.runtrack.domain.route.Place
import com.runtrack.domain.route.routeDistanceLimits
import com.runtrack.routes.RoutesState

/** Что можно сделать в разделе «Маршруты». */
internal class RouteActions(
    val onRefresh: () -> Unit,
    val onQueryChange: (String) -> Unit,
    val onSearch: () -> Unit,
    val onChoosePlace: (Place) -> Unit,
    val onChoosePoint: (GeoPoint) -> Unit,
    val onDistanceChange: (String) -> Unit,
    val onAvoidHillsChange: (Boolean) -> Unit,
    val onAvoidStepsChange: (Boolean) -> Unit,
    val onBuild: () -> Unit,
    val onBuildAnother: () -> Unit,
)

/** Раздел «Маршруты»: параметры кольца и карта с ним. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoutesScreen(state: RoutesState, isWide: Boolean, actions: RouteActions) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.routes) },
                // Пригодится, пока раздел не открылся: связь вернулась или на сервер добавили ключ
                actions = {
                    if (state.isConfigured != true) RefreshButton(actions.onRefresh, enabled = !state.isBusy)
                    SettingsButton()
                },
            )
        },
    ) { innerPadding ->
        val content = Modifier.padding(innerPadding)
        if (state.isConfigured != true) {
            state.error?.let { Text(strings.describe(it), content.readableWidth().padding(16.dp)) }
        } else if (isWide) {
            Row(content) {
                RouteForm(state, actions, Modifier.width(360.dp).fillMaxHeight())
                RouteMap(state.route, state.start?.position, actions.onChoosePoint, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            // Карта не прокручивается вместе с формой: иначе непонятно, что двигает палец, карту или страницу
            Column(content.imePadding()) {
                RouteMap(state.route, state.start?.position, actions.onChoosePoint, Modifier.weight(0.45f).fillMaxWidth())
                RouteForm(state, actions, Modifier.weight(0.55f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun RouteForm(state: RoutesState, actions: RouteActions, modifier: Modifier) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.route?.let { RouteCard(it, state.isBusy, actions.onBuildAnother) }
        state.error?.let { Text(strings.describe(it), color = MaterialTheme.colorScheme.error) }
        StartField(state, actions)
        DistanceField(state, actions.onDistanceChange)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(state.avoidHills, { actions.onAvoidHillsChange(!state.avoidHills) }, { Text(strings.fewerHills) }, enabled = !state.isBusy)
            FilterChip(state.avoidSteps, { actions.onAvoidStepsChange(!state.avoidSteps) }, { Text(strings.withoutStairs) }, enabled = !state.isBusy)
        }
        Button(onClick = actions.onBuild, enabled = !state.isBusy && state.request != null) { Text(strings.buildRoute) }
        Text(strings.routeHint, style = MaterialTheme.typography.bodySmall)
    }
}

/** «5,2 км», «Подъём: 40 м». */
@Composable
private fun RouteCard(route: Route, isBusy: Boolean, onBuildAnother: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(strings.formatDistance(route.distanceMeters), style = MaterialTheme.typography.headlineSmall)
            route.elevationGainMeters?.let { Text("${strings.climb}: $it ${strings.meters}") }
            OutlinedButton(onClick = onBuildAnother, enabled = !isBusy) { Text(strings.anotherRoute) }
        }
    }
}

@Composable
private fun StartField(state: RoutesState, actions: RouteActions) {
    val start = state.start
    OutlinedTextField(
        value = state.query,
        onValueChange = actions.onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.isBusy,
        label = { Text(strings.startAddress) },
        trailingIcon = {
            IconButton(onClick = actions.onSearch, enabled = !state.isBusy && state.query.isNotBlank()) {
                Icon(AppIcons.Search, contentDescription = strings.findPlace)
            }
        },
        singleLine = true,
        supportingText = { Text(if (start == null) strings.startHint else "${strings.startPoint}: ${start.name ?: strings.pointOnMap}") },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { actions.onSearch() }),
    )
    if (state.places.isNotEmpty()) {
        Card(Modifier.fillMaxWidth()) {
            state.places.forEach { place ->
                Text(place.name, Modifier.fillMaxWidth().clickable(enabled = !state.isBusy) { actions.onChoosePlace(place) }.padding(16.dp))
            }
        }
    }
}

@Composable
private fun DistanceField(state: RoutesState, onChange: (String) -> Unit) {
    val isValid = state.distanceMeters != null
    val limits = routeDistanceLimits(state.unit)
    OutlinedTextField(
        value = state.distance,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.isBusy,
        label = { Text(strings.distanceLabel(state.unit)) },
        singleLine = true,
        isError = !isValid,
        supportingText = if (isValid) null else {
            { Text(strings.goalLimits(limits.first, limits.last)) }
        },
    )
}
