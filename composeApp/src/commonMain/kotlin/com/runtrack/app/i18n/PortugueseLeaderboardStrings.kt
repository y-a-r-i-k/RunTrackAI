package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object PortugueseLeaderboardStrings : LeaderboardStrings {
    override val title = "Classificações"
    override val weekDistance = "Distância nesta semana"
    override val streak = "Semanas seguidas"
    override fun weeksInRow(count: Int) = "$count sem."
    override val allCities = "Todas as cidades"
    override val allDistricts = "Todos os bairros"
    override val inCity = "Na cidade"
    override val outside = "Fora da cidade"
    override val everyone = "Todos"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Homens"
        Gender.FEMALE -> "Mulheres"
    }
    override val you = "você"
    override val empty = "Ainda não há nada aqui. Adicione uma corrida de um arquivo GPX ou FIT."
    override val rules =
        "Só contam corridas de arquivos GPX e FIT com registro de GPS, e o servidor lê os números deles. A cidade é " +
            "definida pelo meio da corrida e pode ser imprecisa perto do limite da cidade. Os tempos de 5 e 10 km são o " +
            "melhor trecho dentro de uma corrida. A semana conta se tiver pelo menos 2 corridas."
    override val participate = "Participar das classificações"
    override val participateHint =
        "Os outros verão seu apelido, a cidade e o bairro das corridas, a distância, os tempos e as datas dos recordes. Em uma " +
            "cidade pequena, isso pode bastar para reconhecer você. Se desativar, você some das tabelas na hora."
    override val nicknameNeeded = "Para participar, é preciso ter um apelido. Ele é escolhido na Comunidade."
    override val chooseNickname = "Escolher apelido"
    override val youAreExcluded = "Um moderador retirou você das classificações"
    override val gender = "Sexo"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Não informado"
        Gender.MALE -> "Masculino"
        Gender.FEMALE -> "Feminino"
    }
    override val genderHint = "Opcional. Se informar, você também aparece em “Homens” ou “Mulheres”."
    override fun reportQuestion(nickname: String) = "Denunciar $nickname?"
    override val reportHint = "Se o resultado parecer um erro ou uma viagem de carro, um moderador vai verificar."
    override val reports = "Resultados denunciados"
    override val excluded = "Retirados das classificações"
    override val exclude = "Retirar das classificações"
    override fun excludeQuestion(nickname: String) = "Retirar $nickname das classificações?"
    override val excludeHint = "O diário não será alterado. Você pode desfazer isso aqui."
    override val restore = "Restaurar"
}
