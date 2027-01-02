package com.runtrack.app.i18n

internal object UkrainianAnalysisStrings : AnalysisStrings {
    override val title = "ШІ-аналіз"
    override val explainWorkout = "Пояснити тренування"
    override val explainWeek = "Пояснити тиждень"
    override val thinking = "ШІ читає цифри. Це може тривати до двох хвилин."
    override val summary = "Що вдалося"
    override val attention = "На що звернути увагу"
    override val disclaimer =
        "Текст написав ШІ за цифрами з вашого щоденника. Самі цифри рахує застосунок, але в словах ШІ може помилитися."
    override val notConfigured = "ШІ-аналіз на сервері не ввімкнено"
    override val unreliable = "ШІ помилився в цифрах, тому відповідь не показано. Спробуйте ще раз"
    override val phraseReadByAi = "Фразу розібрав ШІ. Звірте числа й дату."
    override fun unusedNumbers(numbers: String) = "Не ввійшло: $numbers"
}
