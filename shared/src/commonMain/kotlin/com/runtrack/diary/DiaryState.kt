package com.runtrack.diary

import com.runtrack.domain.model.Workout
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.error.AppError

/** Всё, что видно на экране дневника. Экран только рисует это состояние и сам ничего не решает. */
data class DiaryState(
    val workouts: List<Workout> = emptyList(),
    val text: String = "",
    /** Тренировка, которую сейчас проверяют или правят. null, если такой нет. */
    val draft: WorkoutForm? = null,
    /** План, результат которого сейчас записывают. null, если фраза ни к какому плану не относится. */
    val plan: WorkoutPlan? = null,
    val error: AppError? = null,
    /** Идёт запрос: кнопки выключены, чтобы двойное нажатие не отправило его дважды. */
    val isBusy: Boolean = false,
)
