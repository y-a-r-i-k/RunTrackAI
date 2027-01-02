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

internal class GermanStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.GERMAN
    override val community = GermanCommunityStrings
    override val leaderboard = GermanLeaderboardStrings
    override val analysis = GermanAnalysisStrings
    override val profile = GermanProfileStrings

    override val languageLabel = "Sprache"
    override val refresh = "Aktualisieren"
    override val back = "Zurück"
    override val cancel = "Abbrechen"
    override val save = "Speichern"
    override val edit = "Bearbeiten"
    override val delete = "Löschen"
    override val signOut = "Abmelden"
    override val ok = "OK"

    override val signUpTitle = "Registrierung"
    override val signInTitle = "Anmeldung"
    override val email = "E-Mail"
    override val password = "Passwort"
    override fun passwordHint(min: Int) = "Mindestens $min Zeichen"
    override val createAccount = "Konto erstellen"
    override val signIn = "Anmelden"
    override val haveAccount = "Schon ein Konto? Anmelden"
    override val noAccount = "Kein Konto? Registrieren"
    override val signOutFailed = "Abmelden fehlgeschlagen"
    override val stillSignedIn = "Du bist noch angemeldet, versuch es noch einmal."

    override val diary = "Tagebuch"
    override val statistics = "Statistik"
    override val workouts = "Trainings"
    override val routes = "Routen"
    override val settings = "Einstellungen"

    override val theme = "Design"
    override val themeSystem = "Wie im System"
    override val themeLight = "Hell"
    override val themeDark = "Dunkel"
    override val mainColor = "Hauptfarbe"
    override val mainColorHint = "Die anderen Farben passen sich an."
    override val anyHue = "Beliebiger Farbton"
    override val account = "Konto"
    override val unitLabel = "Entfernungseinheit"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Kilometer"
        DistanceUnit.MILES -> "Meilen"
    }

    override val howWasRun = "Wie war dein Lauf?"
    override fun phrasePlaceholder(run: String, series: String) = "$run oder $series"
    override val parse = "Auswerten"
    override val uploadGpx = "GPX / FIT hochladen"
    override val recordWorkout = "Training eintragen"
    override val inWords = "Mit Worten beschreiben"
    override val fromFile = "Oder Datei hochladen"
    override val gpxHint = "Eine GPX / FIT-Datei von Laufuhr oder App, bis 10 MB. Vor dem Speichern kannst du alles prüfen."
    override val fromPhone = "Oder vom Handy holen"
    override fun healthHint(days: Int) = "Läufe der letzten $days Tage aus Uhren und Apps, die Daten mit Health Connect teilen. Du wählst aus, welche übernommen werden."
    override val showRuns = "Läufe anzeigen"
    override fun noNewRuns(days: Int) = "Keine neuen Läufe in den letzten $days Tagen. Prüfe, ob deine Lauf-App Daten mit Health Connect teilt."
    override val similarInDiary = "Ein ähnlicher Lauf ist schon im Tagebuch"
    override fun skippedRuns(count: Int) = "Übersprungene Einträge: $count. Die Distanz fehlt oder die Daten sind unplausibel."
    override fun addSelected(count: Int) = "Ins Tagebuch: $count"
    override val changeLaterHint = "Alle werden als locker gespeichert. Art und Befinden kannst du im Tagebuch ändern."
    override val healthNoAccess = "Kein Zugriff auf deine Läufe. Erlaube RunTrack AI in Health Connect, Training und Distanz zu lesen."
    override val healthNotInstalled = "Health Connect fehlt oder ist veraltet. Installiere es über Google Play."
    override val healthReadFailed = "Health-Connect-Daten konnten nicht gelesen werden. Versuche es noch einmal."
    override val openHealthConnect = "Health Connect öffnen"
    override val healthPrivacyTitle = "Wozu der Zugriff auf Health Connect dient"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI liest nur Trainings und ihre Distanz aus den letzten $days Tagen und nur, wenn du auf „Läufe anzeigen“ tippst. An den Server gehen nur die Läufe, die du ins Tagebuch übernimmst: Datum, Distanz und Zeit. Die App schreibt nichts in Health Connect. Den Zugriff kannst du jederzeit in den Einstellungen von Health Connect entziehen."
    override val noWorkouts = "Noch keine Trainings. Trag das erste ein!"
    override val editWorkout = "Training bearbeiten"
    override val checkDraft = "Prüfe, ob alles stimmt"
    override val distance = "Distanz"
    override val time = "Zeit"
    override val date = "Datum"
    override val feeling = "Gefühl"
    override val deleteWorkoutQuestion = "Dieses Training löschen?"
    override val workoutCannotBeRestored = "Es kann nicht wiederhergestellt werden."
    override fun forExample(value: String) = "Zum Beispiel: $value"

    override fun planResult(title: String) = "Ergebnis zum Plan: $title"
    override val planHint =
        "Um zu sehen, wo dein Tempo nachließ, gib die Zeit jeder Wiederholung an, getrennt durch Kommas. Ohne Angabe übernehmen wir die Pause aus dem Plan."
    override val recordWithoutPlan = "Ohne Plan eintragen"

    override val kilometers = "km"
    override val miles = "mi"
    override val meters = "m"
    override val minutes = "min"
    override val hours = "h"

    override fun distanceInTime(distance: String, time: String) = "$distance in $time"
    override fun seriesInTime(series: String, time: String) = "$series in $time"
    override fun rest(time: String) = "Pause $time"
    override fun times(count: Int) = "$count Mal"
    override fun total(time: String) = "insgesamt $time"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Locker"
        WorkoutType.LONG -> "Langer Lauf"
        WorkoutType.INTERVALS -> "Intervalle"
        WorkoutType.TEMPO -> "Tempolauf"
        WorkoutType.RACE -> "Wettkampf"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Sehr schwer"
        2 -> "Schwer"
        3 -> "Normal"
        4 -> "Leicht"
        else -> "Sehr leicht"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Für alle"
        TemplateLevel.BEGINNER -> "Anfänger"
        TemplateLevel.INTERMEDIATE -> "Mittel"
        TemplateLevel.ADVANCED -> "Erfahren"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Aufwärmen"
        TemplateCategory.COOL_DOWN -> "Auslaufen"
        TemplateCategory.RUN_WALK -> "Laufen und Gehen"
        TemplateCategory.EASY_RUN -> "Lockerer Lauf"
        TemplateCategory.INTERVALS -> "Intervalle"
        TemplateCategory.TEMPO -> "Tempolauf"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Zeit"
        StepUnit.METERS -> "Distanz"
        StepUnit.TIMES -> "Bewegungen"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Minuten:Sekunden"
        StepUnit.METERS -> "Meter"
        StepUnit.TIMES -> "Wie oft"
    }

    override val allLevels = "Alle"
    override val createTemplate = "Vorlage erstellen"
    override val myTemplates = "Meine"
    override val readyTemplates = "Fertige"
    override val deleteTemplateQuestion = "Diese Vorlage löschen?"
    override val templateCannotBeRestored = "Sie kann nicht wiederhergestellt werden."
    override val recordResult = "Ergebnis eintragen"
    override val duplicate = "Duplizieren"
    override val copyToMine = "Zu meinen kopieren"

    override val weekPlan = "Wochenplan"
    override val templates = "Vorlagen"
    override val weekdays = listOf("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag")
    override val today = "heute"
    override val thisWeek = "Diese Woche"
    override val previousWeek = "Vorherige Woche"
    override val nextWeek = "Nächste Woche"
    override val emptyWeekHint = "Für diese Woche ist noch nichts geplant. Tippe neben einem Tag auf „+“ und wähle ein Training."
    override val chooseWorkout = "Training wählen"
    override val done = "Erledigt"
    override val moveTo = "Verschieben auf"
    override val removeFromPlan = "Aus dem Plan entfernen"

    override val newTemplate = "Neue Vorlage"
    override val editTemplate = "Vorlage bearbeiten"
    override val leaveQuestion = "Ohne Speichern verlassen?"
    override val leaveWarning = "Deine Eingaben gehen verloren."
    override val leave = "Verlassen"
    override val addStep = "Schritt hinzufügen"
    override val templateTitle = "Titel"
    override val templateDescription = "Beschreibung, falls nötig"
    override val categoryLabel = "Art"
    override val levelLabel = "Stufe"
    override fun step(number: Int) = "Schritt $number"
    override val whatToDo = "Was tun"
    override val whatToDoExample = "Lockerer Lauf"
    override val repsLabel = "Wiederholungen"
    override val restBetweenReps = "Pause zwischen Wiederholungen, Min:Sek"
    override val hintLabel = "Hinweis, falls nötig"
    override val moveUp = "Nach oben"
    override val moveDown = "Nach unten"
    override val removeStep = "Schritt entfernen"

    override fun plan(title: String) = "Plan: $title"
    override fun beyondPlan(series: String) = "Zusätzlich zum Plan: $series"
    override fun byPlan(series: String) = "Geplant: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: $done von $planned geschafft"
    override fun averageRep(time: String, pace: String) = "Im Schnitt $time, Tempo $pace"
    override fun paceHeld(usual: String) =
        "Dein Tempo blieb stabil: alle Wiederholungen lagen nahe an deiner üblichen Zeit von $usual oder waren schneller"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "Dein Tempo ließ nach: ${if (reps.size == 1) "Wiederholung" else "Wiederholungen"} ${reps.joinToString()}. Übliche Zeit $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 Wochen"
        StatisticsPeriod.QUARTER -> "12 Wochen"
        StatisticsPeriod.HALF_YEAR -> "26 Wochen"
    }

    override val totals = "Übersicht"
    override val thenAndNow = "Früher und jetzt"
    override val byWeeks = "Nach Wochen"
    override val noWorkoutsInPeriod =
        "In diesem Zeitraum gibt es keine Trainings. Trag einen Lauf im Tagebuch ein, dann erscheinen hier Diagramme."
    override val volume = "Umfang"
    override val averagePace = "Durchschnittstempo"
    override val pace = "Tempo"
    override val week = "Woche"
    override val showCalculation = "Berechnung anzeigen"
    override val tapNumberHint =
        "Tippe auf eine unterstrichene Zahl, um die Formel und die zugrunde liegenden Trainings zu sehen."
    override val volumeByWeek get() = "Umfang pro Woche, $distanceUnit"
    override val paceByWeek get() = "Tempo, $paceUnit (höher ist schneller)"
    override val noData = "keine Daten"

    override val nothingToCompareYet = "noch nichts zum Vergleichen"
    override fun volumeMore(percent: Int) = "$percent % mehr als zuvor"
    override fun volumeLess(percent: Int) = "$percent % weniger als zuvor"
    override val volumeSame = "genauso viel wie zuvor"
    override fun paceFaster(difference: String) = "$difference schneller als zuvor"
    override fun paceSlower(difference: String) = "$difference langsamer als zuvor"
    override val paceSame = "genauso wie zuvor"

    override val comparisonRules =
        "Wir vergleichen das erste und das letzte Mal über die gesamte Zeit. Gleiche Läufe: gleiche Art, Distanz höchstens 5 % verschieden. Gleiche Intervalle: gleiche Wiederholungen, Länge und Pause; Zeit und Tempo zählen ohne Pause. Auch Wetter, Gelände und Müdigkeit beeinflussen das Ergebnis."
    override val nothingRepeated =
        "Noch nichts zu vergleichen. Wiederhole an einem anderen Tag einen Lauf über dieselbe Distanz oder dieselben Intervalle, dann siehst du hier, was sich geändert hat."
    override val earlier = "Früher"
    override val between = "Dazwischen"
    override val now = "Jetzt"
    override val addFeelingHint = "Gib bei beiden Trainings an, wie es sich anfühlte, dann siehst du, ob es leichter wurde."
    override val collapse = "Einklappen"
    override fun showAll(count: Int) = "Alle anzeigen: $count"
    override val paceUnchanged = "Gleiches Tempo"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "pro Kilometer"
        DistanceUnit.MILES -> "pro Meile"
    }
    override fun paceFasterPerUnit(difference: String) = "Tempo um $difference $perUnit schneller"
    override fun paceSlowerPerUnit(difference: String) = "Tempo um $difference $perUnit langsamer"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Schneller und leichter"
            Change.SAME -> "Leichter bei gleichem Tempo"
            Change.WORSE -> "Leichter, aber langsamer"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Schneller bei gleichem Gefühl"
            Change.SAME -> "Keine Veränderung"
            Change.WORSE -> "Langsamer bei gleichem Gefühl"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Schneller, aber schwerer"
            Change.SAME -> "Schwerer bei gleichem Tempo"
            Change.WORSE -> "Diesmal langsamer und schwerer"
        }
        null -> when (speed) {
            Change.BETTER -> "Schneller"
            Change.SAME -> "Das Tempo hat sich kaum verändert"
            Change.WORSE -> "Diesmal langsamer"
        }
    }

    override val goalsAndRecords = "Ziele und Rekorde"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Wochenziel"
        GoalPeriod.MONTH -> "Monatsziel"
    }
    override val setGoal = "Ziel setzen"
    override val removeGoal = "Ziel entfernen"
    override fun doneOf(done: String, target: String) = "$done von $target"
    override fun goalLeft(distance: String) = "noch $distance"
    override val goalReached = "Ziel erreicht"
    override fun goalLimits(min: Int, max: Int) = "Von $min bis $max $distanceUnit"
    override val personalRecords = "Persönliche Rekorde"
    override val longestRun = "Längster Lauf"
    override val bestWeek = "Beste Woche"
    override val bestMonth = "Bester Monat"
    override val noRecords = "Deine Rekorde erscheinen hier nach dem ersten Lauf."
    override val recordRules =
        "Bestzeiten stammen aus Läufen mit fast gleicher Distanz (höchstens 1 % kürzer oder 5 % länger) und aus einzelnen Wiederholungen. Intervalle ohne erfasste Wiederholungen zählen nicht, weil ihre Zeit die Pausen enthält."

    override val whereFrom = "Woher die Zahl kommt"
    override val after = "Jetzt"
    override val before = "Vorher"
    override val notInPace = "Nicht im Tempo enthalten"
    override val notInPaceReason = "Ihre Zeit enthält Pausen, das Durchschnittstempo wirkte dadurch langsamer, als es ist."
    override val volumeChange = "Veränderung des Umfangs"
    override val paceChange = "Veränderung des Tempos"
    override fun sumOfDistances(total: String) = "Summe der Distanzen aller Trainings unten = $total"
    override fun sumOfTimes(total: String) = "Summe der Zeiten aller Trainings unten = $total"
    override val timeByDistance = "Zeit ÷ Distanz"
    override val percentFormula = "(jetzt − vorher) ÷ vorher × 100 %"
    override val differenceFormula = "Jetzt − vorher"
    override fun roundedInStatistics(value: String) = "In der Statistik gerundet auf $value."
    override fun roundedToMinutes(value: String) = "In der Statistik auf Minuten gerundet: $value."
    override val paceIsNotAveraged get() =
        "Wir addieren Zeit und Distanz, nicht die Tempowerte: Sonst würde 1 $distanceUnit den Schnitt genauso beeinflussen wie 30 $distanceUnit."
    override val secondsDropped = "Sekundenbruchteile werden weggelassen."
    override val milesRounded =
        "Meilen werden aus Metern umgerechnet und gerundet, daher kann die letzte Ziffer leicht abweichen."
    override val percentsRounded = "Prozentwerte werden auf ganze Zahlen gerundet."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Minus bedeutet schneller: Ein Kilometer dauert kürzer."
        DistanceUnit.MILES -> "Minus bedeutet schneller: Eine Meile dauert kürzer."
    }
    override val samePeriodLength = "Beide Zeiträume sind gleich lang und enden am selben Wochentag."

    override val startAddress = "Startadresse oder Ort"
    override val startHint = "Oder tippe auf die Karte"
    override val startPoint = "Start"
    override val pointOnMap = "Punkt auf der Karte"
    override val findPlace = "Suchen"
    override val fewerHills = "Weniger Anstiege"
    override val withoutStairs = "Ohne Treppen"
    override val buildRoute = "Route erstellen"
    override val anotherRoute = "Andere Variante"
    override val climb = "Anstieg"
    override val routeHint = "Die Route ist ein Rundkurs: Start und Ziel sind am selben Punkt. Die Länge kann leicht abweichen. Adresse und Startpunkt werden an OpenRouteService gesendet."
    override val zoomIn = "Vergrößern"
    override val zoomOut = "Verkleinern"

    override val invalidEmail = "Prüfe die E-Mail-Adresse"
    override fun passwordTooShort(min: Int) = "Das Passwort muss mindestens $min Zeichen lang sein"
    override fun passwordTooLong(max: Int) = "Das Passwort darf höchstens $max Zeichen lang sein"
    override val passwordBlank = "Das Passwort darf nicht nur aus Leerzeichen bestehen"
    override val emailTaken = "Diese E-Mail ist bereits registriert. Versuch dich anzumelden"
    override val wrongCredentials = "Falsche E-Mail oder falsches Passwort"
    override val sessionExpired = "Deine Sitzung ist abgelaufen. Melde dich neu an"

    override val noConnection = "Server nicht erreichbar"
    override val tooManyAttempts = "Zu viele Versuche. Warte eine Minute"
    override val invalidRequest = "Der Server hat die Anfrage nicht angenommen"
    override val requestTooLarge = "Die Anfrage ist zu groß"
    override val unsupportedContent = "Datentyp wird nicht unterstützt"
    override val internalError = "Interner Serverfehler"
    override fun serverStatus(status: Int) = "Der Server antwortete mit Fehler $status"

    override val phraseNotUnderstood = "Der Satz wurde nicht verstanden"
    override val phraseTooLong = "Der Satz ist zu lang"
    override fun unknownNumber(number: String) = "Zahl nicht verstanden: $number"
    override val numbersTooBig = "Die Zahlen sind zu groß. Prüfe Distanz und Zeit"
    override val restNotInTime = "Gib die Pause als Zeit an, nicht als Distanz"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "$reps Wiederholungen, aber $times Zeiten. Gib für jede eine Zeit an oder eine gemeinsame"
    override val implausiblePace = "Das Tempo wirkt unrealistisch. Prüfe Distanz und Zeit"
    override val timeAndPaceDiffer = "Zeit und Tempo passen nicht zusammen. Lass nur eins davon stehen"
    override val aiNotUnderstood = "Die KI konnte das Training nicht auswerten. Gib Wiederholungen und Zeiten an"
    override val aiUnavailable = "Der KI-Dienst ist gerade nicht verfügbar"

    override val planDistanceNeeded = "Der Plan enthält verschieden lange Wiederholungen, gib die Länge an"
    override val planTimeNeeded = "Ergänze die Zeit der Wiederholung"
    override val planSeriesNeeded = "Im Satz sind keine Wiederholungen"

    override val workoutExists = "Ein Training mit dieser ID gibt es schon"
    override val workoutNotFound = "Dieses Training gibt es nicht"
    override val templateExists = "Eine Vorlage mit dieser ID gibt es schon"
    override val templateNotFound = "Vorlage nicht gefunden"
    override val templateIdMismatch = "Die ID in der Adresse passt nicht zur Vorlage"
    override fun tooManyTemplates(max: Int) = "Du kannst höchstens $max eigene Vorlagen haben"
    override fun tooManyPlanned(max: Int) = "Du kannst höchstens $max Trainings pro Tag planen"
    override val templateTitleNeeded = "Gib einen Titel für die Vorlage ein"

    override val stepTitleNeeded = "gib einen Titel ein"
    override fun stepDuration(max: String) = "gib die Zeit als 1:30 oder 5 an, höchstens $max"
    override fun stepDistance(max: Int) = "Distanz von 1 bis $max Meter"
    override fun stepCount(max: Int) = "Bewegungen von 1 bis $max"
    override fun stepReps(max: Int) = "Wiederholungen von 1 bis $max"
    override fun stepRest(max: String) = "gib die Pause als 1:30 oder 2 an, höchstens $max"

    override val routesNotConfigured = "Routen sind noch nicht verbunden: Auf dem Server fehlt der OpenRouteService-Schlüssel"
    override val routesUnavailable = "Der Routendienst ist gerade nicht verfügbar"
    override val routesLimitReached = "Der Routendienst hat zu viele Anfragen erhalten. Versuche es später noch einmal"
    override val routeNotFound = "Von hier lässt sich keine Route erstellen. Wähle einen Punkt näher an einem Weg oder eine andere Länge"
    override val placeNotFound = "Ort nicht gefunden. Gib die Adresse genauer an"

    override fun onlyFormats(formats: String) = "Nur Dateien vom Typ $formats können hochgeladen werden"
    override val importOff = "Der Dateiimport ist ausgeschaltet"
    override val fileTooLarge = "Die Datei ist größer als 10 MB"
    override val fileUnreadable = "Die Datei konnte nicht gelesen werden"
    override val notGpx = "Das ist keine GPX-Datei oder sie ist beschädigt"
    override val notFit = "Das ist keine FIT-Datei oder sie ist beschädigt"
    override val notRunning = "Die Uhr hat eine andere Sportart aufgezeichnet. Nur Läufe können importiert werden"
    override val gpxSeveralTracks = "Die Datei enthält mehrere Trainings. Lade sie einzeln hoch"
    override val gpxNoTime = "Die Datei enthält keine Zeiten. Das ist wohl eine Route, kein aufgezeichneter Lauf"
    override val gpxWrongTime = "Die Datei enthält eine ungültige Zeit"
    override val gpxWrongPosition = "Die Datei enthält ungültige Koordinaten"
    override val gpxNoRun = "Die Datei enthält keinen aufgezeichneten Lauf"
    override val gpxTimeDisorder = "Die Zeiten der Punkte sind durcheinander"
    override val gpxWrongDate = "Das Datum des Laufs in der Datei ist falsch"
    override val gpxTooLong = "Die Aufzeichnung ist länger als zwei Tage"
    override val gpxNoMovement = "Die Datei enthält keine Bewegung"
    override fun gpxTooFar(limit: String) = "Die Distanz ist größer als $limit"
    override val gpxTooFast = "Zu schnell fürs Laufen. Prüfe, ob die Datei einen Lauf enthält"

    override val typeLabel = "Art"
    override val segmentsLabel = "Intervalle"
    override val planLabel = "Plan"
    override val exportDiary = "Tagebuch als CSV herunterladen"
    override val downloadReport = "Bericht herunterladen"
    override val reportTitle = "Trainingsbericht"
    override val reportPrintHint = "Für ein PDF im Browser „Drucken“ öffnen und „Als PDF speichern“ wählen."
    override val fileNotSaved = "Die Datei wurde nicht gespeichert"
    override val tryAgain = "Bitte noch einmal versuchen."
}
