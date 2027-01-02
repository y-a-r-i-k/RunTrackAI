package com.runtrack.app.i18n

internal object TurkishAnalysisStrings : AnalysisStrings {
    override val title = "Yapay zekâ analizi"
    override val explainWorkout = "Antrenmanı açıkla"
    override val explainWeek = "Haftayı açıkla"
    override val thinking = "Yapay zekâ sayıları okuyor. Bu iki dakikaya kadar sürebilir."
    override val summary = "Neler iyi gitti"
    override val attention = "Nelere dikkat etmeli"
    override val disclaimer =
        "Bu metni, günlüğünüzdeki sayılara göre yapay zekâ yazdı. Sayıları uygulama hesaplar, ancak yapay zekâ anlatımda yanılabilir."
    override val notConfigured = "Yapay zekâ analizi sunucuda etkin değil"
    override val unreliable = "Yapay zekâ sayıları yanlış yazdı, bu yüzden yanıt gösterilmiyor. Tekrar deneyin"
    override val phraseReadByAi = "Bu cümleyi yapay zekâ çözümledi. Sayıları ve tarihi kontrol edin."
    override fun unusedNumbers(numbers: String) = "Dahil edilmedi: $numbers"
}
