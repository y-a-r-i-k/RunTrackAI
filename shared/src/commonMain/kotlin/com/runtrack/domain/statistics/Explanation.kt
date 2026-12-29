package com.runtrack.domain.statistics

import kotlinx.datetime.LocalDate

/**
 * Какое число статистики нажал бегун. monday указывает неделю, null значит весь период.
 * Храним указатель, а не готовое объяснение: если дневник обновится, расчёт покажет уже новые данные.
 */
sealed interface FigureRef {
    data class Distance(val monday: LocalDate? = null) : FigureRef
    data class Duration(val monday: LocalDate? = null) : FigureRef
    data class Pace(val monday: LocalDate? = null) : FigureRef
    data object DistanceChange : FigureRef
    data object PaceChange : FigureRef
}

/** Всё, из чего получено число: исходные тренировки и промежуточные итоги. Словами это описывает экран. */
sealed interface Explanation {
    data class Distance(val totals: Totals) : Explanation
    data class Duration(val totals: Totals) : Explanation
    data class Pace(val totals: Totals, val secPerKm: Long) : Explanation
    data class DistanceChange(val before: Totals, val now: Totals, val percent: Int) : Explanation
    data class PaceChange(
        val before: Pace,
        val now: Pace,
        /** Меньше нуля значит быстрее. */
        val secPerKm: Long,
    ) : Explanation
}

/** Ничего не пересчитывает, а берёт те же итоги, что и экран. null, если такого числа в статистике нет. */
fun TrainingStatistics.explain(figure: FigureRef): Explanation? = when (figure) {
    is FigureRef.Distance -> totalsFor(figure.monday)?.let(Explanation::Distance)
    is FigureRef.Duration -> totalsFor(figure.monday)?.let(Explanation::Duration)
    is FigureRef.Pace -> totalsFor(figure.monday)?.explainPace()
    FigureRef.DistanceChange -> trend.distancePercent?.let { Explanation.DistanceChange(previous, totals, it) }
    FigureRef.PaceChange -> {
        val before = previous.explainPace()
        val now = totals.explainPace()
        val change = trend.paceSecPerKm
        if (before == null || now == null || change == null) null else Explanation.PaceChange(before, now, change)
    }
}

private fun TrainingStatistics.totalsFor(monday: LocalDate?): Totals? =
    if (monday == null) totals else weeks.find { it.monday == monday }?.totals

private fun Totals.explainPace(): Explanation.Pace? = paceSecPerKm?.let { Explanation.Pace(this, it) }
