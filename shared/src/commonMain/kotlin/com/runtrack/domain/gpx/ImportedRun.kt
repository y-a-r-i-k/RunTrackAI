package com.runtrack.domain.gpx

import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.error.AppError
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Итоги пробежки из файла. Ещё не тренировка: бегун должен их проверить и выбрать тип. */
@Serializable
data class ImportedRun(
    val startedAt: Instant,
    val distanceMeters: Int,
    val durationSec: Int,
    /**
     * Под каким id сохранить тренировку, чтобы она попала в рейтинг: сервер уже записал под ним свои итоги.
     * null, если в записи нет GPS.
     */
    val workoutId: String? = null,
)

/** Результат импорта. Неподходящий файл это обычная ситуация, поэтому значение, а не исключение. */
@Serializable
sealed interface GpxImportResult {
    @Serializable
    @SerialName("success")
    data class Success(val run: ImportedRun) : GpxImportResult

    @Serializable
    @SerialName("failure")
    data class Failure(val reason: AppError) : GpxImportResult
}

/** Те же границы называет текст ошибки на экране. */
private val MAX_DURATION = 48.hours

/** Больше за двое суток не пробегал никто. */
const val MAX_TRACK_METERS = 500_000

/** 2:00 мин/км. Мировой рекорд на 1000 м медленнее, значит это велосипед, машина или сбой GPS. */
private const val FASTEST_PACE_SEC_PER_KM = 120

/** Раньше GPS не существовало, такая дата в файле заведомо ошибочна. */
private val GPS_EPOCH = Instant.parse("1980-01-06T00:00:00Z")

/** Считает итоги пробежки. [now] приходит параметром, чтобы тесты не зависели от текущей даты. */
fun summarizeTrack(segments: List<TrackSegment>, now: Instant = Clock.System.now()): GpxImportResult {
    val points = segments.flatMap { it.points }
    if (points.size < 2) return GpxImportResult.Failure(AppError.GpxNoRun)
    if (points.zipWithNext().any { (previous, next) -> next.time < previous.time }) {
        return GpxImportResult.Failure(AppError.GpxTimeDisorder)
    }

    return summarizeTotals(
        startedAt = points.first().time,
        distanceMeters = segments.sumOf { it.distanceMeters },
        duration = segments.fold(Duration.ZERO) { total, segment -> total + segment.duration },
        now = now,
    )
}

/** Проверяет итоги на правдоподобие. Общая часть для GPX, где их считаем мы, и FIT, где их посчитали часы. */
fun summarizeTotals(
    startedAt: Instant,
    distanceMeters: Double,
    duration: Duration,
    now: Instant = Clock.System.now(),
): GpxImportResult {
    // Сутки запаса: часы на устройстве могут немного спешить
    if (startedAt !in GPS_EPOCH..now + 1.days) return GpxImportResult.Failure(AppError.GpxWrongDate)
    if (duration > MAX_DURATION) return GpxImportResult.Failure(AppError.GpxTooLong)

    val durationSec = duration.inWholeSeconds.toInt()
    if (distanceMeters < 1 || durationSec < 1) return GpxImportResult.Failure(AppError.GpxNoMovement)
    if (distanceMeters > MAX_TRACK_METERS) return GpxImportResult.Failure(AppError.GpxTooFar)
    if (durationSec * 1000.0 / distanceMeters < FASTEST_PACE_SEC_PER_KM) {
        return GpxImportResult.Failure(AppError.GpxTooFast)
    }
    return GpxImportResult.Success(ImportedRun(startedAt, distanceMeters.roundToInt(), durationSec))
}

/**
 * Время в файле записано по Гринвичу, а дата нужна местная: пробежка в час ночи по Москве
 * иначе попала бы на вчера. Поэтому тренировку собирает клиент, он знает пояс бегуна.
 */
fun ImportedRun.toWorkout(timeZone: TimeZone, type: WorkoutType = WorkoutType.EASY): Workout = Workout(
    id = workoutId ?: Uuid.random().toString(),
    date = startedAt.toLocalDateTime(timeZone).date,
    type = type,
    distanceMeters = distanceMeters,
    durationSec = durationSec,
)
