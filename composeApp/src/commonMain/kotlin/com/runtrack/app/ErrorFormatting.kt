package com.runtrack.app

import com.runtrack.app.i18n.Strings
import com.runtrack.auth.CredentialRules
import com.runtrack.domain.ai.phraseExamples
import com.runtrack.domain.community.NewGroup
import com.runtrack.domain.community.NicknameRules
import com.runtrack.domain.gpx.MAX_TRACK_METERS
import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.week.PlannedWorkout
import com.runtrack.error.AppError
import com.runtrack.error.SeriesExample
import com.runtrack.error.StepProblem

/** Причина ошибки словами. Общая для всех языков: переводятся только фразы, а не выбор между ними. */
internal fun Strings.describe(error: AppError): String = when (error) {
    AppError.InvalidEmail -> invalidEmail
    AppError.PasswordTooShort -> passwordTooShort(CredentialRules.MIN_PASSWORD_LENGTH)
    AppError.PasswordTooLong -> passwordTooLong(CredentialRules.MAX_PASSWORD_LENGTH)
    AppError.PasswordBlank -> passwordBlank
    AppError.EmailTaken -> emailTaken
    AppError.WrongCredentials -> wrongCredentials
    AppError.SessionExpired -> sessionExpired

    AppError.InvalidNickname -> community.invalidNickname(NicknameRules.MIN_LENGTH, NicknameRules.MAX_LENGTH)
    AppError.NicknameTaken -> community.nicknameTaken
    AppError.NicknameNeeded -> community.nicknameNeeded
    AppError.WritingBanned -> community.writingBanned
    AppError.PostNotFound -> community.postNotFound
    AppError.RunnerNotFound -> community.runnerNotFound
    AppError.ModeratorOnly -> community.moderatorOnly
    AppError.TopicIncomplete -> community.topicIncomplete
    AppError.CityNotFound -> community.cityNotFound
    AppError.GroupNotFound -> community.groupNotFound
    AppError.GroupNameNeeded -> community.groupNameNeeded
    AppError.TooManyGroups -> community.tooManyGroups(NewGroup.MAX_OWN_GROUPS)

    AppError.NoConnection -> noConnection
    AppError.TooManyAttempts -> tooManyAttempts
    AppError.InvalidRequest -> invalidRequest
    AppError.RequestTooLarge -> requestTooLarge
    AppError.UnsupportedContent -> unsupportedContent
    AppError.Internal -> internalError
    is AppError.ServerStatus -> serverStatus(error.status)

    AppError.PhraseNotUnderstood -> "$phraseNotUnderstood. ${examples()}"
    AppError.PhraseTooLong -> phraseTooLong
    is AppError.UnknownNumber -> "${unknownNumber(error.number)}. ${examples()}"
    AppError.NumbersTooBig -> numbersTooBig
    AppError.RestNotInTime -> "$restNotInTime. ${forExample(language.phraseExamples.series)}"
    is AppError.RepTimesMismatch -> repTimesMismatch(error.reps, error.times)
    AppError.ImplausiblePace -> implausiblePace
    AppError.TimeAndPaceDiffer -> timeAndPaceDiffer
    AppError.AiNotUnderstood -> aiNotUnderstood
    AppError.AiUnavailable -> aiUnavailable
    AppError.AnalysisNotConfigured -> analysis.notConfigured
    AppError.AnalysisUnreliable -> analysis.unreliable

    is AppError.PlanDistanceNeeded -> "$planDistanceNeeded. ${phraseExample(error.example)}"
    is AppError.PlanTimeNeeded -> "$planTimeNeeded. ${phraseExample(error.example)}"
    is AppError.PlanSeriesNeeded -> "$planSeriesNeeded. ${phraseExample(error.example)}"

    AppError.WorkoutExists -> workoutExists
    AppError.WorkoutNotFound -> workoutNotFound
    AppError.TemplateExists -> templateExists
    AppError.TemplateNotFound -> templateNotFound
    AppError.TemplateIdMismatch -> templateIdMismatch
    AppError.TooManyTemplates -> tooManyTemplates(TemplateLibrary.MAX_OWN_TEMPLATES)
    AppError.TooManyPlanned -> tooManyPlanned(PlannedWorkout.MAX_PER_DAY)
    AppError.TemplateTitleNeeded -> templateTitleNeeded
    is AppError.WrongTemplateStep -> "${step(error.number)}: ${describe(error.problem)}"

    AppError.RoutesNotConfigured -> routesNotConfigured
    AppError.RoutesUnavailable -> routesUnavailable
    AppError.RoutesLimitReached -> routesLimitReached
    AppError.RouteNotFound -> routeNotFound
    AppError.PlaceNotFound -> placeNotFound

    is AppError.UnsupportedFormat ->
        if (error.supportedExtensions.isEmpty()) importOff else onlyFormats(error.supportedExtensions.joinToString { ".$it" })
    AppError.FileTooLarge -> fileTooLarge
    AppError.FileUnreadable -> fileUnreadable
    AppError.NotGpx -> notGpx
    AppError.NotFit -> notFit
    AppError.NotRunning -> notRunning
    AppError.GpxSeveralTracks -> gpxSeveralTracks
    AppError.GpxNoTime -> gpxNoTime
    AppError.GpxWrongTime -> gpxWrongTime
    AppError.GpxWrongPosition -> gpxWrongPosition
    AppError.GpxNoRun -> gpxNoRun
    AppError.GpxTimeDisorder -> gpxTimeDisorder
    AppError.GpxWrongDate -> gpxWrongDate
    AppError.GpxTooLong -> gpxTooLong
    AppError.GpxNoMovement -> gpxNoMovement
    AppError.GpxTooFar -> gpxTooFar(formatDistance(MAX_TRACK_METERS))
    AppError.GpxTooFast -> gpxTooFast
}

private fun Strings.describe(problem: StepProblem): String = when (problem) {
    StepProblem.NO_TITLE -> stepTitleNeeded
    StepProblem.WRONG_DURATION -> stepDuration(formatMinutes(TemplateStep.MAX_AMOUNT))
    StepProblem.WRONG_DISTANCE -> stepDistance(TemplateStep.MAX_AMOUNT)
    StepProblem.WRONG_COUNT -> stepCount(TemplateStep.MAX_AMOUNT)
    StepProblem.WRONG_REPS -> stepReps(TemplateStep.MAX_REPS)
    StepProblem.WRONG_REST -> stepRest(formatMinutes(TemplateStep.MAX_REST_SEC))
}

/** Поле ждёт минуты и секунды, без часов, поэтому и границу называем так же. */
private fun formatMinutes(totalSec: Int): String = formatPace(totalSec.toLong())

private fun Strings.examples(): String = forExample(phraseExamplesText())

/** «10 км за 55 минут или 6x200 по 29, отдых 2 мин». */
internal fun Strings.phraseExamplesText(): String = language.phraseExamples.let { phrasePlaceholder(it.run(unit), it.series) }

/** «Например: 6x200 по 1:00». */
internal fun Strings.phraseExample(example: SeriesExample): String {
    val length = example.distanceMeters?.let { "x$it" }.orEmpty()
    val inTime = language.phraseExamples.inTime
    // Двоеточие пишется слитно с числом, а слово отдельно
    val separator = if (inTime == ":") "" else " "
    return forExample("${example.reps}$length$separator$inTime ${formatDuration(example.timeSec)}")
}
