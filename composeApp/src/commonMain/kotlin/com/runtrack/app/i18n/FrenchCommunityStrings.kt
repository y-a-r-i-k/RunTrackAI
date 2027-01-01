package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object FrenchCommunityStrings : CommunityStrings {
    override val title = "Communauté"
    override val rulesTitle = "Règles"
    override val rules = listOf(
        "Respectez les autres : ni insultes ni menaces.",
        "Ni publicité ni spam.",
        "Ne publiez pas les données personnelles d'autrui ni votre adresse.",
        "Les conseils d'autres coureurs ne remplacent pas un médecin.",
    )
    override val nickname = "Pseudo"
    override fun nicknameHint(min: Int, max: Int) =
        "Les autres le verront, personne ne verra votre e-mail. De $min à $max lettres, chiffres et _"
    override val acceptRules = "Accepter les règles et entrer"
    override val noTopics = "Aucun sujet pour l'instant. Lancez le premier !"
    override val newTopic = "Nouveau sujet"
    override val topicTitle = "Titre"
    override val topicText = "Texte"
    override val publish = "Publier"
    override val showMore = "Afficher plus"
    override fun commentCount(count: Int) = "Commentaires : $count"
    override val noComments = "Aucun commentaire pour l'instant."
    override val showEarlier = "Afficher les précédents"
    override val yourComment = "Votre commentaire"
    override val send = "Envoyer"
    override val deleteTopicQuestion = "Supprimer le sujet et tous ses commentaires ?"
    override val deleteCommentQuestion = "Supprimer le commentaire ?"
    override val cannotBeRestored = "Cette action est définitive."
    override val city = "Ville"
    override val allCities = "Toutes les villes"
    override val otherCity = "Autre ville"
    override val noCity = "Sans ville"
    override val findCity = "Chercher une ville"
    override val cityHint = "Commencez à saisir son nom"
    override val yourCity = "Votre ville"
    override val yourCityHint = "Elle apparaît en premier dans le choix. Les autres ne la voient pas."
    override val noTopicsInCity = "Pas encore de sujet dans cette ville. Lancez le premier !"
    override val actions = "Actions"
    override val report = "Signaler"
    override val reported = "Signalé"
    override val reportQuestion = "Quel est le problème ?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam ou publicité"
        ReportReason.INSULT -> "Insultes"
        ReportReason.DANGER -> "Conseil dangereux ou menace"
        ReportReason.OTHER -> "Autre raison"
    }
    override val block = "Masquer le coureur"
    override fun blockQuestion(nickname: String) = "Masquer $nickname ?"
    override val blockHint =
        "Vous ne verrez plus les sujets ni les commentaires de ce coureur. Il ne sera pas prévenu. Vous pouvez annuler dans votre profil."
    override val profile = "Profil"
    override val blockedRunners = "Coureurs masqués"
    override val nobodyBlocked = "Vous n'avez masqué personne."
    override val unblock = "Réafficher"
    override val moderation = "Modération"
    override val noReports = "Aucun nouveau signalement."
    override val hide = "Masquer pour tous"
    override val hideQuestion = "Masquer pour tous ?"
    override val dismiss = "Garder"
    override val ban = "Interdire d'écrire"
    override fun banQuestion(nickname: String) = "Interdire à $nickname d'écrire ?"
    override val banHint = "Le coureur pourra seulement lire. L'interdiction peut être levée sur cet écran."
    override val bannedRunners = "Interdits d'écriture"
    override val unban = "Autoriser"
    override fun invalidNickname(min: Int, max: Int) =
        "Pseudo : de $min à $max lettres, chiffres et _, sans mélanger lettres latines et cyrilliques"
    override val nicknameTaken = "Ce pseudo est déjà pris"
    override val nicknameNeeded = "Choisissez d'abord un pseudo"
    override val writingBanned = "Un modérateur vous a interdit d'écrire"
    override val postNotFound = "Ce sujet ou commentaire n'existe plus"
    override val runnerNotFound = "Ce coureur n'existe pas"
    override val moderatorOnly = "Seul un modérateur peut le faire"
    override val topicIncomplete = "Remplissez le titre et le texte"
    override val cityNotFound = "Cette ville n'est pas dans la liste"
}
