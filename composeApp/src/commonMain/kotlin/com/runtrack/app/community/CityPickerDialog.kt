package com.runtrack.app.community

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.community.CityPicker
import com.runtrack.community.CommunityController
import com.runtrack.community.CommunityPage
import com.runtrack.community.CommunityState
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Поиск по всем городам. Пока ничего не введено, предлагает свой город и те, где уже есть темы. */
@Composable
internal fun CityPickerDialog(
    picker: CityPicker,
    state: CommunityState,
    controller: CommunityController,
    scope: CoroutineScope,
) {
    val words = strings.community
    val choose = { city: City? -> scope.launch { controller.chooseCity(city) } }

    // Новая буква отменяет прежнее ожидание, поэтому запрос уходит, только когда печатать перестали
    LaunchedEffect(picker.query) {
        if (picker.query.isNotEmpty()) delay(300.milliseconds)
        controller.findCities()
    }

    AlertDialog(
        onDismissRequest = controller::closeCityPicker,
        title = { Text(words.city) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = picker.query,
                    onValueChange = controller::changeCityQuery,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(words.findCity) },
                    supportingText = { Text(words.cityHint) },
                    singleLine = true,
                )
                ErrorText(state.error)
                val home = state.profile?.city.takeIf { picker.query.isBlank() }
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items((listOfNotNull(home) + picker.cities).distinct(), key = { it.id }) { city ->
                        Text(
                            city.titleIn(strings.language),
                            Modifier.fillMaxWidth().clickable { choose(city) }.padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = controller::closeCityPicker) { Text(strings.cancel) } },
        dismissButton = {
            // В списке тем для этого есть кнопка «Все темы»
            if (state.page != CommunityPage.Topics) TextButton(onClick = { choose(null) }) { Text(words.noCity) }
        },
    )
}

/** Показывает выбранный город и открывает поиск. */
@Composable
internal fun CityButton(city: City?, enabled: Boolean, onClick: () -> Unit) {
    val words = strings.community
    OutlinedButton(onClick, enabled = enabled) { Text("${words.city}: ${city?.titleIn(strings.language) ?: words.noCity}") }
}

/** О каком городе тема или из какой она группы. Если ни то ни другое, строки нет. */
@Composable
internal fun PlaceLine(topic: Topic, isGroupShown: Boolean = true) {
    val place = topic.city?.titleIn(strings.language) ?: topic.group?.name?.takeIf { isGroupShown }
    if (place != null) {
        Text(place, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}
