package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object ItalianCommunityStrings : CommunityStrings {
    override val title = "Community"
    override val rulesTitle = "Regole"
    override val rules = listOf(
        "Rispetta gli altri: niente insulti o minacce.",
        "Niente pubblicità o spam.",
        "Non pubblicare dati personali altrui né il tuo indirizzo.",
        "I consigli di altri runner non sostituiscono un medico.",
    )
    override val nickname = "Nickname"
    override fun nicknameHint(min: Int, max: Int) =
        "Gli altri lo vedranno, la tua email non la vedrà nessuno. Da $min a $max lettere, cifre e _"
    override val acceptRules = "Accetta le regole ed entra"
    override val noTopics = "Ancora nessuna discussione. Inizia la prima!"
    override val newTopic = "Nuova discussione"
    override val topicTitle = "Titolo"
    override val topicText = "Testo"
    override val publish = "Pubblica"
    override val showMore = "Mostra altro"
    override fun commentCount(count: Int) = "Commenti: $count"
    override val noComments = "Ancora nessun commento."
    override val showEarlier = "Mostra precedenti"
    override val yourComment = "Il tuo commento"
    override val send = "Invia"
    override val deleteTopicQuestion = "Eliminare la discussione con tutti i commenti?"
    override val deleteCommentQuestion = "Eliminare il commento?"
    override val cannotBeRestored = "Non si potrà recuperare."
    override val city = "Città"
    override val allCities = "Tutte le città"
    override val otherCity = "Altra città"
    override val noCity = "Senza città"
    override val findCity = "Cerca città"
    override val cityHint = "Inizia a scrivere il nome"
    override val yourCity = "La tua città"
    override val yourCityHint = "Compare per prima nella scelta. Gli altri non la vedono."
    override val noTopicsInCity = "Non ci sono ancora discussioni in questa città. Apri la prima!"
    override val actions = "Azioni"
    override val report = "Segnala"
    override val reported = "Segnalato"
    override val reportQuestion = "Qual è il problema?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam o pubblicità"
        ReportReason.INSULT -> "Insulti"
        ReportReason.DANGER -> "Consiglio pericoloso o minaccia"
        ReportReason.OTHER -> "Altro"
    }
    override val block = "Nascondi runner"
    override fun blockQuestion(nickname: String) = "Nascondere $nickname?"
    override val blockHint = "Non vedrai più discussioni e commenti di questo runner. Non lo saprà. Puoi annullare nel profilo."
    override val profile = "Profilo"
    override val blockedRunners = "Runner nascosti"
    override val nobodyBlocked = "Non hai nascosto nessuno."
    override val unblock = "Mostra"
    override val moderation = "Moderazione"
    override val noReports = "Nessuna nuova segnalazione."
    override val hide = "Nascondi a tutti"
    override val hideQuestion = "Nascondere a tutti?"
    override val dismiss = "Mantieni"
    override val ban = "Vieta di scrivere"
    override fun banQuestion(nickname: String) = "Vietare a $nickname di scrivere?"
    override val banHint = "Il runner potrà solo leggere. Il divieto si può togliere in questa schermata."
    override val bannedRunners = "Non possono scrivere"
    override val unban = "Consenti"
    override fun invalidNickname(min: Int, max: Int) =
        "Nickname: da $min a $max lettere, cifre e _, senza mescolare lettere latine e cirilliche"
    override val nicknameTaken = "Questo nickname è già in uso"
    override val nicknameNeeded = "Prima scegli un nickname"
    override val writingBanned = "Un moderatore ti ha vietato di scrivere"
    override val postNotFound = "Questa discussione o questo commento non esiste più"
    override val runnerNotFound = "Questo runner non esiste"
    override val moderatorOnly = "Può farlo solo un moderatore"
    override val topicIncomplete = "Compila titolo e testo"
    override val cityNotFound = "Questa città non è nell'elenco"
}
