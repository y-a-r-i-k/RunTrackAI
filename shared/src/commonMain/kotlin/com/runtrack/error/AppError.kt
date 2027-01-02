package com.runtrack.error

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Что пошло не так. Это причина, а не готовая фраза: сервер и логика не знают языка пользователя,
 * слова подбирает экран. Поэтому при смене языка переводится и ошибка, которая уже показана.
 *
 * По сети уходит код из SerialName, например {"type":"email_taken"}. Менять эти коды нельзя:
 * уже установленное приложение перестанет понимать сервер.
 */
@Serializable
sealed interface AppError {

    // Вход и регистрация

    @Serializable @SerialName("invalid_email")
    data object InvalidEmail : AppError

    @Serializable @SerialName("password_too_short")
    data object PasswordTooShort : AppError

    @Serializable @SerialName("password_too_long")
    data object PasswordTooLong : AppError

    @Serializable @SerialName("password_blank")
    data object PasswordBlank : AppError

    @Serializable @SerialName("email_taken")
    data object EmailTaken : AppError

    /** Одна причина на оба случая: не подсказываем, что именно неверно, почта или пароль. */
    @Serializable @SerialName("wrong_credentials")
    data object WrongCredentials : AppError

    @Serializable @SerialName("session_expired")
    data object SessionExpired : AppError

    // «Сообщество»

    @Serializable @SerialName("invalid_nickname")
    data object InvalidNickname : AppError

    @Serializable @SerialName("nickname_taken")
    data object NicknameTaken : AppError

    /** Писать можно только под ником. */
    @Serializable @SerialName("nickname_needed")
    data object NicknameNeeded : AppError

    /** Модератор запретил этому бегуну писать. */
    @Serializable @SerialName("writing_banned")
    data object WritingBanned : AppError

    /** Темы или комментария уже нет. */
    @Serializable @SerialName("post_not_found")
    data object PostNotFound : AppError

    @Serializable @SerialName("runner_not_found")
    data object RunnerNotFound : AppError

    @Serializable @SerialName("moderator_only")
    data object ModeratorOnly : AppError

    /** Не заполнен заголовок или текст. */
    @Serializable @SerialName("topic_incomplete")
    data object TopicIncomplete : AppError

    /** Такого города нет в списке сервера. */
    @Serializable @SerialName("city_not_found")
    data object CityNotFound : AppError

    /** Группы нет, или она недоступна этому бегуну. */
    @Serializable @SerialName("group_not_found")
    data object GroupNotFound : AppError

    @Serializable @SerialName("group_name_needed")
    data object GroupNameNeeded : AppError

    /** Один бегун основал слишком много групп. */
    @Serializable @SerialName("too_many_groups")
    data object TooManyGroups : AppError

    // Связь с сервером

    @Serializable @SerialName("no_connection")
    data object NoConnection : AppError

    @Serializable @SerialName("too_many_attempts")
    data object TooManyAttempts : AppError

    @Serializable @SerialName("invalid_request")
    data object InvalidRequest : AppError

    @Serializable @SerialName("request_too_large")
    data object RequestTooLarge : AppError

    @Serializable @SerialName("unsupported_content")
    data object UnsupportedContent : AppError

    @Serializable @SerialName("internal")
    data object Internal : AppError

    /** Сервер ответил ошибкой, но причину не назвал. */
    @Serializable @SerialName("server_status")
    data class ServerStatus(val status: Int) : AppError

    // Разбор фразы

    @Serializable @SerialName("phrase_not_understood")
    data object PhraseNotUnderstood : AppError

    @Serializable @SerialName("phrase_too_long")
    data object PhraseTooLong : AppError

    @Serializable @SerialName("unknown_number")
    data class UnknownNumber(val number: String) : AppError

    @Serializable @SerialName("numbers_too_big")
    data object NumbersTooBig : AppError

    @Serializable @SerialName("rest_not_in_time")
    data object RestNotInTime : AppError

    @Serializable @SerialName("rep_times_mismatch")
    data class RepTimesMismatch(val reps: Int, val times: Int) : AppError

    @Serializable @SerialName("implausible_pace")
    data object ImplausiblePace : AppError

    @Serializable @SerialName("time_and_pace_differ")
    data object TimeAndPaceDiffer : AppError

    @Serializable @SerialName("ai_not_understood")
    data object AiNotUnderstood : AppError

    @Serializable @SerialName("ai_unavailable")
    data object AiUnavailable : AppError

    // ИИ-анализ

    /** На сервере не включён ИИ. */
    @Serializable @SerialName("analysis_not_configured")
    data object AnalysisNotConfigured : AppError

