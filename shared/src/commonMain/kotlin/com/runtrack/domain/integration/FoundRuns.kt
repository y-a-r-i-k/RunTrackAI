package com.runtrack.domain.integration

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.summarizeTotals
import com.runtrack.domain.gpx.toWorkout
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.isWorkoutId
import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.asTimeZone

/** Пробежки источника, готовые к сохранению, новые сверху. */
data class FoundRuns(
    val workouts: List<Workout>,
    /** Сколько записей не подошло: нет дистанции или данные неправдоподобны. Об этом говорим, а не молчим. */
    val skipped: Int,
)

/** Насколько могут разойтись дистанции одной пробежки, записанной двумя программами. */
private const val SAME_RUN_DISTANCE_SHARE = 0.03

/**
 * Превращает записи источника в тренировки. Правдоподобие проверяют те же правила, что и для файлов.
 * [accountKey] входит в id, чтобы два аккаунта на одном телефоне могли добавить одну и ту же пробежку.
 */
fun List<RecordedRun>.toFoundRuns(accountKey: String, timeZone: TimeZone, now: Instant): FoundRuns {
    val (valid, broken) = map { it to it.toWorkoutOrNull(accountKey, timeZone, now) }.partition { it.second != null }

    // Часы и телефон могли записать одну пробежку дважды. Оставляем более длинную запись: вторую могли включить позже
    val kept = mutableListOf<Pair<RecordedRun, Workout>>()
    valid.sortedByDescending { (run, _) -> run.endedAt - run.startedAt }.forEach { (run, workout) ->
        if (workout != null && kept.none { (other, _) -> run.isSameRunAs(other) }) kept += run to workout
    }
    return FoundRuns(
        workouts = kept.sortedByDescending { (run, _) -> run.startedAt }.map { it.second },
        // Копия без дистанции не потеря, если та же пробежка нашлась целиком
        skipped = broken.count { (run, _) -> kept.none { (other, _) -> run.isSameRunAs(other) } },
    )
}

private fun RecordedRun.toWorkoutOrNull(accountKey: String, timeZone: TimeZone, now: Instant): Workout? {
    // id постоянный, а не случайный: повторное добавление найдёт ту же тренировку и не создаст вторую
    val id = "hc-$recordId-${accountKey.hashCode().toUInt().toString(16)}"
    val distance = distanceMeters ?: return null
    if (!isWorkoutId(id)) return null
    return when (val result = summarizeTotals(startedAt, distance, movingTime(), now)) {
        // Дата нужна по месту пробежки: в поездке она может отличаться от домашней
        is GpxImportResult.Success -> result.run.toWorkout(utcOffset?.asTimeZone() ?: timeZone).copy(id = id)
        is GpxImportResult.Failure -> null
    }
}

/** Время без пауз. Паузы могут пересекаться или выходить за край пробежки, дважды их не вычитаем. */
internal fun RecordedRun.movingTime(): Duration {
    var pausedUntil = startedAt
    var paused = Duration.ZERO
    pauses.sortedBy { it.start }.forEach { pause ->
        val start = maxOf(pause.start, pausedUntil)
        val end = minOf(pause.end, endedAt)
        if (end > start) {
            paused += end - start
            pausedUntil = end
        }
    }
    return endedAt - startedAt - paused
}

/** Та же пробежка, если записи совпадают по времени хотя бы на половину более короткой. */
private fun RecordedRun.isSameRunAs(other: RecordedRun): Boolean {
    val common = minOf(endedAt, other.endedAt) - maxOf(startedAt, other.startedAt)
    return common > Duration.ZERO && common * 2 >= minOf(endedAt - startedAt, other.endedAt - other.startedAt)
}

/**
 * Похоже, эту пробежку уже записали иначе, файлом или фразой. Время начала дневник не хранит,
 * поэтому это только догадка по дате и дистанции: решает бегун.
 */
fun Workout.looksLike(other: Workout): Boolean =
    date == other.date && abs(distanceMeters - other.distanceMeters) <= distanceMeters * SAME_RUN_DISTANCE_SHARE
