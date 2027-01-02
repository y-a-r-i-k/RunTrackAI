package com.runtrack.app.i18n

import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.statistics.Change
import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.i18n.Language

internal class RussianStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.RUSSIAN
    override val community = RussianCommunityStrings
    override val leaderboard = RussianLeaderboardStrings
    override val analysis = RussianAnalysisStrings
    override val profile = RussianProfileStrings

    override val languageLabel = "Язык"
    override val refresh = "Обновить"
    override val back = "Назад"
    override val cancel = "Отмена"
    override val save = "Сохранить"
    override val edit = "Изменить"
    override val delete = "Удалить"
    override val signOut = "Выйти"
    override val ok = "Понятно"

    override val signUpTitle = "Регистрация"
    override val signInTitle = "Вход"
    override val email = "Почта"
    override val password = "Пароль"
    override fun passwordHint(min: Int) = "Не короче $min символов"
    override val createAccount = "Создать аккаунт"
    override val signIn = "Войти"
    override val haveAccount = "Уже есть аккаунт? Войти"
    override val noAccount = "Нет аккаунта? Зарегистрироваться"
    override val signOutFailed = "Выйти не удалось"
    override val stillSignedIn = "Вы всё ещё в аккаунте, попробуйте ещё раз."

    override val diary = "Дневник"
    override val statistics = "Статистика"
    override val workouts = "Тренировки"
    override val routes = "Маршруты"
    override val settings = "Настройки"

    override val theme = "Тема"
    override val themeSystem = "Как в системе"
    override val themeLight = "Светлая"
    override val themeDark = "Тёмная"
    override val mainColor = "Основной цвет"
    override val mainColorHint = "Остальные цвета подстроятся под него."
    override val anyHue = "Любой оттенок"
    override val account = "Аккаунт"
    override val unitLabel = "Единицы расстояния"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Километры"
        DistanceUnit.MILES -> "Мили"
    }

    override val howWasRun = "Как побегали?"
    override fun phrasePlaceholder(run: String, series: String) = "$run или $series"
    override val parse = "Разобрать"
    override val uploadGpx = "Загрузить GPX / FIT"
    override val recordWorkout = "Записать тренировку"
    override val inWords = "Опишите словами"
    override val fromFile = "Или загрузите файл"
    override val gpxHint = "Подойдёт файл GPX / FIT из беговых часов или приложения, до 10 МБ. Перед сохранением всё можно проверить."
    override val fromPhone = "Или возьмите с телефона"
    override fun healthHint(days: Int) = "Пробежки за последние $days дней из часов и приложений, которые передают данные в Health Connect. Их можно выбрать перед добавлением."
    override val showRuns = "Показать пробежки"
    override fun noNewRuns(days: Int) = "Новых пробежек за последние $days дней нет. Проверьте, что ваше беговое приложение передаёт данные в Health Connect."
    override val similarInDiary = "Похожая уже есть в дневнике"
    override fun skippedRuns(count: Int) = "Пропущено записей: $count. В них нет дистанции или данные неправдоподобны."
    override fun addSelected(count: Int) = "Добавить в дневник: $count"
    override val changeLaterHint = "Все запишутся как лёгкие. Тип и самочувствие можно изменить в дневнике."
    override val healthNoAccess = "Нет доступа к пробежкам. Разрешите RunTrack AI читать тренировки и дистанцию в Health Connect."
    override val healthNotInstalled = "Health Connect не установлен или устарел. Установите его из Google Play."
    override val healthReadFailed = "Не получилось прочитать данные Health Connect. Попробуйте ещё раз."
    override val openHealthConnect = "Открыть Health Connect"
    override val healthPrivacyTitle = "Зачем нужен доступ к Health Connect"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI читает только тренировки и их дистанцию за последние $days дней и только когда вы нажимаете «Показать пробежки». На сервер отправляются лишь пробежки, которые вы добавили в дневник: дата, дистанция и время. В Health Connect приложение ничего не записывает. Отозвать доступ можно в любой момент в настройках Health Connect."
    override val noWorkouts = "Пока нет ни одной тренировки. Запишите первую!"
    override val editWorkout = "Изменить тренировку"
    override val checkDraft = "Проверьте, всё ли верно"
    override val distance = "Дистанция"
    override val time = "Время"
    override val date = "Дата"
    override val feeling = "Самочувствие"
    override val deleteWorkoutQuestion = "Удалить тренировку?"
    override val workoutCannotBeRestored = "Вернуть её будет нельзя."
    override fun forExample(value: String) = "Например: $value"

    override fun planResult(title: String) = "Результат по плану: $title"
    override val planHint =
        "Чтобы увидеть, где просел темп, перечислите время каждого отрезка через запятую. Если не назвать отдых, возьмём его из плана."
    override val recordWithoutPlan = "Записать без плана"

    override val kilometers = "км"
    override val miles = "ми"
    override val meters = "м"
    override val minutes = "мин"
    override val hours = "ч"

    override fun distanceInTime(distance: String, time: String) = "$distance за $time"
    override fun seriesInTime(series: String, time: String) = "$series по $time"
    override fun rest(time: String) = "отдых $time"
    override fun times(count: Int) = "$count раз"
    override fun total(time: String) = "всего $time"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Лёгкая"
        WorkoutType.LONG -> "Длительная"
        WorkoutType.INTERVALS -> "Интервалы"
        WorkoutType.TEMPO -> "Темповая"
        WorkoutType.RACE -> "Соревнование"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Очень тяжело"
        2 -> "Тяжело"
        3 -> "Нормально"
        4 -> "Легко"
        else -> "Очень легко"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Для всех"
        TemplateLevel.BEGINNER -> "Начинающий"
        TemplateLevel.INTERMEDIATE -> "Средний"
        TemplateLevel.ADVANCED -> "Опытный"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Разминка"
        TemplateCategory.COOL_DOWN -> "Заминка"
        TemplateCategory.RUN_WALK -> "Бег и ходьба"
        TemplateCategory.EASY_RUN -> "Лёгкий бег"
        TemplateCategory.INTERVALS -> "Интервалы"
        TemplateCategory.TEMPO -> "Темповая"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Время"
        StepUnit.METERS -> "Расстояние"
        StepUnit.TIMES -> "Число движений"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Минуты:секунды"
        StepUnit.METERS -> "Метры"
        StepUnit.TIMES -> "Сколько раз"
    }

    override val allLevels = "Все"
    override val createTemplate = "Создать шаблон"
    override val myTemplates = "Мои"
    override val readyTemplates = "Готовые"
    override val deleteTemplateQuestion = "Удалить шаблон?"
    override val templateCannotBeRestored = "Вернуть его будет нельзя."
    override val recordResult = "Записать результат"
    override val duplicate = "Сделать копию"
    override val copyToMine = "Скопировать к себе"

    override val weekPlan = "План на неделю"
    override val templates = "Шаблоны"
    override val weekdays = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
    override val today = "сегодня"
    override val thisWeek = "Эта неделя"
    override val previousWeek = "Предыдущая неделя"
    override val nextWeek = "Следующая неделя"
    override val emptyWeekHint = "На эту неделю пока ничего не запланировано. Нажмите «+» у нужного дня и выберите тренировку."
    override val chooseWorkout = "Выберите тренировку"
    override val done = "Выполнено"
    override val moveTo = "Перенести на"
    override val removeFromPlan = "Убрать из плана"

    override val newTemplate = "Новый шаблон"
    override val editTemplate = "Изменить шаблон"
    override val leaveQuestion = "Выйти без сохранения?"
    override val leaveWarning = "Введённое пропадёт."
    override val leave = "Выйти"
    override val addStep = "Добавить шаг"
    override val templateTitle = "Название"
    override val templateDescription = "Описание, если нужно"
    override val categoryLabel = "Вид"
    override val levelLabel = "Уровень"
    override fun step(number: Int) = "Шаг $number"
    override val whatToDo = "Что делать"
    override val whatToDoExample = "Лёгкий бег"
    override val repsLabel = "Повторов"
    override val restBetweenReps = "Отдых между повторами, мин:сек"
    override val hintLabel = "Подсказка, если нужна"
    override val moveUp = "Выше"
    override val moveDown = "Ниже"
    override val removeStep = "Убрать шаг"

    override fun plan(title: String) = "План: $title"
    override fun beyondPlan(series: String) = "Сверх плана: $series"
    override fun byPlan(series: String) = "По плану: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: сделано $done из $planned"
    override fun averageRep(time: String, pace: String) = "В среднем $time, темп $pace"
    override fun paceHeld(usual: String) = "Темп не просел: все отрезки близко к обычному времени $usual или быстрее"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "Темп просел: ${if (reps.size == 1) "отрезок" else "отрезки"} ${reps.joinToString()}. Обычное время $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 недели"
        StatisticsPeriod.QUARTER -> "12 недель"
        StatisticsPeriod.HALF_YEAR -> "26 недель"
    }

    override val totals = "Итоги"
    override val thenAndNow = "Раньше и сейчас"
    override val byWeeks = "По неделям"
    override val noWorkoutsInPeriod = "За этот период тренировок нет. Запишите пробежку в дневнике, и здесь появятся графики."
    override val volume = "Объём"
    override val averagePace = "Средний темп"
    override val pace = "Темп"
    override val week = "Неделя"
    override val showCalculation = "Показать расчёт"
    override val tapNumberHint = "Нажмите на подчёркнутое число, чтобы увидеть формулу и тренировки, из которых оно получено."
    override val volumeByWeek get() = "Объём по неделям, $distanceUnit"
    override val paceByWeek get() = "Темп, $paceUnit (выше значит быстрее)"
    override val noData = "нет данных"

    override val nothingToCompareYet = "сравнить пока не с чем"
    override fun volumeMore(percent: Int) = "на $percent% больше, чем раньше"
    override fun volumeLess(percent: Int) = "на $percent% меньше, чем раньше"
    override val volumeSame = "столько же, сколько раньше"
    override fun paceFaster(difference: String) = "на $difference быстрее, чем раньше"
    override fun paceSlower(difference: String) = "на $difference медленнее, чем раньше"
    override val paceSame = "такой же, как раньше"

    override val comparisonRules =
        "Сравниваем первый и последний раз за всё время. Одинаковые пробежки: тот же тип, дистанция отличается не больше чем на 5%. Одинаковые серии: те же отрезки, повторы и отдых, а время и темп считаем без отдыха. На результат влияют ещё погода, рельеф и усталость."
    override val nothingRepeated =
        "Сравнить пока нечего. Повторите в другой день пробежку на ту же дистанцию или ту же серию, и здесь будет видно, что изменилось."
    override val earlier = "Раньше"
    override val between = "Между ними"
    override val now = "Сейчас"
    override val addFeelingHint = "Укажите самочувствие в обеих тренировках, и будет видно, стало ли легче."
    override val collapse = "Свернуть"
    override fun showAll(count: Int) = "Показать все: $count"
    override val paceUnchanged = "Темп тот же"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "на километр"
        DistanceUnit.MILES -> "на милю"
    }
    override fun paceFasterPerUnit(difference: String) = "Темп быстрее на $difference $perUnit"
    override fun paceSlowerPerUnit(difference: String) = "Темп медленнее на $difference $perUnit"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Стало быстрее и легче"
            Change.SAME -> "Стало легче в том же темпе"
            Change.WORSE -> "Легче, но медленнее"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Быстрее при том же самочувствии"
            Change.SAME -> "Без изменений"
            Change.WORSE -> "Медленнее при том же самочувствии"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Быстрее, но тяжелее"
            Change.SAME -> "Тяжелее в том же темпе"
            Change.WORSE -> "Сейчас медленнее и тяжелее"
        }
        null -> when (speed) {
            Change.BETTER -> "Стало быстрее"
            Change.SAME -> "Темп почти не изменился"
            Change.WORSE -> "Сейчас медленнее"
        }
    }

    override val goalsAndRecords = "Цели и рекорды"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Цель на неделю"
        GoalPeriod.MONTH -> "Цель на месяц"
    }
    override val setGoal = "Поставить цель"
    override val removeGoal = "Убрать цель"
    override fun doneOf(done: String, target: String) = "$done из $target"
    override fun goalLeft(distance: String) = "осталось $distance"
    override val goalReached = "Цель выполнена"
    override fun goalLimits(min: Int, max: Int) = "От $min до $max $distanceUnit"
    override val personalRecords = "Личные рекорды"
    override val longestRun = "Самая длинная пробежка"
    override val bestWeek = "Лучшая неделя"
    override val bestMonth = "Лучший месяц"
    override val noRecords = "Рекорды появятся здесь после первой пробежки."
    override val recordRules =
        "Лучшее время берём из пробежек почти такой же дистанции (короче не больше чем на 1%, длиннее не больше чем на 5%) и из отдельных отрезков. Интервалы, записанные без отрезков, не учитываем: в их время входит отдых."

    override val whereFrom = "Откуда цифра"
    override val after = "Стало"
    override val before = "Было"
    override val notInPace = "Не вошли в темп"
    override val notInPaceReason = "В их время входит отдых, и средний темп стал бы медленнее настоящего."
    override val volumeChange = "Изменение объёма"
    override val paceChange = "Изменение темпа"
    override fun sumOfDistances(total: String) = "Сумма дистанций всех тренировок ниже = $total"
    override fun sumOfTimes(total: String) = "Сумма времени всех тренировок ниже = $total"
    override val timeByDistance = "Время ÷ дистанция"
    override val percentFormula = "(стало − было) ÷ было × 100%"
    override val differenceFormula = "Стало − было"
    override fun roundedInStatistics(value: String) = "В статистике округлено до $value."
    override fun roundedToMinutes(value: String) = "В статистике округлено до минут: $value."
    override val paceIsNotAveraged get() = "Складываем время и дистанцию, а не темпы: иначе 1 $distanceUnit влиял бы на средний так же, как 30 $distanceUnit."
    override val secondsDropped = "Доли секунды отбрасываем."
    override val milesRounded =
        "Мили пересчитаны из метров и округлены, поэтому последняя цифра может немного не сойтись."
    override val percentsRounded = "Проценты округляем до целых."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Минус значит быстрее: на километр уходит меньше времени."
        DistanceUnit.MILES -> "Минус значит быстрее: на милю уходит меньше времени."
    }
    override val samePeriodLength = "Оба периода одной длины и заканчиваются в один и тот же день недели."

    override val startAddress = "Адрес или место старта"
    override val startHint = "Или нажмите на карту"
    override val startPoint = "Старт"
    override val pointOnMap = "точка на карте"
    override val findPlace = "Найти"
    override val fewerHills = "Меньше подъёмов"
    override val withoutStairs = "Без лестниц"
    override val buildRoute = "Построить маршрут"
    override val anotherRoute = "Другой вариант"
    override val climb = "Подъём"
    override val routeHint = "Маршрут кольцевой: начнётся и закончится в одной точке. Длина может немного отличаться от заданной. Адрес и точка старта отправляются сервису OpenRouteService."
    override val zoomIn = "Приблизить"
    override val zoomOut = "Отдалить"

    override val invalidEmail = "Проверьте адрес почты"
    override fun passwordTooShort(min: Int) = "Пароль должен быть не короче $min символов"
    override fun passwordTooLong(max: Int) = "Пароль должен быть не длиннее $max символов"
    override val passwordBlank = "Пароль не может состоять из пробелов"
    override val emailTaken = "Эта почта уже зарегистрирована. Попробуйте войти"
    override val wrongCredentials = "Неверная почта или пароль"
    override val sessionExpired = "Вход больше не действует. Войдите ещё раз"

    override val noConnection = "Не получилось связаться с сервером"
    override val tooManyAttempts = "Слишком много попыток. Подождите минуту"
    override val invalidRequest = "Сервер не принял запрос"
    override val requestTooLarge = "Слишком большой запрос"
    override val unsupportedContent = "Неподдерживаемый тип данных"
    override val internalError = "Внутренняя ошибка сервера"
    override fun serverStatus(status: Int) = "Сервер ответил ошибкой $status"

    override val phraseNotUnderstood = "Не получилось понять фразу"
    override val phraseTooLong = "Фраза слишком длинная"
    override fun unknownNumber(number: String) = "Не понял число $number"
    override val numbersTooBig = "Слишком большие числа. Проверьте дистанцию и время"
    override val restNotInTime = "Укажите отдых временем, а не дистанцией"
    override fun repTimesMismatch(reps: Int, times: Int) = "Повторов $reps, а времён $times. Укажите время каждого или одно общее"
    override val implausiblePace = "Темп получился неправдоподобным. Проверьте дистанцию и время"
    override val timeAndPaceDiffer = "Время и темп не сходятся. Оставьте что-то одно"
    override val aiNotUnderstood = "ИИ не смог разобрать тренировку. Укажите отрезки и время"
    override val aiUnavailable = "ИИ-сервис сейчас недоступен"

    override val planDistanceNeeded = "В плане отрезки разной длины, укажите её"
    override val planTimeNeeded = "Добавьте время отрезка"
    override val planSeriesNeeded = "В фразе нет отрезков"

    override val workoutExists = "Тренировка с таким id уже существует"
    override val workoutNotFound = "Такой тренировки нет"
    override val templateExists = "Шаблон с таким id уже существует"
    override val templateNotFound = "Шаблон не найден"
    override val templateIdMismatch = "id в адресе и в шаблоне не совпадают"
    override fun tooManyTemplates(max: Int) = "Своих шаблонов может быть не больше $max"
    override fun tooManyPlanned(max: Int) = "На один день можно поставить не больше $max тренировок"
    override val templateTitleNeeded = "Введите название шаблона"

    override val stepTitleNeeded = "введите название"
    override fun stepDuration(max: String) = "время укажите как 1:30 или 5, не больше $max"
    override fun stepDistance(max: Int) = "расстояние от 1 до $max метров"
    override fun stepCount(max: Int) = "число движений от 1 до $max"
    override fun stepReps(max: Int) = "повторов от 1 до $max"
    override fun stepRest(max: String) = "отдых укажите как 1:30 или 2, не больше $max"

    override val routesNotConfigured = "Маршруты пока не подключены: на сервере не задан ключ OpenRouteService"
    override val routesUnavailable = "Сервис маршрутов сейчас недоступен"
    override val routesLimitReached = "Сервис маршрутов получил слишком много запросов. Попробуйте позже"
    override val routeNotFound = "Отсюда маршрут не построить. Выберите точку ближе к дороге или другую длину"
    override val placeNotFound = "Такого места не нашлось. Уточните адрес"

    override fun onlyFormats(formats: String) = "Можно загрузить только файл $formats"
    override val importOff = "Импорт файлов отключён"
    override val fileTooLarge = "Файл больше 10 МБ"
    override val fileUnreadable = "Не получилось прочитать файл"
    override val notGpx = "Это не файл GPX или он повреждён"
    override val notFit = "Это не файл FIT или он повреждён"
    override val notRunning = "Часы записали другой вид спорта. Импортировать можно только пробежки"
    override val gpxSeveralTracks = "В файле несколько тренировок. Загрузите их по одной"
    override val gpxNoTime = "В файле нет времени. Похоже, это маршрут, а не запись пробежки"
    override val gpxWrongTime = "В файле неверное время"
    override val gpxWrongPosition = "В файле неверные координаты"
    override val gpxNoRun = "В файле нет записи пробежки"
    override val gpxTimeDisorder = "В файле перепутано время точек"
    override val gpxWrongDate = "В файле неверная дата пробежки"
    override val gpxTooLong = "Запись длиннее двух суток"
    override val gpxNoMovement = "В файле нет движения"
    override fun gpxTooFar(limit: String) = "Дистанция больше $limit"
    override val gpxTooFast = "Слишком быстро для бега. Проверьте, что в файле пробежка"

    override val typeLabel = "Тип"
    override val segmentsLabel = "Отрезки"
    override val planLabel = "План"
    override val exportDiary = "Скачать дневник в CSV"
    override val downloadReport = "Скачать отчёт"
    override val reportTitle = "Отчёт о тренировках"
    override val reportPrintHint = "Чтобы получить PDF, откройте печать в браузере и выберите сохранение в PDF."
    override val fileNotSaved = "Файл не сохранился"
    override val tryAgain = "Попробуйте ещё раз."
}
