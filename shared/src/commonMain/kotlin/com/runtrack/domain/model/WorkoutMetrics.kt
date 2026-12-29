package com.runtrack.domain.model

// Принцип проекта: числа считает обычный код, ИИ только объясняет их словами.
// Поэтому расчёты лежат здесь, а не в промпте.

/** Средний темп в секундах на километр (отдых между отрезками тоже входит во время). */
val Workout.paceSecPerKm: Int
    get() = (durationSec * 1000L / distanceMeters).toInt()

/** Общая дистанция всех серий. */
fun List<Segment>.totalDistanceMeters(): Int = sumOf { it.reps * it.distanceMeters }

/** Время бега без отдыха. Если время каждого повтора неизвестно, берём середину диапазона. */
fun Segment.runningSec(): Int =
    if (repTimesSec.isNotEmpty()) repTimesSec.sum() else reps * (timeSecMin + timeSecMax) / 2

/** Оценка общего времени: бег плюс отдых между отрезками. */
fun List<Segment>.totalDurationSec(): Int = sumOf { segment ->
    // После последнего отрезка отдых уже не часть тренировки
    val restSec = (segment.reps - 1) * segment.restSec
    segment.runningSec() + restSec
}
