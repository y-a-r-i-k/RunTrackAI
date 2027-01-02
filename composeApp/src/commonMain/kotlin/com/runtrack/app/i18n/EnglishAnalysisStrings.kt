package com.runtrack.app.i18n

internal object EnglishAnalysisStrings : AnalysisStrings {
    override val title = "AI analysis"
    override val explainWorkout = "Explain this workout"
    override val explainWeek = "Explain this week"
    override val thinking = "The AI is reading the numbers. This can take up to two minutes."
    override val summary = "What went well"
    override val attention = "What to notice"
    override val disclaimer =
        "Written by AI from the numbers in your diary. The app calculates the numbers, but the AI can get the wording wrong."
    override val notConfigured = "AI analysis is not enabled on the server"
    override val unreliable = "The AI got the numbers wrong, so its answer is not shown. Try again"
    override val phraseReadByAi = "The AI read this phrase. Check the numbers and the date."
    override fun unusedNumbers(numbers: String) = "Left out: $numbers"
}
