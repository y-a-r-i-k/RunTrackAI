package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object DutchProfileStrings : ProfileStrings {
    override val title = "Mijn profiel"
    override val hint =
        "Hiermee berekenen we stappen en calorieën. Het is een schatting: heuvels, wind en hartslag tellen niet mee. Alles is vrijwillig, en alleen jij ziet je lengte en gewicht."
    override val gender = "Geslacht"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Niet ingevuld"
        Gender.MALE -> "Man"
        Gender.FEMALE -> "Vrouw"
    }
    override val height = "Lengte, cm"
    override val weight = "Gewicht, kg"
    override val stepLength = "Staplengte, cm"
    override val stepLengthHint = "Vul je niets in, dan rekenen we met lengte en tempo"
    override fun limits(min: Int, max: Int) = "Van $min tot $max"
    override val steps = "Stappen"
    override val calories = "Calorieën"
    override val kilocalories = "kcal"
    override val fillIn = "Vul lengte en gewicht in om stappen en calorieën te zien"
}
