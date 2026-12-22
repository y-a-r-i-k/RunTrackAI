package com.runtrack.domain.ai

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.WorkoutType

/**
 * Парсер без ИИ: понимает только шаблон «6x200 по 29, отдых 2 мин».
 * Нужен, чтобы тесты и демо работали без запущенной модели.
 */
class FakeWorkoutParser : WorkoutParser {

    override suspend fun parse(text: String): ParseResult {
        // matchEntire, а не find: лучше честно отказать, чем молча разобрать половину фразы
        val match = PATTERN.matchEntire(text.trim())
            ?: return ParseResult.Failure("Не удалось разобрать текст. Пример: 6x200 по 29, отдых 2 мин")

        val (reps, distance, timeFrom, timeTo, rest, restUnit) = match.destructured
        val firstTime = toSeconds(timeFrom)
        val secondTime = if (timeTo.isEmpty()) firstTime else toSeconds(timeTo)

        val segment = Segment(
            reps = reps.toInt(),
            distanceMeters = distance.toInt(),
            timeSecMin = minOf(firstTime, secondTime),
            timeSecMax = maxOf(firstTime, secondTime),
            restSec = when {
                rest.isEmpty() -> 0
                restUnit.startsWith("м", ignoreCase = true) -> rest.toInt() * 60
                else -> rest.toInt()
            },
        )
        return ParseResult.Success(workoutFromSegments(WorkoutType.INTERVALS, listOf(segment)))
    }

    /** «29» → 29, «3:30» → 210. */
    private fun toSeconds(time: String): Int {
        val parts = time.split(":").map(String::toInt)
        return if (parts.size == 2) parts[0] * 60 + parts[1] else parts[0]
    }

    private companion object {
        const val TIME = """[1-9]\d{0,2}(?::[0-5]\d)?"""

        // Собрано по частям, чтобы каждую группу можно было прочитать отдельно
        val PATTERN = Regex(
            """([1-9]\d?)\s*[xх×*]\s*""" +                                   // повторы и знак «x» (латиница или кириллица)
                """([1-9]\d{1,4})\s*м?\s+""" +                               // длина отрезка в метрах
                """по\s+($TIME)(?:\s*[-–]\s*($TIME))?\s*(?:секунд|сек|с)?""" + // время или диапазон времени
                """(?:\s*,?\s*отдых\s+(\d{1,3})\s*(минуты|минут|мин|м|секунд|сек|с)?)?\.?""", // отдых необязателен
            RegexOption.IGNORE_CASE,
        )
    }
}
