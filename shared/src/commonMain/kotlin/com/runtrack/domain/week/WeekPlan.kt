package com.runtrack.domain.week

import com.runtrack.domain.statistics.mondayOfWeek
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateRange
import kotlinx.datetime.plus

/** Календарная неделя с понедельника по воскресенье, в которую попадает [date]. */
fun weekOf(date: LocalDate): LocalDateRange = date.mondayOfWeek().let { it..it.plus(6, DateTimeUnit.DAY) }

data class DayPlan(val date: LocalDate, val workouts: List<PlannedWorkout>) {
    val isFull: Boolean get() = workouts.size >= PlannedWorkout.MAX_PER_DAY
}

/** План одной недели. Дней всегда семь: пустой день это отдых, его тоже нужно видеть. */
data class WeekPlan(val days: List<DayPlan>) {
    val total: Int get() = days.sumOf { it.workouts.size }
    val done: Int get() = days.sumOf { day -> day.workouts.count { it.isDone } }
}

/** Раскладывает тренировки по дням недели [week]. Чужие для этой недели даты пропускает. */
fun weekPlan(week: LocalDateRange, workouts: List<PlannedWorkout>): WeekPlan {
    val byDate = workouts.groupBy { it.date }
    return WeekPlan(week.map { DayPlan(it, byDate[it].orEmpty()) })
}
