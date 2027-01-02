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

internal class DutchStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.DUTCH
    override val community = DutchCommunityStrings
    override val leaderboard = DutchLeaderboardStrings
    override val analysis = DutchAnalysisStrings
    override val profile = DutchProfileStrings

    override val languageLabel = "Taal"
    override val refresh = "Vernieuwen"
    override val back = "Terug"
    override val cancel = "Annuleren"
    override val save = "Opslaan"
    override val edit = "Bewerken"
    override val delete = "Verwijderen"
    override val signOut = "Uitloggen"
    override val ok = "OK"

    override val signUpTitle = "Registreren"
    override val signInTitle = "Inloggen"
    override val email = "E-mail"
    override val password = "Wachtwoord"
    override fun passwordHint(min: Int) = "Minstens $min tekens"
    override val createAccount = "Account aanmaken"
    override val signIn = "Inloggen"
    override val haveAccount = "Al een account? Log in"
    override val noAccount = "Geen account? Registreer je"
    override val signOutFailed = "Uitloggen is mislukt"
    override val stillSignedIn = "Je bent nog ingelogd, probeer het opnieuw."

    override val diary = "Dagboek"
    override val statistics = "Statistieken"
    override val workouts = "Trainingen"
    override val routes = "Routes"
    override val settings = "Instellingen"

    override val theme = "Thema"
    override val themeSystem = "Zoals het systeem"
    override val themeLight = "Licht"
    override val themeDark = "Donker"
    override val mainColor = "Hoofdkleur"
    override val mainColorHint = "De andere kleuren passen zich aan."
    override val anyHue = "Elke tint"
    override val account = "Account"
    override val unitLabel = "Afstandseenheid"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Kilometers"
        DistanceUnit.MILES -> "Mijlen"
    }

    override val howWasRun = "Hoe ging je loop?"
    override fun phrasePlaceholder(run: String, series: String) = "$run of $series"
    override val parse = "Uitlezen"
    override val uploadGpx = "GPX / FIT uploaden"
    override val recordWorkout = "Training noteren"
    override val inWords = "Beschrijf in woorden"
    override val fromFile = "Of upload een bestand"
    override val gpxHint = "Een GPX / FIT-bestand van je horloge of app, tot 10 MB. Je kunt alles controleren voordat je opslaat."
    override val fromPhone = "Of haal het van je telefoon"
    override fun healthHint(days: Int) = "Runs van de laatste $days dagen uit horloges en apps die gegevens delen met Health Connect. Jij kiest welke je toevoegt."
    override val showRuns = "Runs tonen"
    override fun noNewRuns(days: Int) = "Geen nieuwe runs in de laatste $days dagen. Controleer of je hardloopapp gegevens deelt met Health Connect."
    override val similarInDiary = "Er staat al een vergelijkbare in het dagboek"
    override fun skippedRuns(count: Int) = "Overgeslagen: $count. De afstand ontbreekt of de gegevens zijn ongeloofwaardig."
    override fun addSelected(count: Int) = "Toevoegen aan dagboek: $count"
    override val changeLaterHint = "Alles wordt als rustig opgeslagen. Type en gevoel kun je in het dagboek wijzigen."
    override val healthNoAccess = "Geen toegang tot je runs. Sta RunTrack AI toe om training en afstand te lezen in Health Connect."
    override val healthNotInstalled = "Health Connect ontbreekt of is verouderd. Installeer het via Google Play."
    override val healthReadFailed = "Health Connect-gegevens konden niet worden gelezen. Probeer het opnieuw."
    override val openHealthConnect = "Health Connect openen"
    override val healthPrivacyTitle = "Waarom toegang tot Health Connect nodig is"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI leest alleen trainingen en hun afstand van de laatste $days dagen, en alleen als je op ‘Runs tonen’ tikt. Alleen de runs die je aan het dagboek toevoegt gaan naar de server: datum, afstand en tijd. De app schrijft niets naar Health Connect. Je kunt de toegang altijd intrekken in de instellingen van Health Connect."
    override val noWorkouts = "Nog geen trainingen. Noteer je eerste!"
    override val editWorkout = "Training bewerken"
    override val checkDraft = "Controleer of alles klopt"
    override val distance = "Afstand"
    override val time = "Tijd"
    override val date = "Datum"
    override val feeling = "Gevoel"
    override val deleteWorkoutQuestion = "Deze training verwijderen?"
    override val workoutCannotBeRestored = "Je kunt haar niet terughalen."
    override fun forExample(value: String) = "Bijvoorbeeld: $value"

    override fun planResult(title: String) = "Resultaat bij het plan: $title"
    override val planHint =
        "Wil je zien waar je tempo zakte, geef dan de tijd van elke herhaling, gescheiden door komma’s. Noem je geen rust, dan nemen we die uit het plan."
    override val recordWithoutPlan = "Noteren zonder plan"

    override val kilometers = "km"
    override val miles = "mi"
    override val meters = "m"
    override val minutes = "min"
    override val hours = "u"

    override fun distanceInTime(distance: String, time: String) = "$distance in $time"
    override fun seriesInTime(series: String, time: String) = "$series in $time"
    override fun rest(time: String) = "rust $time"
    override fun times(count: Int) = "$count keer"
    override fun total(time: String) = "$time in totaal"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Rustig"
        WorkoutType.LONG -> "Lang"
        WorkoutType.INTERVALS -> "Intervallen"
        WorkoutType.TEMPO -> "Tempo"
        WorkoutType.RACE -> "Wedstrijd"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Heel zwaar"
        2 -> "Zwaar"
        3 -> "Normaal"
        4 -> "Makkelijk"
        else -> "Heel makkelijk"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Voor iedereen"
        TemplateLevel.BEGINNER -> "Beginner"
        TemplateLevel.INTERMEDIATE -> "Gemiddeld"
        TemplateLevel.ADVANCED -> "Gevorderd"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Warming-up"
        TemplateCategory.COOL_DOWN -> "Cooling-down"
        TemplateCategory.RUN_WALK -> "Lopen en wandelen"
        TemplateCategory.EASY_RUN -> "Rustige loop"
        TemplateCategory.INTERVALS -> "Intervallen"
        TemplateCategory.TEMPO -> "Tempo"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Tijd"
        StepUnit.METERS -> "Afstand"
        StepUnit.TIMES -> "Aantal bewegingen"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Minuten:seconden"
        StepUnit.METERS -> "Meters"
        StepUnit.TIMES -> "Hoe vaak"
    }

    override val allLevels = "Alle"
    override val createTemplate = "Sjabloon maken"
    override val myTemplates = "Mijn sjablonen"
    override val readyTemplates = "Kant-en-klaar"
    override val deleteTemplateQuestion = "Dit sjabloon verwijderen?"
    override val templateCannotBeRestored = "Je kunt het niet terughalen."
    override val recordResult = "Resultaat noteren"
    override val duplicate = "Dupliceren"
    override val copyToMine = "Naar mijn sjablonen kopiëren"

    override val weekPlan = "Weekplan"
    override val templates = "Sjablonen"
    override val weekdays = listOf("Maandag", "Dinsdag", "Woensdag", "Donderdag", "Vrijdag", "Zaterdag", "Zondag")
    override val today = "vandaag"
    override val thisWeek = "Deze week"
    override val previousWeek = "Vorige week"
    override val nextWeek = "Volgende week"
    override val emptyWeekHint = "Er is nog niets gepland voor deze week. Tik op ‘+’ naast een dag en kies een training."
    override val chooseWorkout = "Kies een training"
    override val done = "Gedaan"
    override val moveTo = "Verplaatsen naar"
    override val removeFromPlan = "Uit het plan halen"

    override val newTemplate = "Nieuw sjabloon"
    override val editTemplate = "Sjabloon bewerken"
    override val leaveQuestion = "Weggaan zonder opslaan?"
    override val leaveWarning = "Wat je hebt ingevuld gaat verloren."
    override val leave = "Weggaan"
    override val addStep = "Stap toevoegen"
    override val templateTitle = "Titel"
    override val templateDescription = "Beschrijving, indien nodig"
    override val categoryLabel = "Soort"
    override val levelLabel = "Niveau"
    override fun step(number: Int) = "Stap $number"
    override val whatToDo = "Wat te doen"
    override val whatToDoExample = "Rustige loop"
    override val repsLabel = "Herhalingen"
    override val restBetweenReps = "Rust tussen herhalingen, min:sec"
    override val hintLabel = "Tip, indien nodig"
    override val moveUp = "Omhoog"
    override val moveDown = "Omlaag"
    override val removeStep = "Stap verwijderen"

    override fun plan(title: String) = "Plan: $title"
    override fun beyondPlan(series: String) = "Buiten het plan: $series"
    override fun byPlan(series: String) = "Gepland: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: $done van $planned gedaan"
    override fun averageRep(time: String, pace: String) = "Gemiddeld $time, tempo $pace"
    override fun paceHeld(usual: String) =
        "Je tempo zakte niet: alle herhalingen lagen dicht bij je gewone tijd van $usual of waren sneller"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "Je tempo zakte: ${if (reps.size == 1) "herhaling" else "herhalingen"} ${reps.joinToString()}. Gewone tijd $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 weken"
        StatisticsPeriod.QUARTER -> "12 weken"
        StatisticsPeriod.HALF_YEAR -> "26 weken"
    }

    override val totals = "Totalen"
    override val thenAndNow = "Toen en nu"
    override val byWeeks = "Per week"
    override val noWorkoutsInPeriod =
        "Geen trainingen in deze periode. Noteer een loop in het dagboek, dan verschijnen hier grafieken."
    override val volume = "Volume"
    override val averagePace = "Gemiddeld tempo"
    override val pace = "Tempo"
    override val week = "Week"
    override val showCalculation = "Berekening tonen"
    override val tapNumberHint = "Tik op een onderstreept getal om de formule en de trainingen erachter te zien."
    override val volumeByWeek get() = "Volume per week, $distanceUnit"
    override val paceByWeek get() = "Tempo, $paceUnit (hoger is sneller)"
    override val noData = "geen gegevens"

    override val nothingToCompareYet = "nog niets om mee te vergelijken"
    override fun volumeMore(percent: Int) = "$percent% meer dan eerder"
    override fun volumeLess(percent: Int) = "$percent% minder dan eerder"
    override val volumeSame = "evenveel als eerder"
    override fun paceFaster(difference: String) = "$difference sneller dan eerder"
    override fun paceSlower(difference: String) = "$difference langzamer dan eerder"
    override val paceSame = "hetzelfde als eerder"

    override val comparisonRules =
        "We vergelijken de eerste en de laatste keer over de hele periode. Dezelfde lopen: zelfde soort, afstand hooguit 5% verschillend. Dezelfde intervallen: zelfde herhalingen, lengte en rust; tijd en tempo tellen zonder rust. Weer, terrein en vermoeidheid spelen ook mee."
    override val nothingRepeated =
        "Nog niets te vergelijken. Herhaal op een andere dag een loop over dezelfde afstand of dezelfde intervallen, dan zie je hier wat er is veranderd."
    override val earlier = "Toen"
    override val between = "Ertussen"
    override val now = "Nu"
    override val addFeelingHint = "Vul bij beide trainingen je gevoel in, dan zie je of het makkelijker werd."
    override val collapse = "Inklappen"
    override fun showAll(count: Int) = "Alles tonen: $count"
    override val paceUnchanged = "Zelfde tempo"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "per kilometer"
        DistanceUnit.MILES -> "per mijl"
    }
    override fun paceFasterPerUnit(difference: String) = "Tempo $difference $perUnit sneller"
    override fun paceSlowerPerUnit(difference: String) = "Tempo $difference $perUnit langzamer"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Sneller en makkelijker"
            Change.SAME -> "Makkelijker in hetzelfde tempo"
            Change.WORSE -> "Makkelijker, maar langzamer"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Sneller met hetzelfde gevoel"
            Change.SAME -> "Geen verandering"
            Change.WORSE -> "Langzamer met hetzelfde gevoel"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Sneller, maar zwaarder"
            Change.SAME -> "Zwaarder in hetzelfde tempo"
            Change.WORSE -> "Deze keer langzamer en zwaarder"
        }
        null -> when (speed) {
            Change.BETTER -> "Sneller"
            Change.SAME -> "Je tempo is nauwelijks veranderd"
            Change.WORSE -> "Deze keer langzamer"
        }
    }

    override val goalsAndRecords = "Doelen en records"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Weekdoel"
        GoalPeriod.MONTH -> "Maanddoel"
    }
    override val setGoal = "Doel instellen"
    override val removeGoal = "Doel verwijderen"
    override fun doneOf(done: String, target: String) = "$done van $target"
    override fun goalLeft(distance: String) = "nog $distance"
    override val goalReached = "Doel gehaald"
    override fun goalLimits(min: Int, max: Int) = "Van $min tot $max $distanceUnit"
    override val personalRecords = "Persoonlijke records"
    override val longestRun = "Langste loop"
    override val bestWeek = "Beste week"
    override val bestMonth = "Beste maand"
    override val noRecords = "Je records verschijnen hier na je eerste loop."
    override val recordRules =
        "Beste tijden komen uit lopen van bijna dezelfde afstand (hooguit 1% korter of 5% langer) en uit losse herhalingen. Intervallen zonder herhalingen tellen niet mee, omdat hun tijd ook de rust bevat."

    override val whereFrom = "Waar dit getal vandaan komt"
    override val after = "Nu"
    override val before = "Eerder"
    override val notInPace = "Niet meegeteld in het tempo"
    override val notInPaceReason = "Hun tijd bevat rust, waardoor het gemiddelde tempo langzamer zou lijken dan het is."
    override val volumeChange = "Verandering in volume"
    override val paceChange = "Verandering in tempo"
    override fun sumOfDistances(total: String) = "Som van de afstanden van alle trainingen hieronder = $total"
    override fun sumOfTimes(total: String) = "Som van de tijden van alle trainingen hieronder = $total"
    override val timeByDistance = "Tijd ÷ afstand"
    override val percentFormula = "(nu − eerder) ÷ eerder × 100%"
    override val differenceFormula = "Nu − eerder"
    override fun roundedInStatistics(value: String) = "In de statistieken afgerond op $value."
    override fun roundedToMinutes(value: String) = "In de statistieken afgerond op minuten: $value."
    override val paceIsNotAveraged get() =
        "We tellen tijd en afstand op, niet de tempo’s: anders zou 1 $distanceUnit het gemiddelde even sterk beïnvloeden als 30 $distanceUnit."
    override val secondsDropped = "Delen van een seconde laten we weg."
    override val milesRounded =
        "Mijlen worden uit meters omgerekend en afgerond, dus het laatste cijfer kan iets afwijken."
    override val percentsRounded = "Percentages ronden we af op hele getallen."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Een minteken betekent sneller: een kilometer kost minder tijd."
        DistanceUnit.MILES -> "Een minteken betekent sneller: een mijl kost minder tijd."
    }
    override val samePeriodLength = "Beide periodes zijn even lang en eindigen op dezelfde dag van de week."

    override val startAddress = "Startadres of plaats"
    override val startHint = "Of tik op de kaart"
    override val startPoint = "Start"
    override val pointOnMap = "punt op de kaart"
    override val findPlace = "Zoeken"
    override val fewerHills = "Minder heuvels"
    override val withoutStairs = "Zonder trappen"
    override val buildRoute = "Route maken"
    override val anotherRoute = "Andere optie"
    override val climb = "Stijging"
    override val routeHint = "De route is een rondje: start en finish zijn op hetzelfde punt. De lengte kan iets afwijken. Het adres en startpunt worden naar OpenRouteService gestuurd."
    override val zoomIn = "Inzoomen"
    override val zoomOut = "Uitzoomen"

    override val invalidEmail = "Controleer het e-mailadres"
    override fun passwordTooShort(min: Int) = "Het wachtwoord moet minstens $min tekens lang zijn"
    override fun passwordTooLong(max: Int) = "Het wachtwoord mag hooguit $max tekens lang zijn"
    override val passwordBlank = "Het wachtwoord mag niet alleen uit spaties bestaan"
    override val emailTaken = "Dit e-mailadres is al geregistreerd. Probeer in te loggen"
    override val wrongCredentials = "E-mail of wachtwoord klopt niet"
    override val sessionExpired = "Je sessie is verlopen. Log opnieuw in"

    override val noConnection = "Kan de server niet bereiken"
    override val tooManyAttempts = "Te veel pogingen. Wacht een minuut"
    override val invalidRequest = "De server accepteerde het verzoek niet"
    override val requestTooLarge = "Het verzoek is te groot"
    override val unsupportedContent = "Gegevenstype wordt niet ondersteund"
    override val internalError = "Interne serverfout"
    override fun serverStatus(status: Int) = "De server antwoordde met fout $status"

    override val phraseNotUnderstood = "De zin is niet begrepen"
    override val phraseTooLong = "De zin is te lang"
    override fun unknownNumber(number: String) = "Getal niet begrepen: $number"
    override val numbersTooBig = "De getallen zijn te groot. Controleer de afstand en de tijd"
    override val restNotInTime = "Geef de rust als tijd, niet als afstand"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "$reps herhalingen, maar $times tijden. Geef voor elke herhaling een tijd of één voor allemaal"
    override val implausiblePace = "Het tempo lijkt onrealistisch. Controleer de afstand en de tijd"
    override val timeAndPaceDiffer = "Tijd en tempo kloppen niet met elkaar. Laat er één staan"
    override val aiNotUnderstood = "De AI kon de training niet uitlezen. Geef herhalingen en tijden"
    override val aiUnavailable = "De AI-dienst is nu niet beschikbaar"

    override val planDistanceNeeded = "Het plan heeft herhalingen van verschillende lengte, geef de lengte"
    override val planTimeNeeded = "Voeg de tijd van de herhaling toe"
    override val planSeriesNeeded = "Er staan geen herhalingen in de zin"

    override val workoutExists = "Er bestaat al een training met deze id"
    override val workoutNotFound = "Deze training bestaat niet"
    override val templateExists = "Er bestaat al een sjabloon met deze id"
    override val templateNotFound = "Sjabloon niet gevonden"
    override val templateIdMismatch = "De id in het adres komt niet overeen met het sjabloon"
    override fun tooManyTemplates(max: Int) = "Je kunt hooguit $max eigen sjablonen hebben"
    override fun tooManyPlanned(max: Int) = "Je kunt hooguit $max trainingen per dag plannen"
    override val templateTitleNeeded = "Vul een titel voor het sjabloon in"

    override val stepTitleNeeded = "vul een titel in"
    override fun stepDuration(max: String) = "geef de tijd als 1:30 of 5, hooguit $max"
    override fun stepDistance(max: Int) = "afstand van 1 tot $max meter"
    override fun stepCount(max: Int) = "aantal bewegingen van 1 tot $max"
    override fun stepReps(max: Int) = "herhalingen van 1 tot $max"
    override fun stepRest(max: String) = "geef de rust als 1:30 of 2, hooguit $max"

    override val routesNotConfigured = "Routes zijn nog niet gekoppeld: op de server ontbreekt de OpenRouteService-sleutel"
    override val routesUnavailable = "De routedienst is nu niet beschikbaar"
    override val routesLimitReached = "De routedienst heeft te veel verzoeken gekregen. Probeer het later opnieuw"
    override val routeNotFound = "Vanaf hier kan geen route worden gemaakt. Kies een punt dichter bij een weg of een andere lengte"
    override val placeNotFound = "Plaats niet gevonden. Geef een preciezer adres op"

    override fun onlyFormats(formats: String) = "Je kunt alleen $formats-bestanden uploaden"
    override val importOff = "Bestanden importeren is uitgeschakeld"
    override val fileTooLarge = "Het bestand is groter dan 10 MB"
    override val fileUnreadable = "Kan het bestand niet lezen"
    override val notGpx = "Dit is geen GPX-bestand of het is beschadigd"
    override val notFit = "Dit is geen FIT-bestand of het is beschadigd"
    override val notRunning = "Het horloge heeft een andere sport opgenomen. Alleen hardlopen kan worden geïmporteerd"
    override val gpxSeveralTracks = "Het bestand bevat meerdere trainingen. Upload ze één voor één"
    override val gpxNoTime = "Het bestand bevat geen tijden. Het lijkt een route, geen opgenomen loop"
    override val gpxWrongTime = "Het bestand bevat een ongeldige tijd"
    override val gpxWrongPosition = "Het bestand bevat ongeldige coördinaten"
    override val gpxNoRun = "Er staat geen opgenomen loop in het bestand"
    override val gpxTimeDisorder = "De tijden van de punten staan door elkaar"
    override val gpxWrongDate = "De datum van de loop in het bestand klopt niet"
    override val gpxTooLong = "De opname duurt langer dan twee dagen"
    override val gpxNoMovement = "Er is geen beweging in het bestand"
    override fun gpxTooFar(limit: String) = "De afstand is meer dan $limit"
    override val gpxTooFast = "Te snel voor hardlopen. Controleer of het bestand een loop bevat"

    override val typeLabel = "Soort"
    override val segmentsLabel = "Intervallen"
    override val planLabel = "Plan"
    override val exportDiary = "Dagboek als CSV downloaden"
    override val downloadReport = "Rapport downloaden"
    override val reportTitle = "Trainingsrapport"
    override val reportPrintHint = "Open Afdrukken in de browser en kies opslaan als pdf om een pdf te krijgen."
    override val fileNotSaved = "Het bestand is niet opgeslagen"
    override val tryAgain = "Probeer het opnieuw."
}
