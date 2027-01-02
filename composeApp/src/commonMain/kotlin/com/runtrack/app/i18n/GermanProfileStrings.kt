package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object GermanProfileStrings : ProfileStrings {
    override val title = "Mein Profil"
    override val hint =
        "Daraus werden Schritte und Kalorien berechnet. Das ist eine Schätzung ohne Steigung, Wind und Puls. Alle Angaben sind freiwillig, Größe und Gewicht siehst nur du."
    override val gender = "Geschlecht"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Keine Angabe"
        Gender.MALE -> "Männlich"
        Gender.FEMALE -> "Weiblich"
    }
    override val height = "Größe, cm"
    override val weight = "Gewicht, kg"
    override val stepLength = "Schrittlänge, cm"
    override val stepLengthHint = "Ohne Angabe rechnen wir mit Größe und Tempo"
    override fun limits(min: Int, max: Int) = "Von $min bis $max"
    override val steps = "Schritte"
    override val calories = "Kalorien"
    override val kilocalories = "kcal"
    override val fillIn = "Größe und Gewicht angeben, um Schritte und Kalorien zu sehen"
}
