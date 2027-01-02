package com.runtrack.app.i18n

internal object PortugueseAnalysisStrings : AnalysisStrings {
    override val title = "Análise com IA"
    override val explainWorkout = "Explicar o treino"
    override val explainWeek = "Explicar a semana"
    override val thinking = "A IA está lendo os números. Pode levar até dois minutos."
    override val summary = "O que deu certo"
    override val attention = "No que prestar atenção"
    override val disclaimer =
        "Texto escrito por IA com base nos números do seu diário. O aplicativo calcula os números, mas a IA pode errar nas palavras."
    override val notConfigured = "A análise com IA não está ativada no servidor"
    override val unreliable = "A IA errou os números, por isso a resposta não é exibida. Tente novamente"
    override val phraseReadByAi = "A IA interpretou esta frase. Confira os números e a data."
    override fun unusedNumbers(numbers: String) = "Não incluído: $numbers"
}
