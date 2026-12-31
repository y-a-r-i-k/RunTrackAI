package com.runtrack.app.export

import com.runtrack.app.describe
import com.runtrack.app.formatDuration
import com.runtrack.app.i18n.Strings
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.paceSecPerKm
import com.runtrack.i18n.formatKilometers

/** Невидимый знак в начале файла. Без него Excel принимает UTF-8 за старую кодировку и портит буквы. */
private const val BYTE_ORDER_MARK = "\uFEFF"

/** С этих знаков в Excel начинается формула. */
private val FORMULA_STARTS = setOf('=', '+', '-', '@', '\t', '\r')

/** Дневник таблицей: строка на тренировку, в том же порядке, что и на экране. */
internal fun Strings.diaryCsv(workouts: List<Workout>): String {
    val header = listOf(
        date,
        typeLabel,
        distanceKm,
        time,
        "$pace, $minutesPerKilometer",
        "$feeling, 1–5",
        segmentsLabel,
        planLabel,
    )
    val rows = workouts.map { workout ->
        listOf(
            // Год-месяц-день Excel понимает в любой стране, а 03/04/2026 прочитал бы по-разному
            workout.date.toString(),
            workoutType(workout.type),
            language.formatKilometers(workout.distanceMeters.toLong()),
            spreadsheetTime(workout.durationSec),
            spreadsheetTime(workout.paceSecPerKm),
            workout.feeling?.toString().orEmpty(),
            workout.segments.joinToString("; ") { describeWithReps(it) },
            workout.plan?.title.orEmpty(),
        )
    }
    // Там, где дробь пишут через запятую, Excel ждёт между столбцами точку с запятой
    val separator = if (language.decimalSeparator == ',') ";" else ","
    return (listOf(header) + rows).joinToString(separator = "\r\n", prefix = BYTE_ORDER_MARK, postfix = "\r\n") { row ->
        row.joinToString(separator) { csvCell(it) }
    }
}

/** Часы пишем всегда: «5:30» Excel понял бы как пять с половиной часов. */
private fun spreadsheetTime(totalSec: Int): String {
    val minutes = (totalSec / 60 % 60).toString().padStart(2, '0')
    val seconds = (totalSec % 60).toString().padStart(2, '0')
    return "${totalSec / 3600}:$minutes:$seconds"
}

/** «6 × 200 м по 0:28–0:31 (0:28, 0:30, …)»: время каждого повтора тоже данные, терять их при выгрузке нельзя. */
private fun Strings.describeWithReps(segment: Segment): String {
    val reps = segment.repTimesSec
    return describe(segment) + if (reps.isEmpty()) "" else reps.joinToString(prefix = " (", postfix = ")") { formatDuration(it) }
}

/**
 * Название плана придумывает пользователь. Если оно начинается как формула, апостроф превращает его в обычный текст:
 * иначе таблица выполнила бы его при открытии. Кавычки нужны, чтобы разделитель внутри текста не разорвал ячейку.
 */
private fun csvCell(text: String): String {
    val safe = if (text.firstOrNull() in FORMULA_STARTS) "'$text" else text
    return if (safe.any { it in "\",;\r\n" }) "\"${safe.replace("\"", "\"\"")}\"" else safe
}
