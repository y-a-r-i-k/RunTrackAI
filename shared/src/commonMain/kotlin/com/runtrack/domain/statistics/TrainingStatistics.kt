package com.runtrack.domain.statistics

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.math.roundToInt
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateRange
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

// Как и WorkoutMetrics: числа считает обычный код. Позже эти же цифры получит ИИ, чтобы объяснить их словами.

/** За сколько недель показываем статистику. Текущая неделя входит в счёт. */
enum class StatisticsPeriod(val weeks: Int) { MONTH(4), QUARTER(12), HALF_YEAR(26) }

/**
 * Итоги за любой отрезок времени: за неделю или за весь период.
 * Хранит сами тренировки, а числа считает из них. Поэтому список за числом всегда тот, из которого оно получено.
 */
data class Totals(
    val dates: LocalDateRange,
    val workouts: List<Workout>,
    /** На километр или на милю считаем темп. */
    val unit: DistanceUnit,
) {
    val workoutCount: Int get() = workouts.size

    // Long: сумма многих тренировок может не поместиться в Int
    val distanceMeters: Long = workouts.sumDistance()
    val durationSec: Long = workouts.sumDuration()

    // Во время интервальной тренировки входит отдых, и её темп похож на ходьбу. Такие тренировки испортили бы средний
    val paceWorkouts: List<Workout> = workouts.filter { it.type != WorkoutType.INTERVALS }
    val skippedInPace: List<Workout> = workouts - paceWorkouts.toSet()
    val paceDistanceMeters: Long = paceWorkouts.sumDistance()
    val paceDurationSec: Long = paceWorkouts.sumDuration()

    /** Средний темп без интервальных тренировок. null, если других не было. */
    val paceSec: Long?
        // Всё время делим на всю дистанцию. Среднее из темпов приравняло бы короткую пробежку к длинной
        get() = if (paceDistanceMeters == 0L) null else unit.paceSec(paceDurationSec, paceDistanceMeters)
}

data class WeekStatistics(val monday: LocalDate, val totals: Totals) {
    val sunday: LocalDate get() = monday.plus(6, DateTimeUnit.DAY)
}

/** Изменения по сравнению с прошлым периодом. null, если сравнивать не с чем. */
data class Trend(
    val distancePercent: Int?,
    /** Меньше нуля значит быстрее: на километр или милю уходит меньше секунд. */
    val paceSec: Long?,
)

data class TrainingStatistics(
    /** Все недели периода от старых к новым. Пустые тоже: на графике должен быть виден перерыв. */
    val weeks: List<WeekStatistics>,
    val totals: Totals,
    /** Такой же период перед этим: с ним сравнивает [trend]. */
    val previous: Totals,
    val trend: Trend,
)

/** Считает статистику. [today] приходит параметром, чтобы тесты не зависели от текущей даты. */
fun trainingStatistics(
    workouts: List<Workout>,
    today: LocalDate,
    period: StatisticsPeriod,
    unit: DistanceUnit,
): TrainingStatistics {
    val firstMonday = today.mondayOfWeek().minus(period.weeks - 1, DateTimeUnit.WEEK)
    val current = workouts.filter { it.date in firstMonday..today }
    val byWeek = current.groupBy { it.date.mondayOfWeek() }
    val weeks = List(period.weeks) { index ->
        val monday = firstMonday.plus(index, DateTimeUnit.WEEK)
        val sunday = monday.plus(6, DateTimeUnit.DAY)
        WeekStatistics(monday, Totals(monday..minOf(sunday, today), byWeek[monday].orEmpty(), unit))
    }

    // Текущая неделя ещё не закончилась, поэтому и прошлый период обрываем на том же дне недели.
    // Иначе в понедельник казалось бы, что объём резко упал
    val previousDates = firstMonday.minus(period.weeks, DateTimeUnit.WEEK)..today.minus(period.weeks, DateTimeUnit.WEEK)
    val previous = Totals(previousDates, workouts.filter { it.date in previousDates }, unit)

    val totals = Totals(firstMonday..today, current, unit)
    return TrainingStatistics(weeks, totals, previous, trend(previous, totals))
}

internal fun trend(previous: Totals, current: Totals): Trend {
    val before = previous.paceSec
    val now = current.paceSec
    return Trend(
        distancePercent = if (previous.distanceMeters == 0L) {
            null
        } else {
            ((current.distanceMeters - previous.distanceMeters) * 100.0 / previous.distanceMeters).roundToInt()
        },
        paceSec = if (before == null || now == null) null else now - before,
    )
}

private fun List<Workout>.sumDistance(): Long = sumOf { it.distanceMeters.toLong() }

private fun List<Workout>.sumDuration(): Long = sumOf { it.durationSec.toLong() }

internal fun LocalDate.mondayOfWeek(): LocalDate = minus(dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
