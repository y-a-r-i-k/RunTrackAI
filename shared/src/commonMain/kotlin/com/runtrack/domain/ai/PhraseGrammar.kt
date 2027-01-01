package com.runtrack.domain.ai

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.i18n.Language

/** Буквы, которые остаются после [normalizePhrase]. Обычный \b и \w на разных платформах по-разному понимают кириллицу. */
private const val LETTER = "a-zа-яіїєґ"

/** Конец и начало слова. */
private const val END = "(?![$LETTER])"
private const val START = "(?<![$LETTER])"

/** «29», «3:30» или «0:29», как время показывает само приложение. */
private const val TIME = """(?:[1-9]\d{0,2}(?::[0-5]\d)?|0:(?:0[1-9]|[1-5]\d))"""
private const val CLOCK_TIME = """\d{1,2}:[0-5]\d"""

/**
 * Регулярные выражения парсера, собранные из словаря языка.
 * Группы названы, чтобы в парсере читались имена, а не номера.
 */
internal class PhraseGrammar(words: PhraseWords) {
    private val hour = "(?:${words.hour})$END"
    private val minute = "(?:${words.minute})$END"
    private val second = "(?:${words.second})$END"
    private val kilometer = "(?:${words.kilometer})$END"
    private val mile = "(?:${words.mile})$END"
    private val meter = "(?:${words.meter})$END"
    private val rest = "$START(?:${words.rest})$END"
    private val inTime = "$START(?:${words.inTime})$END"

    // «м» и «m» это и метры, и минуты. Парсер решает по числу
    private val restUnit = "(?:$minute|$second|$meter)"

    // Ещё одно время в перечислении. Число перед «x», «км», «мин» или отдыхом начинает уже что-то другое
    private val nextTime = """(?:\s*$second)?(?:\s*[,;/]\s*|\s+(?:${words.and})\s+|\s+)$TIME(?![\d:])""" +
        """(?!\s*(?:[xх×*]|$kilometer|$mile|$meter|$minute|$hour|(?:$second\s*)?$rest(?!\s*:?\s*\d)))"""

    // Собрано по частям, чтобы каждую группу можно было прочитать отдельно
    val intervals = Regex(
        """(?<!\d)(?<reps>[1-9]\d?)\s*[xх×*]\s*""" + // повторы и знак «x» (латиница или кириллица)
            """(?:(?<km>[1-9]\d?)\s*$kilometer|(?<miles>[1-9]\d?)\s*$mile|(?<meters>[1-9]\d{1,4})\s*(?:$meter)?)""" + // длина отрезка
            """(?:\s+$inTime\s+|\s*[:@]\s*)""" +
            """(?<time>$TIME)(?:\s*[-–]\s*(?<timeTo>$TIME)|(?<others>(?:$nextTime)+))?""" + // время, диапазон или время каждого повтора
            """(?:\s*(?<minutes>$minute)|\s*$second)?""" +
            // отдых необязателен, число бывает и до слова, и после: «отдых 2 мин», «2 min rest»
            """(?:\s*,?\s*(?:$START(?:${words.with})\s+)?(?:$rest\s*:?\s*(?<rest>\d{1,3}(?::[0-5]\d)?)\s*(?<restUnit>$restUnit)?$END""" +
            """|(?<restBefore>\d{1,3}(?::[0-5]\d)?)\s*(?<restUnitBefore>$restUnit)?\s*$rest))?""",
    )

    val pace = Regex(
        """$START(?:${words.atPace}|${words.pace})[\s:–-]+$CLOCK_TIME(?![\d:])(?:\s*$minute)?(?:\s*(?:/|$START(?:${words.perKm})$END)?\s*(?:$kilometer|$mile))?""" +
            """|(?<![\d:])$CLOCK_TIME\s*(?:$minute)?\s*(?:/|$START(?:${words.perKm})$END)\s*(?:$kilometer|$mile)""" +
            // «5:30 pace», но не «55:00, темп 5:30»: там темп идёт следом
            """|(?<![\d:])$CLOCK_TIME\s+(?:${words.pace})$END(?![\s:–-]*\d)""",
    )

    val halfHour = Regex("$START(?:${words.halfHour})$END")
    val oneAndHalfHours = Regex("$START(?:${words.oneAndHalfHours})$END")
    val hours = Regex(
        """(?:(?<!\d)(?<hours>\d{1,2})\s*$hour|$START(?:${words.oneHour})$END)""" +
            """(?:\s*(?<half>(?:${words.andHalf})$END)""" +
            // «1 час 5 минут», «1h 5m» или слитно «1h05»
            """|\s*(?:$START(?:${words.and})\s+)?(?<minutes>\d{1,2})\s*(?:$minute|$meter)|(?<=\S)(?<minutesAfterHour>\d{2})(?!\d|[.,:]\d|\s*(?:$kilometer|$mile|$meter)))?""" +
            """(?:\s*(?<seconds>\d{1,2})\s*$second)?""",
    )
    val minutes = Regex("""(?<!\d)(?<minutes>\d{1,3})\s*$minute(?:\s*(?:$START(?:${words.and})\s+)?(?<seconds>\d{1,2})\s*$second)?""")
    private val decimal = """(?<!\d)(?<!\d[.,])(?<whole>\d{1,3})(?:[.,](?<fraction>\d{1,3}))?"""
    val kilometers = Regex("""$decimal\s*$kilometer""")
    val miles = Regex("""$decimal\s*$mile""")
    val meters = Regex("""(?<!\d)(?<!\d[.,])(?<whole>\d{3,6})\s*$meter""")

