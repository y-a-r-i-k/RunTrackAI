package com.runtrack.server.leaderboard

import com.runtrack.domain.leaderboard.Leaderboard
import com.runtrack.domain.leaderboard.LeaderboardMetric
import com.runtrack.domain.leaderboard.LeaderboardRow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus

class RankingTest {
    // Среда
    private val today = LocalDate(2026, 12, 23)
    private val monday = LocalDate(2026, 12, 21)

    private fun run(
        date: LocalDate,
        meters: Int = 5_000,
        best5k: Int? = null,
        startsAfter: Duration = 8.hours,
        duration: Duration = 30.minutes,
    ): RankedRun {
        val start = date.atStartOfDayIn(TimeZone.UTC) + startsAfter
        return RankedRun("$start-$meters", start, start + duration, date, meters, place = null, best5kSec = best5k, best10kSec = null)
    }

    private fun rank(metric: LeaderboardMetric, vararg runs: Pair<String, List<RankedRun>>, me: String? = null) =
        leaderboard(metric, mapOf(*runs), today, me)

    private fun weeksAgo(weeks: Int) = monday.minus(weeks, DateTimeUnit.WEEK)

    private fun twice(date: LocalDate) = listOf(run(date), run(date, startsAfter = 18.hours))

    @Test
    fun sumsCurrentWeekOnly() {
        val sunday = monday.minus(1, DateTimeUnit.DAY)

        val result = rank(
            LeaderboardMetric.WEEK_DISTANCE,
            "Anna" to listOf(run(monday), run(today, meters = 7_000), run(sunday, meters = 40_000)),
            "Boris" to listOf(run(today, meters = 15_000)),
            "Vera" to listOf(run(sunday)),
        )

        assertEquals(listOf(LeaderboardRow(1, "Boris", 15_000), LeaderboardRow(2, "Anna", 12_000)), result.top)
    }

    @Test
    fun equalResultsShareRank() {
        val result = rank(
            LeaderboardMetric.WEEK_DISTANCE,
            "D" to listOf(run(today, meters = 1_000)),
            "C" to listOf(run(today)),
            "B" to listOf(run(today)),
            "A" to listOf(run(today, meters = 9_000)),
        )

        assertEquals(listOf(1 to "A", 2 to "B", 2 to "C", 4 to "D"), result.top.map { it.rank to it.nickname })
    }

    @Test
    fun sameRunUploadedTwiceCountsOnce() {
        val whole = run(today, meters = 10_000, duration = 1.hours)
        val cut = run(today, meters = 8_000, startsAfter = 8.hours + 5.minutes, duration = 50.minutes)
        val evening = run(today, meters = 3_000, startsAfter = 19.hours)

        val result = rank(LeaderboardMetric.WEEK_DISTANCE, "Anna" to listOf(cut, whole, whole.copy(id = "fit"), evening))

        assertEquals(13_000, result.top.single().value)
    }

    @Test
    fun streakCountsWeeksWithTwoRuns() {
        fun streak(runs: List<RankedRun>) = rank(LeaderboardMetric.STREAK, "Anna" to runs).top.singleOrNull()?.value

        assertEquals(3, streak(twice(today) + twice(weeksAgo(1)) + twice(weeksAgo(2)) + twice(weeksAgo(4))))
        assertEquals(1, streak(listOf(run(today)) + twice(weeksAgo(1))), "текущая неделя ещё не кончилась")
        assertNull(streak(listOf(run(today), run(weeksAgo(1))) + twice(weeksAgo(2))))
        assertNull(streak(listOf(run(today), run(today).copy(id = "copy"))), "копия второй пробежкой не считается")
    }

    @Test
    fun recordIsFastestTimeWithItsDate() {
        val result = rank(
            LeaderboardMetric.BEST_5K,
            "Anna" to listOf(run(weeksAgo(9), best5k = 1_200), run(today, best5k = 1_200), run(monday, best5k = 1_300)),
            "Boris" to listOf(run(today, best5k = 1_100)),
            "Vera" to listOf(run(today)),
        )

        val expected = listOf(LeaderboardRow(1, "Boris", 1_100, today), LeaderboardRow(2, "Anna", 1_200, weeksAgo(9)))
        assertEquals(expected, result.top)
    }

    @Test
    fun myRowIsThereEvenFarBelow() {
        val others = (1..60).map { "Runner$it" to listOf(run(today, meters = 10_000 + it)) }

        val result = rank(LeaderboardMetric.WEEK_DISTANCE, *others.toTypedArray(), "Me" to listOf(run(today)), me = "Me")

        assertEquals(50, result.top.size)
        assertEquals(LeaderboardRow(61, "Me", 5_000), result.mine)
        assertEquals(Leaderboard(emptyList()), rank(LeaderboardMetric.BEST_10K, me = "Me"))
    }
}
