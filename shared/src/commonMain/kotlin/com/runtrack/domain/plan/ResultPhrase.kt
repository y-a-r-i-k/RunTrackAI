package com.runtrack.domain.plan

import com.runtrack.domain.ai.PhraseGrammar
import com.runtrack.domain.ai.normalizePhrase
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.totalDurationSec
import com.runtrack.error.AppError
import com.runtrack.error.SeriesExample
import com.runtrack.i18n.Language

/** Фраза о результате, дополненная из плана. */
sealed interface ResultPhrase {
    /** [hasRest] = false, если об отдыхе бегун ничего не сказал. */
    data class Ready(val text: String, val hasRest: Boolean) : ResultPhrase
    data class Problem(val reason: AppError) : ResultPhrase
}

private val SERIES_SIGN = Regex("""\d\s*[xх×*]\s*\d""")

/** Подсказка с числами из самого плана. */
fun WorkoutPlan.phraseExample(): SeriesExample {
    val first = series.first()
    return SeriesExample(
        reps = first.reps,
        distanceMeters = if (commonDistance() == null) first.distanceMeters else null,
        // Время для примера берём при темпе 5:00 на километр, чтобы оно подходило и к 200 м, и к 5 км
        timeSec = maxOf(1, first.distanceMeters * 300 / 1000),
    )
}

/**
 * Превращает «сделал 6 по 30» в «сделал 6x200: 30»: длину отрезка знает план.
 * Дальше фразу разбирает обычный WorkoutParser, поэтому правило работает с любой его реализацией.
 * Двоеточие вместо «по» подходит для всех языков.
 */
fun WorkoutPlan.completePhrase(text: String, language: Language): ResultPhrase {
    val candidates = PhraseGrammar.candidates(language)
    val typed = normalizePhrase(text)
    val hasRest = candidates.any { it.hasRest.containsMatchIn(typed) }
    // Как и парсер, понимаем не только язык интерфейса
    val grammar = candidates.firstOrNull { it.spokenDistance.containsMatchIn(typed) || it.shortSeries.containsMatchIn(typed) }
        ?: return ResultPhrase.Ready(typed, hasRest)

    val phrase = typed.replace(grammar.spokenDistance) { "${it.text("reps")}x${it.text("meters")}: " }
    if (SERIES_SIGN.containsMatchIn(phrase) || !grammar.shortSeries.containsMatchIn(phrase)) return ResultPhrase.Ready(phrase, hasRest)

    val distance = commonDistance() ?: return ResultPhrase.Problem(AppError.PlanDistanceNeeded(phraseExample()))
    // «6 по 200» это 6 отрезков по 200 метров, а не по 200 секунд
    if (grammar.distanceInsteadOfTime(distance).containsMatchIn(phrase)) {
        return ResultPhrase.Problem(AppError.PlanTimeNeeded(phraseExample()))
    }
    return ResultPhrase.Ready(phrase.replace(grammar.shortSeries) { completeSeries(it, distance) }, hasRest)
}

private fun WorkoutPlan.completeSeries(match: MatchResult, distance: Int): String {
    val planned = series.sumOf { it.reps }
    val done = match.text("done")
    val outOf = match.text("outOf")
    return when {
        done.isEmpty() -> "${planned}x$distance: "
        // «6 из 10», когда в плане 8: число не сходится, пусть парсер честно откажет
        outOf.isNotEmpty() && outOf.toInt() != planned -> match.value
        else -> "${done}x$distance: "
    }
}

private fun MatchResult.text(group: String): String = groups[group]?.value.orEmpty()

/** null, если в плане отрезки разной длины. */
private fun WorkoutPlan.commonDistance(): Int? = series.map { it.distanceMeters }.distinct().singleOrNull()

/** Привязывает разобранный результат к плану. null, если отрезков в нём нет и сравнивать нечего. */
fun Workout.withPlan(plan: WorkoutPlan, hasRest: Boolean): Workout? {
    if (segments.isEmpty()) return null
    if (hasRest) return copy(plan = plan)
    // Об отдыхе не сказали: считаем, что отдыхали по плану. Иначе время тренировки вышло бы заниженным
    val rested = segments.map { segment ->
        val planned = plan.series.firstOrNull { it.distanceMeters == segment.distanceMeters }
        segment.copy(restSec = planned?.restSec ?: segment.restSec)
    }
    return copy(plan = plan, segments = rested, durationSec = rested.totalDurationSec())
}
