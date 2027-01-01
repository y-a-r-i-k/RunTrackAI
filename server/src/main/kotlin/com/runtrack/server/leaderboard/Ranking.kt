package com.runtrack.server.leaderboard

import com.runtrack.domain.leaderboard.Leaderboard
import com.runtrack.domain.leaderboard.LeaderboardMetric
import com.runtrack.domain.leaderboard.LeaderboardRow
import com.runtrack.domain.week.weekOf
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** Сколько строк показываем. Своя видна всегда, даже если она ниже. */
private const val TOP_SIZE = 50

private class Score(val value: Int, val date: LocalDate? = null)

/**
 * Строит таблицу из пробежек, сгруппированных по никам. Обычный код без базы и HTTP:
 * правила рейтинга одинаковы для любого хранилища и проверяются простыми тестами.
 */
fun leaderboard(
    metric: LeaderboardMetric,
    runs: Map<String, List<RankedRun>>,
    today: LocalDate,
    myNickname: String?,
): Leaderboard {
    val scores = runs.mapNotNull { (nickname, own) -> own.withoutRepeats().score(metric, today)?.let { nickname to it } }
    // У расстояния и серии лучше большее, у времени меньшее
    val best = if (metric.recordMeters == null) compareByDescending<Pair<String, Score>> { it.second.value } else compareBy { it.second.value }
    val sorted = scores.sortedWith(best.thenBy { it.second.date }.thenBy { it.first })

    val rows = mutableListOf<LeaderboardRow>()
    sorted.forEachIndexed { index, (nickname, score) ->
        val rank = rows.lastOrNull()?.takeIf { it.value == score.value }?.rank ?: (index + 1)
        rows += LeaderboardRow(rank, nickname, score.value, score.date)
    }
    return Leaderboard(rows.take(TOP_SIZE), rows.find { it.nickname == myNickname })
}

/** null, если бегуну в этом рейтинге нечего показать. */
private fun List<RankedRun>.score(metric: LeaderboardMetric, today: LocalDate): Score? = when (metric) {
    LeaderboardMetric.WEEK_DISTANCE -> filter { it.date in weekOf(today) }.sumOf { it.distanceMeters }.takeIf { it > 0 }?.let { Score(it) }
    LeaderboardMetric.STREAK -> streak(today).takeIf { it > 0 }?.let { Score(it) }
    LeaderboardMetric.BEST_5K -> record { it.best5kSec }
    LeaderboardMetric.BEST_10K -> record { it.best10kSec }
}

private fun List<RankedRun>.record(time: (RankedRun) -> Int?): Score? =
    mapNotNull { run -> time(run)?.let { Score(it, run.date) } }
        // Если результат повторили, рекордом остаётся первый
        .minWithOrNull(compareBy({ it.value }, { it.date }))

/** Сколько недель подряд, считая от текущей назад, было достаточно пробежек. */
private fun List<RankedRun>.streak(today: LocalDate): Int {
    val runsByWeek = groupingBy { weekOf(it.date).start }.eachCount()
    val isEnough = { monday: LocalDate -> (runsByWeek[monday] ?: 0) >= LeaderboardMetric.MIN_RUNS_A_WEEK }
    val thisWeek = weekOf(today).start
    // Текущая неделя ещё не кончилась, поэтому пустой она серию не обрывает
    val last = if (isEnough(thisWeek)) thisWeek else thisWeek.minus(1, DateTimeUnit.WEEK)
    return generateSequence(last) { it.minus(1, DateTimeUnit.WEEK) }.takeWhile(isEnough).count()
}

/**
 * Один человек не может бежать две пробежки сразу. Если записи пересекаются по времени, это одна и та же:
 * загрузили дважды, в двух форматах или обрезанной. Оставляем более длинную.
 */
private fun List<RankedRun>.withoutRepeats(): List<RankedRun> {
    val kept = mutableListOf<RankedRun>()
    sortedBy { it.startedAt }.forEach { run ->
        val previous = kept.lastOrNull()
        when {
            previous == null || run.startedAt >= previous.endedAt -> kept += run
            run.distanceMeters > previous.distanceMeters -> kept[kept.lastIndex] = run
        }
    }
    return kept
}
