package com.runtrack.domain.analysis

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.plan.DistanceComparison
import com.runtrack.domain.plan.PlanComparison
import com.runtrack.domain.plan.comparePlan
import com.runtrack.domain.statistics.Totals
import com.runtrack.domain.statistics.Trend
import com.runtrack.domain.statistics.WorkoutComparison
import com.runtrack.domain.statistics.compareWorkouts
import com.runtrack.domain.statistics.trend
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** За сколько дней до пробежки берём обычный темп бегуна. */
internal const val USUAL_PACE_DAYS = 28

/**
 * Всё, что ИИ узнает о тренировке или неделе. Числа уже посчитаны обычным кодом, ИИ только объясняет их словами.
 * Ни почты, ни имени, ни места пробежки здесь нет: для объяснения они не нужны.
 */
sealed interface TrainingFacts {
    val unit: DistanceUnit

    data class OneWorkout(
        val workout: Workout,
        override val unit: DistanceUnit,
        /** Отрезки одной длины вместе: по ним видно, где просел темп. */
        val repeats: List<DistanceComparison>,
        /** null, если бежали без плана. */
        val plan: PlanComparison?,
        /** Такая же тренировка раньше. null, если её не было. */
        val sameBefore: WorkoutComparison?,
        /** Средний темп за [USUAL_PACE_DAYS] дней до этой пробежки. null, если сравнивать не с чем. */
        val usualPaceSec: Long?,
    ) : TrainingFacts

    data class Week(
        val totals: Totals,
        /** Прошлая неделя. Если эта ещё идёт, то только те же дни, иначе сравнение было бы нечестным. */
        val previous: Totals,
        val trend: Trend,
        val isFinished: Boolean,
    ) : TrainingFacts {
        override val unit: DistanceUnit get() = totals.unit
    }
}

/** [diary] весь дневник: по нему ищем такую же тренировку и обычный темп. */
fun workoutFacts(workout: Workout, diary: List<Workout>, unit: DistanceUnit): TrainingFacts.OneWorkout {
    val before = workout.date.minus(USUAL_PACE_DAYS, DateTimeUnit.DAY)..workout.date.minus(1, DateTimeUnit.DAY)
    return TrainingFacts.OneWorkout(
        workout = workout,
        unit = unit,
        repeats = workout.segments.groupBy(Segment::distanceMeters).map { (distance, done) -> DistanceComparison(distance, emptyList(), done) },
        plan = workout.comparePlan(),
        // Будущие тренировки отсекает дата: объяснение старой записи не должно ссылаться на более новые
        sameBefore = compareWorkouts(diary, today = workout.date).find { it.now.id == workout.id },
        // В темп интервальной тренировки входит отдых, с обычным его сравнивать нельзя
        usualPaceSec = if (workout.type == WorkoutType.INTERVALS) null else Totals(before, diary.filter { it.date in before }, unit).paceSec,
    )
}

/** null, если на этой неделе ещё не бегали. [today] присылает телефон: на сервере может быть уже другой день. */
fun weekFacts(day: LocalDate, today: LocalDate, diary: List<Workout>, unit: DistanceUnit): TrainingFacts.Week? {
    val monday = day.minus(day.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
    val sunday = monday.plus(6, DateTimeUnit.DAY)
    val dates = monday..minOf(sunday, today)
    val previousDates = dates.start.minus(1, DateTimeUnit.WEEK)..dates.endInclusive.minus(1, DateTimeUnit.WEEK)

    val totals = Totals(dates, diary.filter { it.date in dates }, unit)
    if (totals.workoutCount == 0) return null
    val previous = Totals(previousDates, diary.filter { it.date in previousDates }, unit)
    return TrainingFacts.Week(totals, previous, trend(previous, totals), isFinished = today >= sunday)
}
