package com.runtrack.leaderboard

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.leaderboard.Leaderboard
import com.runtrack.domain.leaderboard.LeaderboardFilter
import com.runtrack.domain.leaderboard.LeaderboardModeration
import com.runtrack.domain.leaderboard.LeaderboardProfile
import com.runtrack.domain.leaderboard.NewParticipation
import com.runtrack.domain.place.City
import kotlinx.datetime.LocalDate

/** Порт к серверу для рейтингов. */
interface LeaderboardGateway {
    suspend fun loadProfile(): GatewayResult<LeaderboardProfile>
    suspend fun saveParticipation(participation: NewParticipation): GatewayResult<LeaderboardProfile>

    /** [today] по часам бегуна: от него зависит, какая неделя текущая. */
    suspend fun load(filter: LeaderboardFilter, today: LocalDate): GatewayResult<Leaderboard>

    /** Города по началу названия. Для пустой строки те, где есть результаты. */
    suspend fun findCities(query: String): GatewayResult<List<City>>
    suspend fun report(nickname: String): GatewayResult<Unit>

    // Только для модератора

    suspend fun loadModeration(): GatewayResult<LeaderboardModeration>
    suspend fun dismissReports(nickname: String): GatewayResult<Unit>
    suspend fun setExcluded(nickname: String, isExcluded: Boolean): GatewayResult<Unit>
}
