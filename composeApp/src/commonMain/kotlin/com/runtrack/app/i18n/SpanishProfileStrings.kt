package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object SpanishProfileStrings : ProfileStrings {
    override val title = "Mi perfil"
    override val hint =
        "Con estos datos se calculan los pasos y las calorías. Es una estimación: no tiene en cuenta cuestas, viento ni pulso. Todo es opcional, y solo tú ves tu altura y tu peso."
    override val gender = "Sexo"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Sin indicar"
        Gender.MALE -> "Hombre"
        Gender.FEMALE -> "Mujer"
    }
    override val height = "Altura, cm"
    override val weight = "Peso, kg"
    override val stepLength = "Longitud del paso, cm"
    override val stepLengthHint = "Si lo dejas vacío, se calcula por altura y ritmo"
    override fun limits(min: Int, max: Int) = "De $min a $max"
    override val steps = "Pasos"
    override val calories = "Calorías"
    override val kilocalories = "kcal"
    override val fillIn = "Indica tu altura y peso para ver pasos y calorías"
}
