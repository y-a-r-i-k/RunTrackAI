package com.runtrack.app.i18n


/** Слова для ошибок. Какой ошибке какая фраза соответствует, решает [describe]. */
internal interface ErrorStrings {
    // Вход
    val invalidEmail: String
    fun passwordTooShort(min: Int): String
    fun passwordTooLong(max: Int): String
    val passwordBlank: String
    val emailTaken: String
    val wrongCredentials: String
    val sessionExpired: String

    // Связь с сервером
    val noConnection: String
    val tooManyAttempts: String
    val invalidRequest: String
    val requestTooLarge: String
    val unsupportedContent: String
    val internalError: String
    fun serverStatus(status: Int): String

    // Разбор фразы
    val phraseNotUnderstood: String
    val phraseTooLong: String
    fun unknownNumber(number: String): String
    val numbersTooBig: String
    val restNotInTime: String
    fun repTimesMismatch(reps: Int, times: Int): String
    val implausiblePace: String
    val timeAndPaceDiffer: String
    val aiNotUnderstood: String
    val aiUnavailable: String

    // Результат по плану, дальше идёт пример
    val planDistanceNeeded: String
    val planTimeNeeded: String
    val planSeriesNeeded: String

    // Тренировки и шаблоны
    val workoutExists: String
    val workoutNotFound: String
    val templateExists: String
    val templateNotFound: String
    val templateIdMismatch: String
    fun tooManyTemplates(max: Int): String
    fun tooManyPlanned(max: Int): String
    val templateTitleNeeded: String

    // Шаг шаблона, перед этим идёт его номер
    val stepTitleNeeded: String
    fun stepDuration(max: String): String
    fun stepDistance(max: Int): String
    fun stepCount(max: Int): String
    fun stepReps(max: Int): String
    fun stepRest(max: String): String

    // Маршруты
    val routesNotConfigured: String
    val routesUnavailable: String
    val routesLimitReached: String
    val routeNotFound: String
    val placeNotFound: String

    // Импорт файла
    fun onlyFormats(formats: String): String
    val importOff: String
    val fileTooLarge: String
    val fileUnreadable: String
    val notGpx: String
    val notFit: String
    val notRunning: String
    val gpxSeveralTracks: String
    val gpxNoTime: String
    val gpxWrongTime: String
    val gpxWrongPosition: String
    val gpxNoRun: String
    val gpxTimeDisorder: String
    val gpxWrongDate: String
    val gpxTooLong: String
    val gpxNoMovement: String
    fun gpxTooFar(limit: String): String
    val gpxTooFast: String
}
