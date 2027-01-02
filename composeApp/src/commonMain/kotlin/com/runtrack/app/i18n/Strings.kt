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

/**
 * Все слова интерфейса. Каждый язык это класс с этим интерфейсом, поэтому забытый перевод не скомпилируется.
 * Сами языки перечислены в [Language], выбирает нужный объект [strings].
 */
internal interface Strings : ErrorStrings {
    val language: Language

    /** В чём показываем дистанцию и темп. Лежит рядом с языком: от обоих зависит, как написать «8,2 км». */
    val unit: DistanceUnit

    /** Раздел «Сообщество»: `strings.community.title`. */
    val community: CommunityStrings

    /** Вкладка «Рейтинги». */
    val leaderboard: LeaderboardStrings

    /** ИИ-анализ тренировки и недели. */
    val analysis: AnalysisStrings

    /** Личный кабинет, шаги и калории. */
    val profile: ProfileStrings

    // Общие кнопки
    val languageLabel: String
    val refresh: String
    val back: String
    val cancel: String
    val save: String
    val edit: String
    val delete: String
    val signOut: String
    val ok: String

    // Вход
    val signUpTitle: String
    val signInTitle: String
    val email: String
    val password: String
    fun passwordHint(min: Int): String
    val createAccount: String
    val signIn: String
    val haveAccount: String
    val noAccount: String
    val signOutFailed: String
    val stillSignedIn: String

    // Разделы
    val diary: String
    val statistics: String
    val workouts: String
    val routes: String
    val settings: String

    // Настройки
    val theme: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val mainColor: String
    val mainColorHint: String
    val anyHue: String
    val account: String
    val unitLabel: String
    fun unitTitle(unit: DistanceUnit): String

    // Дневник
    val howWasRun: String
    fun phrasePlaceholder(run: String, series: String): String
    val parse: String
    val uploadGpx: String
    val recordWorkout: String
    val inWords: String
    val fromFile: String
    val gpxHint: String
    val noWorkouts: String
    val editWorkout: String
    val checkDraft: String
    val distance: String
    val time: String
    val date: String
    val feeling: String
    val deleteWorkoutQuestion: String
    val workoutCannotBeRestored: String
    fun forExample(value: String): String

    // Пробежки из Health Connect
    val fromPhone: String
    fun healthHint(days: Int): String
    val showRuns: String
    fun noNewRuns(days: Int): String
    val similarInDiary: String
    fun skippedRuns(count: Int): String
    fun addSelected(count: Int): String
    val changeLaterHint: String
    val healthNoAccess: String
    val healthNotInstalled: String
    val healthReadFailed: String
    val openHealthConnect: String
    val healthPrivacyTitle: String
    fun healthPrivacy(days: Int): String

    // Запись результата по плану
    fun planResult(title: String): String
    val planHint: String
    val recordWithoutPlan: String

    // Единицы
    val kilometers: String
    val miles: String
    val meters: String
    val minutes: String
    val hours: String

    fun shortUnit(unit: DistanceUnit): String = when (unit) {
        DistanceUnit.KILOMETERS -> kilometers
        DistanceUnit.MILES -> miles
    }

    /** «км» или «ми», смотря что выбрано. */
    val distanceUnit: String get() = shortUnit(unit)

    /** «мин/км» или «мин/ми». */
    val paceUnit: String get() = "$minutes/$distanceUnit"

    // Составные значения
    fun distanceInTime(distance: String, time: String): String
    fun seriesInTime(series: String, time: String): String
    fun rest(time: String): String
    fun times(count: Int): String
    fun total(time: String): String
    fun workoutType(type: WorkoutType): String
    fun feelingTitle(feeling: Int): String
    fun level(level: TemplateLevel): String
    fun category(category: TemplateCategory): String
    fun stepUnit(unit: StepUnit): String
    fun stepAmount(unit: StepUnit): String

    // Шаблоны
    val allLevels: String
    val createTemplate: String
    val myTemplates: String
    val readyTemplates: String
    val deleteTemplateQuestion: String
    val templateCannotBeRestored: String
    val recordResult: String
    val duplicate: String
    val copyToMine: String

