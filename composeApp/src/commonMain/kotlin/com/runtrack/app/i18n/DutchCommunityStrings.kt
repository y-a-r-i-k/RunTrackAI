package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object DutchCommunityStrings : CommunityStrings {
    override val title = "Community"
    override val rulesTitle = "Regels"
    override val rules = listOf(
        "Respecteer anderen: geen beledigingen of bedreigingen.",
        "Geen reclame of spam.",
        "Plaats geen persoonlijke gegevens van anderen en ook niet je adres.",
        "Advies van andere lopers vervangt geen arts.",
    )
    override val nickname = "Bijnaam"
    override fun nicknameHint(min: Int, max: Int) =
        "Anderen zien die, je e-mail ziet niemand. $min tot $max letters, cijfers en _"
    override val acceptRules = "Regels accepteren en meedoen"
    override val noTopics = "Nog geen onderwerpen. Begin het eerste!"
    override val newTopic = "Nieuw onderwerp"
    override val topicTitle = "Titel"
    override val topicText = "Tekst"
    override val publish = "Plaatsen"
    override val showMore = "Meer tonen"
    override fun commentCount(count: Int) = "Reacties: $count"
    override val noComments = "Nog geen reacties."
    override val showEarlier = "Eerdere tonen"
    override val yourComment = "Je reactie"
    override val send = "Versturen"
    override val deleteTopicQuestion = "Onderwerp met alle reacties verwijderen?"
    override val deleteCommentQuestion = "Reactie verwijderen?"
    override val cannotBeRestored = "Dit kan niet ongedaan worden gemaakt."
    override val city = "Stad"
    override val allCities = "Alle steden"
    override val otherCity = "Andere stad"
    override val noCity = "Geen stad"
    override val findCity = "Stad zoeken"
    override val cityHint = "Begin de naam te typen"
    override val yourCity = "Jouw stad"
    override val yourCityHint = "Die staat bovenaan bij het kiezen. Anderen zien hem niet."
    override val noTopicsInCity = "Nog geen onderwerpen in deze stad. Begin het eerste!"
    override val actions = "Acties"
    override val report = "Melden"
    override val reported = "Gemeld"
    override val reportQuestion = "Wat is er mis?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam of reclame"
        ReportReason.INSULT -> "Beledigingen"
        ReportReason.DANGER -> "Gevaarlijk advies of bedreiging"
        ReportReason.OTHER -> "Iets anders"
    }
    override val block = "Loper verbergen"
    override fun blockQuestion(nickname: String) = "$nickname verbergen?"
    override val blockHint =
        "Je ziet geen onderwerpen en reacties van deze loper meer. De loper merkt dit niet. In je profiel kun je dit terugdraaien."
    override val profile = "Profiel"
    override val blockedRunners = "Verborgen lopers"
    override val nobodyBlocked = "Je hebt niemand verborgen."
    override val unblock = "Weer tonen"
    override val moderation = "Moderatie"
    override val noReports = "Geen nieuwe meldingen."
    override val hide = "Voor iedereen verbergen"
    override val hideQuestion = "Voor iedereen verbergen?"
    override val dismiss = "Laten staan"
    override val ban = "Schrijven verbieden"
    override fun banQuestion(nickname: String) = "$nickname verbieden te schrijven?"
    override val banHint = "De loper kan dan alleen lezen. Je kunt het verbod op dit scherm opheffen."
    override val bannedRunners = "Mogen niet schrijven"
    override val unban = "Toestaan"
    override fun invalidNickname(min: Int, max: Int) =
        "Bijnaam: $min tot $max letters, cijfers en _, zonder Latijnse en Cyrillische letters te mengen"
    override val nicknameTaken = "Deze bijnaam is al bezet"
    override val nicknameNeeded = "Kies eerst een bijnaam"
    override val writingBanned = "Een moderator heeft je verboden te schrijven"
    override val postNotFound = "Dit onderwerp of deze reactie bestaat niet meer"
    override val runnerNotFound = "Deze loper bestaat niet"
    override val moderatorOnly = "Dat kan alleen een moderator"
    override val topicIncomplete = "Vul de titel en de tekst in"
    override val cityNotFound = "Deze stad staat niet in de lijst"
}
