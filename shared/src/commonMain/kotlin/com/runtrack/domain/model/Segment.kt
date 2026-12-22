package com.runtrack.domain.model

import kotlinx.serialization.Serializable

/**
 * Серия одинаковых отрезков. «6x200 по 28-29, отдых 2 мин» — это один Segment.
 * Время хранится диапазоном, потому что отрезки в серии редко пробегают секунда в секунду.
 */
@Serializable
data class Segment(
    val reps: Int,
    val distanceMeters: Int,
    val timeSecMin: Int,
    val timeSecMax: Int,
    val restSec: Int = 0,
) {
    init {
        require(reps > 0) { "Число повторов должно быть больше нуля" }
        require(distanceMeters > 0) { "Длина отрезка должна быть больше нуля" }
        require(timeSecMin in 1..timeSecMax) { "Неверный диапазон времени отрезка" }
        require(restSec >= 0) { "Отдых не может быть отрицательным" }
    }
}
