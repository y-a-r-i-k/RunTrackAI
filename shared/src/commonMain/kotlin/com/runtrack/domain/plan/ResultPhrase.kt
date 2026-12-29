package com.runtrack.domain.plan

import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.totalDurationSec

/** Фраза о результате, дополненная из плана. */
sealed interface ResultPhrase {
    /** [hasRest] = false, если об отдыхе бегун ничего не сказал. */
    data class Ready(val text: String, val hasRest: Boolean) : ResultPhrase
    data class Problem(val reason: String) : ResultPhrase
}

// «6 по 200 за 30»: длина названа, но без знака «x»
private val SPOKEN_DISTANCE = Regex("""(?<!\d)(\d{1,2})\s+по\s+(\d{2,5})(?:\s*(?:метров|м))?\s*,?\s+(?:по|за)\s+""")

// «6 по», «6 из 8 по», «6 раз по», «6: », «все по»
private val SHORT_SERIES = Regex(
    """(?<![\d:.,а-я])(?:([1-9]\d?)(?:\s+из\s+(\d{1,3}))?|все)(?:\s+(?:раза|раз|повтор[а-я]*|отрезк[а-я]*))?(?:\s+по|:)\s+""",
)
private val SERIES_SIGN = Regex("""\d\s*[xх×*]\s*\d""")

/** Подсказка с числами из самого плана. */
fun WorkoutPlan.phraseExample(): String {
    val first = series.first()
    // Время для примера берём при темпе 5:00 на километр, чтобы оно подходило и к 200 м, и к 5 км
    val seconds = maxOf(1, first.distanceMeters * 300 / 1000)
    val time = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    val length = if (commonDistance() == null) "x${first.distanceMeters}" else ""
    return "Например: ${first.reps}$length по $time"
}

/**
 * Превращает «сделал 6 по 30» в «сделал 6x200 по 30»: длину отрезка знает план.
 * Дальше фразу разбирает обычный WorkoutParser, поэтому правило работает с любой его реализацией.
 */
fun WorkoutPlan.completePhrase(text: String): ResultPhrase {
    val phrase = text.lowercase().replace('ё', 'е').replace(SPOKEN_DISTANCE, "$1x$2 по ")
    val completed = when {
        SERIES_SIGN.containsMatchIn(phrase) || !SHORT_SERIES.containsMatchIn(phrase) -> phrase
        else -> {
            val distance = commonDistance()
                ?: return ResultPhrase.Problem("В плане отрезки разной длины, укажите её. ${phraseExample()}")
            // «6 по 200» это 6 отрезков по 200 метров, а не по 200 секунд
            if (Regex("""(?:по|:)\s+$distance(?![\d:])""").containsMatchIn(phrase)) {
                return ResultPhrase.Problem("Добавьте время отрезка. ${phraseExample()}")
            }
            phrase.replace(SHORT_SERIES) { match -> completeSeries(match, distance) }
        }
    }
    return ResultPhrase.Ready(completed, hasRest = "отдых" in phrase)
}

private fun WorkoutPlan.completeSeries(match: MatchResult, distance: Int): String {
    val planned = series.sumOf { it.reps }
    val (done, outOf) = match.destructured
    return when {
        done.isEmpty() -> "${planned}x$distance по "
        // «6 из 10», когда в плане 8: число не сходится, пусть парсер честно откажет
        outOf.isNotEmpty() && outOf.toInt() != planned -> match.value
        else -> "${done}x$distance по "
    }
}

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
