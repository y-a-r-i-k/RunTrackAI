package com.runtrack.domain.model

// Принцип проекта: числа считает обычный код, ИИ только объясняет их словами.
// Поэтому расчёты лежат здесь, а не в промпте.

/** Средний темп в секундах на километр (отдых между отрезками тоже входит во время). */
val Workout.paceSecPerKm: Int
    get() = (durationSec * 1000L / distanceMeters).toInt()

/** Общая дистанция всех серий. */
fun List<Segment>.totalDistanceMeters(): Int = sumOf { it.reps * it.distanceMeters }

/** Оценка общего времени: середина диапазона на каждый отрезок плюс отдых между отрезками. */
fun List<Segment>.totalDurationSec(): Int = sumOf { segment ->
    val runningSec = segment.reps * (segment.timeSecMin + segment.timeSecMax) / 2
    // После последнего отрезка отдых уже не часть тренировки
    val restSec = (segment.reps - 1) * segment.restSec
    runningSec + restSec
}
