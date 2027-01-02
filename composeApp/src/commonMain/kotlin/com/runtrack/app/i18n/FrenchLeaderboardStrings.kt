package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object FrenchLeaderboardStrings : LeaderboardStrings {
    override val title = "Classements"
    override val weekDistance = "Distance cette semaine"
    override val streak = "Semaines d'affilée"
    override fun weeksInRow(count: Int) = "$count sem."
    override val allCities = "Toutes les villes"
    override val allDistricts = "Tous les quartiers"
    override val inCity = "En ville"
    override val outside = "Hors de la ville"
    override val everyone = "Tous"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Hommes"
        Gender.FEMALE -> "Femmes"
    }
    override val you = "vous"
    override val empty = "Rien pour l'instant. Ajoutez une course depuis un fichier GPX ou FIT."
    override val rules =
        "Seules comptent les courses issues de fichiers GPX et FIT avec trace GPS, dont le serveur lit les chiffres. " +
            "La ville est déterminée par le milieu de la course et peut être imprécise en limite de ville. Les temps sur " +
            "5 et 10 km sont la meilleure portion d'une course. Une semaine compte à partir de 2 courses."
    override val participate = "Participer aux classements"
    override val participateHint =
        "Les autres verront votre pseudo, la ville et le quartier de vos courses, la distance, les temps et les dates de vos " +
            "records. Dans une petite ville, cela peut suffire à vous reconnaître. Si vous désactivez l'option, vous " +
            "disparaissez aussitôt des tableaux."
    override val nicknameNeeded = "Il faut un pseudo pour participer. Il se choisit dans la Communauté."
    override val chooseNickname = "Choisir un pseudo"
    override val youAreExcluded = "Un modérateur vous a retiré des classements"
    override val gender = "Sexe"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Non précisé"
        Gender.MALE -> "Homme"
        Gender.FEMALE -> "Femme"
    }
    override val genderHint = "Facultatif. Si vous le précisez, vous apparaissez aussi dans « Hommes » ou « Femmes »."
    override fun reportQuestion(nickname: String) = "Signaler $nickname ?"
    override val reportHint = "Si le résultat ressemble à une erreur ou à un trajet en voiture, un modérateur le vérifiera."
    override val reports = "Résultats signalés"
    override val excluded = "Retirés des classements"
    override val exclude = "Retirer des classements"
    override fun excludeQuestion(nickname: String) = "Retirer $nickname des classements ?"
    override val excludeHint = "Le journal du coureur ne change pas. Vous pouvez annuler ici."
    override val restore = "Rétablir"
}
