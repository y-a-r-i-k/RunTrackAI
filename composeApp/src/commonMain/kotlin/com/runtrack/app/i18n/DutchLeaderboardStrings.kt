package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object DutchLeaderboardStrings : LeaderboardStrings {
    override val title = "Ranglijsten"
    override val weekDistance = "Afstand deze week"
    override val streak = "Weken op rij"
    override fun weeksInRow(count: Int) = "$count wk"
    override val allCities = "Alle steden"
    override val allDistricts = "Alle wijken"
    override val inCity = "In de stad"
    override val outside = "Buiten de stad"
    override val everyone = "Iedereen"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Mannen"
        Gender.FEMALE -> "Vrouwen"
    }
    override val you = "jij"
    override val empty = "Hier staat nog niets. Voeg een loop toe uit een GPX- of FIT-bestand."
    override val rules =
        "Alleen lopen uit GPX- en FIT-bestanden met GPS-opname tellen mee, de server leest de cijfers eruit. De stad " +
            "volgt uit het midden van de loop en kan bij de stadsgrens onnauwkeurig zijn. De tijden op 5 en 10 km zijn " +
            "het beste stuk binnen een loop. Een week telt bij minstens 2 lopen."
    override val participate = "Meedoen aan ranglijsten"
    override val participateHint =
        "Anderen zien je bijnaam, de stad en wijk van je lopen, afstand, tijden en de datums van je records. In een kleine " +
            "stad kunnen ze je daaraan herkennen. Zet je dit uit, dan verdwijn je meteen uit de tabellen."
    override val nicknameNeeded = "Om mee te doen heb je een bijnaam nodig. Die kies je in Community."
    override val chooseNickname = "Bijnaam kiezen"
    override val youAreExcluded = "Een moderator heeft je uit de ranglijsten gehaald"
    override val gender = "Geslacht"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Niet ingevuld"
        Gender.MALE -> "Man"
        Gender.FEMALE -> "Vrouw"
    }
    override val genderHint = "Niet verplicht. Vul je het in, dan sta je ook bij ‘Mannen’ of ‘Vrouwen’."
    override fun reportQuestion(nickname: String) = "$nickname melden?"
    override val reportHint = "Lijkt het resultaat op een fout of een autorit, dan controleert een moderator het."
    override val reports = "Gemelde resultaten"
    override val excluded = "Uit de ranglijsten gehaald"
    override val exclude = "Uit ranglijsten halen"
    override fun excludeQuestion(nickname: String) = "$nickname uit de ranglijsten halen?"
    override val excludeHint = "Het dagboek verandert niet. Je kunt dit hier ongedaan maken."
    override val restore = "Terugzetten"
}
