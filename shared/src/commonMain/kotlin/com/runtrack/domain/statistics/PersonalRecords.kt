package com.runtrack.domain.statistics

import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.domain.goal.datesAround
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateRange

/** Дистанции, на которых ищем лучшее время: 1, 5 и 10 км, полумарафон и марафон. */
val RECORD_DISTANCES = listOf(1_000, 5_000, 10_000, 21_097, 42_195)

// GPS редко показывает ровно 5 км. Чаще выходит больше: бегун не срезает углы, как линейка.
// Лишние метры время только ухудшают, а недостающие улучшают, поэтому вниз допуск меньше
private const val SHORTER_PERCENT = 1
private const val LONGER_PERCENT = 5

/** Лучшее время на дистанции. [workout] показывает, где оно получено. */
data class TimeRecord(val distanceMeters: Int, val timeSec: Int, val workout: Workout)

/** Самая объёмная неделя или месяц. */
data class VolumeRecord(val dates: LocalDateRange, val distanceMeters: Long)

data class PersonalRecords(
    /** Только те дистанции, которые бегун уже пробегал, от коротких к длинным. */
    val times: List<TimeRecord>,
    val longestRun: Workout?,
    val bestWeek: VolumeRecord?,
    val bestMonth: VolumeRecord?,
)

/** Ищет личные рекорды за всё время. Если результат повторили, рекордом остаётся первый. */
fun personalRecords(workouts: List<Workout>, today: LocalDate): PersonalRecords {
    // Не меняет порядок внутри дня, а maxBy и minBy берут первого из равных, то есть самого раннего
    val past = workouts.filter { it.date <= today }.sortedBy { it.date }
    return PersonalRecords(
        times = RECORD_DISTANCES.mapNotNull { past.fastest(it) },
        longestRun = past.filter { it.isNonStop() }.maxByOrNull { it.distanceMeters },
        bestWeek = past.bestVolume(GoalPeriod.WEEK),
        bestMonth = past.bestVolume(GoalPeriod.MONTH),
    )
}

private fun List<Workout>.fastest(distanceMeters: Int): TimeRecord? {
    val allowed = distanceMeters * (100 - SHORTER_PERCENT) / 100..distanceMeters * (100 + LONGER_PERCENT) / 100
    return flatMap { workout ->
        workout.efforts().filter { it.meters in allowed }.map { TimeRecord(distanceMeters, it.sec, workout) }
    }.minByOrNull { it.timeSec }
}

private class Effort(val meters: Int, val sec: Int)

/** Куски, которые пробежали без отдыха: вся пробежка целиком или самый быстрый отрезок каждой серии. */
private fun Workout.efforts(): List<Effort> = when {
    segments.isNotEmpty() -> segments.map { Effort(it.distanceMeters, it.timeSecMin) }
    isNonStop() -> listOf(Effort(distanceMeters, durationSec))
    else -> emptyList()
}

/** Во время интервалов входит отдых, поэтому целиком такая тренировка рекордом быть не может. */
private fun Workout.isNonStop(): Boolean = segments.isEmpty() && type != WorkoutType.INTERVALS

private fun List<Workout>.bestVolume(period: GoalPeriod): VolumeRecord? =
    groupBy { period.datesAround(it.date) }
        .map { (dates, workouts) -> VolumeRecord(dates, workouts.sumOf { it.distanceMeters.toLong() }) }
        .maxByOrNull { it.distanceMeters }
