package com.runtrack.leaderboard

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.leaderboard.Gender
import com.runtrack.domain.leaderboard.Leaderboard
import com.runtrack.domain.leaderboard.LeaderboardFilter
import com.runtrack.domain.leaderboard.LeaderboardMetric
import com.runtrack.domain.leaderboard.LeaderboardModeration
import com.runtrack.domain.leaderboard.LeaderboardProfile
import com.runtrack.domain.leaderboard.LeaderboardRow
import com.runtrack.domain.leaderboard.NewParticipation
import com.runtrack.domain.leaderboard.ReportedRunner
import com.runtrack.domain.place.City
import com.runtrack.domain.place.District
import com.runtrack.error.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class LeaderboardControllerTest {
    private val gateway = FakeLeaderboardGateway()
    private val controller = LeaderboardController(gateway, today = { today })
    private val state get() = controller.state.value

    @Test
    fun loadsProfileAndBoard() = runTest {
        controller.refresh()

        assertEquals("Anna", state.profile?.nickname)
        assertEquals(gateway.board, state.board)
        assertNull(state.moderation, "обычному бегуну жалобы не показываем и не запрашиваем")
        assertFalse(state.isBusy)
    }

    @Test
    fun filterAsksForAnotherBoard() = runTest {
        controller.chooseCity(kazan)
        controller.changeFilter { it.copy(metric = LeaderboardMetric.BEST_5K, isOutside = true) }
        assertEquals(LeaderboardFilter(LeaderboardMetric.BEST_5K, kazan, isOutside = true), gateway.requested.last())

        controller.chooseCity(null)
        assertEquals(LeaderboardFilter(LeaderboardMetric.BEST_5K), gateway.requested.last())
    }

    @Test
    fun districtsBelongToChosenCity() = runTest {
        gateway.board = gateway.board.copy(districts = listOf(center))
        controller.chooseCity(kazan)
        controller.changeFilter { it.copy(district = center) }
        assertEquals(center, gateway.requested.last().district)

        gateway.failure = AppError.NoConnection
        controller.changeFilter { it.copy(metric = LeaderboardMetric.STREAK) }
        assertEquals(listOf(center), state.districts, "кнопка не пропадает, пока таблицы нет")

        controller.chooseCity(null)
        assertNull(state.filter.district)
        assertEquals(emptyList(), state.districts)
    }

    @Test
    fun oldBoardDoesNotStayUnderNewFilter() = runTest {
        controller.refresh()
        gateway.failure = AppError.NoConnection

        controller.changeFilter { it.copy(metric = LeaderboardMetric.STREAK) }

        assertNull(state.board)
        assertEquals(AppError.NoConnection, state.error)
    }

    @Test
    fun joiningReloadsBoard() = runTest {
        controller.refresh()
        controller.setParticipation(isParticipant = true, Gender.FEMALE)

        assertEquals(true, state.profile?.isParticipant)
        assertEquals(Gender.FEMALE, state.profile?.gender)
        assertEquals(2, gateway.requested.size)
    }

    @Test
    fun reportsOnce() = runTest {
        controller.report("Boris")

        assertEquals(setOf("Boris"), state.reported)
    }

    @Test
    fun moderatorSeesReportsAndExcludes() = runTest {
        gateway.profile = gateway.profile.copy(isModerator = true)
        controller.refresh()
        assertEquals(listOf(ReportedRunner("Boris", 2)), state.moderation?.reported)

        controller.setExcluded("Boris", isExcluded = true)
        assertEquals(listOf("Boris"), state.moderation?.excluded)

        controller.setExcluded("Boris", isExcluded = false)
        controller.dismissReports("Boris")
        assertEquals(true, state.moderation?.isEmpty)
    }

    @Test
    fun cityPickerIgnoresLateAnswer() = runTest {
        controller.openCityPicker()
        gateway.beforeCitiesAnswer = { controller.changeCityQuery("Каз") }
        controller.findCities()
        assertEquals(emptyList(), assertNotNull(state.cityPicker).cities)

        gateway.beforeCitiesAnswer = {}
        controller.findCities()
        assertEquals(listOf(kazan), state.cityPicker?.cities)
    }
}

private val today = LocalDate(2026, 12, 23)
private val kazan = City(551487, "RU", "Kazan")
private val center = District(1, "Center")

private class FakeLeaderboardGateway : LeaderboardGateway {
    var profile = LeaderboardProfile("Anna")
    var board = Leaderboard(listOf(LeaderboardRow(1, "Boris", 12_000)))
    var moderation = LeaderboardModeration(listOf(ReportedRunner("Boris", 2)), emptyList())
    var failure: AppError? = null
    var beforeCitiesAnswer: () -> Unit = {}
    val requested = mutableListOf<LeaderboardFilter>()

    private fun <T> answer(value: T): GatewayResult<T> = failure?.let { GatewayResult.Failure(it) } ?: GatewayResult.Success(value)

    override suspend fun loadProfile() = answer(profile)

    override suspend fun saveParticipation(participation: NewParticipation): GatewayResult<LeaderboardProfile> {
        profile = profile.copy(isParticipant = participation.isParticipant, gender = participation.gender)
        return answer(profile)
    }

    override suspend fun load(filter: LeaderboardFilter, today: LocalDate): GatewayResult<Leaderboard> {
        requested += filter
        return answer(board)
    }

    override suspend fun findCities(query: String): GatewayResult<List<City>> {
        beforeCitiesAnswer()
        return answer(listOf(kazan))
    }

    override suspend fun report(nickname: String) = answer(Unit)
    override suspend fun loadModeration() = answer(moderation)

    override suspend fun dismissReports(nickname: String): GatewayResult<Unit> {
        moderation = moderation.copy(reported = moderation.reported.filterNot { it.nickname == nickname })
        return answer(Unit)
    }

    override suspend fun setExcluded(nickname: String, isExcluded: Boolean): GatewayResult<Unit> {
        moderation = moderation.copy(excluded = if (isExcluded) moderation.excluded + nickname else moderation.excluded - nickname)
        return answer(Unit)
    }
}
