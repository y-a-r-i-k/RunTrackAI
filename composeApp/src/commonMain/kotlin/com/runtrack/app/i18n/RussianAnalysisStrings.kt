package com.runtrack.app.i18n

internal object RussianAnalysisStrings : AnalysisStrings {
    override val title = "ИИ-анализ"
    override val explainWorkout = "Объяснить тренировку"
    override val explainWeek = "Объяснить неделю"
    override val thinking = "ИИ читает цифры. Это может занять до двух минут."
    override val summary = "Что получилось"
    override val attention = "На что обратить внимание"
    override val disclaimer =
        "Текст написал ИИ по цифрам из вашего дневника. Сами цифры считает приложение, но в словах ИИ может ошибиться."
    override val notConfigured = "ИИ-анализ на сервере не включён"
    override val unreliable = "ИИ ошибся в цифрах, поэтому ответ не показан. Попробуйте ещё раз"
    override val phraseReadByAi = "Фразу разобрал ИИ. Сверьте числа и дату."
    override fun unusedNumbers(numbers: String) = "Не вошло: $numbers"
}
