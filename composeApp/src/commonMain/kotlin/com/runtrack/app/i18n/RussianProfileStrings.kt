package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object RussianProfileStrings : ProfileStrings {
    override val title = "Личный кабинет"
    override val hint =
        "По этим данным считаются шаги и калории. Это оценка: рельеф, ветер и пульс она не учитывает. Всё по желанию, рост и вес видите только вы."
    override val gender = "Пол"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Не указан"
        Gender.MALE -> "Мужской"
        Gender.FEMALE -> "Женский"
    }
    override val height = "Рост, см"
    override val weight = "Вес, кг"
    override val stepLength = "Длина шага, см"
    override val stepLengthHint = "Если не указать, посчитаем по росту и темпу"
    override fun limits(min: Int, max: Int) = "От $min до $max"
    override val steps = "Шаги"
    override val calories = "Калории"
    override val kilocalories = "ккал"
    override val fillIn = "Указать рост и вес, чтобы видеть шаги и калории"
}
