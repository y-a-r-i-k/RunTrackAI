package com.runtrack.week

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.week.PlannedWorkout
import kotlinx.datetime.LocalDate

/** Порт к серверу для плана на неделю. */
interface WeekPlanGateway {
    /** План недели, в которую попадает [date], в порядке добавления. */
    suspend fun loadWeek(date: LocalDate): GatewayResult<List<PlannedWorkout>>

    /** Добавляет тренировку в план или заменяет ту, у которой такой же id. */
    suspend fun save(workout: PlannedWorkout): GatewayResult<PlannedWorkout>

    suspend fun delete(id: String): GatewayResult<Unit>
}
