package com.runtrack.app.i18n

internal object ItalianAnalysisStrings : AnalysisStrings {
    override val title = "Analisi con IA"
    override val explainWorkout = "Spiega l’allenamento"
    override val explainWeek = "Spiega la settimana"
    override val thinking = "L’IA sta leggendo i numeri. Possono volerci fino a due minuti."
    override val summary = "Cosa è andato bene"
    override val attention = "A cosa fare attenzione"
    override val disclaimer =
        "Testo scritto dall’IA in base ai numeri del tuo diario. I numeri li calcola l’app, ma l’IA può sbagliare le parole."
    override val notConfigured = "L’analisi con IA non è attiva sul server"
    override val unreliable = "L’IA ha sbagliato i numeri, quindi la risposta non viene mostrata. Riprova"
    override val phraseReadByAi = "L’IA ha interpretato questa frase. Controlla i numeri e la data."
    override fun unusedNumbers(numbers: String) = "Non incluso: $numbers"
}
