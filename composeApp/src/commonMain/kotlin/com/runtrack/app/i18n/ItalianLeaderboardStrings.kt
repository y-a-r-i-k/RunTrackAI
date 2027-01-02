package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object ItalianLeaderboardStrings : LeaderboardStrings {
    override val title = "Classifiche"
    override val weekDistance = "Distanza questa settimana"
    override val streak = "Settimane di fila"
    override fun weeksInRow(count: Int) = "$count sett."
    override val allCities = "Tutte le città"
    override val allDistricts = "Tutti i quartieri"
    override val inCity = "In città"
    override val outside = "Fuori città"
    override val everyone = "Tutti"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Uomini"
        Gender.FEMALE -> "Donne"
    }
    override val you = "tu"
    override val empty = "Qui non c'è ancora nulla. Aggiungi una corsa da un file GPX o FIT."
    override val rules =
        "Contano solo le corse da file GPX e FIT con traccia GPS: i numeri li legge il server. La città è quella a " +
            "metà della corsa e vicino al confine può essere imprecisa. I tempi sui 5 e 10 km sono il tratto migliore di " +
            "una corsa. Una settimana conta se ha almeno 2 corse."
    override val participate = "Partecipa alle classifiche"
    override val participateHint =
        "Gli altri vedranno il tuo nickname, la città e il quartiere delle corse, la distanza, i tempi e le date dei record. In una " +
            "città piccola potrebbero riconoscerti. Se lo disattivi, sparisci subito dalle tabelle."
    override val nicknameNeeded = "Per partecipare serve un nickname. Si sceglie nella Community."
    override val chooseNickname = "Scegli un nickname"
    override val youAreExcluded = "Un moderatore ti ha tolto dalle classifiche"
    override val gender = "Sesso"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Non indicato"
        Gender.MALE -> "Uomo"
        Gender.FEMALE -> "Donna"
    }
    override val genderHint = "Facoltativo. Se lo indichi, compari anche in «Uomini» o «Donne»."
    override fun reportQuestion(nickname: String) = "Segnalare $nickname?"
    override val reportHint = "Se il risultato sembra un errore o un viaggio in auto, un moderatore lo controllerà."
    override val reports = "Risultati segnalati"
    override val excluded = "Tolti dalle classifiche"
    override val exclude = "Togli dalle classifiche"
    override fun excludeQuestion(nickname: String) = "Togliere $nickname dalle classifiche?"
    override val excludeHint = "Il diario non cambierà. Puoi annullare qui."
    override val restore = "Ripristina"
}
