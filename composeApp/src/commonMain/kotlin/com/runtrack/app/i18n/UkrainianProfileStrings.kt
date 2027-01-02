package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object UkrainianProfileStrings : ProfileStrings {
    override val title = "Особистий кабінет"
    override val hint =
        "За цими даними рахуються кроки й калорії. Це оцінка: рельєф, вітер і пульс вона не враховує. Усе за бажанням, зріст і вагу бачите тільки ви."
    override val gender = "Стать"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Не вказано"
        Gender.MALE -> "Чоловіча"
        Gender.FEMALE -> "Жіноча"
    }
    override val height = "Зріст, см"
    override val weight = "Вага, кг"
    override val stepLength = "Довжина кроку, см"
    override val stepLengthHint = "Якщо не вказати, порахуємо за зростом і темпом"
    override fun limits(min: Int, max: Int) = "Від $min до $max"
    override val steps = "Кроки"
    override val calories = "Калорії"
    override val kilocalories = "ккал"
    override val fillIn = "Вказати зріст і вагу, щоб бачити кроки й калорії"
}
