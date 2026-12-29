package com.runtrack.domain.ai

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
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
 *
 * Незнакомые слова он пропускает, а незнакомое число считает ошибкой:
 * лучше честно отказать, чем молча потерять часть тренировки.
 */
class FakeWorkoutParser(
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZoneContext.System.currentTimeZone()) },
) : WorkoutParser {

    override suspend fun parse(text: String): ParseResult {
        val phrase = text.lowercase().replace('ё', 'е')
        return try {
            parseIntervals(phrase) ?: parseRun(phrase)
        } catch (_: IllegalArgumentException) {
            // Фраза понятна, но числа не прошли проверку в модели, например «99x99999 по 29»
            ParseResult.Failure("Слишком большие числа. Проверьте дистанцию и время")
        }
    }

    /** null, если серий во фразе нет. */
    private fun parseIntervals(phrase: String): ParseResult? {
        val matches = INTERVALS.findAll(phrase).toList()
        if (matches.isEmpty()) return null
        unknownNumber(INTERVALS.replace(phrase, " "))?.let { return it }

        matches.firstNotNullOfOrNull(::wrongTimesCount)?.let { return it }

        val segments = matches.map { toSegment(it) ?: return ParseResult.Failure("Укажите отдых временем, например: отдых 2 мин") }
        val type = findType(phrase) ?: WorkoutType.INTERVALS
        return ParseResult.Success(workoutFromSegments(type, segments, findFeeling(phrase), findDate(phrase)))
    }

    private fun parseRun(phrase: String): ParseResult {
        // Найденное вырезаем, чтобы в конце увидеть, не осталось ли непонятных чисел.
        // Темп ищем первым: «5:30/км» похоже и на время, и на дистанцию
        val (pace, withoutPace) = phrase.cut(PACE)
        val (time, withoutTime) = withoutPace.cutFirstOf(HOURS, MINUTES, HALF_HOUR, CLOCK)
        val (distance, rest) = withoutTime.cutFirstOf(KILOMETERS, METERS)

        if (distance == null || (time == null && pace == null)) return ParseResult.Failure(HELP)
        unknownNumber(rest)?.let { return it }

        val meters = distance.toMeters()
        val paceSec = pace?.let { clockToSeconds(CLOCK.find(it.value)?.value ?: return ParseResult.Failure(HELP)) }
        val durationByPace = paceSec?.let { (it.toLong() * meters / 1000).toInt() }
        val durationSec = time?.toSeconds(meters) ?: durationByPace ?: return ParseResult.Failure(HELP)

        if (!isPlausible(durationSec, meters)) {
            return ParseResult.Failure("Темп получился неправдоподобным. Проверьте дистанцию и время")
        }
        if (durationByPace != null && abs(durationSec - durationByPace) * 20L > durationByPace) {
            // Допускаем 5 %: темп обычно называют округлённо
            return ParseResult.Failure("Время и темп не сходятся. Оставьте что-то одно")
        }
        return ParseResult.Success(
            Workout(
                id = Uuid.random().toString(),
                date = findDate(phrase),
                type = findType(phrase) ?: WorkoutType.EASY,
                distanceMeters = meters,
                durationSec = durationSec,
                feeling = findFeeling(phrase),
            ),
        )
    }

    /** Если перечислены времена, их должно быть столько же, сколько повторов: иначе какой-то повтор потерян. */
    private fun wrongTimesCount(match: MatchResult): ParseResult.Failure? {
        val reps = match.groupValues[1].toInt()
        val times = match.listedTimes()
        return if (times.isEmpty() || times.size == reps) {
            null
        } else {
            ParseResult.Failure("Повторов $reps, а времён ${times.size}. Укажите время каждого или одно общее")
        }
    }

    /** «29, 30, 33» → [29, 30, 33]. Пусто, если времена не перечислены по одному. */
    private fun MatchResult.listedTimes(): List<Int> {
        val others = TIME_VALUE.findAll(groupValues[6]).map { clockToSeconds(it.value) }.toList()
        return if (others.isEmpty()) others else listOf(clockToSeconds(groupValues[4])) + others
    }

    /** null, если отдых указан метрами («отдых 200 м»): сколько он длился, мы не знаем. */
    private fun toSegment(match: MatchResult): Segment? {
        val (reps, kilometers, meters, timeFrom, timeTo, _, rest, restUnit) = match.destructured
        val firstTime = clockToSeconds(timeFrom)
        val times = match.listedTimes()
        val secondTime = if (timeTo.isEmpty()) firstTime else clockToSeconds(timeTo)
        if (restUnit == "м" && rest.toInt() > MAX_REST_MINUTES) return null

        return Segment(
            reps = reps.toInt(),
            distanceMeters = if (kilometers.isEmpty()) meters.toInt() else kilometers.toInt() * 1000,
            timeSecMin = times.minOrNull() ?: minOf(firstTime, secondTime),
            timeSecMax = times.maxOrNull() ?: maxOf(firstTime, secondTime),
            restSec = when {
                rest.isEmpty() -> 0
                restUnit.startsWith("м") -> rest.toInt() * 60
                else -> rest.toInt()
            },
            repTimesSec = times,
        )
    }

    private fun findDate(phrase: String): LocalDate = when {
        "позавчера" in phrase -> today().minus(2, DateTimeUnit.DAY)
        "вчера" in phrase -> today().minus(1, DateTimeUnit.DAY)
        else -> today()
    }

    private fun findType(phrase: String): WorkoutType? = when {
        "длительн" in phrase -> WorkoutType.LONG
        "темпов" in phrase -> WorkoutType.TEMPO
        "соревнован" in phrase || "забег" in phrase || "гонк" in phrase -> WorkoutType.RACE
        "интервал" in phrase -> WorkoutType.INTERVALS
        else -> null
    }

    private fun findFeeling(phrase: String): Int? {
        val match = FEELING.find(phrase) ?: return null
        val (not, very, word) = match.destructured
        return when {
            // «Не тяжело» может значить и «нормально», и «легко». Не угадываем
            not.isNotEmpty() -> null
            word == "нормально" -> 3
            word == "тяжело" -> if (very.isEmpty()) 2 else 1
            else -> if (very.isEmpty()) 4 else 5
        }
    }

    private fun unknownNumber(rest: String): ParseResult.Failure? =
        NUMBER.find(rest)?.let { ParseResult.Failure("Не понял число ${it.value}. $HELP") }

    private fun MatchResult.toMeters(): Int =
        // «10,5 км» собираем из целых чисел: дробные в компьютере неточны
        if (groups.size == 3) number(1) * 1000 + groupValues[2].padEnd(3, '0').toInt() else number(1)

    private fun MatchResult.toSeconds(meters: Int): Int {
        if (value.startsWith("полчаса")) return 30 * 60
        if (value.contains(':')) {
            val seconds = clockToSeconds(value)
            // «10 км за 1:05» это час и пять минут, а не 65 секунд: понять это помогает темп
            val asHours = seconds * 60
            return if (value.count { it == ':' } == 1 && !isPlausible(seconds, meters) && isPlausible(asHours, meters)) {
                asHours
            } else {
                seconds
            }
        }
        // В HOURS три числа (часы, минуты, секунды), в MINUTES два. «Час» без числа значит один
        val parts = groupValues.drop(1)
        return if (parts.size == 3) {
            (parts[0].toIntOrNull() ?: 1) * 3600 + (parts[1].toIntOrNull() ?: 0) * 60 + (parts[2].toIntOrNull() ?: 0)
        } else {
            parts[0].toInt() * 60 + (parts[1].toIntOrNull() ?: 0)
        }
    }

    private fun MatchResult.number(group: Int): Int = groupValues[group].toInt()

    /** «29» → 29, «3:30» → 210, «1:05:00» → 3900. */
    private fun clockToSeconds(time: String): Int = time.split(":").fold(0) { total, part -> total * 60 + part.toInt() }

    private fun isPlausible(durationSec: Int, meters: Int): Boolean =
        meters > 0 && durationSec * 1000L / meters in PLAUSIBLE_PACE

    private fun String.cut(pattern: Regex): Pair<MatchResult?, String> {
        val match = pattern.find(this) ?: return null to this
        return match to replaceRange(match.range, " ")
    }

    private fun String.cutFirstOf(vararg patterns: Regex): Pair<MatchResult?, String> =
        patterns.firstNotNullOfOrNull { pattern -> cut(pattern).takeIf { it.first != null } } ?: (null to this)

    private companion object {
        const val HELP = "Примеры: 6x200 по 29, отдых 2 мин; 10 км за 55 минут"

        /** От 2:00 до 30:00 на километр: быстрее мировых рекордов не бегают, а медленнее уже прогулка. */
        val PLAUSIBLE_PACE = 120L..1800L

        /** Больше «м» после отдыха похоже на метры, а не на минуты. */
        const val MAX_REST_MINUTES = 15

        // Конец слова. Обычный \b на разных платформах по-разному понимает русские буквы
        const val END = "(?![а-я])"
        // «29», «3:30» или «0:29», как время показывает само приложение
        const val TIME = """(?:[1-9]\d{0,2}(?::[0-5]\d)?|0:(?:0[1-9]|[1-5]\d))"""
        const val MINUTE = "(?:минуты|минуту|минут|мин)$END"
        const val SECOND = "(?:секунды|секунду|секунд|сек|с)$END"

        val TIME_VALUE = Regex(TIME)

        // Ещё одно время в перечислении. Число перед «x», «км» или «мин» начинает уже что-то другое
        const val NEXT_TIME = """(?:\s*$SECOND)?(?:\s*[,;/]\s*|\s+и\s+|\s+)$TIME(?![\d:])(?!\s*(?:[xх×*]|(?:км|м|мин|ч)$END))"""

        // Собрано по частям, чтобы каждую группу можно было прочитать отдельно
        val INTERVALS = Regex(
            """(?<!\d)([1-9]\d?)\s*[xх×*]\s*""" +                             // повторы и знак «x» (латиница или кириллица)
                """(?:([1-9]\d?)\s*км|([1-9]\d{1,4})\s*м?)(?:\s+по|:)\s+""" +   // длина отрезка: километры или метры
                """($TIME)(?:\s*[-–]\s*($TIME)|((?:$NEXT_TIME)+))?(?:\s*$SECOND)?""" + // время, диапазон или время каждого повтора
                """(?:\s*,?\s*(?:с\s+)?отдых(?:ом)?\s+(\d{1,3})\s*(минуты|минут|мин|м|секунд|сек|с)?$END)?""", // отдых необязателен
        )

        val PACE = Regex(
            """(?:(?<![а-я])(?:по|темпе|темпом|темп)[\s:–-]+)\d{1,2}:[0-5]\d(?![\d:])(?:\s*(?:мин)?\s*(?:/|на)?\s*км$END)?""" +
                """|(?<![\d:])\d{1,2}:[0-5]\d\s*(?:мин)?\s*/\s*км$END""",
        )
        val HOURS = Regex(
            """(?:(?<!\d)(\d{1,2})\s*(?:часов|часа|час|ч)|(?<![а-я])час)$END""" +
                """(?:\s*(?:и\s+)?(\d{1,2})\s*(?:$MINUTE|м$END))?(?:\s*(\d{1,2})\s*$SECOND)?""",
        )
        val MINUTES = Regex("""(?<!\d)(\d{1,3})\s*$MINUTE(?:\s*(\d{1,2})\s*$SECOND)?""")
        val HALF_HOUR = Regex("полчаса$END")
        val CLOCK = Regex("""(?<![\d:])\d{1,3}:[0-5]\d(?::[0-5]\d)?(?![\d:])""")
        val KILOMETERS = Regex("""(?<!\d)(?<!\d[.,])(\d{1,3})(?:[.,](\d{1,3}))?\s*(?:километр[а-я]*|км$END)""")
        val METERS = Regex("""(?<!\d)(?<!\d[.,])(\d{3,6})\s*(?:метр[а-я]*|м$END)""")
        val FEELING = Regex("""(?<![а-я])(не\s+)?(очень\s+)?(тяжело|нормально|легко)$END""")
        val NUMBER = Regex("""\d+(?:[.,:]\d+)*""")
    }
}
