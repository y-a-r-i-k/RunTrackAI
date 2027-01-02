package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object ItalianProfileStrings : ProfileStrings {
    override val title = "Il mio profilo"
    override val hint =
        "Da questi dati si calcolano passi e calorie. È una stima: non considera salite, vento e battito. Tutto è facoltativo, e solo tu vedi altezza e peso."
    override val gender = "Sesso"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Non indicato"
        Gender.MALE -> "Uomo"
        Gender.FEMALE -> "Donna"
    }
    override val height = "Altezza, cm"
    override val weight = "Peso, kg"
    override val stepLength = "Lunghezza del passo, cm"
    override val stepLengthHint = "Se è vuoto, la calcoliamo da altezza e ritmo"
    override fun limits(min: Int, max: Int) = "Da $min a $max"
    override val steps = "Passi"
    override val calories = "Calorie"
    override val kilocalories = "kcal"
    override val fillIn = "Indica altezza e peso per vedere passi e calorie"
}
