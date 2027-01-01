package com.runtrack.domain.plan

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.runningSec
import com.runtrack.domain.model.totalDistanceMeters

// Как и вся статистика: сравнивает обычный код, поэтому каждое число можно проверить руками.

/** Насколько отрезок должен быть медленнее обычного, чтобы считать, что темп просел. */
private const val SLOWDOWN_PERCENT = 5

data class PlanComparison(
    val distances: List<DistanceComparison>,
    /** Отрезки такой длины, которой в плане не было. */
    val extra: List<Segment>,
)

/** План и факт для отрезков одной длины. */
data class DistanceComparison(
    val distanceMeters: Int,
    val planned: List<PlannedSeries>,
    val done: List<Segment>,
) {
    val plannedReps: Int get() = planned.sumOf { it.reps }
    val doneReps: Int get() = done.sumOf { it.reps }

    /** null, если таких отрезков не бегали. */
    val averageSec: Int? get() = if (done.isEmpty()) null else done.sumOf { it.runningSec() } / doneReps
    fun paceSec(unit: DistanceUnit): Long? =
        if (done.isEmpty()) null else unit.paceSec(done.sumOf { it.runningSec().toLong() }, done.totalDistanceMeters().toLong())

    /**
     * Время каждого повтора по порядку. Пусто, если бегун назвал только общее время:
     * «6 по 30» не значит, что все шесть были ровно по 30.
     */
    val repTimesSec: List<Int>
        get() = when {
            done.size == 1 -> done.single().repTimesSec
            // «4 по 29 и 2 по 32» уже показывает, как менялся темп
            done.all { it.repTimesSec.isNotEmpty() || it.timeSecMin == it.timeSecMax } ->
                done.flatMap { it.repTimesSec.ifEmpty { List(it.reps) { _ -> it.timeSecMin } } }
            else -> emptyList()
        }

    /**
     * Обычное время бегуна в этой тренировке: медиана, то есть середина списка, если упорядочить его по времени.
     * Среднее не подходит: один провальный отрезок сдвинул бы его и спрятал сам себя.
     */
    val usualSec: Int? get() = if (repTimesSec.isEmpty()) null else doubledMedian() / 2

    /** Номера повторов (с единицы), где темп просел. */
    val slowReps: List<Int>
        get() {
            if (repTimesSec.isEmpty()) return emptyList()
            // Сравниваем удвоенные числа, чтобы не терять половину секунды у медианы
            val limit = doubledMedian().toLong() * (100 + SLOWDOWN_PERCENT)
            return repTimesSec.mapIndexedNotNull { index, time -> (index + 1).takeIf { time * 200L > limit } }
        }

    private fun doubledMedian(): Int {
        val sorted = repTimesSec.sorted()
        return sorted[(sorted.size - 1) / 2] + sorted[sorted.size / 2]
    }
}

/** null, если тренировка записана без плана. */
fun Workout.comparePlan(): PlanComparison? {
    val plan = plan ?: return null
    // Сопоставляем по длине отрезка: по порядку нельзя, бегун мог что-то пропустить
    val plannedByDistance = plan.series.groupBy { it.distanceMeters }
    return PlanComparison(
        distances = plannedByDistance.map { (distance, planned) ->
            DistanceComparison(distance, planned, segments.filter { it.distanceMeters == distance })
        },
        extra = segments.filter { it.distanceMeters !in plannedByDistance },
    )
}
