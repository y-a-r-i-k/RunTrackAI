package com.runtrack.app.i18n

/** Слова ИИ-анализа. Отдельно от [Strings], чтобы файлы языков не разрастались. */
internal interface AnalysisStrings {
    val title: String
    val explainWorkout: String
    val explainWeek: String
    val thinking: String

    // Части ответа
    val summary: String
    val attention: String

    /** ИИ ошибается, и об этом нужно сказать рядом с ответом. */
    val disclaimer: String

    // Ошибки
    val notConfigured: String
    val unreliable: String

    // Разбор фразы
    val phraseReadByAi: String

    /** Числа из фразы, которых нет в тренировке, например пульс. */
    fun unusedNumbers(numbers: String): String
}