    /** Модель назвала числа, которых не было в данных, или ответила не по форме. Такой ответ не показываем. */
    @Serializable @SerialName("analysis_unreliable")
    data object AnalysisUnreliable : AppError

    // Результат по плану. example это подсказка с числами из самого плана

    @Serializable @SerialName("plan_distance_needed")
    data class PlanDistanceNeeded(val example: SeriesExample) : AppError

    @Serializable @SerialName("plan_time_needed")
    data class PlanTimeNeeded(val example: SeriesExample) : AppError

    @Serializable @SerialName("plan_series_needed")
    data class PlanSeriesNeeded(val example: SeriesExample) : AppError

    // Тренировки и шаблоны

    @Serializable @SerialName("workout_exists")
    data object WorkoutExists : AppError

    @Serializable @SerialName("workout_not_found")
    data object WorkoutNotFound : AppError

    @Serializable @SerialName("template_exists")
    data object TemplateExists : AppError

    @Serializable @SerialName("template_not_found")
    data object TemplateNotFound : AppError

    @Serializable @SerialName("template_id_mismatch")
    data object TemplateIdMismatch : AppError

    @Serializable @SerialName("too_many_templates")
    data object TooManyTemplates : AppError

    @Serializable @SerialName("template_title_needed")
    data object TemplateTitleNeeded : AppError

    /** [number] считается с единицы, как на экране. */
    @Serializable @SerialName("wrong_template_step")
    data class WrongTemplateStep(val number: Int, val problem: StepProblem) : AppError

    /** На один день поставлено больше тренировок, чем разрешено. */
    @Serializable @SerialName("too_many_planned")
    data object TooManyPlanned : AppError

    // Маршруты

    /** На сервере нет ключа движка маршрутизации. */
    @Serializable @SerialName("routes_not_configured")
    data object RoutesNotConfigured : AppError

    @Serializable @SerialName("routes_unavailable")
    data object RoutesUnavailable : AppError

    /** Движок ограничивает число запросов по нашему ключу. */
    @Serializable @SerialName("routes_limit_reached")
    data object RoutesLimitReached : AppError

    @Serializable @SerialName("route_not_found")
    data object RouteNotFound : AppError

    @Serializable @SerialName("place_not_found")
    data object PlaceNotFound : AppError

    // Импорт файла

    /** Пустой список значит, что импорт выключен. */
    @Serializable @SerialName("unsupported_format")
    data class UnsupportedFormat(val supportedExtensions: List<String>) : AppError

    @Serializable @SerialName("file_too_large")
    data object FileTooLarge : AppError

    @Serializable @SerialName("file_unreadable")
    data object FileUnreadable : AppError

    @Serializable @SerialName("not_gpx")
    data object NotGpx : AppError

    @Serializable @SerialName("not_fit")
    data object NotFit : AppError

    /** Часы записали другой вид спорта. */
    @Serializable @SerialName("not_running")
    data object NotRunning : AppError

    @Serializable @SerialName("gpx_several_tracks")
    data object GpxSeveralTracks : AppError

    @Serializable @SerialName("gpx_no_time")
    data object GpxNoTime : AppError

    @Serializable @SerialName("gpx_wrong_time")
    data object GpxWrongTime : AppError

    @Serializable @SerialName("gpx_wrong_position")
    data object GpxWrongPosition : AppError

    @Serializable @SerialName("gpx_no_run")
    data object GpxNoRun : AppError

    @Serializable @SerialName("gpx_time_disorder")
    data object GpxTimeDisorder : AppError

    @Serializable @SerialName("gpx_wrong_date")
    data object GpxWrongDate : AppError

    @Serializable @SerialName("gpx_too_long")
    data object GpxTooLong : AppError

    @Serializable @SerialName("gpx_no_movement")
    data object GpxNoMovement : AppError

    @Serializable @SerialName("gpx_too_far")
    data object GpxTooFar : AppError

    @Serializable @SerialName("gpx_too_fast")
    data object GpxTooFast : AppError
}

/** Что не так в шаге шаблона. Границы экран берёт из TemplateStep, поэтому здесь их нет. */
@Serializable
enum class StepProblem { NO_TITLE, WRONG_DURATION, WRONG_DISTANCE, WRONG_COUNT, WRONG_REPS, WRONG_REST }

/** Числа для примера фразы: «6x200 по 1:00». Без [distanceMeters] получится «6 по 1:00». */
@Serializable
data class SeriesExample(val reps: Int, val distanceMeters: Int?, val timeSec: Int)
