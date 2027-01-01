package com.runtrack.domain.goal

import com.runtrack.domain.model.Workout
import com.runtrack.domain.statistics.mondayOfWeek
import com.runtrack.i18n.parseKilometers
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateRange
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.serialization.Serializable

/** На какой срок ставят цель. Каждую новую неделю или месяц отсчёт начинается с нуля. */
@Serializable
enum class GoalPeriod { WEEK, MONTH }

/** Сколько бегун хочет пробегать за неделю или за месяц. На каждый срок цель одна. */
@Serializable
data class Goal(val period: GoalPeriod, val distanceMeters: Int) {
    // Как и в Workout: проверка в модели не пропустит неверную цель и в обход экрана
    init {
        require(distanceMeters in MIN_KILOMETERS * 1000..MAX_KILOMETERS * 1000) { "Недопустимая цель" }
    }

    companion object {
        const val MIN_KILOMETERS = 1
        const val MAX_KILOMETERS = 1_000

        /** Цель из текста «30» или «30,5». null, если это не число или оно вне границ. */
        fun fromKilometers(period: GoalPeriod, text: String): Goal? =
            parseKilometers(text)
                ?.takeIf { it in MIN_KILOMETERS * 1000..MAX_KILOMETERS * 1000 }
                ?.let { Goal(period, it) }
    }
}

/** Сколько пробежали за текущую неделю или месяц. Есть и без цели: по этому числу её легче выбрать. */
data class GoalProgress(
    val period: GoalPeriod,
    val dates: LocalDateRange,
    val doneMeters: Long,
    /** null, если цели нет. */
    val targetMeters: Int?,
) {
    val isReached: Boolean get() = targetMeters != null && doneMeters >= targetMeters

    /** Может быть больше 100. Дробную часть отбрасываем: 99,9% это ещё не выполненная цель. */
    val percent: Long? get() = targetMeters?.let { doneMeters * 100 / it }
}

fun goalProgress(workouts: List<Workout>, goals: List<Goal>, period: GoalPeriod, today: LocalDate): GoalProgress {
    val dates = period.datesAround(today)
    return GoalProgress(
        period = period,
        dates = dates,
        // Тренировки с будущей датой не считаем, как и в статистике
        doneMeters = workouts.filter { it.date in dates && it.date <= today }.sumOf { it.distanceMeters.toLong() },
        targetMeters = goals.find { it.period == period }?.distanceMeters,
    )
}

/** Календарная неделя с понедельника или календарный месяц, в который попадает [date]. */
internal fun GoalPeriod.datesAround(date: LocalDate): LocalDateRange = when (this) {
    GoalPeriod.WEEK -> date.mondayOfWeek().let { it..it.plus(6, DateTimeUnit.DAY) }
    GoalPeriod.MONTH -> LocalDate(date.year, date.month, 1).let {
        // В месяцах разное число дней, поэтому последний день ищем от начала следующего
        it..it.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
    }
}
