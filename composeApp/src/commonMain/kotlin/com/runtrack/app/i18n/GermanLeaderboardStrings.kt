package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object GermanLeaderboardStrings : LeaderboardStrings {
    override val title = "Ranglisten"
    override val weekDistance = "Distanz diese Woche"
    override val streak = "Wochen in Folge"
    override fun weeksInRow(count: Int) = "$count Wo."
    override val allCities = "Alle Städte"
    override val allDistricts = "Alle Bezirke"
    override val inCity = "In der Stadt"
    override val outside = "Außerhalb"
    override val everyone = "Alle"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Männer"
        Gender.FEMALE -> "Frauen"
    }
    override val you = "du"
    override val empty = "Hier ist noch nichts. Füge einen Lauf aus einer GPX- oder FIT-Datei hinzu."
    override val rules =
        "Es zählen nur Läufe aus GPX- und FIT-Dateien mit GPS-Aufzeichnung, die Zahlen liest der Server daraus. Die " +
            "Stadt ergibt sich aus der Mitte des Laufs und kann an der Stadtgrenze ungenau sein. Die Zeiten über 5 und 10 " +
            "km sind der beste Abschnitt innerhalb eines Laufs. Eine Woche zählt ab 2 Läufen."
    override val participate = "An Ranglisten teilnehmen"
    override val participateHint =
        "Andere sehen deinen Nickname, Stadt und Bezirk deiner Läufe, Distanz, Zeiten und das Datum deiner Rekorde. In einer " +
            "kleinen Stadt könnte man dich daran erkennen. Beim Ausschalten verschwindest du sofort aus den Tabellen."
    override val nicknameNeeded = "Zum Mitmachen brauchst du einen Nickname. Du wählst ihn in der Community."
    override val chooseNickname = "Nickname wählen"
    override val youAreExcluded = "Ein Moderator hat dich aus den Ranglisten entfernt"
    override val gender = "Geschlecht"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Keine Angabe"
        Gender.MALE -> "Männlich"
        Gender.FEMALE -> "Weiblich"
    }
    override val genderHint = "Freiwillig. Mit Angabe erscheinst du auch unter „Männer“ oder „Frauen“."
    override fun reportQuestion(nickname: String) = "$nickname melden?"
    override val reportHint = "Wenn das Ergebnis nach einem Fehler oder einer Autofahrt aussieht, prüft es ein Moderator."
    override val reports = "Gemeldete Ergebnisse"
    override val excluded = "Aus Ranglisten entfernt"
    override val exclude = "Aus Ranglisten entfernen"
    override fun excludeQuestion(nickname: String) = "$nickname aus den Ranglisten entfernen?"
    override val excludeHint = "Das Tagebuch bleibt unverändert. Du kannst das hier rückgängig machen."
    override val restore = "Wiederherstellen"
}
