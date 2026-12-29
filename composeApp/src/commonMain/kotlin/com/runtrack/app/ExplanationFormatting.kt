package com.runtrack.app

import com.runtrack.diary.formatDate
import com.runtrack.diary.formatKilometers
import com.runtrack.domain.statistics.Explanation
import com.runtrack.domain.statistics.Totals
import kotlin.math.absoluteValue

// В расчёте показываем точные значения, а не округлённые, как в статистике: иначе сложенные вручную числа не сошлись бы

internal fun Explanation.title(): String = when (this) {
    is Explanation.Distance -> "Объём"
    is Explanation.Duration -> "Время"
    is Explanation.Pace -> "Средний темп"
    is Explanation.DistanceChange -> "Изменение объёма"
    is Explanation.PaceChange -> "Изменение темпа"
}

internal fun Explanation.formula(): String = when (this) {
    is Explanation.Distance -> "Сумма дистанций всех тренировок ниже = ${totals.exactDistance()}"
    is Explanation.Duration -> "Сумма времени всех тренировок ниже = ${formatDuration(totals.durationSec)}"
    is Explanation.Pace -> "Время ÷ дистанция = ${division()}"
    is Explanation.DistanceChange -> {
        val old = formatKilometers(before.distanceMeters)
        "(стало − было) ÷ было × 100% = (${formatKilometers(now.distanceMeters)} − $old) ÷ $old × 100% = ${signed(percent.toLong()) { "$it%" }}"
    }
    is Explanation.PaceChange ->
        "Стало − было = ${formatPace(now.secPerKm)} − ${formatPace(before.secPerKm)} = ${signed(secPerKm, ::formatPace)} мин/км"
}

/** Что ещё нужно знать, чтобы получить то же число самому. */
internal fun Explanation.notes(): List<String> = when (this) {
    is Explanation.Distance -> listOfNotNull(
        "В статистике округлено до ${formatDistance(totals.distanceMeters)}.".takeIf { totals.distanceMeters % 100 != 0L },
    )
    is Explanation.Duration -> listOfNotNull(
        "В статистике округлено до минут: ${formatHours(totals.durationSec)}.".takeIf { totals.durationSec % 60 != 0L },
    )
    is Explanation.Pace -> listOf(
        "Складываем время и дистанцию, а не темпы: иначе 1 км влиял бы на средний так же, как 30 км.",
        "Доли секунды отбрасываем.",
    )
    is Explanation.DistanceChange -> listOf("Проценты округляем до целых.", SAME_LENGTH)
    is Explanation.PaceChange -> listOf("Минус значит быстрее: на километр уходит меньше времени.", SAME_LENGTH)
}

/** «2:05:30 ÷ 23,54 км = 5:19 мин/км». */
internal fun Explanation.Pace.division(): String =
    "${formatDuration(totals.paceDurationSec)} ÷ ${formatKilometers(totals.paceDistanceMeters)} км = ${formatPace(secPerKm)} мин/км"

internal fun Totals.exactDistance(): String = "${formatKilometers(distanceMeters)} км"

/** С годом: прошлый период может начаться в другом году. */
internal fun Totals.fullDates(): String = "${formatDate(dates.start)}–${formatDate(dates.endInclusive)}"

private const val SAME_LENGTH = "Оба периода одной длины и заканчиваются в один и тот же день недели."

/** Настоящий знак минуса и явный плюс: видно, что это изменение, а не само значение. */
private fun signed(value: Long, format: (Long) -> String): String {
    val sign = when {
        value > 0 -> "+"
        value < 0 -> "−"
        else -> ""
    }
    return sign + format(value.absoluteValue)
}
