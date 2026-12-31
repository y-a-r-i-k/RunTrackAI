package com.runtrack.goals

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.error.AppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GoalsState(
    /** null, пока цели не загрузились: иначе экран предложил бы поставить цель, которая уже есть. */
    val goals: List<Goal>? = null,
    val error: AppError? = null,
    val isBusy: Boolean = false,
)

/** Логика целей. Устроена как DiaryController: не знает ни о Compose, ни о HTTP. */
class GoalsController(private val gateway: GoalGateway) {

    private val _state = MutableStateFlow(GoalsState())
    val state: StateFlow<GoalsState> = _state.asStateFlow()

    suspend fun refresh() {
        request({ gateway.loadGoals() }) { _, loaded -> loaded }
    }

    /** true, если сохранилось: тогда окно с целью можно закрыть. */
    suspend fun save(goal: Goal): Boolean =
        request({ gateway.save(goal) }) { goals, saved -> goals.filterNot { it.period == saved.period } + saved }

    suspend fun delete(period: GoalPeriod): Boolean =
        request({ gateway.delete(period) }) { goals, _ -> goals.filterNot { it.period == period } }

    fun dismissError() {
        _state.update { it.copy(error = null) }
    }

    /** Одновременно выполняется только один запрос: двойное нажатие не отправит его дважды. */
    private suspend fun <T> request(send: suspend () -> GatewayResult<T>, change: (List<Goal>, T) -> List<Goal>): Boolean {
        if (_state.value.isBusy) return false
        _state.update { it.copy(isBusy = true, error = null) }
        try {
            return when (val result = send()) {
                is GatewayResult.Success -> {
                    _state.update { it.copy(goals = change(it.goals.orEmpty(), result.value)) }
                    true
                }
                is GatewayResult.Failure -> {
                    _state.update { it.copy(error = result.reason) }
                    false
                }
            }
        } finally {
            _state.update { it.copy(isBusy = false) }
        }
    }
}
