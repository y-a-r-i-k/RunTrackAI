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

internal class UkrainianStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.UKRAINIAN
    override val community = UkrainianCommunityStrings
    override val leaderboard = UkrainianLeaderboardStrings
    override val analysis = UkrainianAnalysisStrings
    override val profile = UkrainianProfileStrings

    override val languageLabel = "Мова"
    override val refresh = "Оновити"
    override val back = "Назад"
    override val cancel = "Скасувати"
    override val save = "Зберегти"
    override val edit = "Змінити"
    override val delete = "Видалити"
    override val signOut = "Вийти"
    override val ok = "Зрозуміло"

    override val signUpTitle = "Реєстрація"
    override val signInTitle = "Вхід"
    override val email = "Пошта"
    override val password = "Пароль"
    override fun passwordHint(min: Int) = "Не менше $min символів"
    override val createAccount = "Створити акаунт"
    override val signIn = "Увійти"
    override val haveAccount = "Уже є акаунт? Увійти"
    override val noAccount = "Немає акаунта? Зареєструватися"
    override val signOutFailed = "Не вдалося вийти"
    override val stillSignedIn = "Ви досі в акаунті, спробуйте ще раз."

    override val diary = "Щоденник"
    override val statistics = "Статистика"
    override val workouts = "Тренування"
    override val routes = "Маршрути"
    override val settings = "Налаштування"

    override val theme = "Тема"
    override val themeSystem = "Як у системі"
    override val themeLight = "Світла"
    override val themeDark = "Темна"
    override val mainColor = "Основний колір"
    override val mainColorHint = "Інші кольори підлаштуються під нього."
    override val anyHue = "Будь-який відтінок"
    override val account = "Обліковий запис"
    override val unitLabel = "Одиниці відстані"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Кілометри"
        DistanceUnit.MILES -> "Милі"
    }

    override val howWasRun = "Як побігали?"
    override fun phrasePlaceholder(run: String, series: String) = "$run або $series"
    override val parse = "Розібрати"
    override val uploadGpx = "Завантажити GPX / FIT"
    override val recordWorkout = "Записати тренування"
    override val inWords = "Опишіть словами"
    override val fromFile = "Або завантажте файл"
    override val gpxHint = "Підійде файл GPX / FIT з бігового годинника або застосунку, до 10 МБ. Перед збереженням усе можна перевірити."
    override val fromPhone = "Або візьміть з телефону"
    override fun healthHint(days: Int) = "Пробіжки за останні $days днів із годинників і застосунків, які передають дані в Health Connect. Ви обираєте, які додати."
    override val showRuns = "Показати пробіжки"
    override fun noNewRuns(days: Int) = "Нових пробіжок за останні $days днів немає. Перевірте, чи ваш біговий застосунок передає дані в Health Connect."
    override val similarInDiary = "Схожа вже є в щоденнику"
    override fun skippedRuns(count: Int) = "Пропущено записів: $count. У них немає дистанції або дані неправдоподібні."
    override fun addSelected(count: Int) = "Додати в щоденник: $count"
    override val changeLaterHint = "Усі запишуться як легкі. Тип і самопочуття можна змінити в щоденнику."
    override val healthNoAccess = "Немає доступу до пробіжок. Дозвольте RunTrack AI читати тренування й дистанцію в Health Connect."
    override val healthNotInstalled = "Health Connect не встановлено або він застарів. Встановіть його з Google Play."
    override val healthReadFailed = "Не вдалося прочитати дані Health Connect. Спробуйте ще раз."
    override val openHealthConnect = "Відкрити Health Connect"
    override val healthPrivacyTitle = "Навіщо потрібен доступ до Health Connect"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI читає лише тренування та їхню дистанцію за останні $days днів і тільки коли ви натискаєте «Показати пробіжки». На сервер надсилаються лише пробіжки, які ви додали в щоденник: дата, дистанція і час. У Health Connect застосунок нічого не записує. Відкликати доступ можна будь-коли в налаштуваннях Health Connect."
    override val noWorkouts = "Ще немає жодного тренування. Запишіть перше!"
    override val editWorkout = "Змінити тренування"
    override val checkDraft = "Перевірте, чи все правильно"
    override val distance = "Дистанція"
    override val time = "Час"
    override val date = "Дата"
    override val feeling = "Самопочуття"
    override val deleteWorkoutQuestion = "Видалити тренування?"
    override val workoutCannotBeRestored = "Повернути його буде неможливо."
    override fun forExample(value: String) = "Наприклад: $value"

    override fun planResult(title: String) = "Результат за планом: $title"
    override val planHint =
        "Щоб побачити, де впав темп, перелічіть час кожного відрізка через кому. Якщо не вказати відпочинок, візьмемо його з плану."
    override val recordWithoutPlan = "Записати без плану"

    override val kilometers = "км"
    override val miles = "ми"
    override val meters = "м"
    override val minutes = "хв"
    override val hours = "год"

    override fun distanceInTime(distance: String, time: String) = "$distance за $time"
    override fun seriesInTime(series: String, time: String) = "$series по $time"
    override fun rest(time: String) = "відпочинок $time"
    override fun times(count: Int) = "$count разів"
    override fun total(time: String) = "усього $time"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Легке"
        WorkoutType.LONG -> "Тривале"
        WorkoutType.INTERVALS -> "Інтервали"
        WorkoutType.TEMPO -> "Темпове"
        WorkoutType.RACE -> "Змагання"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Дуже важко"
        2 -> "Важко"
        3 -> "Нормально"
        4 -> "Легко"
        else -> "Дуже легко"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Для всіх"
        TemplateLevel.BEGINNER -> "Початківець"
        TemplateLevel.INTERMEDIATE -> "Середній"
        TemplateLevel.ADVANCED -> "Досвідчений"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Розминка"
        TemplateCategory.COOL_DOWN -> "Заминка"
        TemplateCategory.RUN_WALK -> "Біг і ходьба"
        TemplateCategory.EASY_RUN -> "Легкий біг"
        TemplateCategory.INTERVALS -> "Інтервали"
        TemplateCategory.TEMPO -> "Темпове"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Час"
        StepUnit.METERS -> "Відстань"
        StepUnit.TIMES -> "Кількість рухів"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Хвилини:секунди"
        StepUnit.METERS -> "Метри"
        StepUnit.TIMES -> "Скільки разів"
    }

    override val allLevels = "Усі"
    override val createTemplate = "Створити шаблон"
    override val myTemplates = "Мої"
    override val readyTemplates = "Готові"
    override val deleteTemplateQuestion = "Видалити шаблон?"
    override val templateCannotBeRestored = "Повернути його буде неможливо."
    override val recordResult = "Записати результат"
    override val duplicate = "Зробити копію"
    override val copyToMine = "Скопіювати до себе"

    override val weekPlan = "План на тиждень"
    override val templates = "Шаблони"
    override val weekdays = listOf("Понеділок", "Вівторок", "Середа", "Четвер", "П’ятниця", "Субота", "Неділя")
    override val today = "сьогодні"
    override val thisWeek = "Цей тиждень"
    override val previousWeek = "Попередній тиждень"
    override val nextWeek = "Наступний тиждень"
    override val emptyWeekHint =
        "На цей тиждень ще нічого не заплановано. Натисніть «+» біля потрібного дня й виберіть тренування."
    override val chooseWorkout = "Виберіть тренування"
    override val done = "Виконано"
    override val moveTo = "Перенести на"
    override val removeFromPlan = "Прибрати з плану"

    override val newTemplate = "Новий шаблон"
    override val editTemplate = "Змінити шаблон"
    override val leaveQuestion = "Вийти без збереження?"
    override val leaveWarning = "Введене зникне."
    override val leave = "Вийти"
    override val addStep = "Додати крок"
    override val templateTitle = "Назва"
    override val templateDescription = "Опис, якщо потрібен"
    override val categoryLabel = "Вид"
    override val levelLabel = "Рівень"
    override fun step(number: Int) = "Крок $number"
    override val whatToDo = "Що робити"
    override val whatToDoExample = "Легкий біг"
    override val repsLabel = "Повторів"
    override val restBetweenReps = "Відпочинок між повторами, хв:сек"
    override val hintLabel = "Підказка, якщо потрібна"
    override val moveUp = "Вище"
    override val moveDown = "Нижче"
    override val removeStep = "Прибрати крок"

    override fun plan(title: String) = "План: $title"
    override fun beyondPlan(series: String) = "Понад план: $series"
    override fun byPlan(series: String) = "За планом: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: виконано $done із $planned"
    override fun averageRep(time: String, pace: String) = "У середньому $time, темп $pace"
    override fun paceHeld(usual: String) = "Темп не впав: усі відрізки близькі до звичайного часу $usual або швидші"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "Темп упав: ${if (reps.size == 1) "відрізок" else "відрізки"} ${reps.joinToString()}. Звичайний час $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 тижні"
        StatisticsPeriod.QUARTER -> "12 тижнів"
        StatisticsPeriod.HALF_YEAR -> "26 тижнів"
    }

    override val totals = "Підсумки"
    override val thenAndNow = "Раніше і зараз"
    override val byWeeks = "По тижнях"
    override val noWorkoutsInPeriod = "За цей період тренувань немає. Запишіть пробіжку в щоденнику, і тут з’являться графіки."
    override val volume = "Обсяг"
    override val averagePace = "Середній темп"
    override val pace = "Темп"
    override val week = "Тиждень"
    override val showCalculation = "Показати розрахунок"
    override val tapNumberHint = "Натисніть на підкреслене число, щоб побачити формулу й тренування, з яких воно отримане."
    override val volumeByWeek get() = "Обсяг за тижнями, $distanceUnit"
    override val paceByWeek get() = "Темп, $paceUnit (вище означає швидше)"
    override val noData = "немає даних"

    override val nothingToCompareYet = "поки немає з чим порівняти"
    override fun volumeMore(percent: Int) = "на $percent% більше, ніж раніше"
    override fun volumeLess(percent: Int) = "на $percent% менше, ніж раніше"
    override val volumeSame = "стільки ж, скільки раніше"
    override fun paceFaster(difference: String) = "на $difference швидше, ніж раніше"
    override fun paceSlower(difference: String) = "на $difference повільніше, ніж раніше"
    override val paceSame = "такий самий, як раніше"

    override val comparisonRules =
        "Порівнюємо перший і останній раз за весь час. Однакові пробіжки: той самий вид, дистанція відрізняється не більше ніж на 5%. Однакові серії: ті самі відрізки, повтори й відпочинок, а час і темп рахуємо без відпочинку. На результат впливають ще погода, рельєф і втома."
    override val nothingRepeated =
        "Порівняти поки нічого. Повторіть іншого дня пробіжку на ту саму дистанцію або ту саму серію, і тут буде видно, що змінилося."
    override val earlier = "Раніше"
    override val between = "Між ними"
    override val now = "Зараз"
    override val addFeelingHint = "Вкажіть самопочуття в обох тренуваннях, і буде видно, чи стало легше."
    override val collapse = "Згорнути"
    override fun showAll(count: Int) = "Показати всі: $count"
    override val paceUnchanged = "Темп той самий"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "на кілометр"
        DistanceUnit.MILES -> "на милю"
    }
    override fun paceFasterPerUnit(difference: String) = "Темп швидший на $difference $perUnit"
    override fun paceSlowerPerUnit(difference: String) = "Темп повільніший на $difference $perUnit"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Стало швидше й легше"
            Change.SAME -> "Стало легше в тому самому темпі"
            Change.WORSE -> "Легше, але повільніше"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Швидше за того самого самопочуття"
            Change.SAME -> "Без змін"
            Change.WORSE -> "Повільніше за того самого самопочуття"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Швидше, але важче"
            Change.SAME -> "Важче в тому самому темпі"
            Change.WORSE -> "Зараз повільніше й важче"
        }
        null -> when (speed) {
            Change.BETTER -> "Стало швидше"
            Change.SAME -> "Темп майже не змінився"
            Change.WORSE -> "Зараз повільніше"
        }
    }

    override val goalsAndRecords = "Цілі та рекорди"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Ціль на тиждень"
        GoalPeriod.MONTH -> "Ціль на місяць"
    }
    override val setGoal = "Поставити ціль"
    override val removeGoal = "Прибрати ціль"
    override fun doneOf(done: String, target: String) = "$done із $target"
    override fun goalLeft(distance: String) = "залишилося $distance"
    override val goalReached = "Ціль досягнуто"
    override fun goalLimits(min: Int, max: Int) = "Від $min до $max $distanceUnit"
    override val personalRecords = "Особисті рекорди"
    override val longestRun = "Найдовша пробіжка"
    override val bestWeek = "Найкращий тиждень"
    override val bestMonth = "Найкращий місяць"
    override val noRecords = "Рекорди з'являться тут після першої пробіжки."
    override val recordRules =
        "Найкращий час беремо з пробіжок майже такої самої дистанції (коротших не більше ніж на 1%, довших не більше ніж на 5%) та з окремих відрізків. Інтервали, записані без відрізків, не враховуємо: у їхній час входить відпочинок."

    override val whereFrom = "Звідки число"
    override val after = "Стало"
    override val before = "Було"
    override val notInPace = "Не враховані в темпі"
    override val notInPaceReason = "Їхній час містить відпочинок, і середній темп став би повільнішим за справжній."
    override val volumeChange = "Зміна обсягу"
    override val paceChange = "Зміна темпу"
    override fun sumOfDistances(total: String) = "Сума дистанцій усіх тренувань нижче = $total"
    override fun sumOfTimes(total: String) = "Сума часу всіх тренувань нижче = $total"
    override val timeByDistance = "Час ÷ дистанція"
    override val percentFormula = "(стало − було) ÷ було × 100%"
    override val differenceFormula = "Стало − було"
    override fun roundedInStatistics(value: String) = "У статистиці округлено до $value."
    override fun roundedToMinutes(value: String) = "У статистиці округлено до хвилин: $value."
    override val paceIsNotAveraged get() = "Додаємо час і дистанцію, а не темпи: інакше 1 $distanceUnit впливав би на середній так само, як 30 $distanceUnit."
    override val secondsDropped = "Частки секунди відкидаємо."
    override val milesRounded =
        "Милі перераховано з метрів і округлено, тому остання цифра може трохи не збігатися."
    override val percentsRounded = "Відсотки округлюємо до цілих."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Мінус означає швидше: на кілометр іде менше часу."
        DistanceUnit.MILES -> "Мінус означає швидше: на милю іде менше часу."
    }
    override val samePeriodLength = "Обидва періоди однакової тривалості й закінчуються в той самий день тижня."

    override val startAddress = "Адреса або місце старту"
    override val startHint = "Або натисніть на карту"
    override val startPoint = "Старт"
    override val pointOnMap = "точка на карті"
    override val findPlace = "Знайти"
    override val fewerHills = "Менше підйомів"
    override val withoutStairs = "Без сходів"
    override val buildRoute = "Побудувати маршрут"
    override val anotherRoute = "Інший варіант"
    override val climb = "Підйом"
    override val routeHint = "Маршрут кільцевий: почнеться й закінчиться в одній точці. Довжина може трохи відрізнятися від заданої. Адреса й точка старту надсилаються сервісу OpenRouteService."
    override val zoomIn = "Наблизити"
    override val zoomOut = "Віддалити"

    override val invalidEmail = "Перевірте адресу пошти"
    override fun passwordTooShort(min: Int) = "Пароль має бути не коротшим за $min символів"
    override fun passwordTooLong(max: Int) = "Пароль має бути не довшим за $max символів"
    override val passwordBlank = "Пароль не може складатися з пробілів"
    override val emailTaken = "Ця пошта вже зареєстрована. Спробуйте увійти"
    override val wrongCredentials = "Неправильна пошта або пароль"
    override val sessionExpired = "Вхід більше не діє. Увійдіть ще раз"

    override val noConnection = "Не вдалося зв’язатися із сервером"
    override val tooManyAttempts = "Забагато спроб. Зачекайте хвилину"
    override val invalidRequest = "Сервер не прийняв запит"
    override val requestTooLarge = "Завеликий запит"
    override val unsupportedContent = "Непідтримуваний тип даних"
    override val internalError = "Внутрішня помилка сервера"
    override fun serverStatus(status: Int) = "Сервер відповів помилкою $status"

    override val phraseNotUnderstood = "Не вдалося зрозуміти фразу"
    override val phraseTooLong = "Фраза задовга"
    override fun unknownNumber(number: String) = "Незрозуміле число $number"
    override val numbersTooBig = "Завеликі числа. Перевірте дистанцію та час"
    override val restNotInTime = "Вкажіть відпочинок часом, а не дистанцією"
    override fun repTimesMismatch(reps: Int, times: Int) = "Повторів $reps, а часів $times. Вкажіть час кожного або один спільний"
    override val implausiblePace = "Темп вийшов неправдоподібним. Перевірте дистанцію та час"
    override val timeAndPaceDiffer = "Час і темп не збігаються. Залиште щось одне"
    override val aiNotUnderstood = "ШІ не зміг розібрати тренування. Вкажіть відрізки та час"
    override val aiUnavailable = "Сервіс ШІ зараз недоступний"

    override val planDistanceNeeded = "У плані відрізки різної довжини, вкажіть її"
    override val planTimeNeeded = "Додайте час відрізка"
    override val planSeriesNeeded = "У фразі немає відрізків"

    override val workoutExists = "Тренування з таким id вже існує"
    override val workoutNotFound = "Такого тренування немає"
    override val templateExists = "Шаблон із таким id вже існує"
    override val templateNotFound = "Шаблон не знайдено"
    override val templateIdMismatch = "id в адресі й у шаблоні не збігаються"
    override fun tooManyTemplates(max: Int) = "Власних шаблонів може бути не більше $max"
    override fun tooManyPlanned(max: Int) = "На один день можна поставити не більше $max тренувань"
    override val templateTitleNeeded = "Введіть назву шаблону"

    override val stepTitleNeeded = "введіть назву"
    override fun stepDuration(max: String) = "час вкажіть як 1:30 або 5, не більше $max"
    override fun stepDistance(max: Int) = "відстань від 1 до $max метрів"
    override fun stepCount(max: Int) = "кількість рухів від 1 до $max"
    override fun stepReps(max: Int) = "повторів від 1 до $max"
    override fun stepRest(max: String) = "відпочинок вкажіть як 1:30 або 2, не більше $max"

    override val routesNotConfigured = "Маршрути ще не підключені: на сервері не задано ключ OpenRouteService"
    override val routesUnavailable = "Сервіс маршрутів зараз недоступний"
    override val routesLimitReached = "Сервіс маршрутів отримав забагато запитів. Спробуйте пізніше"
    override val routeNotFound = "Звідси маршрут не побудувати. Виберіть точку ближче до дороги або іншу довжину"
    override val placeNotFound = "Такого місця не знайдено. Уточніть адресу"

    override fun onlyFormats(formats: String) = "Можна завантажити лише файл $formats"
    override val importOff = "Імпорт файлів вимкнено"
    override val fileTooLarge = "Файл більший за 10 МБ"
    override val fileUnreadable = "Не вдалося прочитати файл"
    override val notGpx = "Це не файл GPX або він пошкоджений"
    override val notFit = "Це не файл FIT або він пошкоджений"
    override val notRunning = "Годинник записав інший вид спорту. Імпортувати можна лише пробіжки"
    override val gpxSeveralTracks = "У файлі кілька тренувань. Завантажте їх по одному"
    override val gpxNoTime = "У файлі немає часу. Схоже, це маршрут, а не запис пробіжки"
    override val gpxWrongTime = "У файлі неправильний час"
    override val gpxWrongPosition = "У файлі неправильні координати"
    override val gpxNoRun = "У файлі немає запису пробіжки"
    override val gpxTimeDisorder = "У файлі переплутано час точок"
    override val gpxWrongDate = "У файлі неправильна дата пробіжки"
    override val gpxTooLong = "Запис довший за дві доби"
    override val gpxNoMovement = "У файлі немає руху"
    override fun gpxTooFar(limit: String) = "Дистанція понад $limit"
    override val gpxTooFast = "Надто швидко для бігу. Перевірте, що у файлі пробіжка"

    override val typeLabel = "Тип"
    override val segmentsLabel = "Відрізки"
    override val planLabel = "План"
    override val exportDiary = "Завантажити щоденник у CSV"
    override val downloadReport = "Завантажити звіт"
    override val reportTitle = "Звіт про тренування"
    override val reportPrintHint = "Щоб отримати PDF, відкрийте друк у браузері та виберіть збереження в PDF."
    override val fileNotSaved = "Файл не збережено"
    override val tryAgain = "Спробуйте ще раз."
}
