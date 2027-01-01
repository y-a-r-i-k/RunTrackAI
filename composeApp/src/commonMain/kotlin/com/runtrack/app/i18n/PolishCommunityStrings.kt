package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object PolishCommunityStrings : CommunityStrings {
    override val title = "Społeczność"
    override val rulesTitle = "Zasady"
    override val rules = listOf(
        "Szanuj innych: bez obelg i gróźb.",
        "Bez reklam i spamu.",
        "Nie publikuj cudzych danych osobowych ani swojego adresu.",
        "Rady innych biegaczy nie zastąpią lekarza.",
    )
    override val nickname = "Nick"
    override fun nicknameHint(min: Int, max: Int) =
        "Zobaczą go inni, adresu e-mail nie zobaczy nikt. Od $min do $max liter, cyfr i _"
    override val acceptRules = "Zaakceptuj zasady i dołącz"
    override val noTopics = "Nie ma jeszcze tematów. Zacznij pierwszy!"
    override val newTopic = "Nowy temat"
    override val topicTitle = "Tytuł"
    override val topicText = "Treść"
    override val publish = "Opublikuj"
    override val showMore = "Pokaż więcej"
    override fun commentCount(count: Int) = "Komentarze: $count"
    override val noComments = "Nie ma jeszcze komentarzy."
    override val showEarlier = "Pokaż wcześniejsze"
    override val yourComment = "Twój komentarz"
    override val send = "Wyślij"
    override val deleteTopicQuestion = "Usunąć temat ze wszystkimi komentarzami?"
    override val deleteCommentQuestion = "Usunąć komentarz?"
    override val cannotBeRestored = "Tego nie da się cofnąć."
    override val city = "Miasto"
    override val allCities = "Wszystkie miasta"
    override val otherCity = "Inne miasto"
    override val noCity = "Bez miasta"
    override val findCity = "Znajdź miasto"
    override val cityHint = "Zacznij wpisywać nazwę"
    override val yourCity = "Twoje miasto"
    override val yourCityHint = "Jest pierwsze przy wyborze. Inni go nie widzą."
    override val noTopicsInCity = "W tym mieście nie ma jeszcze tematów. Zacznij pierwszy!"
    override val actions = "Działania"
    override val report = "Zgłoś"
    override val reported = "Zgłoszono"
    override val reportQuestion = "Co jest nie tak?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam lub reklama"
        ReportReason.INSULT -> "Obelgi"
        ReportReason.DANGER -> "Niebezpieczna rada lub groźba"
        ReportReason.OTHER -> "Coś innego"
    }
    override val block = "Ukryj biegacza"
    override fun blockQuestion(nickname: String) = "Ukryć $nickname?"
    override val blockHint = "Nie zobaczysz już tematów i komentarzy tej osoby. Nie dowie się o tym. Możesz to cofnąć w profilu."
    override val profile = "Profil"
    override val blockedRunners = "Ukryci biegacze"
    override val nobodyBlocked = "Nikogo nie ukryto."
    override val unblock = "Pokaż"
    override val moderation = "Moderacja"
    override val noReports = "Brak nowych zgłoszeń."
    override val hide = "Ukryj dla wszystkich"
    override val hideQuestion = "Ukryć dla wszystkich?"
    override val dismiss = "Zostaw"
    override val ban = "Zablokuj pisanie"
    override fun banQuestion(nickname: String) = "Zablokować pisanie: $nickname?"
    override val banHint = "Ta osoba będzie mogła tylko czytać. Blokadę można zdjąć na tym ekranie."
    override val bannedRunners = "Z blokadą pisania"
    override val unban = "Odblokuj"
    override fun invalidNickname(min: Int, max: Int) =
        "Nick: od $min do $max liter, cyfr i _, bez mieszania liter łacińskich i cyrylicy"
    override val nicknameTaken = "Ten nick jest już zajęty"
    override val nicknameNeeded = "Najpierw wybierz nick"
    override val writingBanned = "Moderator zablokował ci pisanie"
    override val postNotFound = "Tego tematu lub komentarza już nie ma"
    override val runnerNotFound = "Nie ma takiego biegacza"
    override val moderatorOnly = "Może to zrobić tylko moderator"
    override val topicIncomplete = "Wypełnij tytuł i treść"
    override val cityNotFound = "Tego miasta nie ma na liście"
}
