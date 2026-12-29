package com.runtrack.diary

import com.runtrack.domain.model.Workout

/** Всё, что видно на экране дневника. Экран только рисует это состояние и сам ничего не решает. */
data class DiaryState(
    val workouts: List<Workout> = emptyList(),
    val text: String = "",
    /** Тренировка, которую сейчас проверяют или правят. null, если такой нет. */
    val draft: WorkoutForm? = null,
    val error: String? = null,
    /** Идёт запрос: кнопки выключены, чтобы двойное нажатие не отправило его дважды. */
    val isBusy: Boolean = false,
)
