package com.runtrack.domain.statistics

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.model.runningSec
import com.runtrack.domain.model.totalDistanceMeters
import kotlin.math.abs
import kotlinx.datetime.LocalDate

/** GPS и округление дают 10,2 км вместо 10. Это та же тренировка, а 8 и 10 км уже разные. */
private const val DISTANCE_TOLERANCE_PERCENT = 5

/** Разницу меньше 1 % создают секундомер и GPS, выдавать её за прогресс нечестно. */
private const val PACE_TOLERANCE_PERCENT = 1

enum class Change { BETTER, SAME, WORSE }

/** Одна и та же тренировка, которую бегун делал в разные дни. */
data class WorkoutComparison(
    /** От новой к старой, как в дневнике. */
    val attempts: List<Workout>,
) {
    val now: Workout get() = attempts.first()
    val before: Workout get() = attempts.last()

    /** Меньше нуля значит быстрее: на километр или милю уходит меньше секунд. */
    fun paceDifferenceSec(unit: DistanceUnit): Long = now.runningPaceSec(unit) - before.runningPaceSec(unit)

    /** Всегда по темпу на километр: вывод не должен меняться от того, в чём показаны числа. */
    val speed: Change
        get() = paceChange(before.runningPaceSec(DistanceUnit.KILOMETERS), now.runningPaceSec(DistanceUnit.KILOMETERS))

    /** null, если самочувствие не указано хотя бы в одной из двух тренировок: угадывать его нельзя. */
    val feeling: Change?
        get() {
            val feelingBefore = before.feeling ?: return null
            val feelingNow = now.feeling ?: return null
            return when {
                feelingNow > feelingBefore -> Change.BETTER
                feelingNow < feelingBefore -> Change.WORSE
                else -> Change.SAME
            }
        }
}

/** Быстрее или медленнее. Меньше секунд на километр значит быстрее. */
internal fun paceChange(beforeSec: Long, nowSec: Long): Change = when {
    abs(nowSec - beforeSec) * 100 <= beforeSec * PACE_TOLERANCE_PERCENT -> Change.SAME
    nowSec < beforeSec -> Change.BETTER
    else -> Change.WORSE
}

/** Время самого бега. У серий без отдыха: по нему видно, стали ли быстрее отрезки. */
val Workout.runningSec: Int
    get() = if (segments.isEmpty()) durationSec else segments.sumOf { it.runningSec() }

/** Дистанция, к которой относится [runningSec]. */
val Workout.runningMeters: Int
    get() = if (segments.isEmpty()) distanceMeters else segments.totalDistanceMeters()

/** Темп самого бега, в отличие от paceSec, куда входит и отдых. */
fun Workout.runningPaceSec(unit: DistanceUnit): Long = unit.paceSec(runningSec.toLong(), runningMeters.toLong())

/** Находит повторявшиеся тренировки. Сверху те, что были недавно. */
fun compareWorkouts(workouts: List<Workout>, today: LocalDate): List<WorkoutComparison> {
    val remaining = workouts
        .filter { it.date <= today && it.isComparable() }
        // Не меняет порядок внутри дня: там новые уже стоят первыми
        .sortedByDescending { it.date }
        .toMutableList()

    return buildList {
        while (remaining.isNotEmpty()) {
            // Похожие ищем на самую новую: бегуну важно, как изменилась она
            val newest = remaining.first()
            val attempts = remaining.filter { it.isSameAs(newest) }
            remaining.removeAll(attempts)
            // Две пробежки за один день ещё не «раньше и сейчас»
            if (attempts.last().date < newest.date) add(WorkoutComparison(attempts))
        }
    }
}

/** У интервалов без отрезков (например, из GPX) отдых не отделить от бега, их темп ни о чём не говорит. */
private fun Workout.isComparable(): Boolean = segments.isNotEmpty() || type != WorkoutType.INTERVALS

private fun Workout.isSameAs(other: Workout): Boolean = when {
    segments.isNotEmpty() || other.segments.isNotEmpty() -> series() == other.series()
    else -> type == other.type &&
        abs(distanceMeters - other.distanceMeters) * 100L <= other.distanceMeters.toLong() * DISTANCE_TOLERANCE_PERCENT
}

/** Что было задано, без времени: время и есть результат. А отдых важен: с коротким та же серия труднее. */
data class Series(val reps: Int, val distanceMeters: Int, val restSec: Int)

/** Соседние одинаковые отрезки складываем: «4 по 29 и 2 по 32» это та же серия 6×200, что и «6 по 30». */
fun Workout.series(): List<Series> = segments.fold(emptyList()) { series, segment ->
    val last = series.lastOrNull()
    if (last != null && last.distanceMeters == segment.distanceMeters && last.restSec == segment.restSec) {
        series.dropLast(1) + last.copy(reps = last.reps + segment.reps)
    } else {
        series + Series(segment.reps, segment.distanceMeters, segment.restSec)
    }
}
