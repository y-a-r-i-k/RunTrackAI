package com.runtrack.app.i18n

internal object DutchAnalysisStrings : AnalysisStrings {
    override val title = "AI-analyse"
    override val explainWorkout = "Training uitleggen"
    override val explainWeek = "Week uitleggen"
    override val thinking = "De AI leest de cijfers. Dit kan tot twee minuten duren."
    override val summary = "Wat goed ging"
    override val attention = "Waar je op kunt letten"
    override val disclaimer =
        "Geschreven door AI op basis van de cijfers in je dagboek. De app berekent de cijfers, maar de AI kan zich in de tekst vergissen."
    override val notConfigured = "AI-analyse staat op de server niet aan"
    override val unreliable = "De AI had de cijfers fout, daarom tonen we het antwoord niet. Probeer het opnieuw"
    override val phraseReadByAi = "De AI heeft deze zin gelezen. Controleer de getallen en de datum."
    override fun unusedNumbers(numbers: String) = "Niet meegenomen: $numbers"
}