    // План на неделю
    val weekPlan: String
    val templates: String

    /** С понедельника по воскресенье. */
    val weekdays: List<String>
    val today: String
    val thisWeek: String
    val previousWeek: String
    val nextWeek: String
    val emptyWeekHint: String
    val chooseWorkout: String
    val done: String
    val moveTo: String
    val removeFromPlan: String

    // Форма шаблона
    val newTemplate: String
    val editTemplate: String
    val leaveQuestion: String
    val leaveWarning: String
    val leave: String
    val addStep: String
    val templateTitle: String
    val templateDescription: String
    val categoryLabel: String
    val levelLabel: String
    fun step(number: Int): String
    val whatToDo: String
    val whatToDoExample: String
    val repsLabel: String
    val restBetweenReps: String
    val hintLabel: String
    val moveUp: String
    val moveDown: String
    val removeStep: String

    // План и факт
    fun plan(title: String): String
    fun beyondPlan(series: String): String
    fun byPlan(series: String): String
    fun repsDone(length: String, done: Int, planned: Int): String
    fun averageRep(time: String, pace: String): String
    fun paceHeld(usual: String): String
    fun paceDropped(reps: List<Int>, usual: String): String
    fun period(period: StatisticsPeriod): String

    // Статистика
    val totals: String
    val thenAndNow: String
    val byWeeks: String
    val noWorkoutsInPeriod: String
    val volume: String
    val averagePace: String
    val pace: String
    val week: String
    val showCalculation: String
    val tapNumberHint: String
    val volumeByWeek: String
    val paceByWeek: String
    val noData: String

    // Изменение за период
    val nothingToCompareYet: String
    fun volumeMore(percent: Int): String
    fun volumeLess(percent: Int): String
    val volumeSame: String
    fun paceFaster(difference: String): String
    fun paceSlower(difference: String): String
    val paceSame: String

    // Раньше и сейчас
    val comparisonRules: String
    val nothingRepeated: String
    val earlier: String
    val between: String
    val now: String
    val addFeelingHint: String
    val collapse: String
    fun showAll(count: Int): String
    val paceUnchanged: String
    fun paceFasterPerUnit(difference: String): String
    fun paceSlowerPerUnit(difference: String): String

    /** Вывод делаем только из того, что известно. Когда скорость и самочувствие спорят, говорим об обоих. */
    fun verdict(speed: Change, feeling: Change?): String

    // Цели и рекорды
    val goalsAndRecords: String
    fun goalTitle(period: GoalPeriod): String
    val setGoal: String
    val removeGoal: String
    fun doneOf(done: String, target: String): String
    fun goalLeft(distance: String): String
    val goalReached: String
    fun goalLimits(min: Int, max: Int): String
    val personalRecords: String
    val longestRun: String
    val bestWeek: String
    val bestMonth: String
    val noRecords: String
    val recordRules: String

    // Откуда цифра
    val whereFrom: String
    val after: String
    val before: String
    val notInPace: String
    val notInPaceReason: String
    val volumeChange: String
    val paceChange: String
    fun sumOfDistances(total: String): String
    fun sumOfTimes(total: String): String
    val timeByDistance: String
    val percentFormula: String
    val differenceFormula: String
    fun roundedInStatistics(value: String): String
    fun roundedToMinutes(value: String): String
    val paceIsNotAveraged: String
    val secondsDropped: String
    val milesRounded: String
    val percentsRounded: String
    val minusMeansFaster: String
    val samePeriodLength: String

    // Маршруты
    val startAddress: String
    val startHint: String
    val startPoint: String
    val pointOnMap: String
    val findPlace: String
    val fewerHills: String
    val withoutStairs: String
    val buildRoute: String
    val anotherRoute: String
    val climb: String
    val routeHint: String
    val zoomIn: String
    val zoomOut: String

    // Экспорт
    val typeLabel: String
    val segmentsLabel: String
    val planLabel: String
    val exportDiary: String
    val downloadReport: String
    val reportTitle: String
    val reportPrintHint: String
    val fileNotSaved: String
    val tryAgain: String
}
