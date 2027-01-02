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
import com.runtrack.domain.community.Topic
import com.runtrack.domain.place.City
import com.runtrack.error.AppError
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

/**
 * Поиск по всем городам. Общий для «Сообщества» и рейтингов, поэтому о контроллерах не знает.
 * [onSearch] вызывается, когда печатать перестали. [onNoCity] равен null, если выбор «без города» здесь не нужен.
 */
@Composable
internal fun CityPickerDialog(
    picker: CityPicker,
    /** Свой город: стоит первым, пока ничего не введено. */
    home: City?,
    error: AppError?,
    onQueryChange: (String) -> Unit,
    onSearch: suspend () -> Unit,
    onChoose: (City) -> Unit,
    onNoCity: (() -> Unit)?,
    onClose: () -> Unit,
) {
    val words = strings.community

    // Новая буква отменяет прежнее ожидание, поэтому запрос уходит, только когда печатать перестали
    LaunchedEffect(picker.query) {
        if (picker.query.isNotEmpty()) delay(300.milliseconds)
        onSearch()
    }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(words.city) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = picker.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(words.findCity) },
                    supportingText = { Text(words.cityHint) },
                    singleLine = true,
                )
                ErrorText(error)
                val first = home.takeIf { picker.query.isBlank() }
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items((listOfNotNull(first) + picker.cities).distinct(), key = { it.id }) { city ->
                        Text(
                            city.titleIn(strings.language),
                            Modifier.fillMaxWidth().clickable { onChoose(city) }.padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(strings.cancel) } },
        dismissButton = onNoCity?.let { { TextButton(onClick = it) { Text(words.noCity) } } },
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
