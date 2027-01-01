package com.runtrack.routes

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.route.MAX_PLACE_QUERY_LENGTH
import com.runtrack.domain.route.Place
import com.runtrack.domain.route.RouteRequest
import com.runtrack.domain.route.routeDistanceLimits
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import com.runtrack.i18n.formatRoundedDistance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Логика раздела «Маршруты». Устроена как DiaryController: не знает ни о Compose, ни о HTTP. */
class RoutesController(
    private val gateway: RouteGateway,
    /** Функция, а не значение: язык меняют, пока приложение открыто. */
    private val language: () -> Language,
) {

    private val _state = MutableStateFlow(RoutesState())
    val state: StateFlow<RoutesState> = _state.asStateFlow()

    /** Узнаёт, настроены ли маршруты на сервере. */
    suspend fun check() = whenIdle {
        when (val result = gateway.checkAvailable()) {
            is GatewayResult.Success -> _state.update { it.copy(isConfigured = true) }
            is GatewayResult.Failure -> _state.update {
                // Нет связи ещё не значит, что ключа нет
                it.copy(isConfigured = if (result.reason == AppError.RoutesNotConfigured) false else it.isConfigured, error = result.reason)
            }
        }
    }

    fun onQueryChange(query: String) = changeForm { it.copy(query = query.take(MAX_PLACE_QUERY_LENGTH), places = emptyList()) }

    fun onDistanceChange(distance: String) = changeForm { it.copy(distance = distance.take(MAX_DISTANCE_LENGTH)) }

    /** Переводит введённую длину в новые единицы: «5» км станет «3,1» мили. */
    fun onUnitChange(unit: DistanceUnit) {
        _state.update { state ->
            if (state.unit == unit) return@update state
            val limits = routeDistanceLimits(unit)
            // 50 км это 31,07 мили, то есть чуть больше границы в милях. Человек выбрал верную длину, ошибку показывать не за что
            val meters = state.distanceMeters?.toLong()?.coerceIn(unit.toMeters(limits.first * 1000L), unit.toMeters(limits.last * 1000L))
            state.copy(unit = unit, distance = meters?.let { language().formatRoundedDistance(it, unit) } ?: state.distance)
        }
    }

    fun onAvoidHillsChange(avoid: Boolean) = changeForm { it.copy(avoidHills = avoid) }

    fun onAvoidStepsChange(avoid: Boolean) = changeForm { it.copy(avoidSteps = avoid) }

    fun choosePlace(place: Place) = changeStart(RouteStart(place.position, place.name))

    fun choosePoint(position: GeoPoint) = changeStart(RouteStart(position))

    suspend fun search() = whenIdle {
        val query = _state.value.query.trim()
        if (query.isEmpty()) return@whenIdle
        when (val result = gateway.findPlaces(query, language())) {
            is GatewayResult.Success -> _state.update { it.copy(places = result.value) }
            is GatewayResult.Failure -> _state.update { it.copy(places = emptyList(), error = result.reason) }
        }
    }

    suspend fun build() = build(variant = 0)

    /** Кольцо той же длины из той же точки, но в другую сторону. */
    suspend fun buildAnother() = build(variant = (_state.value.variant + 1) % (RouteRequest.MAX_VARIANT + 1))

    private suspend fun build(variant: Int) = whenIdle {
        val request = _state.value.request?.copy(variant = variant) ?: return@whenIdle
        when (val result = gateway.plan(request)) {
            is GatewayResult.Success -> _state.update { it.copy(route = result.value, variant = variant) }
            // Номер запоминаем и при неудаче, иначе «Другой вариант» повторял бы тот же неудачный запрос
            is GatewayResult.Failure -> _state.update { it.copy(variant = variant, error = result.reason) }
        }
    }

    // Старый маршрут начинается в другом месте, рядом с новой точкой он только запутал бы
    private fun changeStart(start: RouteStart) = changeForm { it.copy(start = start, places = emptyList(), route = null) }

    private fun changeForm(change: (RoutesState) -> RoutesState) {
        // Пока идёт запрос, форму не меняем: иначе ответ пришёл бы уже не к ней
        _state.update { if (it.isBusy) it else change(it).copy(error = null) }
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

    private companion object {
        const val MAX_DISTANCE_LENGTH = 10
    }
}
