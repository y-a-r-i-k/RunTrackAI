package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object GermanCommunityStrings : CommunityStrings {
    override val title = "Community"
    override val rulesTitle = "Regeln"
    override val rules = listOf(
        "Respektiere andere: keine Beleidigungen oder Drohungen.",
        "Keine Werbung und kein Spam.",
        "Veröffentliche keine fremden persönlichen Daten und nicht deine Adresse.",
        "Tipps anderer Läufer ersetzen keinen Arzt.",
    )
    override val nickname = "Nickname"
    override fun nicknameHint(min: Int, max: Int) =
        "Andere sehen ihn, deine E-Mail sieht niemand. $min bis $max Buchstaben, Ziffern und _"
    override val acceptRules = "Regeln akzeptieren und beitreten"
    override val noTopics = "Noch keine Themen. Starte das erste!"
    override val newTopic = "Neues Thema"
    override val topicTitle = "Titel"
    override val topicText = "Text"
    override val publish = "Veröffentlichen"
    override val showMore = "Mehr anzeigen"
    override fun commentCount(count: Int) = "Kommentare: $count"
    override val noComments = "Noch keine Kommentare."
    override val showEarlier = "Frühere anzeigen"
    override val yourComment = "Dein Kommentar"
    override val send = "Senden"
    override val deleteTopicQuestion = "Thema mit allen Kommentaren löschen?"
    override val deleteCommentQuestion = "Kommentar löschen?"
    override val cannotBeRestored = "Das lässt sich nicht rückgängig machen."
    override val city = "Stadt"
    override val allCities = "Alle Städte"
    override val otherCity = "Andere Stadt"
    override val noCity = "Ohne Stadt"
    override val findCity = "Stadt suchen"
    override val cityHint = "Gib den Namen ein"
    override val yourCity = "Deine Stadt"
    override val yourCityHint = "Sie steht bei der Auswahl oben. Andere sehen sie nicht."
    override val noTopicsInCity = "In dieser Stadt gibt es noch keine Themen. Starte das erste!"
    override val actions = "Aktionen"
    override val report = "Melden"
    override val reported = "Gemeldet"
    override val reportQuestion = "Was ist das Problem?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam oder Werbung"
        ReportReason.INSULT -> "Beleidigungen"
        ReportReason.DANGER -> "Gefährlicher Rat oder Drohung"
        ReportReason.OTHER -> "Etwas anderes"
    }
    override val block = "Läufer ausblenden"
    override fun blockQuestion(nickname: String) = "$nickname ausblenden?"
    override val blockHint =
        "Du siehst keine Themen und Kommentare dieses Läufers mehr. Er erfährt davon nichts. Im Profil kannst du das rückgängig machen."
    override val profile = "Profil"
    override val blockedRunners = "Ausgeblendete Läufer"
    override val nobodyBlocked = "Du hast niemanden ausgeblendet."
    override val unblock = "Einblenden"
    override val moderation = "Moderation"
    override val noReports = "Keine neuen Meldungen."
    override val hide = "Für alle ausblenden"
    override val hideQuestion = "Für alle ausblenden?"
    override val dismiss = "Behalten"
    override val ban = "Schreiben verbieten"
    override fun banQuestion(nickname: String) = "$nickname das Schreiben verbieten?"
    override val banHint = "Der Läufer kann dann nur noch lesen. Das Verbot lässt sich auf dieser Seite aufheben."
    override val bannedRunners = "Schreibverbot"
    override val unban = "Erlauben"
    override fun invalidNickname(min: Int, max: Int) =
        "Nickname: $min bis $max Buchstaben, Ziffern und _, lateinische und kyrillische Buchstaben nicht mischen"
    override val nicknameTaken = "Dieser Nickname ist schon vergeben"
    override val nicknameNeeded = "Wähle zuerst einen Nickname"
    override val writingBanned = "Ein Moderator hat dir das Schreiben verboten"
    override val postNotFound = "Dieses Thema oder diesen Kommentar gibt es nicht mehr"
    override val runnerNotFound = "Diesen Läufer gibt es nicht"
    override val moderatorOnly = "Das darf nur ein Moderator"
    override val topicIncomplete = "Fülle Titel und Text aus"
    override val cityNotFound = "Diese Stadt ist nicht in der Liste"
}
