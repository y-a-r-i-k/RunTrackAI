package com.runtrack.domain.analysis

/** Число целиком: «6», «10,2», «5:30», «1:28:00». */
private val NUMBER = Regex("""\d+(?:[.,:]\d+)*""")

/** «5 минут 25 секунд», «1 h 35 min»: целые числа, между которыми только одно слово. Язык здесь не важен. */
private val SPELLED_TIME = Regex("""\d+(?:\s*\p{L}+\.?\s+\d+){1,2}(?![.,:]?\d)""")
private val WHOLE_NUMBER = Regex("""\d+""")

/**
 * Числа из ответа ИИ, которых не было в фактах. Языковая модель может их выдумать или пересчитать с ошибкой,
 * поэтому верим только тем, что посчитал наш код. Пустое множество значит, что ответ можно показать.
 *
 * Проверка не ловит числа, написанные словами, и верное число, сказанное не о том.
 */
fun inventedNumbers(answer: String, factSheet: String): Set<String> {
    val known = numbersIn(factSheet).flatMap(::spellings).toSet()
    // Сначала убираем время, верно записанное словами: «5 минут 25 секунд» это наше 5:25
    val rest = answer.replace(SPELLED_TIME) { match ->
        val time = WHOLE_NUMBER.findAll(match.value).joinToString(":") { it.value.padStart(2, '0') }.removePrefix("0")
        if (time in known) "" else match.value
    }
    return numbersIn(rest) - known
}

private fun numbersIn(text: String): Set<String> =
    // «10,0 км», «10.0 км» и «10 км» это одно и то же число
    NUMBER.findAll(text).map { it.value.replace(',', '.').removeSuffix(".0") }.toSet()

/** 0:18 можно назвать «18 секунд», 44:00 «44 минуты», а 1:35:00 «1 час 35 минут». */
private fun spellings(number: String): List<String> =
    if (':' in number) listOf(number, number.removePrefix("0:").removePrefix("0"), number.removeSuffix(":00")) else listOf(number)
