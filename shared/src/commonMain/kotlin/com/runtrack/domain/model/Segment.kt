package com.runtrack.domain.model

import kotlinx.serialization.Serializable

private const val SECONDS_PER_DAY = 86_400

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
    /** Время каждого повтора по порядку. Пусто, если бегун назвал только общее «по 30». */
    val repTimesSec: List<Int> = emptyList(),
) {
    init {
        // Верхние границы отсекают мусор и не дают суммам в WorkoutMetrics переполнить Int
        require(reps in 1..200) { "Число повторов должно быть от 1 до 200" }
        require(distanceMeters in 1..200_000) { "Длина отрезка должна быть от 1 м до 200 км" }
        require(timeSecMin in 1..timeSecMax) { "Неверный диапазон времени отрезка" }
        require(timeSecMax <= SECONDS_PER_DAY) { "Отрезок не может длиться больше суток" }
        require(restSec in 0..SECONDS_PER_DAY) { "Отдых должен быть от 0 секунд до суток" }
        // Иначе диапазон говорил бы одно, а времена повторов другое
        require(repTimesSec.isEmpty() || repTimesSec.size == reps) { "Время нужно указать для каждого повтора" }
        require(repTimesSec.isEmpty() || (repTimesSec.min() == timeSecMin && repTimesSec.max() == timeSecMax)) {
            "Время повторов не совпадает с диапазоном"
        }
    }
}
