package com.runtrack.server.leaderboard

import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.ImportedRun
import com.runtrack.domain.gpx.TrackSegment
import com.runtrack.domain.gpx.bestTime
import com.runtrack.domain.gpx.middlePoint
import com.runtrack.domain.leaderboard.LeaderboardMetric
import com.runtrack.server.auth.UserId
import com.runtrack.server.gpx.TrackFile
import com.runtrack.server.place.PlaceFinder
import com.runtrack.server.place.RunPlace
import com.runtrack.server.repository.LeaderboardRepository
import kotlin.math.ceil
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** Пробежка, как её увидел сервер в файле. Координат нет: для рейтинга хватает города и района. */
data class RankedRun(
    /** Он же id тренировки в дневнике. */
    val id: String,
    val startedAt: Instant,
    val endedAt: Instant,
    val date: LocalDate,
    val distanceMeters: Int,
    /** null, если рядом нет ни одного города. Такая пробежка есть только в общем рейтинге. */
    val place: RunPlace?,
    val best5kSec: Int?,
    val best10kSec: Int?,
)

/**
 * Записывает итоги файла для рейтинга. Делает это сервер в момент разбора, а не приложение при сохранении:
 * по дороге через приложение цифры можно подменить.
 */
class RunRecorder(private val repository: LeaderboardRepository, private val places: PlaceFinder) {

    /** Возвращает результат импорта, а если пробежка годится для рейтинга, то вместе с id для тренировки. */
    suspend fun record(owner: UserId, file: TrackFile): GpxImportResult {
        val result = file.result
        if (result !is GpxImportResult.Success) return result
        val ranked = rankedRun(Uuid.random().toString(), result.run, file.segments, places) ?: return result
        repository.saveRun(owner, ranked)
        return GpxImportResult.Success(result.run.copy(workoutId = ranked.id))
    }
}

/** Часы теряют спутники в тоннелях, поэтому немного не хватать может. */
private const val MIN_TRACK_SHARE = 0.9

/** 2:30 мин/км. Мировые рекорды на 5 и 10 км чуть медленнее, значит это сбой GPS или машина. */
private const val FASTEST_RECORD_SEC_PER_KM = 150

/** null, если пробежка не подтверждена записью GPS: дорожка в зале или почти пустой трек. */
internal fun rankedRun(id: String, run: ImportedRun, segments: List<TrackSegment>, places: PlaceFinder): RankedRun? {
    val points = segments.flatMap { it.points }
    val middle = segments.middlePoint() ?: return null
    if (segments.sumOf { it.distanceMeters } < run.distanceMeters * MIN_TRACK_SHARE) return null
    if (points.zipWithNext().any { (previous, next) -> next.time < previous.time }) return null

    return RankedRun(
        id = id,
        startedAt = points.first().time,
        endedAt = points.last().time,
        date = localDate(run.startedAt, middle.longitude),
        distanceMeters = run.distanceMeters,
        place = places.find(middle),
        best5kSec = segments.recordSec(LeaderboardMetric.BEST_5K),
        best10kSec = segments.recordSec(LeaderboardMetric.BEST_10K),
    )
}

private fun List<TrackSegment>.recordSec(metric: LeaderboardMetric): Int? {
    val meters = metric.recordMeters ?: return null
    val time = bestTime(meters) ?: return null
    // Округляем вверх, как в забегах: 20:00,1 это ещё не «ровно двадцать минут»
    val seconds = ceil(time / 1.seconds).toInt()
    return seconds.takeIf { it * 1_000L >= meters.toLong() * FASTEST_RECORD_SEC_PER_KM }
}

/**
 * Дата там, где бежали. Часового пояса в файле нет, а спросить его у приложения значило бы поверить ему на слово.
 * Поэтому берём солнечное время: Земля поворачивается на 15 градусов в час. От часов на руке оно отличается
 * обычно не больше чем на час, и заметно это только у пробежек около полуночи.
 */
internal fun localDate(moment: Instant, longitude: Double): LocalDate =
    (moment + (longitude / 15).hours).toLocalDateTime(TimeZone.UTC).date
