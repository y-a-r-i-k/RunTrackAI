package com.runtrack.app.i18n

internal object PolishAnalysisStrings : AnalysisStrings {
    override val title = "Analiza AI"
    override val explainWorkout = "Wyjaśnij trening"
    override val explainWeek = "Wyjaśnij tydzień"
    override val thinking = "AI czyta liczby. Może to potrwać do dwóch minut."
    override val summary = "Co się udało"
    override val attention = "Na co zwrócić uwagę"
    override val disclaimer =
        "Tekst napisała AI na podstawie liczb z dziennika. Liczby oblicza aplikacja, ale AI może się pomylić w słowach."
    override val notConfigured = "Analiza AI nie jest włączona na serwerze"
    override val unreliable = "AI pomyliła liczby, dlatego nie pokazujemy odpowiedzi. Spróbuj ponownie"
    override val phraseReadByAi = "To zdanie odczytała AI. Sprawdź liczby i datę."
    override fun unusedNumbers(numbers: String) = "Nie uwzględniono: $numbers"
}
