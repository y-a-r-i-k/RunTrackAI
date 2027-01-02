package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object PolishLeaderboardStrings : LeaderboardStrings {
    override val title = "Rankingi"
    override val weekDistance = "Dystans w tym tygodniu"
    override val streak = "Tygodnie z rzędu"
    override fun weeksInRow(count: Int) = "$count tyg."
    override val allCities = "Wszystkie miasta"
    override val allDistricts = "Wszystkie dzielnice"
    override val inCity = "W mieście"
    override val outside = "Poza miastem"
    override val everyone = "Wszyscy"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Mężczyźni"
        Gender.FEMALE -> "Kobiety"
    }
    override val you = "ty"
    override val empty = "Na razie pusto. Dodaj bieg z pliku GPX lub FIT."
    override val rules =
        "Liczą się tylko biegi z plików GPX i FIT z zapisem GPS, a liczby odczytuje z nich serwer. Miasto ustalamy po " +
            "środku biegu, przy granicy miasta może być niedokładne. Czasy na 5 i 10 km to najlepszy odcinek wewnątrz " +
            "biegu. Tydzień się liczy, jeśli są w nim co najmniej 2 biegi."
    override val participate = "Udział w rankingach"
    override val participateHint =
        "Inni zobaczą twój nick, miasto i dzielnicę biegów, dystans, czasy i daty rekordów. W małym mieście ktoś może cię po tym " +
            "rozpoznać. Po wyłączeniu od razu znikniesz z tabel."
    override val nicknameNeeded = "Aby wziąć udział, potrzebujesz nicku. Wybiera się go w Społeczności."
    override val chooseNickname = "Wybierz nick"
    override val youAreExcluded = "Moderator usunął cię z rankingów"
    override val gender = "Płeć"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Nie podano"
        Gender.MALE -> "Mężczyzna"
        Gender.FEMALE -> "Kobieta"
    }
    override val genderHint = "Nieobowiązkowe. Jeśli podasz, pojawisz się też w tabeli „Mężczyźni” lub „Kobiety”."
    override fun reportQuestion(nickname: String) = "Zgłosić $nickname?"
    override val reportHint = "Jeśli wynik wygląda na błąd lub jazdę samochodem, sprawdzi go moderator."
    override val reports = "Zgłoszone wyniki"
    override val excluded = "Usunięci z rankingów"
    override val exclude = "Usuń z rankingów"
    override fun excludeQuestion(nickname: String) = "Usunąć $nickname z rankingów?"
    override val excludeHint = "Dziennik się nie zmieni. Możesz to cofnąć tutaj."
    override val restore = "Przywróć"
}
