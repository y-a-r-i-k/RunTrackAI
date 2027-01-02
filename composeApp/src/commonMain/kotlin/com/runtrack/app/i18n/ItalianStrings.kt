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

internal class ItalianStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.ITALIAN
    override val community = ItalianCommunityStrings
    override val leaderboard = ItalianLeaderboardStrings
    override val analysis = ItalianAnalysisStrings
    override val profile = ItalianProfileStrings

    override val languageLabel = "Lingua"
    override val refresh = "Aggiorna"
    override val back = "Indietro"
    override val cancel = "Annulla"
    override val save = "Salva"
    override val edit = "Modifica"
    override val delete = "Elimina"
    override val signOut = "Esci"
    override val ok = "OK"

    override val signUpTitle = "Registrazione"
    override val signInTitle = "Accesso"
    override val email = "E-mail"
    override val password = "Password"
    override fun passwordHint(min: Int) = "Almeno $min caratteri"
    override val createAccount = "Crea account"
    override val signIn = "Accedi"
    override val haveAccount = "Hai già un account? Accedi"
    override val noAccount = "Non hai un account? Registrati"
    override val signOutFailed = "Impossibile uscire"
    override val stillSignedIn = "Sei ancora nel tuo account, riprova."

    override val diary = "Diario"
    override val statistics = "Statistiche"
    override val workouts = "Allenamenti"
    override val routes = "Percorsi"
    override val settings = "Impostazioni"

    override val theme = "Tema"
    override val themeSystem = "Come il sistema"
    override val themeLight = "Chiaro"
    override val themeDark = "Scuro"
    override val mainColor = "Colore principale"
    override val mainColorHint = "Gli altri colori si adatteranno."
    override val anyHue = "Qualsiasi tonalità"
    override val account = "Account"
    override val unitLabel = "Unità di distanza"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Chilometri"
        DistanceUnit.MILES -> "Miglia"
    }

    override val howWasRun = "Com’è andata la corsa?"
    override fun phrasePlaceholder(run: String, series: String) = "$run oppure $series"
    override val parse = "Interpreta"
    override val uploadGpx = "Carica GPX / FIT"
    override val recordWorkout = "Registra allenamento"
    override val inWords = "Descrivilo a parole"
    override val fromFile = "Oppure carica un file"
    override val gpxHint = "Un file GPX / FIT dall’orologio o dall’app, fino a 10 MB. Puoi controllare tutto prima di salvare."
    override val fromPhone = "Oppure prendila dal telefono"
    override fun healthHint(days: Int) = "Corse degli ultimi $days giorni da orologi e app che condividono i dati con Health Connect. Scegli tu quali aggiungere."
    override val showRuns = "Mostra le corse"
    override fun noNewRuns(days: Int) = "Nessuna nuova corsa negli ultimi $days giorni. Controlla che la tua app condivida i dati con Health Connect."
    override val similarInDiary = "Nel diario ce n’è già una simile"
    override fun skippedRuns(count: Int) = "Registrazioni saltate: $count. Manca la distanza o i dati non sono plausibili."
    override fun addSelected(count: Int) = "Aggiungi al diario: $count"
    override val changeLaterHint = "Saranno tutte salvate come facili. Puoi cambiare tipo e sensazioni nel diario."
    override val healthNoAccess = "Nessun accesso alle corse. Consenti a RunTrack AI di leggere esercizio e distanza in Health Connect."
    override val healthNotInstalled = "Health Connect manca o non è aggiornato. Installalo da Google Play."
    override val healthReadFailed = "Impossibile leggere i dati di Health Connect. Riprova."
    override val openHealthConnect = "Apri Health Connect"
    override val healthPrivacyTitle = "Perché serve l’accesso a Health Connect"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI legge solo gli allenamenti e la loro distanza degli ultimi $days giorni, e solo quando tocchi «Mostra le corse». Al server vengono inviate solo le corse che aggiungi al diario: data, distanza e tempo. L’app non scrive nulla in Health Connect. Puoi revocare l’accesso in qualsiasi momento nelle impostazioni di Health Connect."
    override val noWorkouts = "Ancora nessun allenamento. Annota il primo!"
    override val editWorkout = "Modifica allenamento"
    override val checkDraft = "Controlla che sia tutto giusto"
    override val distance = "Distanza"
    override val time = "Tempo"
    override val date = "Data"
    override val feeling = "Sensazioni"
    override val deleteWorkoutQuestion = "Eliminare questo allenamento?"
    override val workoutCannotBeRestored = "Non potrà essere recuperato."
    override fun forExample(value: String) = "Per esempio: $value"

    override fun planResult(title: String) = "Risultato del piano: $title"
    override val planHint =
        "Per vedere dove il ritmo è calato, scrivi il tempo di ogni ripetuta separato da virgole. Se non indichi il riposo, lo prendiamo dal piano."
    override val recordWithoutPlan = "Annota senza piano"

    override val kilometers = "km"
    override val miles = "mi"
    override val meters = "m"
    override val minutes = "min"
    override val hours = "h"

    override fun distanceInTime(distance: String, time: String) = "$distance in $time"
    override fun seriesInTime(series: String, time: String) = "$series in $time"
    override fun rest(time: String) = "riposo $time"
    override fun times(count: Int) = "$count volte"
    override fun total(time: String) = "$time in totale"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Facile"
        WorkoutType.LONG -> "Lungo"
        WorkoutType.INTERVALS -> "Ripetute"
        WorkoutType.TEMPO -> "Ritmo sostenuto"
        WorkoutType.RACE -> "Gara"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Molto duro"
        2 -> "Duro"
        3 -> "Normale"
        4 -> "Facile"
        else -> "Molto facile"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Per tutti"
        TemplateLevel.BEGINNER -> "Principiante"
        TemplateLevel.INTERMEDIATE -> "Intermedio"
        TemplateLevel.ADVANCED -> "Esperto"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Riscaldamento"
        TemplateCategory.COOL_DOWN -> "Defaticamento"
        TemplateCategory.RUN_WALK -> "Corsa e camminata"
        TemplateCategory.EASY_RUN -> "Corsa facile"
        TemplateCategory.INTERVALS -> "Ripetute"
        TemplateCategory.TEMPO -> "Ritmo sostenuto"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Tempo"
        StepUnit.METERS -> "Distanza"
        StepUnit.TIMES -> "Movimenti"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Minuti:secondi"
        StepUnit.METERS -> "Metri"
        StepUnit.TIMES -> "Quante volte"
    }

    override val allLevels = "Tutti"
    override val createTemplate = "Crea modello"
    override val myTemplates = "Miei"
    override val readyTemplates = "Pronti"
    override val deleteTemplateQuestion = "Eliminare questo modello?"
    override val templateCannotBeRestored = "Non potrà essere recuperato."
    override val recordResult = "Annota il risultato"
    override val duplicate = "Duplica"
    override val copyToMine = "Copia tra i miei"

    override val weekPlan = "Piano settimanale"
    override val templates = "Modelli"
    override val weekdays = listOf("Lunedì", "Martedì", "Mercoledì", "Giovedì", "Venerdì", "Sabato", "Domenica")
    override val today = "oggi"
    override val thisWeek = "Questa settimana"
    override val previousWeek = "Settimana precedente"
    override val nextWeek = "Settimana successiva"
    override val emptyWeekHint =
        "Per questa settimana non c’è ancora nulla in programma. Tocca “+” accanto a un giorno e scegli un allenamento."
    override val chooseWorkout = "Scegli un allenamento"
    override val done = "Fatto"
    override val moveTo = "Sposta a"
    override val removeFromPlan = "Togli dal piano"

    override val newTemplate = "Nuovo modello"
    override val editTemplate = "Modifica modello"
    override val leaveQuestion = "Uscire senza salvare?"
    override val leaveWarning = "Quello che hai scritto andrà perso."
    override val leave = "Esci"
    override val addStep = "Aggiungi passo"
    override val templateTitle = "Titolo"
    override val templateDescription = "Descrizione, se serve"
    override val categoryLabel = "Tipo"
    override val levelLabel = "Livello"
    override fun step(number: Int) = "Passo $number"
    override val whatToDo = "Cosa fare"
    override val whatToDoExample = "Corsa facile"
    override val repsLabel = "Ripetizioni"
    override val restBetweenReps = "Riposo tra le ripetizioni, min:sec"
    override val hintLabel = "Suggerimento, se serve"
    override val moveUp = "Su"
    override val moveDown = "Giù"
    override val removeStep = "Rimuovi passo"

    override fun plan(title: String) = "Piano: $title"
    override fun beyondPlan(series: String) = "Oltre il piano: $series"
    override fun byPlan(series: String) = "Previsto: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: $done su $planned fatte"
    override fun averageRep(time: String, pace: String) = "In media $time, ritmo $pace"
    override fun paceHeld(usual: String) =
        "Il ritmo non è calato: tutte le ripetute sono state vicine al tuo tempo abituale di $usual o più veloci"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "Il ritmo è calato: ${if (reps.size == 1) "ripetuta" else "ripetute"} ${reps.joinToString()}. Tempo abituale $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 settimane"
        StatisticsPeriod.QUARTER -> "12 settimane"
        StatisticsPeriod.HALF_YEAR -> "26 settimane"
    }

    override val totals = "Totali"
    override val thenAndNow = "Prima e adesso"
    override val byWeeks = "Per settimana"
    override val noWorkoutsInPeriod =
        "Nessun allenamento in questo periodo. Annota una corsa nel diario e qui appariranno i grafici."
    override val volume = "Volume"
    override val averagePace = "Ritmo medio"
    override val pace = "Ritmo"
    override val week = "Settimana"
    override val showCalculation = "Mostra il calcolo"
    override val tapNumberHint = "Tocca un numero sottolineato per vedere la formula e gli allenamenti da cui deriva."
    override val volumeByWeek get() = "Volume settimanale, $distanceUnit"
    override val paceByWeek get() = "Ritmo, $paceUnit (più in alto è più veloce)"
    override val noData = "nessun dato"

    override val nothingToCompareYet = "ancora nulla da confrontare"
    override fun volumeMore(percent: Int) = "$percent% in più di prima"
    override fun volumeLess(percent: Int) = "$percent% in meno di prima"
    override val volumeSame = "come prima"
    override fun paceFaster(difference: String) = "$difference più veloce di prima"
    override fun paceSlower(difference: String) = "$difference più lento di prima"
    override val paceSame = "come prima"

    override val comparisonRules =
        "Confrontiamo la prima e l’ultima volta di tutto lo storico. Corse uguali: stesso tipo e distanza con differenza fino al 5%. Ripetute uguali: stesse ripetizioni, lunghezza e riposo; tempo e ritmo sono calcolati senza riposo. Influiscono anche meteo, terreno e stanchezza."
    override val nothingRepeated =
        "Ancora nulla da confrontare. Ripeti in un altro giorno una corsa della stessa distanza o le stesse ripetute e qui vedrai cosa è cambiato."
    override val earlier = "Prima"
    override val between = "Nel mezzo"
    override val now = "Adesso"
    override val addFeelingHint = "Indica le sensazioni in entrambi gli allenamenti per vedere se è diventato più facile."
    override val collapse = "Comprimi"
    override fun showAll(count: Int) = "Mostra tutti: $count"
    override val paceUnchanged = "Stesso ritmo"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "al chilometro"
        DistanceUnit.MILES -> "al miglio"
    }
    override fun paceFasterPerUnit(difference: String) = "Ritmo più veloce di $difference $perUnit"
    override fun paceSlowerPerUnit(difference: String) = "Ritmo più lento di $difference $perUnit"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Più veloce e più facile"
            Change.SAME -> "Più facile allo stesso ritmo"
            Change.WORSE -> "Più facile ma più lento"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Più veloce con le stesse sensazioni"
            Change.SAME -> "Nessun cambiamento"
            Change.WORSE -> "Più lento con le stesse sensazioni"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Più veloce ma più duro"
            Change.SAME -> "Più duro allo stesso ritmo"
            Change.WORSE -> "Stavolta più lento e più duro"
        }
        null -> when (speed) {
            Change.BETTER -> "Più veloce"
            Change.SAME -> "Il ritmo è quasi invariato"
            Change.WORSE -> "Stavolta più lento"
        }
    }

    override val goalsAndRecords = "Obiettivi e record"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Obiettivo settimanale"
        GoalPeriod.MONTH -> "Obiettivo mensile"
    }
    override val setGoal = "Imposta un obiettivo"
    override val removeGoal = "Rimuovi obiettivo"
    override fun doneOf(done: String, target: String) = "$done su $target"
    override fun goalLeft(distance: String) = "mancano $distance"
    override val goalReached = "Obiettivo raggiunto"
    override fun goalLimits(min: Int, max: Int) = "Da $min a $max $distanceUnit"
    override val personalRecords = "Record personali"
    override val longestRun = "Corsa più lunga"
    override val bestWeek = "Settimana migliore"
    override val bestMonth = "Mese migliore"
    override val noRecords = "I tuoi record appariranno qui dopo la prima corsa."
    override val recordRules =
        "I tempi migliori vengono da corse di distanza quasi uguale (fino all'1% più corte o al 5% più lunghe) e dalle singole ripetizioni. Gli intervalli registrati senza ripetizioni non contano, perché il loro tempo include il recupero."

    override val whereFrom = "Da dove viene il numero"
    override val after = "Adesso"
    override val before = "Prima"
    override val notInPace = "Non inclusi nel ritmo"
    override val notInPaceReason = "Il loro tempo include il riposo e il ritmo medio sembrerebbe più lento del reale."
    override val volumeChange = "Variazione del volume"
    override val paceChange = "Variazione del ritmo"
    override fun sumOfDistances(total: String) = "Somma delle distanze di tutti gli allenamenti qui sotto = $total"
    override fun sumOfTimes(total: String) = "Somma dei tempi di tutti gli allenamenti qui sotto = $total"
    override val timeByDistance = "Tempo ÷ distanza"
    override val percentFormula = "(adesso − prima) ÷ prima × 100%"
    override val differenceFormula = "Adesso − prima"
    override fun roundedInStatistics(value: String) = "Nelle statistiche arrotondato a $value."
    override fun roundedToMinutes(value: String) = "Nelle statistiche arrotondato ai minuti: $value."
    override val paceIsNotAveraged get() = "Sommiamo tempo e distanza, non i ritmi: altrimenti 1 $distanceUnit peserebbe sulla media quanto 30 $distanceUnit."
    override val secondsDropped = "Le frazioni di secondo vengono scartate."
    override val milesRounded =
        "Le miglia sono calcolate dai metri e arrotondate, quindi l'ultima cifra può variare leggermente."
    override val percentsRounded = "Le percentuali sono arrotondate agli interi."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Il segno meno significa più veloce: ogni chilometro richiede meno tempo."
        DistanceUnit.MILES -> "Il segno meno significa più veloce: ogni miglio richiede meno tempo."
    }
    override val samePeriodLength = "I due periodi hanno la stessa durata e finiscono nello stesso giorno della settimana."

    override val startAddress = "Indirizzo o luogo di partenza"
    override val startHint = "Oppure tocca la mappa"
    override val startPoint = "Partenza"
    override val pointOnMap = "punto sulla mappa"
    override val findPlace = "Cerca"
    override val fewerHills = "Meno salite"
    override val withoutStairs = "Senza scale"
    override val buildRoute = "Crea percorso"
    override val anotherRoute = "Altra opzione"
    override val climb = "Dislivello"
    override val routeHint = "Il percorso è ad anello: inizia e finisce nello stesso punto. La lunghezza può variare leggermente. L’indirizzo e il punto di partenza vengono inviati a OpenRouteService."
    override val zoomIn = "Ingrandisci"
    override val zoomOut = "Riduci"

    override val invalidEmail = "Controlla l’indirizzo e-mail"
    override fun passwordTooShort(min: Int) = "La password deve avere almeno $min caratteri"
    override fun passwordTooLong(max: Int) = "La password deve avere al massimo $max caratteri"
    override val passwordBlank = "La password non può essere fatta solo di spazi"
    override val emailTaken = "Questa e-mail è già registrata. Prova ad accedere"
    override val wrongCredentials = "E-mail o password errata"
    override val sessionExpired = "La sessione è scaduta. Accedi di nuovo"

    override val noConnection = "Impossibile contattare il server"
    override val tooManyAttempts = "Troppi tentativi. Aspetta un minuto"
    override val invalidRequest = "Il server non ha accettato la richiesta"
    override val requestTooLarge = "La richiesta è troppo grande"
    override val unsupportedContent = "Tipo di dati non supportato"
    override val internalError = "Errore interno del server"
    override fun serverStatus(status: Int) = "Il server ha risposto con l’errore $status"

    override val phraseNotUnderstood = "Impossibile capire la frase"
    override val phraseTooLong = "La frase è troppo lunga"
    override fun unknownNumber(number: String) = "Numero non capito: $number"
    override val numbersTooBig = "I numeri sono troppo grandi. Controlla distanza e tempo"
    override val restNotInTime = "Indica il riposo come tempo, non come distanza"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "Ci sono $reps ripetute ma $times tempi. Indica il tempo di ognuna o uno per tutte"
    override val implausiblePace = "Il ritmo non sembra realistico. Controlla distanza e tempo"
    override val timeAndPaceDiffer = "Tempo e ritmo non coincidono. Lasciane solo uno"
    override val aiNotUnderstood = "L’IA non è riuscita a interpretare l’allenamento. Indica ripetute e tempi"
    override val aiUnavailable = "Il servizio di IA non è disponibile al momento"

    override val planDistanceNeeded = "Il piano ha ripetute di lunghezza diversa, indica quale"
    override val planTimeNeeded = "Aggiungi il tempo della ripetuta"
    override val planSeriesNeeded = "Nella frase non ci sono ripetute"

    override val workoutExists = "Esiste già un allenamento con questo id"
    override val workoutNotFound = "Questo allenamento non esiste"
    override val templateExists = "Esiste già un modello con questo id"
    override val templateNotFound = "Modello non trovato"
    override val templateIdMismatch = "L’id nell’indirizzo non corrisponde a quello del modello"
    override fun tooManyTemplates(max: Int) = "Puoi avere al massimo $max modelli tuoi"
    override fun tooManyPlanned(max: Int) = "Puoi programmare al massimo $max allenamenti al giorno"
    override val templateTitleNeeded = "Inserisci il titolo del modello"

    override val stepTitleNeeded = "inserisci un titolo"
    override fun stepDuration(max: String) = "indica il tempo come 1:30 o 5, al massimo $max"
    override fun stepDistance(max: Int) = "la distanza deve essere da 1 a $max metri"
    override fun stepCount(max: Int) = "i movimenti devono essere da 1 a $max"
    override fun stepReps(max: Int) = "le ripetizioni devono essere da 1 a $max"
    override fun stepRest(max: String) = "indica il riposo come 1:30 o 2, al massimo $max"

    override val routesNotConfigured = "I percorsi non sono ancora collegati: sul server manca la chiave OpenRouteService"
    override val routesUnavailable = "Il servizio percorsi non è disponibile al momento"
    override val routesLimitReached = "Il servizio percorsi ha ricevuto troppe richieste. Riprova più tardi"
    override val routeNotFound = "Da qui non si può creare un percorso. Scegli un punto più vicino a una strada o un’altra lunghezza"
    override val placeNotFound = "Luogo non trovato. Precisa l’indirizzo"

    override fun onlyFormats(formats: String) = "Si possono caricare solo file $formats"
    override val importOff = "L’importazione dei file è disattivata"
    override val fileTooLarge = "Il file supera i 10 MB"
    override val fileUnreadable = "Impossibile leggere il file"
    override val notGpx = "Non è un file GPX oppure è danneggiato"
    override val notFit = "Non è un file FIT oppure è danneggiato"
    override val notRunning = "L’orologio ha registrato un altro sport. Si possono importare solo corse"
    override val gpxSeveralTracks = "Il file contiene più allenamenti. Caricali uno alla volta"
    override val gpxNoTime = "Il file non contiene orari. Sembra un percorso, non una corsa registrata"
    override val gpxWrongTime = "Il file contiene un orario errato"
    override val gpxWrongPosition = "Il file contiene coordinate errate"
    override val gpxNoRun = "Nel file non c’è una corsa registrata"
    override val gpxTimeDisorder = "Gli orari dei punti sono in disordine"
    override val gpxWrongDate = "La data della corsa nel file è errata"
    override val gpxTooLong = "La registrazione dura più di due giorni"
    override val gpxNoMovement = "Nel file non c’è movimento"
    override fun gpxTooFar(limit: String) = "La distanza supera i $limit"
    override val gpxTooFast = "Troppo veloce per la corsa. Controlla che il file contenga una corsa"

    override val typeLabel = "Tipo"
    override val segmentsLabel = "Ripetute"
    override val planLabel = "Piano"
    override val exportDiary = "Scarica il diario in CSV"
    override val downloadReport = "Scarica il rapporto"
    override val reportTitle = "Rapporto di allenamento"
    override val reportPrintHint = "Per ottenere un PDF, apri Stampa nel browser e scegli di salvare come PDF."
    override val fileNotSaved = "Il file non è stato salvato"
    override val tryAgain = "Riprova."
}
