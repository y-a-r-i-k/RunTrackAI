package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object FrenchProfileStrings : ProfileStrings {
    override val title = "Mon profil"
    override val hint =
        "Ces données servent à calculer les pas et les calories. C'est une estimation, sans le relief, le vent ni le pouls. Tout est facultatif, et vous seul voyez votre taille et votre poids."
    override val gender = "Sexe"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Non précisé"
        Gender.MALE -> "Homme"
        Gender.FEMALE -> "Femme"
    }
    override val height = "Taille, cm"
    override val weight = "Poids, kg"
    override val stepLength = "Longueur du pas, cm"
    override val stepLengthHint = "Si le champ est vide, nous la calculons selon la taille et l'allure"
    override fun limits(min: Int, max: Int) = "De $min à $max"
    override val steps = "Pas"
    override val calories = "Calories"
    override val kilocalories = "kcal"
    override val fillIn = "Indiquer taille et poids pour voir les pas et les calories"
}
