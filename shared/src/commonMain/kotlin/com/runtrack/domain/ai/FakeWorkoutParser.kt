package com.runtrack.domain.ai

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlin.math.abs
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn

/**
 * Парсер без ИИ: работает по шаблонам и не требует запущенной модели.
 * Понимает серии («6x200 по 29, отдых 2 мин», «4x200 по 29, 29, 30, 33») и обычные пробежки («вчера 10 км за 55 минут, тяжело»).
 * Слова каждого языка лежат в [PhraseWords], правила здесь общие.
 *
 * Незнакомые слова он пропускает, а незнакомое число считает ошибкой:
 * лучше честно отказать, чем молча потерять часть тренировки.
 */
class FakeWorkoutParser(
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZoneContext.System.currentTimeZone()) },
) : WorkoutParser {

    override suspend fun parse(text: String, language: Language): ParseResult {
        val phrase = normalizePhrase(text)
        val candidates = PhraseGrammar.candidates(language)
        // «Yesterday 10 km» поймёт и французский словарь, но слово «yesterday» молча пропустит, поэтому день ищем по всем сразу
        val date = candidates.firstNotNullOfOrNull { findDate(phrase, it) } ?: today()
        val results = candidates.map { parse(phrase, date, it) }
        // Пишут не всегда на языке интерфейса. Если не подошёл ни один, причину называем по первому, то есть по выбранному
        return results.firstOrNull { it is ParseResult.Success }
            ?: results.firstOrNull { it is ParseResult.Failure && it.reason != AppError.PhraseNotUnderstood }
            ?: results.first()
    }

    private fun parse(phrase: String, date: LocalDate, grammar: PhraseGrammar): ParseResult =
        try {
            parseIntervals(phrase, date, grammar) ?: parseRun(phrase, date, grammar)
        } catch (_: IllegalArgumentException) {
            // Фраза понятна, но числа не прошли проверку в модели, например «99x99999 по 29»
            ParseResult.Failure(AppError.NumbersTooBig)
        }

    /** null, если серий во фразе нет. */
    private fun parseIntervals(phrase: String, date: LocalDate, grammar: PhraseGrammar): ParseResult? {
        val matches = grammar.intervals.findAll(phrase).toList()
        if (matches.isEmpty()) return null
        unknownNumber(grammar.intervals.replace(phrase, " "))?.let { return it }

        matches.firstNotNullOfOrNull(::wrongTimesCount)?.let { return it }

        val segments = matches.map { toSegment(it, grammar) ?: return ParseResult.Failure(AppError.RestNotInTime) }
        val paces = segments.flatMap { listOf(it.timeSecMin, it.timeSecMax).map { time -> time * 1000L / it.distanceMeters } }
        if (paces.any { it !in FASTEST_SPRINT..SLOWEST_PACE }) {
            // Например, «6x1000 по 4»: имелись в виду минуты, а получились секунды
            return ParseResult.Failure(AppError.ImplausiblePace)
        }
        val type = findType(phrase, grammar) ?: WorkoutType.INTERVALS
        return ParseResult.Success(workoutFromSegments(type, segments, findFeeling(phrase, grammar), date))
    }

    private fun parseRun(phrase: String, date: LocalDate, grammar: PhraseGrammar): ParseResult {
        // Найденное вырезаем, чтобы в конце увидеть, не осталось ли непонятных чисел.
        // Темп ищем первым: «5:30/км» похоже и на время, и на дистанцию
        val (pace, withoutPace) = phrase.cut(grammar.pace) {
            RunPace(clockToSeconds(PhraseGrammar.clock.find(it.value)?.value.orEmpty()), grammar.paceUnit(it.value))
        }
        val (time, withoutTime) = withoutPace.cutTime(grammar)
        val (distance, rest) = withoutTime.cutDistance(grammar)

        if (distance == null || (time == null && pace == null)) return ParseResult.Failure(AppError.PhraseNotUnderstood)
        unknownNumber(rest)?.let { return it }

        val meters = distance.meters
        // «6 миль по 8:30»: темп без единиц относится к тому же, в чём названа дистанция
        val durationByPace = pace?.let { (pace.unit ?: distance.unit).durationSec(pace.seconds, meters) }
        val durationSec = time?.toSeconds(meters) ?: durationByPace ?: return ParseResult.Failure(AppError.PhraseNotUnderstood)

        if (!isPlausible(durationSec, meters)) return ParseResult.Failure(AppError.ImplausiblePace)
        if (durationByPace != null && abs(durationSec - durationByPace) * 20L > durationByPace) {
            // Допускаем 5 %: темп обычно называют округлённо
            return ParseResult.Failure(AppError.TimeAndPaceDiffer)
        }
        return ParseResult.Success(
            Workout(
                id = Uuid.random().toString(),
                date = date,
                type = findType(phrase, grammar) ?: WorkoutType.EASY,
                distanceMeters = meters,
                durationSec = durationSec,
                feeling = findFeeling(phrase, grammar),
            ),
        )
    }

    /** Если перечислены времена, их должно быть столько же, сколько повторов: иначе какой-то повтор потерян. */
    private fun wrongTimesCount(match: MatchResult): ParseResult.Failure? {
        val reps = match.number("reps")
        val times = match.listedTimes()
        return if (times.isEmpty() || times.size == reps) {
            null
        } else {
            ParseResult.Failure(AppError.RepTimesMismatch(reps, times.size))
        }
    }

    /** «29, 30, 33» → [29, 30, 33]. Пусто, если времена не перечислены по одному. */
    private fun MatchResult.listedTimes(): List<Int> {
        val others = PhraseGrammar.timeValue.findAll(text("others")).map { clockToSeconds(it.value) }.toList()
        return if (others.isEmpty()) others else listOf(clockToSeconds(text("time"))) + others
    }

    /** null, если отдых указан метрами («отдых 200 м»): сколько он длился, мы не знаем. */
    private fun toSegment(match: MatchResult, grammar: PhraseGrammar): Segment? {
        val times = match.listedTimes()
        // «По 4 мин» это минуты, а в «по 3:30 мин» они уже отделены двоеточием
        val inMinutes = match.text("minutes").isNotEmpty()
        fun seconds(time: String) = clockToSeconds(time) * (if (inMinutes && ':' !in time) 60 else 1)

        val firstTime = seconds(match.text("time"))
        val secondTime = match.text("timeTo").let { if (it.isEmpty()) firstTime else seconds(it) }
        val rest = match.text("rest") + match.text("restBefore")

        return Segment(
            reps = match.number("reps"),
            distanceMeters = match.numberOrNull("km")?.let { it * 1000 }
                ?: match.numberOrNull("miles")?.let { DistanceUnit.MILES.toMeters(it * 1000L).toInt() }
                ?: match.number("meters"),
            timeSecMin = times.minOrNull() ?: minOf(firstTime, secondTime),
            timeSecMax = times.maxOrNull() ?: maxOf(firstTime, secondTime),
            restSec = if (rest.isEmpty()) {
                0
            } else {
                restToSeconds(rest, unit = match.text("restUnit") + match.text("restUnitBefore"), grammar) ?: return null
            },
            repTimesSec = times,
        )
    }

    private fun restToSeconds(rest: String, unit: String, grammar: PhraseGrammar): Int? = when {
        ':' in rest -> clockToSeconds(rest)
        grammar.isMinute(unit) -> rest.toInt() * 60
        // Одна буква «м» это и метры, и минуты. Большое число похоже на метры
        grammar.isMeter(unit) -> if (unit.length == 1 && rest.toInt() <= MAX_REST_MINUTES) rest.toInt() * 60 else null
        else -> rest.toInt()
    }

    private fun findDate(phrase: String, grammar: PhraseGrammar): LocalDate? = when {
        phrase.contains(grammar.dayBeforeYesterday) -> today().minus(2, DateTimeUnit.DAY)
        phrase.contains(grammar.yesterday) -> today().minus(1, DateTimeUnit.DAY)
        else -> null
    }

    private fun findType(phrase: String, grammar: PhraseGrammar): WorkoutType? = when {
        phrase.contains(grammar.long) -> WorkoutType.LONG
        phrase.contains(grammar.tempo) -> WorkoutType.TEMPO
        phrase.contains(grammar.race) -> WorkoutType.RACE
        phrase.contains(grammar.interval) -> WorkoutType.INTERVALS
        else -> null
    }

    private fun findFeeling(phrase: String, grammar: PhraseGrammar): Int? {
        val match = grammar.feeling.find(phrase) ?: return null
        val isVery = match.text("very").isNotEmpty()
        return when {
            // «Не тяжело» может значить и «нормально», и «легко». Не угадываем
            match.text("not").isNotEmpty() -> null
            match.text("normal").isNotEmpty() -> 3
            match.text("hard").isNotEmpty() -> if (isVery) 1 else 2
            else -> if (isVery) 5 else 4
        }
    }

    private fun unknownNumber(rest: String): ParseResult.Failure? =
        PhraseGrammar.number.find(rest)?.let { ParseResult.Failure(AppError.UnknownNumber(it.value)) }

    /** Время пробежки. [clock] не пусто, если его записали через двоеточие и единицы ещё нужно угадать. */
    private class RunTime(private val seconds: Int, private val clock: String = "") {
        fun toSeconds(meters: Int): Int {
            // «10 км за 1:05» это час и пять минут, а не 65 секунд: понять это помогает темп
            val asHours = seconds * 60
            val isHours = clock.count { it == ':' } == 1 && !isPlausible(seconds, meters) && isPlausible(asHours, meters)
            return if (isHours) asHours else seconds
        }
    }

    private class RunPace(val seconds: Int, val unit: DistanceUnit?)

    private class RunDistance(val meters: Int, val unit: DistanceUnit)

    private fun String.cutTime(grammar: PhraseGrammar): Pair<RunTime?, String> = cutFirst(
        // «Полтора часа» и «полчаса» раньше «часа», иначе «half an hour» стало бы часом
        { cut(grammar.oneAndHalfHours) { RunTime(90 * 60) } },
        { cut(grammar.halfHour) { RunTime(30 * 60) } },
        {
            cut(grammar.hours) {
                val minutes = it.numberOrNull("minutes") ?: it.numberOrNull("minutesAfterHour")
                    ?: if (it.text("half").isEmpty()) 0 else 30
                // «Час» без числа значит один
                RunTime((it.numberOrNull("hours") ?: 1) * 3600 + minutes * 60 + (it.numberOrNull("seconds") ?: 0))
            }
        },
        { cut(grammar.minutes) { RunTime(it.number("minutes") * 60 + (it.numberOrNull("seconds") ?: 0)) } },
        { cut(PhraseGrammar.clock) { RunTime(clockToSeconds(it.value), clock = it.value) } },
    )

    private fun String.cutDistance(grammar: PhraseGrammar): Pair<RunDistance?, String> = cutFirst(
        // «10,5 км» собираем из целых чисел: дробные в компьютере неточны
        { cut(grammar.kilometers) { it.toDistance(DistanceUnit.KILOMETERS) } },
        { cut(grammar.miles) { it.toDistance(DistanceUnit.MILES) } },
        { cut(grammar.meters) { RunDistance(it.number("whole"), DistanceUnit.KILOMETERS) } },
    )

    private fun MatchResult.toDistance(unit: DistanceUnit): RunDistance {
        val thousandths = number("whole") * 1000L + text("fraction").padEnd(3, '0').toInt()
        return RunDistance(unit.toMeters(thousandths).toInt(), unit)
    }

    /** Находит шаблон, превращает его в значение и убирает из фразы. */
    private fun <T : Any> String.cut(pattern: Regex, toValue: (MatchResult) -> T): Pair<T?, String> {
        val match = pattern.find(this) ?: return null to this
        return toValue(match) to replaceRange(match.range, " ")
    }

    private fun <T : Any> String.cutFirst(vararg attempts: () -> Pair<T?, String>): Pair<T?, String> =
        attempts.firstNotNullOfOrNull { attempt -> attempt().takeIf { it.first != null } } ?: (null to this)

    /** Пустая строка, если этой части во фразе нет. */
    private fun MatchResult.text(group: String): String = groups[group]?.value.orEmpty()
    private fun MatchResult.numberOrNull(group: String): Int? = text(group).toIntOrNull()
    private fun MatchResult.number(group: String): Int = text(group).toInt()

    private companion object {
        /** Секунды на километр. Быстрее мировых рекордов не бегают, а медленнее 30:00 уже прогулка. */
        const val FASTEST_PACE = 120L
        const val SLOWEST_PACE = 1800L

        /** На коротких отрезках бегут быстрее, рекорд на 100 м это 96 секунд на километр. */
        const val FASTEST_SPRINT = 80L

        /** Больше «м» после отдыха похоже на метры, а не на минуты. */
        const val MAX_REST_MINUTES = 15

        /** «29» → 29, «3:30» → 210, «1:05:00» → 3900. */
        fun clockToSeconds(time: String): Int = time.split(":").fold(0) { total, part -> total * 60 + part.toInt() }

        fun isPlausible(durationSec: Int, meters: Int): Boolean =
            meters > 0 && durationSec * 1000L / meters in FASTEST_PACE..SLOWEST_PACE
    }
}