    val dayBeforeYesterday = Regex("$START(?:${words.dayBeforeYesterday})")
    val yesterday = Regex("$START(?:${words.yesterday})$END")
    val long = Regex("$START(?:${words.long})")
    val tempo = Regex("$START(?:${words.tempo})")
    val race = Regex("$START(?:${words.race})")
    val interval = Regex("$START(?:${words.intervals})")
    val feeling = Regex(
        """$START(?<not>(?:${words.not})\s+)?(?<very>(?:${words.very})\s+)?""" +
            """(?:(?<hard>(?:${words.hard})$END)|(?<normal>(?:${words.normal})$END)|(?<easy>(?:${words.easy})$END))""",
    )

    val hasRest = Regex(rest)
    private val minuteWord = Regex(minute)
    private val kilometerWord = Regex(START + kilometer)
    private val mileWord = Regex(START + mile)
    private val meterWord = Regex(meter)

    /** На что назван темп: «5:30/км», «8:30 на милю». null, если просто «по 5:30». */
    fun paceUnit(pace: String): DistanceUnit? = when {
        kilometerWord.containsMatchIn(pace) -> DistanceUnit.KILOMETERS
        mileWord.containsMatchIn(pace) -> DistanceUnit.MILES
        else -> null
    }

    fun isMinute(unit: String) = minuteWord.matches(unit)
    fun isMeter(unit: String) = meterWord.matches(unit)

    // Результат по плану, где длину отрезка можно не называть

    /** «6 по 200 за 30»: длина названа, но без знака «x». */
    val spokenDistance = Regex(
        """(?<!\d)(?<reps>\d{1,2})\s+(?:${words.times})\s+(?<meters>\d{2,5})(?:\s*$meter)?\s*,?\s*(?:$inTime\s+|:\s*)""",
    )

    /** «6 по», «6 из 8 по», «6 раз по», «6: », «все по». */
    val shortSeries = Regex(
        """(?<![\d:.,$LETTER])(?:(?<done>[1-9]\d?)(?:\s+(?:${words.outOf})\s+(?<outOf>\d{1,3}))?|(?:${words.all}))""" +
            """(?:\s+(?:${words.reps}))?(?:\s+$inTime|:)\s+""",
    )

    /** «6 по 200» по-русски это длина отрезков, а не время. */
    fun distanceInsteadOfTime(distance: Int) = Regex("""(?:$inTime|:)\s+$distance(?![\d:])""")

    companion object {
        val clock = Regex("""(?<![\d:])\d{1,3}:[0-5]\d(?::[0-5]\d)?(?![\d:])""")
        val timeValue = Regex(TIME)
        val number = Regex("""\d+(?:[.,:]\d+)*""")

        // Собирать выражения заново на каждую фразу дорого, а большинство языков одному серверу и не понадобится
        private val byLanguage = Language.entries.associateWith { lazy { PhraseGrammar(it.phraseWords) } }

        /**
         * В каком порядке пробовать языки. Кроме языка интерфейса понимаем английский и русский:
         * интерфейс могли переключить, а писать по привычке.
         */
        fun candidates(language: Language): List<PhraseGrammar> =
            listOf(language, Language.ENGLISH, Language.RUSSIAN).distinct().map { byLanguage.getValue(it).value }
    }
}

/** Приводит фразу к виду, в котором её ждёт [PhraseGrammar]: строчные буквы без диакритики. */
internal fun normalizePhrase(text: String): String = buildString {
    for (char in text.lowercase()) {
        // Знаки, которые накладываются на предыдущую букву, в том числе точка, оставшаяся от турецкой İ
        if (char in '\u0300'..'\u036F') continue
        append(PLAIN_LETTERS[char] ?: char)
    }
}

private val PLAIN_LETTERS: Map<Char, Char> = buildMap {
    mapOf(
        'a' to "àáâãäåąă", 'c' to "çćč", 'd' to "ď", 'e' to "èéêëęě", 'g' to "ğ", 'i' to "ìíîïı", 'l' to "ł",
        'n' to "ñńň", 'o' to "òóôõöő", 'r' to "ř", 's' to "śşšș", 't' to "țť", 'u' to "ùúûüůű", 'y' to "ýÿ", 'z' to "źżž",
        'е' to "ё", '\'' to "’ʼ",
    ).forEach { (plain, accented) -> accented.forEach { put(it, plain) } }
}
