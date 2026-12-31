package com.runtrack.goals

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod

/** Порт к серверу для целей. */
interface GoalGateway {
    suspend fun loadGoals(): GatewayResult<List<Goal>>

    /** Ставит цель. Прежняя на тот же срок заменяется. */
    suspend fun save(goal: Goal): GatewayResult<Goal>

    suspend fun delete(period: GoalPeriod): GatewayResult<Unit>
}
