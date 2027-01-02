package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object PolishProfileStrings : ProfileStrings {
    override val title = "Mój profil"
    override val hint =
        "Z tych danych liczymy kroki i kalorie. To szacunek: nie uwzględnia wzniesień, wiatru ani tętna. Wszystko jest dobrowolne, a wzrost i wagę widzisz tylko ty."
    override val gender = "Płeć"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Nie podano"
        Gender.MALE -> "Mężczyzna"
        Gender.FEMALE -> "Kobieta"
    }
    override val height = "Wzrost, cm"
    override val weight = "Waga, kg"
    override val stepLength = "Długość kroku, cm"
    override val stepLengthHint = "Jeśli puste, policzymy ze wzrostu i tempa"
    override fun limits(min: Int, max: Int) = "Od $min do $max"
    override val steps = "Kroki"
    override val calories = "Kalorie"
    override val kilocalories = "kcal"
    override val fillIn = "Podaj wzrost i wagę, aby widzieć kroki i kalorie"
}
