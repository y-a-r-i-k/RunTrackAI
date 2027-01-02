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

internal class EnglishStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.ENGLISH
    override val community = EnglishCommunityStrings
    override val leaderboard = EnglishLeaderboardStrings
    override val analysis = EnglishAnalysisStrings
    override val profile = EnglishProfileStrings

    override val languageLabel = "Language"
    override val refresh = "Refresh"
    override val back = "Back"
    override val cancel = "Cancel"
    override val save = "Save"
    override val edit = "Edit"
    override val delete = "Delete"
    override val signOut = "Sign out"
    override val ok = "OK"

    override val signUpTitle = "Sign up"
    override val signInTitle = "Sign in"
    override val email = "Email"
    override val password = "Password"
    override fun passwordHint(min: Int) = "At least $min characters"
    override val createAccount = "Create account"
    override val signIn = "Sign in"
    override val haveAccount = "Already have an account? Sign in"
    override val noAccount = "No account? Sign up"
    override val signOutFailed = "Could not sign out"
    override val stillSignedIn = "You are still signed in, please try again."

    override val diary = "Diary"
    override val statistics = "Statistics"
    override val workouts = "Workouts"
    override val routes = "Routes"
    override val settings = "Settings"

    override val theme = "Theme"
    override val themeSystem = "Same as system"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val mainColor = "Main color"
    override val mainColorHint = "The other colors will adjust to it."
    override val anyHue = "Any shade"
    override val account = "Account"
    override val unitLabel = "Distance units"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Kilometers"
        DistanceUnit.MILES -> "Miles"
    }

    override val howWasRun = "How was your run?"
    override fun phrasePlaceholder(run: String, series: String) = "$run or $series"
    override val parse = "Read"
    override val uploadGpx = "Upload GPX / FIT"
    override val recordWorkout = "Log workout"
    override val inWords = "Describe it in words"
    override val fromFile = "Or upload a file"
    override val gpxHint = "A GPX / FIT file from a running watch or app, up to 10 MB. You can check everything before saving."
    override val fromPhone = "Or get it from your phone"
    override fun healthHint(days: Int) = "Runs from the last $days days, from watches and apps that share data with Health Connect. You choose which ones to add."
    override val showRuns = "Show runs"
    override fun noNewRuns(days: Int) = "No new runs in the last $days days. Check that your running app shares data with Health Connect."
    override val similarInDiary = "A similar one is already in the diary"
    override fun skippedRuns(count: Int) = "Skipped records: $count. They have no distance or the data looks implausible."
    override fun addSelected(count: Int) = "Add to diary: $count"
    override val changeLaterHint = "All will be saved as easy runs. You can change the type and feeling in the diary."
    override val healthNoAccess = "No access to your runs. Allow RunTrack AI to read exercise and distance in Health Connect."
    override val healthNotInstalled = "Health Connect is missing or out of date. Install it from Google Play."
    override val healthReadFailed = "Could not read Health Connect data. Try again."
    override val openHealthConnect = "Open Health Connect"
    override val healthPrivacyTitle = "Why Health Connect access is needed"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI reads only workouts and their distance from the last $days days, and only when you tap “Show runs”. Only the runs you add to the diary are sent to the server: date, distance and time. The app writes nothing to Health Connect. You can revoke access at any time in Health Connect settings."
    override val noWorkouts = "No workouts yet. Record your first one!"
    override val editWorkout = "Edit workout"
    override val checkDraft = "Check that everything is right"
    override val distance = "Distance"
    override val time = "Time"
    override val date = "Date"
    override val feeling = "How it felt"
    override val deleteWorkoutQuestion = "Delete this workout?"
    override val workoutCannotBeRestored = "It cannot be restored."
    override fun forExample(value: String) = "For example: $value"

    override fun planResult(title: String) = "Result for the plan: $title"
    override val planHint =
        "To see where your pace dropped, list the time of each rep separated by commas. If you do not mention rest, it is taken from the plan."
    override val recordWithoutPlan = "Record without a plan"

    override val kilometers = "km"
    override val miles = "mi"
    override val meters = "m"
    override val minutes = "min"
    override val hours = "h"

    override fun distanceInTime(distance: String, time: String) = "$distance in $time"
    override fun seriesInTime(series: String, time: String) = "$series in $time"
    override fun rest(time: String) = "rest $time"
    override fun times(count: Int) = "$count times"
    override fun total(time: String) = "$time in total"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Easy"
        WorkoutType.LONG -> "Long"
        WorkoutType.INTERVALS -> "Intervals"
        WorkoutType.TEMPO -> "Tempo"
        WorkoutType.RACE -> "Race"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Very hard"
        2 -> "Hard"
        3 -> "OK"
        4 -> "Easy"
        else -> "Very easy"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "For everyone"
        TemplateLevel.BEGINNER -> "Beginner"
        TemplateLevel.INTERMEDIATE -> "Intermediate"
        TemplateLevel.ADVANCED -> "Advanced"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Warm-up"
        TemplateCategory.COOL_DOWN -> "Cool-down"
        TemplateCategory.RUN_WALK -> "Run and walk"
        TemplateCategory.EASY_RUN -> "Easy run"
        TemplateCategory.INTERVALS -> "Intervals"
        TemplateCategory.TEMPO -> "Tempo"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Time"
        StepUnit.METERS -> "Distance"
        StepUnit.TIMES -> "Movements"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Minutes:seconds"
        StepUnit.METERS -> "Meters"
        StepUnit.TIMES -> "How many times"
    }

    override val allLevels = "All"
    override val createTemplate = "Create template"
    override val myTemplates = "Mine"
    override val readyTemplates = "Ready-made"
    override val deleteTemplateQuestion = "Delete this template?"
    override val templateCannotBeRestored = "It cannot be restored."
    override val recordResult = "Record result"
    override val duplicate = "Duplicate"
    override val copyToMine = "Copy to mine"

    override val weekPlan = "Week plan"
    override val templates = "Templates"
    override val weekdays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    override val today = "today"
    override val thisWeek = "This week"
    override val previousWeek = "Previous week"
    override val nextWeek = "Next week"
    override val emptyWeekHint = "Nothing is planned for this week yet. Tap “+” next to a day and choose a workout."
    override val chooseWorkout = "Choose a workout"
    override val done = "Done"
    override val moveTo = "Move to"
    override val removeFromPlan = "Remove from plan"

    override val newTemplate = "New template"
    override val editTemplate = "Edit template"
    override val leaveQuestion = "Leave without saving?"
    override val leaveWarning = "What you entered will be lost."
    override val leave = "Leave"
    override val addStep = "Add step"
    override val templateTitle = "Title"
    override val templateDescription = "Description, if needed"
    override val categoryLabel = "Type"
    override val levelLabel = "Level"
    override fun step(number: Int) = "Step $number"
    override val whatToDo = "What to do"
    override val whatToDoExample = "Easy run"
    override val repsLabel = "Reps"
    override val restBetweenReps = "Rest between reps, min:sec"
    override val hintLabel = "Hint, if needed"
    override val moveUp = "Move up"
    override val moveDown = "Move down"
    override val removeStep = "Remove step"

    override fun plan(title: String) = "Plan: $title"
    override fun beyondPlan(series: String) = "Beyond the plan: $series"
    override fun byPlan(series: String) = "Planned: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: $done of $planned done"
    override fun averageRep(time: String, pace: String) = "Average $time, pace $pace"
    override fun paceHeld(usual: String) = "Your pace held: every rep was close to your usual time of $usual or faster"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "Your pace dropped: ${if (reps.size == 1) "rep" else "reps"} ${reps.joinToString()}. Usual time $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 weeks"
        StatisticsPeriod.QUARTER -> "12 weeks"
        StatisticsPeriod.HALF_YEAR -> "26 weeks"
    }

    override val totals = "Totals"
    override val thenAndNow = "Then and now"
    override val byWeeks = "By week"
    override val noWorkoutsInPeriod = "No workouts in this period. Record a run in the diary and charts will appear here."
    override val volume = "Volume"
    override val averagePace = "Average pace"
    override val pace = "Pace"
    override val week = "Week"
    override val showCalculation = "Show calculation"
    override val tapNumberHint = "Tap an underlined number to see the formula and the workouts behind it."
    override val volumeByWeek get() = "Weekly volume, $distanceUnit"
    override val paceByWeek get() = "Pace, $paceUnit (higher is faster)"
    override val noData = "no data"

    override val nothingToCompareYet = "nothing to compare with yet"
    override fun volumeMore(percent: Int) = "$percent% more than before"
    override fun volumeLess(percent: Int) = "$percent% less than before"
    override val volumeSame = "the same as before"
    override fun paceFaster(difference: String) = "$difference faster than before"
    override fun paceSlower(difference: String) = "$difference slower than before"
    override val paceSame = "the same as before"

    override val comparisonRules =
        "We compare the first and the latest time overall. Matching runs: same type, distance within 5%. Matching intervals: same reps, length and rest, with time and pace counted without rest. Weather, terrain and fatigue also affect the result."
    override val nothingRepeated =
        "Nothing to compare yet. On another day, repeat a run of the same distance or the same intervals, and you will see here what has changed."
    override val earlier = "Then"
    override val between = "In between"
    override val now = "Now"
    override val addFeelingHint = "Add how it felt to both workouts to see whether it got easier."
    override val collapse = "Collapse"
    override fun showAll(count: Int) = "Show all: $count"
    override val paceUnchanged = "Same pace"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "per kilometer"
        DistanceUnit.MILES -> "per mile"
    }
    override fun paceFasterPerUnit(difference: String) = "Pace is $difference $perUnit faster"
    override fun paceSlowerPerUnit(difference: String) = "Pace is $difference $perUnit slower"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Faster and easier"
            Change.SAME -> "Easier at the same pace"
            Change.WORSE -> "Easier but slower"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Faster with the same effort"
            Change.SAME -> "No change"
            Change.WORSE -> "Slower with the same effort"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Faster but harder"
            Change.SAME -> "Harder at the same pace"
            Change.WORSE -> "Slower and harder this time"
        }
        null -> when (speed) {
            Change.BETTER -> "Faster"
            Change.SAME -> "Pace has hardly changed"
            Change.WORSE -> "Slower this time"
        }
    }

    override val goalsAndRecords = "Goals and records"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Weekly goal"
        GoalPeriod.MONTH -> "Monthly goal"
    }
    override val setGoal = "Set a goal"
    override val removeGoal = "Remove goal"
    override fun doneOf(done: String, target: String) = "$done of $target"
    override fun goalLeft(distance: String) = "$distance to go"
    override val goalReached = "Goal reached"
    override fun goalLimits(min: Int, max: Int) = "From $min to $max $distanceUnit"
    override val personalRecords = "Personal records"
    override val longestRun = "Longest run"
    override val bestWeek = "Biggest week"
    override val bestMonth = "Biggest month"
    override val noRecords = "Your records will appear here after your first run."
    override val recordRules =
        "Best times come from runs of about the right distance (from 1% shorter to 5% longer) and from single reps. Intervals logged without reps are left out because their time includes rest."

    override val whereFrom = "Where this number comes from"
    override val after = "Now"
    override val before = "Before"
    override val notInPace = "Not included in pace"
    override val notInPaceReason = "Their time includes rest, so the average pace would look slower than it really is."
    override val volumeChange = "Change in volume"
    override val paceChange = "Change in pace"
    override fun sumOfDistances(total: String) = "Sum of the distances of all workouts below = $total"
    override fun sumOfTimes(total: String) = "Sum of the times of all workouts below = $total"
    override val timeByDistance = "Time ÷ distance"
    override val percentFormula = "(now − before) ÷ before × 100%"
    override val differenceFormula = "Now − before"
    override fun roundedInStatistics(value: String) = "Rounded to $value in statistics."
    override fun roundedToMinutes(value: String) = "Rounded to minutes in statistics: $value."
    override val paceIsNotAveraged get() =
        "We add up time and distance, not paces: otherwise 1 $distanceUnit would affect the average as much as 30 $distanceUnit."
    override val secondsDropped = "Fractions of a second are dropped."
    override val milesRounded =
        "Miles are converted from meters and rounded, so the last digit may differ slightly."
    override val percentsRounded = "Percentages are rounded to whole numbers."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Minus means faster: each kilometer takes less time."
        DistanceUnit.MILES -> "Minus means faster: each mile takes less time."
    }
    override val samePeriodLength = "Both periods have the same length and end on the same day of the week."

    override val startAddress = "Start address or place"
    override val startHint = "Or tap the map"
    override val startPoint = "Start"
    override val pointOnMap = "point on the map"
    override val findPlace = "Find"
    override val fewerHills = "Fewer hills"
    override val withoutStairs = "No stairs"
    override val buildRoute = "Build route"
    override val anotherRoute = "Another option"
    override val climb = "Climb"
    override val routeHint = "The route is a loop: it starts and ends at the same point. Its length may differ slightly from what you set. The address and starting point are sent to OpenRouteService."
    override val zoomIn = "Zoom in"
    override val zoomOut = "Zoom out"

    override val invalidEmail = "Check the email address"
    override fun passwordTooShort(min: Int) = "The password must be at least $min characters long"
    override fun passwordTooLong(max: Int) = "The password must be no longer than $max characters"
    override val passwordBlank = "The password cannot consist of spaces"
    override val emailTaken = "This email is already registered. Try signing in"
    override val wrongCredentials = "Wrong email or password"
    override val sessionExpired = "Your session has expired. Please sign in again"

    override val noConnection = "Could not reach the server"
    override val tooManyAttempts = "Too many attempts. Wait a minute"
    override val invalidRequest = "The server did not accept the request"
    override val requestTooLarge = "The request is too large"
    override val unsupportedContent = "Unsupported data type"
    override val internalError = "Internal server error"
    override fun serverStatus(status: Int) = "The server responded with error $status"

    override val phraseNotUnderstood = "Could not understand the phrase"
    override val phraseTooLong = "The phrase is too long"
    override fun unknownNumber(number: String) = "Could not understand the number $number"
    override val numbersTooBig = "The numbers are too big. Check the distance and time"
    override val restNotInTime = "Give the rest as time, not distance"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "There are $reps reps but $times times. Give a time for each rep or one for all"
    override val implausiblePace = "The pace looks unrealistic. Check the distance and time"
    override val timeAndPaceDiffer = "Time and pace do not match. Keep just one of them"
    override val aiNotUnderstood = "The AI could not read this workout. Give the reps and times"
    override val aiUnavailable = "The AI service is unavailable right now"

    override val planDistanceNeeded = "The plan has reps of different lengths, so name the length"
    override val planTimeNeeded = "Add the time of a rep"
    override val planSeriesNeeded = "There are no reps in the phrase"

    override val workoutExists = "A workout with this id already exists"
    override val workoutNotFound = "There is no such workout"
    override val templateExists = "A template with this id already exists"
    override val templateNotFound = "Template not found"
    override val templateIdMismatch = "The id in the address does not match the template"
    override fun tooManyTemplates(max: Int) = "You can have at most $max templates of your own"
    override fun tooManyPlanned(max: Int) = "You can plan at most $max workouts per day"
    override val templateTitleNeeded = "Enter a template title"

    override val stepTitleNeeded = "enter a title"
    override fun stepDuration(max: String) = "give the time as 1:30 or 5, no more than $max"
    override fun stepDistance(max: Int) = "distance must be from 1 to $max meters"
    override fun stepCount(max: Int) = "movements must be from 1 to $max"
    override fun stepReps(max: Int) = "reps must be from 1 to $max"
    override fun stepRest(max: String) = "give the rest as 1:30 or 2, no more than $max"

    override val routesNotConfigured = "Routes are not connected yet: the server has no OpenRouteService key"
    override val routesUnavailable = "The route service is unavailable right now"
    override val routesLimitReached = "The route service has received too many requests. Try again later"
    override val routeNotFound = "No route can be built from here. Choose a point closer to a road or another length"
    override val placeNotFound = "No such place found. Try a more precise address"

    override fun onlyFormats(formats: String) = "Only $formats files can be uploaded"
    override val importOff = "File import is turned off"
    override val fileTooLarge = "The file is larger than 10 MB"
    override val fileUnreadable = "Could not read the file"
    override val notGpx = "This is not a GPX file, or it is damaged"
    override val notFit = "This is not a FIT file, or it is damaged"
    override val notRunning = "The watch recorded another sport. Only runs can be imported"
    override val gpxSeveralTracks = "The file contains several workouts. Upload them one at a time"
    override val gpxNoTime = "The file has no times. It looks like a route, not a recorded run"
    override val gpxWrongTime = "The file contains an invalid time"
    override val gpxWrongPosition = "The file contains invalid coordinates"
    override val gpxNoRun = "There is no recorded run in the file"
    override val gpxTimeDisorder = "The times of the points are out of order"
    override val gpxWrongDate = "The date of the run in the file is wrong"
    override val gpxTooLong = "The recording is longer than two days"
    override val gpxNoMovement = "There is no movement in the file"
    override fun gpxTooFar(limit: String) = "The distance is over $limit"
    override val gpxTooFast = "Too fast for running. Check that the file contains a run"

    override val typeLabel = "Type"
    override val segmentsLabel = "Intervals"
    override val planLabel = "Plan"
    override val exportDiary = "Download diary as CSV"
    override val downloadReport = "Download report"
    override val reportTitle = "Training report"
    override val reportPrintHint = "To get a PDF, open Print in your browser and choose Save as PDF."
    override val fileNotSaved = "The file was not saved"
    override val tryAgain = "Please try again."
}
