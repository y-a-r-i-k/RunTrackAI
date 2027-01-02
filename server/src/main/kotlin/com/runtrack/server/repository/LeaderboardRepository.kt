package com.runtrack.server.repository

import com.runtrack.domain.leaderboard.Gender
import com.runtrack.domain.leaderboard.ReportedRunner
import com.runtrack.domain.place.City
import com.runtrack.domain.place.District
import com.runtrack.server.auth.UserId
import com.runtrack.server.leaderboard.RankedRun
import com.runtrack.server.place.RunPlace
import kotlin.time.Duration.Companion.days
import kotlinx.datetime.LocalDateRange

/** Итоги пробежек для рейтинга и участие в нём. Считает места не хранилище, а Ranking.kt. */
interface LeaderboardRepository {
    /**
     * Запоминает итоги файла. Бегун может и не сохранить тренировку, поэтому заодно удаляет его итоги,
     * которые старше [DRAFT_LIFETIME] и так и не попали в дневник.
     */
    suspend fun saveRun(owner: UserId, run: RankedRun)

    /**
     * Пробежки по никам: только тех, кто участвует и не убран модератором, и только те, что есть в дневнике.
     * Поэтому удалённая тренировка исчезает из рейтинга сама.
     */
    suspend fun findRuns(query: RunQuery): Map<String, List<RankedRun>>

    /** Города, в которых у участников больше всего пробежек. */
    suspend fun findActiveCities(limit: Int): List<City>

    /** Районы города, в которых у участников есть пробежки. Остальные таблицы пустые, предлагать их незачем. */
    suspend fun findActiveDistricts(cityId: Int): List<District>

    /** null, если бегун ещё ни разу не включал участие. */
    suspend fun findMember(user: UserId): LeaderboardMember?

    /** false, если ника ещё нет. */
    suspend fun saveMember(user: UserId, isParticipant: Boolean, gender: Gender?): Boolean

    /** Повторная жалоба того же человека ничего не меняет. false, если такого участника нет или это он сам. */
    suspend fun report(reporter: UserId, nickname: String): Boolean

    /** Те, на кого пожаловались и кого модератор ещё не разобрал, сначала с большим числом жалоб. */
    suspend fun findReported(): List<ReportedRunner>
    suspend fun dismissReports(nickname: String)

    /** false, если такого участника нет. */
    suspend fun setExcluded(nickname: String, isExcluded: Boolean): Boolean
    suspend fun findExcluded(): List<String>

    companion object {
        val DRAFT_LIFETIME = 1.days
    }
}

data class LeaderboardMember(val isParticipant: Boolean, val gender: Gender?, val isExcluded: Boolean = false)

/** null в любом поле значит «все», и в районе у [place] тоже. */
data class RunQuery(val place: RunPlace? = null, val gender: Gender? = null, val dates: LocalDateRange? = null)
