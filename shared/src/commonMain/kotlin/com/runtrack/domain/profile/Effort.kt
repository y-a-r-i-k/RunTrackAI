package com.runtrack.domain.profile

import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.runningSec
import com.runtrack.domain.model.totalDistanceMeters
import kotlin.math.roundToInt

// Шаги и калории это оценка по средним людям. Формулы опубликованы, ссылки в README, раздел «Личный кабинет»

private const val METERS_PER_MILE = 1609.344
private const val CM_PER_INCH = 2.54

/** Медленнее 4 миль в час (9:19 мин/км) считаем ходьбой: до этой скорости действует формула ходьбы ACSM. */
private const val WALKING_MIN_PER_MILE = 15.0

/** Темпы, которые измеряли в исследовании. За их пределами берём ближайший: дальше формула ничем не подтверждена. */
private val RUN_PACES = 6.0..12.0
private val WALK_PACES = 15.0..20.0

/** Сколько шагов в тренировке. null, если нет ни роста, ни своей длины шага. */
fun Workout.steps(profile: BodyProfile): Int? {
    profile.stepLengthCm?.let { return (distanceMeters * 100.0 / it).roundToInt() }
    val heightInches = (profile.heightCm ?: return null) / CM_PER_INCH
    val pace = movingMinPerMile()
    // Hoeger и др., 2008: шагов на милю по росту и темпу. Пол влияет только на ходьбу
    val perMile = if (pace <= WALKING_MIN_PER_MILE) {
        1084 + 143.6 * pace.coerceIn(RUN_PACES) - 13.5 * heightInches
    } else {
        val base = when (profile.gender) {
            Gender.MALE -> 1916.0
            Gender.FEMALE -> 1949.0
            null -> (1916 + 1949) / 2.0
        }
        base + 63.4 * pace.coerceIn(WALK_PACES) - 14.1 * heightInches
    }
    return (perMile * distanceMeters / METERS_PER_MILE).roundToInt()
}

/** Сколько килокалорий потрачено, вместе с теми, что тело тратит в покое. null, если вес не указан. */
fun Workout.kilocalories(profile: BodyProfile): Int? {
    val weightKg = (profile.weightGrams ?: return null) / 1000.0
    // ACSM: кислород в мл на кг веса. Каждый метр бега стоит 0,2 (ходьбы 0,1), каждая минута ещё 3,5.
    // Минуты отдыха между отрезками тоже входят, но по цене покоя
    val perMeter = if (movingMinPerMile() <= WALKING_MIN_PER_MILE) 0.2 else 0.1
    val oxygenMl = (perMeter * distanceMeters + 3.5 * durationSec / 60) * weightKg
    // Литр кислорода это примерно 5 ккал
    return (oxygenMl / 1000 * 5).roundToInt()
}

/** Темп самого бега. Отдых из серий убираем, иначе быстрые отрезки выглядели бы ходьбой. */
private fun Workout.movingMinPerMile(): Double {
    val movingSec = if (segments.totalDistanceMeters() == distanceMeters) segments.sumOf { it.runningSec() } else durationSec
    return movingSec / 60.0 / (distanceMeters / METERS_PER_MILE)
}
