package com.runtrack.domain.ai

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.model.totalDistanceMeters
import com.runtrack.domain.model.totalDurationSec
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn

/**
 * Собирает тренировку из распознанных отрезков. Общая для всех парсеров:
 * парсер только понимает текст, а итоговые дистанцию и время всегда считает код.
 */
fun workoutFromSegments(
    type: WorkoutType,
    segments: List<Segment>,
    feeling: Int? = null,
    date: LocalDate = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone()),
): Workout = Workout(
    id = Uuid.random().toString(),
    date = date,
    type = type,
    distanceMeters = segments.totalDistanceMeters(),
    durationSec = segments.totalDurationSec(),
    segments = segments,
    feeling = feeling,
)
