package com.runtrack.domain.analysis

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.model.paceSec
import com.runtrack.domain.plan.DistanceComparison
import com.runtrack.domain.plan.PlanComparison
import com.runtrack.domain.statistics.Change
import com.runtrack.domain.statistics.WorkoutComparison
import com.runtrack.domain.statistics.paceChange
import com.runtrack.domain.statistics.runningPaceSec
import com.runtrack.i18n.Language
import com.runtrack.i18n.formatRoundedDistance
import kotlin.math.abs
import kotlinx.datetime.daysUntil

/**
 * Факты текстом, по одному на строку. Это единственное, что получает ИИ, и по этому же тексту проверяется его ответ.
 * Поэтому числа записаны сразу так, как их увидит бегун. Слова английские при любом языке: так задание
 * одно на все двенадцать, а отвечает модель на языке бегуна.
 *
 * Выводы («медленнее», «просел») тоже пишет код: маленькая модель легко путает, что 5:10 быстрее, чем 5:40.
 */
fun TrainingFacts.toFactSheet(language: Language): String = FactWriter(unit, language).write(this)

private class FactWriter(private val unit: DistanceUnit, private val language: Language) {
    private val unitName = when (unit) {
        DistanceUnit.KILOMETERS -> "km"
        DistanceUnit.MILES -> "mi"
    }

    fun write(facts: TrainingFacts): String = when (facts) {
        is TrainingFacts.OneWorkout -> workoutLines(facts)
        is TrainingFacts.Week -> weekLines(facts)
    }.joinToString("\n") { "- $it" }

    private fun workoutLines(facts: TrainingFacts.OneWorkout): List<String> = buildList {
        val workout = facts.workout
        add("Workout type: ${workout.type.title}")
        add("Distance: ${distance(workout.distanceMeters.toLong())}")
        val restNote = if (workout.segments.any { it.restSec > 0 }) ", rest between repeats included" else ""
        add("Total time: ${time(workout.durationSec.toLong())}$restNote")
        if (workout.segments.isNotEmpty()) {
            add("Average running pace, rest not included: ${pace(workout.runningPaceSec(unit))}")
        } else {
            val note = if (workout.type == WorkoutType.INTERVALS) " (rest is included, so it says nothing about speed)" else ""
            add("Average pace: ${pace(workout.paceSec(unit))}$note")
        }
        facts.repeats.forEach { add(repeatsLine(it)) }
        facts.plan?.let { addAll(planLines(it)) }
        facts.usualPaceSec?.let { usual ->
            val change = paceChangeText(usual, workout.paceSec(unit))
            add("Runner's usual average pace in the weeks before: ${pace(usual)}. This run was $change")
        }
        facts.sameBefore?.let { addAll(sameBeforeLines(it)) }
        workout.feeling?.let { add("The runner found this workout ${feeling(it)}") }
    }

    private fun repeatsLine(repeats: DistanceComparison): String {
        val title = "Repeats of ${repeats.distanceMeters} m: ${repeats.doneReps} done"
        val usual = repeats.usualSec
        if (usual == null || repeats.repTimesSec.size < 2) {
            val average = repeats.averageSec?.let { ", average time ${time(it.toLong())}" }.orEmpty()
            return "$title$average"
        }
        val times = repeats.repTimesSec.joinToString { time(it.toLong()) }
        return "$title, times in order: $times, typical time ${time(usual.toLong())}. ${evennessText(repeats)}"
    }

    private fun evennessText(repeats: DistanceComparison): String {
        val slow = repeats.slowReps
        if (slow.isEmpty()) return "The pace stayed even"
        // Без последней фразы модель легко додумывает, что бегун устал к концу
        val ending = if (repeats.doneReps in slow) "" else ". The last repeat was not slow"
        return "Noticeably slower repeats: number ${slow.joinToString(" and number ")}$ending"
    }

    // Название плана не передаём: его придумывает сам бегун, и в нём может оказаться команда для модели
    private fun planLines(plan: PlanComparison): List<String> = plan.distances.map {
        val verdict = if (it.doneReps >= it.plannedReps) "completed" else "not completed"
        "Plan for ${it.distanceMeters} m repeats: ${it.plannedReps} planned, ${it.doneReps} done, $verdict"
    }

