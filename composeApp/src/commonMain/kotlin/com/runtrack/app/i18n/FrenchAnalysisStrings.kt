package com.runtrack.app.i18n

internal object FrenchAnalysisStrings : AnalysisStrings {
    override val title = "Analyse par IA"
    override val explainWorkout = "Expliquer la séance"
    override val explainWeek = "Expliquer la semaine"
    override val thinking = "L’IA lit les chiffres. Cela peut prendre jusqu’à deux minutes."
    override val summary = "Ce qui a marché"
    override val attention = "À surveiller"
    override val disclaimer =
        "Texte rédigé par une IA à partir des chiffres de votre journal. L’application calcule les chiffres, mais l’IA peut se tromper dans ses phrases."
    override val notConfigured = "L’analyse par IA n’est pas activée sur le serveur"
    override val unreliable = "L’IA s’est trompée dans les chiffres, sa réponse n’est donc pas affichée. Réessayez"
    override val phraseReadByAi = "L’IA a interprété cette phrase. Vérifiez les chiffres et la date."
    override fun unusedNumbers(numbers: String) = "Non pris en compte : $numbers"
}
