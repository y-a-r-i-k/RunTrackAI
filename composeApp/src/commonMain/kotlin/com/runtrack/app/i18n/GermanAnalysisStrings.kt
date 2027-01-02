package com.runtrack.app.i18n

internal object GermanAnalysisStrings : AnalysisStrings {
    override val title = "KI-Analyse"
    override val explainWorkout = "Training erklären"
    override val explainWeek = "Woche erklären"
    override val thinking = "Die KI liest die Zahlen. Das kann bis zu zwei Minuten dauern."
    override val summary = "Was gut lief"
    override val attention = "Worauf achten"
    override val disclaimer =
        "Von einer KI anhand der Zahlen aus deinem Tagebuch geschrieben. Die Zahlen berechnet die App, aber die KI kann sich im Text irren."
    override val notConfigured = "Die KI-Analyse ist auf dem Server nicht aktiviert"
    override val unreliable = "Die KI hat Zahlen verwechselt, deshalb wird die Antwort nicht gezeigt. Versuche es noch einmal"
    override val phraseReadByAi = "Die KI hat diesen Satz ausgewertet. Prüfe die Zahlen und das Datum."
    override fun unusedNumbers(numbers: String) = "Nicht übernommen: $numbers"
}
