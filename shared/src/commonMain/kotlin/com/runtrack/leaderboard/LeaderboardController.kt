package com.runtrack.leaderboard

import com.runtrack.community.CityPicker
import com.runtrack.diary.GatewayResult
import com.runtrack.domain.leaderboard.Gender
import com.runtrack.domain.leaderboard.Leaderboard
import com.runtrack.domain.leaderboard.LeaderboardFilter
import com.runtrack.domain.leaderboard.LeaderboardModeration
import com.runtrack.domain.leaderboard.LeaderboardProfile
import com.runtrack.domain.leaderboard.NewParticipation
import com.runtrack.domain.place.City
import com.runtrack.domain.place.District
import com.runtrack.error.AppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

data class LeaderboardState(
    /** null, пока сервер не ответил. */
    val profile: LeaderboardProfile? = null,
    val filter: LeaderboardFilter = LeaderboardFilter(),
    /** null, пока таблица для этого фильтра не загрузилась. */
    val board: Leaderboard? = null,
    /** Из чего выбирать район. Отдельно от [board], чтобы кнопка не пропадала, пока грузится новая таблица. */
    val districts: List<District> = emptyList(),
    /** null у всех, кроме модератора. */
    val moderation: LeaderboardModeration? = null,
    /** Поиск города поверх таблицы. null, если он закрыт. */
    val cityPicker: CityPicker? = null,
    /** На кого уже пожаловались: повторная жалоба ничего не добавит. */
    val reported: Set<String> = emptySet(),
    val error: AppError? = null,
    val isBusy: Boolean = false,
)

/** Логика рейтингов. Как и остальные контроллеры, не знает ни о Compose, ни о HTTP. */
class LeaderboardController(private val gateway: LeaderboardGateway, private val today: () -> LocalDate) {

    private val _state = MutableStateFlow(LeaderboardState())
    val state: StateFlow<LeaderboardState> = _state.asStateFlow()

    suspend fun refresh() = whenIdle {
        gateway.loadProfile().onSuccess { profile -> _state.update { it.copy(profile = profile) } }
        loadBoard()
        loadModeration()
    }

    suspend fun changeFilter(change: (LeaderboardFilter) -> LeaderboardFilter) = whenIdle {
        // Прежнюю таблицу убираем сразу: под новым заголовком чужие числа сбили бы с толку
        _state.update { it.copy(filter = change(it.filter), board = null) }
        loadBoard()
    }

    suspend fun setParticipation(isParticipant: Boolean, gender: Gender?) = whenIdle {
        gateway.saveParticipation(NewParticipation(isParticipant, gender)).onSuccess { profile ->
            _state.update { it.copy(profile = profile) }
            loadBoard()
        }
    }

    // Выбор города

    fun openCityPicker() = _state.update { it.copy(cityPicker = CityPicker(), error = null) }

    fun closeCityPicker() = _state.update { it.copy(cityPicker = null, error = null) }

    fun changeCityQuery(query: String) = _state.update { it.copy(cityPicker = it.cityPicker?.copy(query = query), error = null) }

    /** Идёт мимо [whenIdle]: следующая буква не должна ждать ответа на предыдущую. */
    suspend fun findCities() {
        val query = _state.value.cityPicker?.query ?: return
        gateway.findCities(query).onSuccess { cities ->
            _state.update { state ->
                // Ответ на прежний запрос мог прийти позже нового, такой пропускаем
                if (state.cityPicker?.query == query) state.copy(cityPicker = CityPicker(query, cities)) else state
            }
        }
    }

    /** null показывает все города. */
    suspend fun chooseCity(city: City?) {
        closeCityPicker()
        // Районы и окрестности у каждого города свои, поэтому этот выбор начинаем заново
        _state.update { it.copy(districts = emptyList()) }
        changeFilter { it.copy(city = city, district = null, isOutside = false) }
    }

    suspend fun report(nickname: String) = whenIdle {
        gateway.report(nickname).onSuccess {
            _state.update { it.copy(reported = it.reported + nickname) }
            loadModeration()
        }
    }

    // Модератор

    suspend fun dismissReports(nickname: String) = whenIdle {
        gateway.dismissReports(nickname).onSuccess { loadModeration() }
    }

    suspend fun setExcluded(nickname: String, isExcluded: Boolean) = whenIdle {
        gateway.setExcluded(nickname, isExcluded).onSuccess {
            loadModeration()
            loadBoard()
        }
    }

    private suspend fun loadBoard() {
        gateway.load(_state.value.filter, today()).onSuccess { board ->
            _state.update { it.copy(board = board, districts = board.districts) }
        }
    }

    private suspend fun loadModeration() {
        if (_state.value.profile?.isModerator != true) return
        gateway.loadModeration().onSuccess { moderation -> _state.update { it.copy(moderation = moderation) } }
    }

    /** Неудача у всех запросов одна: показать причину и ничего больше не менять. */
    private suspend fun <T> GatewayResult<T>.onSuccess(action: suspend (T) -> Unit) {
        when (this) {
            is GatewayResult.Success -> action(value)
            is GatewayResult.Failure -> _state.update { it.copy(error = reason) }
        }
    }

    /** Одновременно выполняется только один запрос. */
    private suspend fun whenIdle(action: suspend () -> Unit) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, error = null) }
        try {
            action()
        } finally {
            _state.update { it.copy(isBusy = false) }
        }
    }
}
