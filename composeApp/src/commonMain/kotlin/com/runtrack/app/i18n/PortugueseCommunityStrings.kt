package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object PortugueseCommunityStrings : CommunityStrings {
    override val title = "Comunidade"
    override val rulesTitle = "Regras"
    override val rules = listOf(
        "Respeite os outros: sem insultos nem ameaças.",
        "Sem publicidade nem spam.",
        "Não publique dados pessoais de outros nem o seu endereço.",
        "Os conselhos de outros corredores não substituem um médico.",
    )
    override val nickname = "Apelido"
    override fun nicknameHint(min: Int, max: Int) =
        "Os outros vão vê-lo; o seu e-mail ninguém vê. De $min a $max letras, números e _"
    override val acceptRules = "Aceitar as regras e entrar"
    override val noTopics = "Ainda não há tópicos. Crie o primeiro!"
    override val newTopic = "Novo tópico"
    override val topicTitle = "Título"
    override val topicText = "Texto"
    override val publish = "Publicar"
    override val showMore = "Mostrar mais"
    override fun commentCount(count: Int) = "Comentários: $count"
    override val noComments = "Ainda não há comentários."
    override val showEarlier = "Mostrar anteriores"
    override val yourComment = "Seu comentário"
    override val send = "Enviar"
    override val deleteTopicQuestion = "Excluir o tópico com todos os comentários?"
    override val deleteCommentQuestion = "Excluir o comentário?"
    override val cannotBeRestored = "Não será possível recuperar."
    override val city = "Cidade"
    override val allCities = "Todas as cidades"
    override val otherCity = "Outra cidade"
    override val noCity = "Sem cidade"
    override val findCity = "Buscar cidade"
    override val cityHint = "Comece a digitar o nome"
    override val yourCity = "Sua cidade"
    override val yourCityHint = "Ela aparece primeiro ao escolher a cidade. Os outros não a veem."
    override val noTopicsInCity = "Ainda não há tópicos nesta cidade. Crie o primeiro!"
    override val actions = "Ações"
    override val report = "Denunciar"
    override val reported = "Denúncia enviada"
    override val reportQuestion = "Qual é o problema?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam ou publicidade"
        ReportReason.INSULT -> "Insultos"
        ReportReason.DANGER -> "Conselho perigoso ou ameaça"
        ReportReason.OTHER -> "Outro motivo"
    }
    override val block = "Ocultar corredor"
    override fun blockQuestion(nickname: String) = "Ocultar $nickname?"
    override val blockHint =
        "Você não verá mais os tópicos e comentários deste corredor. Ele não será avisado. É possível desfazer no perfil."
    override val profile = "Perfil"
    override val blockedRunners = "Corredores ocultos"
    override val nobodyBlocked = "Você não ocultou ninguém."
    override val unblock = "Mostrar"
    override val moderation = "Moderação"
    override val noReports = "Não há novas denúncias."
    override val hide = "Ocultar de todos"
    override val hideQuestion = "Ocultar de todos?"
    override val dismiss = "Manter"
    override val ban = "Proibir de escrever"
    override fun banQuestion(nickname: String) = "Proibir $nickname de escrever?"
    override val banHint = "O corredor só poderá ler. A proibição pode ser retirada nesta tela."
    override val bannedRunners = "Proibidos de escrever"
    override val unban = "Permitir"
    override fun invalidNickname(min: Int, max: Int) =
        "Apelido: de $min a $max letras, números e _, sem misturar letras latinas e cirílicas"
    override val nicknameTaken = "Este apelido já está em uso"
    override val nicknameNeeded = "Primeiro escolha um apelido"
    override val writingBanned = "Um moderador proibiu você de escrever"
    override val postNotFound = "Este tópico ou comentário não existe mais"
    override val runnerNotFound = "Este corredor não existe"
    override val moderatorOnly = "Só um moderador pode fazer isso"
    override val topicIncomplete = "Preencha o título e o texto"
    override val cityNotFound = "Esta cidade não está na lista"
}
