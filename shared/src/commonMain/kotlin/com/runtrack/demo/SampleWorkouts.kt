package com.runtrack.demo

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.model.totalDistanceMeters
import com.runtrack.domain.model.totalDurationSec
import kotlinx.datetime.LocalDate

private val intervals = listOf(
    Segment(reps = 6, distanceMeters = 200, timeSecMin = 28, timeSecMax = 29, restSec = 120),
)

/** Данные для экрана-заглушки, пока клиент не ходит на сервер. */
val sampleWorkouts: List<Workout> = listOf(
    Workout(
        id = "demo-1",
        date = LocalDate(2026, 12, 21),
        type = WorkoutType.INTERVALS,
        distanceMeters = intervals.totalDistanceMeters(),
        durationSec = intervals.totalDurationSec(),
        segments = intervals,
        feeling = 3,
    ),
    Workout("demo-2", LocalDate(2026, 12, 18), WorkoutType.LONG, distanceMeters = 16_000, durationSec = 5_280, feeling = 4),
    Workout("demo-3", LocalDate(2026, 12, 16), WorkoutType.EASY, distanceMeters = 8_200, durationSec = 2_706, feeling = 5),
)