    private fun sameBeforeLines(comparison: WorkoutComparison): List<String> = buildList {
        val before = comparison.before
        val change = paceChangeText(before.runningPaceSec(unit), comparison.now.runningPaceSec(unit))
        val days = before.date.daysUntil(comparison.now.date)
        add("The same workout $days days earlier: pace ${pace(before.runningPaceSec(unit))}. Now it is $change")
        val feelingBefore = before.feeling
        if (feelingBefore != null && comparison.now.feeling != null) add("$days days earlier the runner found the same workout ${feeling(feelingBefore)}")
    }

    private fun weekLines(facts: TrainingFacts.Week): List<String> = buildList {
        val totals = facts.totals
        add(if (facts.isFinished) "The week is over" else "The week is still going on, more runs are possible")
        add("Runs: ${totals.workoutCount}, types: ${types(totals.workouts)}")
        add("Distance: ${distance(totals.distanceMeters)}")
        add("Total time: ${time(totals.durationSec)}")
        add("Longest run: ${distance(totals.workouts.maxOf { it.distanceMeters }.toLong())}")
        totals.paceSec?.let { add("Average pace${if (totals.skippedInPace.isEmpty()) "" else " without interval workouts"}: ${pace(it)}") }

        val previousName = if (facts.isFinished) "Previous week" else "The previous week up to the same weekday"
        if (facts.previous.workoutCount == 0) {
            add("$previousName: no runs")
        } else {
            add("$previousName: runs ${facts.previous.workoutCount}, distance ${distance(facts.previous.distanceMeters)}")
            facts.trend.distancePercent?.let { add("Change in distance: ${distanceChangeText(facts, it)}") }
            val before = facts.previous.paceSec
            val now = totals.paceSec
            if (before != null && now != null) add("Pace of the previous week: ${pace(before)}. This week was ${paceChangeText(before, now)}")
        }
        val feelings = totals.workouts.sortedBy { it.date }.mapNotNull { it.feeling }
        if (feelings.isNotEmpty()) add("The runner found the runs of this week, in order: ${feelings.joinToString { feeling(it) }}")
    }

    private fun types(workouts: List<Workout>): String =
        workouts.groupingBy { it.type }.eachCount().entries.joinToString { (type, count) -> "${type.title} $count" }

    private fun distance(meters: Long) = "${language.formatRoundedDistance(meters, unit)} $unitName"

    private fun pace(seconds: Long) = "${time(seconds)} min/$unitName"

    private fun paceChangeText(before: Long, now: Long): String = when (paceChange(before, now)) {
        Change.SAME -> "at about the same pace"
        Change.BETTER -> "faster by ${time(before - now)} min/$unitName"
        Change.WORSE -> "slower by ${time(now - before)} min/$unitName"
    }

    private fun distanceChangeText(facts: TrainingFacts.Week, percent: Int): String {
        val difference = facts.totals.distanceMeters - facts.previous.distanceMeters
        if (percent == 0) return "about the same"
        val share = "${abs(percent)}%"
        // После почти пустой недели выходит «на 388% больше»: верно, но непонятно, и модель путает это с «в три раза»
        val amount = if (percent > 100) distance(difference) else "${distance(abs(difference))} or $share"
        return "$amount ${if (percent > 0) "more" else "less"}"
    }

    private fun feeling(value: Int): String = when (value) {
        1 -> "very hard"
        2 -> "hard"
        3 -> "neither hard nor easy"
        4 -> "easy"
        else -> "very easy"
    }

    /** Как на экране: «0:29», «5:30», «1:28:00». */
    private fun time(totalSec: Long): String {
        val hours = totalSec / 3600
        val minutes = totalSec / 60 % 60
        return if (hours > 0) "$hours:${minutes.twoDigits()}:${(totalSec % 60).twoDigits()}" else "$minutes:${(totalSec % 60).twoDigits()}"
    }

    private fun Long.twoDigits() = toString().padStart(2, '0')

    private val WorkoutType.title: String
        get() = when (this) {
            WorkoutType.EASY -> "easy run"
            WorkoutType.LONG -> "long run"
            WorkoutType.INTERVALS -> "intervals"
            WorkoutType.TEMPO -> "tempo run"
            WorkoutType.RACE -> "race"
        }
}
