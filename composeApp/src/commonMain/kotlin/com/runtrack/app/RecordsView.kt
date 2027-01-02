package com.runtrack.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.Strings
import com.runtrack.app.i18n.strings
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.PersonalRecords
import com.runtrack.i18n.formatDate
import kotlinx.datetime.LocalDateRange

/** Личные рекорды. Нажатие на рекорд открывает тренировку, в которой он поставлен. */
internal fun LazyListScope.recordItems(
    words: Strings,
    records: PersonalRecords,
    isLoaded: Boolean,
    onOpenWorkout: (Workout) -> Unit,
) {
    val lines = words.lines(records)
    item { Text(words.personalRecords, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleLarge) }
    if (lines.isNotEmpty()) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 8.dp)) { lines.forEach { RecordRow(it, onOpenWorkout) } }
            }
        }
        item { Text(words.recordRules, style = MaterialTheme.typography.bodySmall) }
    } else if (isLoaded) {
        item { Text(words.noRecords) }
    }
}

private class RecordLine(
    val title: String,
    val date: String,
    val value: String,
    /** null у недели и месяца: там рекорд сложился из нескольких тренировок. */
    val workout: Workout? = null,
)

private fun Strings.lines(records: PersonalRecords): List<RecordLine> = buildList {
    records.times.forEach {
        add(RecordLine(recordTitle(it.distanceMeters), language.formatDate(it.workout.date), formatDuration(it.timeSec), it.workout))
    }
    records.longestRun?.let { add(RecordLine(longestRun, language.formatDate(it.date), formatDistance(it.distanceMeters), it)) }
    records.bestWeek?.let { add(RecordLine(bestWeek, fullDates(it.dates), formatDistance(it.distanceMeters))) }
    records.bestMonth?.let { add(RecordLine(bestMonth, fullDates(it.dates), formatDistance(it.distanceMeters))) }
}

/** «5,0 км» или «5,0 км (3,1 ми)»: забеги и в милях называют «пять километров». */
internal fun Strings.recordTitle(meters: Int): String {
    val kilometers = formatDistance(meters.toLong(), DistanceUnit.KILOMETERS)
    return if (unit == DistanceUnit.KILOMETERS) kilometers else "$kilometers (${formatDistance(meters)})"
}

/** С годом, в отличие от графиков: рекорду может быть и несколько лет. */
private fun Strings.fullDates(dates: LocalDateRange): String =
    "${language.formatDate(dates.start)} – ${language.formatDate(dates.endInclusive)}"

@Composable
private fun RecordRow(line: RecordLine, onOpenWorkout: (Workout) -> Unit) {
    val clickable = line.workout?.let { workout ->
        Modifier.clickable(role = Role.Button) { onOpenWorkout(workout) }
    } ?: Modifier
    Row(
        Modifier.fillMaxWidth().then(clickable).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(line.title)
            Text(line.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            line.value,
            style = MaterialTheme.typography.titleMedium,
            textDecoration = if (line.workout == null) null else TextDecoration.Underline,
        )
    }
}
