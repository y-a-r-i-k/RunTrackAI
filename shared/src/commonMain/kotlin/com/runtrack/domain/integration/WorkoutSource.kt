package com.runtrack.domain.integration

import kotlin.time.Instant
import kotlinx.datetime.UtcOffset

/**
 * Порт внешнего источника пробежек. Общий код не знает, откуда они: сейчас это Health Connect на Android,
 * а новый источник станет ещё одной реализацией этого же интерфейса.
 */
interface WorkoutSource {
    suspend fun loadRuns(since: Instant): SourceResult
}

/** Нет доступа или нужной программы это обычная ситуация, поэтому значение, а не исключение. */
sealed interface SourceResult {
    data class Success(val runs: List<RecordedRun>) : SourceResult
    data class Failure(val problem: SourceProblem) : SourceResult
}

enum class SourceProblem { NO_ACCESS, NOT_INSTALLED, READ_FAILED }

/** Пробежка в том виде, в каком её хранит источник. Проверяет и пересчитывает её [toFoundRuns]. */
data class RecordedRun(
    /** Постоянный номер записи в источнике. По нему узнаём пробежку, которую уже добавили. */
    val recordId: String,
    val startedAt: Instant,
    val endedAt: Instant,
    val pauses: List<TimeSpan> = emptyList(),
    /** null, если источник знает только время. */
    val distanceMeters: Double?,
    /** Часовой пояс места пробежки. null, если его не записали. */
    val utcOffset: UtcOffset? = null,
)

data class TimeSpan(val start: Instant, val end: Instant)
