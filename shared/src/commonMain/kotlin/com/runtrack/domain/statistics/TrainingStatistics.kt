package com.runtrack.domain.statistics

import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.math.roundToInt
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

// Как и WorkoutMetrics: числа считает обычный код. Позже эти же цифры получит ИИ, чтобы объяснить их словами.

/** За сколько недель показываем статистику. Текущая неделя входит в счёт. */
enum class StatisticsPeriod(val weeks: Int) { MONTH(4), QUARTER(12), HALF_YEAR(26) }

/** Итоги за любой отрезок времени: за неделю или за весь период. */
data class Totals(
    val workoutCount: Int,
    // Long: сумма многих тренировок может не поместиться в Int
    val distanceMeters: Long,
    val durationSec: Long,
    /** Средний темп без интервальных тренировок. null, если других не было. */
    val paceSecPerKm: Long?,
)

data class WeekStatistics(val monday: LocalDate, val totals: Totals) {
    val sunday: LocalDate get() = monday.plus(6, DateTimeUnit.DAY)
}

/** Изменения по сравнению с прошлым периодом. null, если сравнивать не с чем. */
data class Trend(
    val distancePercent: Int?,
    /** Меньше нуля значит быстрее: на километр уходит меньше секунд. */
    val paceSecPerKm: Long?,
)

data class TrainingStatistics(
    /** Все недели периода от старых к новым. Пустые тоже: на графике должен быть виден перерыв. */
    val weeks: List<WeekStatistics>,
    val totals: Totals,
    val trend: Trend,
)

/** Считает статистику. [today] приходит параметром, чтобы тесты не зависели от текущей даты. */
fun trainingStatistics(workouts: List<Workout>, today: LocalDate, period: StatisticsPeriod): TrainingStatistics {
    val firstMonday = today.mondayOfWeek().minus(period.weeks - 1, DateTimeUnit.WEEK)
    val current = workouts.filter { it.date in firstMonday..today }
    val byWeek = current.groupBy { it.date.mondayOfWeek() }
    val weeks = List(period.weeks) { index ->
        val monday = firstMonday.plus(index, DateTimeUnit.WEEK)
        WeekStatistics(monday, byWeek[monday].orEmpty().totals())
    }

    // Текущая неделя ещё не закончилась, поэтому и прошлый период обрываем на том же дне недели.
    // Иначе в понедельник казалось бы, что объём резко упал
    val previousDates = firstMonday.minus(period.weeks, DateTimeUnit.WEEK)..today.minus(period.weeks, DateTimeUnit.WEEK)
    val previous = workouts.filter { it.date in previousDates }.totals()

    val totals = current.totals()
    return TrainingStatistics(weeks, totals, trend(previous, totals))
}

private fun trend(previous: Totals, current: Totals): Trend {
    val before = previous.paceSecPerKm
    val now = current.paceSecPerKm
    return Trend(
        distancePercent = if (previous.distanceMeters == 0L) {
            null
        } else {
            ((current.distanceMeters - previous.distanceMeters) * 100.0 / previous.distanceMeters).roundToInt()
        },
        paceSecPerKm = if (before == null || now == null) null else now - before,
    )
}

private fun List<Workout>.totals(): Totals {
    // Во время интервальной тренировки входит отдых, и её темп похож на ходьбу. Такие тренировки испортили бы средний
    val steady = filter { it.type != WorkoutType.INTERVALS }
    val steadyMeters = steady.sumOf { it.distanceMeters.toLong() }
    return Totals(
        workoutCount = size,
        distanceMeters = sumOf { it.distanceMeters.toLong() },
        durationSec = sumOf { it.durationSec.toLong() },
        // Всё время делим на всю дистанцию. Среднее из темпов приравняло бы 1 км к 30 км
        paceSecPerKm = if (steadyMeters == 0L) null else steady.sumOf { it.durationSec.toLong() } * 1000 / steadyMeters,
    )
}

private fun LocalDate.mondayOfWeek(): LocalDate = minus(dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
