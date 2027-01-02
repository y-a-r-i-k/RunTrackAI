package com.runtrack.app.i18n

internal object SpanishAnalysisStrings : AnalysisStrings {
    override val title = "Análisis con IA"
    override val explainWorkout = "Explicar el entrenamiento"
    override val explainWeek = "Explicar la semana"
    override val thinking = "La IA está leyendo los datos. Puede tardar hasta dos minutos."
    override val summary = "Qué salió bien"
    override val attention = "En qué fijarse"
    override val disclaimer =
        "Texto escrito por IA a partir de los datos de tu diario. Los números los calcula la aplicación, pero la IA puede equivocarse al describirlos."
    override val notConfigured = "El análisis con IA no está activado en el servidor"
    override val unreliable = "La IA se equivocó con los números, así que no mostramos su respuesta. Inténtalo de nuevo"
    override val phraseReadByAi = "La IA interpretó esta frase. Comprueba los números y la fecha."
    override fun unusedNumbers(numbers: String) = "No incluido: $numbers"
}
