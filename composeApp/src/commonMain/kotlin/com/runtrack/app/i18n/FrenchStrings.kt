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

internal class FrenchStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.FRENCH
    override val community = FrenchCommunityStrings
    override val leaderboard = FrenchLeaderboardStrings
    override val analysis = FrenchAnalysisStrings
    override val profile = FrenchProfileStrings

    override val languageLabel = "Langue"
    override val refresh = "Actualiser"
    override val back = "Retour"
    override val cancel = "Annuler"
    override val save = "Enregistrer"
    override val edit = "Modifier"
    override val delete = "Supprimer"
    override val signOut = "Se déconnecter"
    override val ok = "Compris"

    override val signUpTitle = "Inscription"
    override val signInTitle = "Connexion"
    override val email = "E-mail"
    override val password = "Mot de passe"
    override fun passwordHint(min: Int) = "Au moins $min caractères"
    override val createAccount = "Créer un compte"
    override val signIn = "Se connecter"
    override val haveAccount = "Déjà un compte ? Se connecter"
    override val noAccount = "Pas de compte ? S’inscrire"
    override val signOutFailed = "Impossible de se déconnecter"
    override val stillSignedIn = "Vous êtes toujours connecté, réessayez."

    override val diary = "Journal"
    override val statistics = "Statistiques"
    override val workouts = "Séances"
    override val routes = "Parcours"
    override val settings = "Réglages"

    override val theme = "Thème"
    override val themeSystem = "Comme le système"
    override val themeLight = "Clair"
    override val themeDark = "Sombre"
    override val mainColor = "Couleur principale"
    override val mainColorHint = "Les autres couleurs s’y adapteront."
    override val anyHue = "Toute autre teinte"
    override val account = "Compte"
    override val unitLabel = "Unités de distance"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Kilomètres"
        DistanceUnit.MILES -> "Miles"
    }

    override val howWasRun = "Comment était la course ?"
    override fun phrasePlaceholder(run: String, series: String) = "$run ou $series"
    override val parse = "Analyser"
    override val uploadGpx = "Importer un GPX / FIT"
    override val recordWorkout = "Noter une séance"
    override val inWords = "Décrivez-la avec des mots"
    override val fromFile = "Ou importez un fichier"
    override val gpxHint = "Un fichier GPX / FIT de votre montre ou application, 10 Mo maximum. Vous pourrez tout vérifier avant d’enregistrer."
    override val fromPhone = "Ou depuis votre téléphone"
    override fun healthHint(days: Int) =
        "Courses des $days derniers jours, issues des montres et applications qui partagent leurs données avec Health Connect. Vous choisissez celles à ajouter."
    override val showRuns = "Afficher les courses"
    override fun noNewRuns(days: Int) = "Aucune nouvelle course ces $days derniers jours. Vérifiez que votre application partage ses données avec Health Connect."
    override val similarInDiary = "Une course semblable est déjà dans le journal"
    override fun skippedRuns(count: Int) = "Enregistrements ignorés : $count. Distance absente ou données peu plausibles."
    override fun addSelected(count: Int) = "Ajouter au journal : $count"
    override val changeLaterHint = "Toutes seront enregistrées comme faciles. Vous pourrez changer le type et les sensations dans le journal."
    override val healthNoAccess = "Pas d’accès à vos courses. Autorisez RunTrack AI à lire l’exercice et la distance dans Health Connect."
    override val healthNotInstalled = "Health Connect est absent ou obsolète. Installez-le depuis Google Play."
    override val healthReadFailed = "Impossible de lire les données de Health Connect. Réessayez."
    override val openHealthConnect = "Ouvrir Health Connect"
    override val healthPrivacyTitle = "Pourquoi l’accès à Health Connect est nécessaire"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI lit uniquement les séances et leur distance des $days derniers jours, et seulement quand vous touchez « Afficher les courses ». Seules les courses ajoutées au journal sont envoyées au serveur : date, distance et temps. L’application n’écrit rien dans Health Connect. Vous pouvez retirer l’accès à tout moment dans les réglages de Health Connect."
    override val noWorkouts = "Aucune séance pour l’instant. Notez la première !"
    override val editWorkout = "Modifier la séance"
    override val checkDraft = "Vérifiez que tout est correct"
    override val distance = "Distance"
    override val time = "Temps"
    override val date = "Date"
    override val feeling = "Ressenti"
    override val deleteWorkoutQuestion = "Supprimer cette séance ?"
    override val workoutCannotBeRestored = "Elle ne pourra pas être restaurée."
    override fun forExample(value: String) = "Par exemple : $value"

    override fun planResult(title: String) = "Résultat du plan : $title"
    override val planHint =
        "Pour voir où l’allure a baissé, indiquez le temps de chaque répétition, séparé par des virgules. Sans indication de repos, nous prenons celui du plan."
    override val recordWithoutPlan = "Noter sans plan"

    override val kilometers = "km"
    override val miles = "mi"
    override val meters = "m"
    override val minutes = "min"
    override val hours = "h"

    override fun distanceInTime(distance: String, time: String) = "$distance en $time"
    override fun seriesInTime(series: String, time: String) = "$series en $time"
    override fun rest(time: String) = "repos $time"
    override fun times(count: Int) = "$count fois"
    override fun total(time: String) = "$time au total"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Facile"
        WorkoutType.LONG -> "Sortie longue"
        WorkoutType.INTERVALS -> "Fractionné"
        WorkoutType.TEMPO -> "Tempo"
        WorkoutType.RACE -> "Compétition"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Très dur"
        2 -> "Dur"
        3 -> "Normal"
        4 -> "Facile"
        else -> "Très facile"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Pour tous"
        TemplateLevel.BEGINNER -> "Débutant"
        TemplateLevel.INTERMEDIATE -> "Intermédiaire"
        TemplateLevel.ADVANCED -> "Avancé"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Échauffement"
        TemplateCategory.COOL_DOWN -> "Retour au calme"
        TemplateCategory.RUN_WALK -> "Course et marche"
        TemplateCategory.EASY_RUN -> "Course facile"
        TemplateCategory.INTERVALS -> "Fractionné"
        TemplateCategory.TEMPO -> "Tempo"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Temps"
        StepUnit.METERS -> "Distance"
        StepUnit.TIMES -> "Mouvements"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Minutes:secondes"
        StepUnit.METERS -> "Mètres"
        StepUnit.TIMES -> "Combien de fois"
    }

    override val allLevels = "Tous"
    override val createTemplate = "Créer un modèle"
    override val myTemplates = "Les miens"
    override val readyTemplates = "Prêts à l’emploi"
    override val deleteTemplateQuestion = "Supprimer ce modèle ?"
    override val templateCannotBeRestored = "Il ne pourra pas être restauré."
    override val recordResult = "Noter le résultat"
    override val duplicate = "Dupliquer"
    override val copyToMine = "Copier dans les miens"

    override val weekPlan = "Plan de la semaine"
    override val templates = "Modèles"
    override val weekdays = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
    override val today = "aujourd’hui"
    override val thisWeek = "Cette semaine"
    override val previousWeek = "Semaine précédente"
    override val nextWeek = "Semaine suivante"
    override val emptyWeekHint =
        "Rien n’est encore prévu cette semaine. Appuyez sur « + » à côté d’un jour et choisissez une séance."
    override val chooseWorkout = "Choisissez une séance"
    override val done = "Fait"
    override val moveTo = "Déplacer à"
    override val removeFromPlan = "Retirer du plan"

    override val newTemplate = "Nouveau modèle"
    override val editTemplate = "Modifier le modèle"
    override val leaveQuestion = "Quitter sans enregistrer ?"
    override val leaveWarning = "Votre saisie sera perdue."
    override val leave = "Quitter"
    override val addStep = "Ajouter une étape"
    override val templateTitle = "Titre"
    override val templateDescription = "Description, si besoin"
    override val categoryLabel = "Type"
    override val levelLabel = "Niveau"
    override fun step(number: Int) = "Étape $number"
    override val whatToDo = "Que faire"
    override val whatToDoExample = "Course facile"
    override val repsLabel = "Répétitions"
    override val restBetweenReps = "Repos entre les répétitions, min:s"
    override val hintLabel = "Conseil, si besoin"
    override val moveUp = "Monter"
    override val moveDown = "Descendre"
    override val removeStep = "Retirer l’étape"

    override fun plan(title: String) = "Plan : $title"
    override fun beyondPlan(series: String) = "Hors plan : $series"
    override fun byPlan(series: String) = "Prévu : $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length : $done sur $planned"
    override fun averageRep(time: String, pace: String) = "Moyenne $time, allure $pace"
    override fun paceHeld(usual: String) =
        "L’allure n’a pas baissé : chaque répétition est proche de votre temps habituel de $usual ou plus rapide"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "L’allure a baissé : ${if (reps.size == 1) "répétition" else "répétitions"} ${reps.joinToString()}. Temps habituel $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 semaines"
        StatisticsPeriod.QUARTER -> "12 semaines"
        StatisticsPeriod.HALF_YEAR -> "26 semaines"
    }

    override val totals = "Bilan"
    override val thenAndNow = "Avant et maintenant"
    override val byWeeks = "Par semaine"
    override val noWorkoutsInPeriod =
        "Aucune séance sur cette période. Notez une course dans le journal et les graphiques apparaîtront ici."
    override val volume = "Volume"
    override val averagePace = "Allure moyenne"
    override val pace = "Allure"
    override val week = "Semaine"
    override val showCalculation = "Afficher le calcul"
    override val tapNumberHint = "Touchez un nombre souligné pour voir la formule et les séances dont il provient."
    override val volumeByWeek get() = "Volume par semaine, $distanceUnit"
    override val paceByWeek get() = "Allure, $paceUnit (plus haut = plus rapide)"
    override val noData = "pas de données"

    override val nothingToCompareYet = "rien à comparer pour l’instant"
    override fun volumeMore(percent: Int) = "$percent % de plus qu’avant"
    override fun volumeLess(percent: Int) = "$percent % de moins qu’avant"
    override val volumeSame = "comme avant"
    override fun paceFaster(difference: String) = "$difference plus rapide qu’avant"
    override fun paceSlower(difference: String) = "$difference plus lent qu’avant"
    override val paceSame = "comme avant"

    override val comparisonRules =
        "Nous comparons la première et la dernière fois, toutes périodes confondues. Courses identiques : même type, distance à 5 % près. Fractionnés identiques : mêmes répétitions, longueur et repos ; le temps et l’allure sont calculés sans le repos. La météo, le terrain et la fatigue jouent aussi."
    override val nothingRepeated =
        "Rien à comparer pour l’instant. Refaites un autre jour une course de même distance ou le même fractionné, et vous verrez ici ce qui a changé."
    override val earlier = "Avant"
    override val between = "Entre les deux"
    override val now = "Maintenant"
    override val addFeelingHint = "Indiquez votre ressenti pour les deux séances afin de voir si c’est devenu plus facile."
    override val collapse = "Réduire"
    override fun showAll(count: Int) = "Tout afficher : $count"
    override val paceUnchanged = "Même allure"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "par kilomètre"
        DistanceUnit.MILES -> "par mile"
    }
    override fun paceFasterPerUnit(difference: String) = "Allure plus rapide de $difference $perUnit"
    override fun paceSlowerPerUnit(difference: String) = "Allure plus lente de $difference $perUnit"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Plus rapide et plus facile"
            Change.SAME -> "Plus facile à la même allure"
            Change.WORSE -> "Plus facile, mais plus lent"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Plus rapide avec le même ressenti"
            Change.SAME -> "Aucun changement"
            Change.WORSE -> "Plus lent avec le même ressenti"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Plus rapide, mais plus dur"
            Change.SAME -> "Plus dur à la même allure"
            Change.WORSE -> "Plus lent et plus dur cette fois"
        }
        null -> when (speed) {
            Change.BETTER -> "Plus rapide"
            Change.SAME -> "L’allure n’a presque pas changé"
            Change.WORSE -> "Plus lent cette fois"
        }
    }

    override val goalsAndRecords = "Objectifs et records"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Objectif de la semaine"
        GoalPeriod.MONTH -> "Objectif du mois"
    }
    override val setGoal = "Fixer un objectif"
    override val removeGoal = "Supprimer l'objectif"
    override fun doneOf(done: String, target: String) = "$done sur $target"
    override fun goalLeft(distance: String) = "encore $distance"
    override val goalReached = "Objectif atteint"
    override fun goalLimits(min: Int, max: Int) = "De $min à $max $distanceUnit"
    override val personalRecords = "Records personnels"
    override val longestRun = "Course la plus longue"
    override val bestWeek = "Meilleure semaine"
    override val bestMonth = "Meilleur mois"
    override val noRecords = "Vos records apparaîtront ici après votre première course."
    override val recordRules =
        "Les meilleurs temps viennent des courses de distance presque identique (jusqu'à 1 % plus courtes ou 5 % plus longues) et des répétitions seules. Les fractionnés enregistrés sans répétitions sont ignorés, car leur temps inclut le repos."

    override val whereFrom = "D’où vient ce nombre"
    override val after = "Maintenant"
    override val before = "Avant"
    override val notInPace = "Non compris dans l’allure"
    override val notInPaceReason = "Leur temps comprend le repos, et l’allure moyenne semblerait plus lente qu’en réalité."
    override val volumeChange = "Évolution du volume"
    override val paceChange = "Évolution de l’allure"
    override fun sumOfDistances(total: String) = "Somme des distances de toutes les séances ci-dessous = $total"
    override fun sumOfTimes(total: String) = "Somme des temps de toutes les séances ci-dessous = $total"
    override val timeByDistance = "Temps ÷ distance"
    override val percentFormula = "(maintenant − avant) ÷ avant × 100 %"
    override val differenceFormula = "Maintenant − avant"
    override fun roundedInStatistics(value: String) = "Arrondi à $value dans les statistiques."
    override fun roundedToMinutes(value: String) = "Arrondi à la minute dans les statistiques : $value."
    override val paceIsNotAveraged get() =
        "Nous additionnons le temps et la distance, pas les allures : sinon 1 $distanceUnit compterait autant que 30 $distanceUnit dans la moyenne."
    override val secondsDropped = "Les fractions de seconde sont ignorées."
    override val milesRounded =
        "Les miles sont calculés à partir des mètres et arrondis : le dernier chiffre peut légèrement différer."
    override val percentsRounded = "Les pourcentages sont arrondis à l’entier."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Le signe moins signifie plus rapide : chaque kilomètre prend moins de temps."
        DistanceUnit.MILES -> "Le signe moins signifie plus rapide : chaque mile prend moins de temps."
    }
    override val samePeriodLength = "Les deux périodes ont la même durée et se terminent le même jour de la semaine."

    override val startAddress = "Adresse ou lieu de départ"
    override val startHint = "Ou touchez la carte"
    override val startPoint = "Départ"
    override val pointOnMap = "point sur la carte"
    override val findPlace = "Rechercher"
    override val fewerHills = "Moins de côtes"
    override val withoutStairs = "Sans escaliers"
    override val buildRoute = "Créer un parcours"
    override val anotherRoute = "Autre option"
    override val climb = "Dénivelé positif"
    override val routeHint = "Le parcours est une boucle : il commence et finit au même endroit. Sa longueur peut légèrement varier. L’adresse et le point de départ sont envoyés à OpenRouteService."
    override val zoomIn = "Zoomer"
    override val zoomOut = "Dézoomer"

    override val invalidEmail = "Vérifiez l’adresse e-mail"
    override fun passwordTooShort(min: Int) = "Le mot de passe doit contenir au moins $min caractères"
    override fun passwordTooLong(max: Int) = "Le mot de passe ne doit pas dépasser $max caractères"
    override val passwordBlank = "Le mot de passe ne peut pas être composé d’espaces"
    override val emailTaken = "Cet e-mail est déjà inscrit. Essayez de vous connecter"
    override val wrongCredentials = "E-mail ou mot de passe incorrect"
    override val sessionExpired = "Votre session a expiré. Reconnectez-vous"

    override val noConnection = "Impossible de joindre le serveur"
    override val tooManyAttempts = "Trop de tentatives. Attendez une minute"
    override val invalidRequest = "Le serveur n’a pas accepté la requête"
    override val requestTooLarge = "La requête est trop volumineuse"
    override val unsupportedContent = "Type de données non pris en charge"
    override val internalError = "Erreur interne du serveur"
    override fun serverStatus(status: Int) = "Le serveur a répondu avec l’erreur $status"

    override val phraseNotUnderstood = "Impossible de comprendre la phrase"
    override val phraseTooLong = "La phrase est trop longue"
    override fun unknownNumber(number: String) = "Nombre non compris : $number"
    override val numbersTooBig = "Les nombres sont trop grands. Vérifiez la distance et le temps"
    override val restNotInTime = "Indiquez le repos en temps, pas en distance"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "$reps répétitions, mais $times temps. Indiquez le temps de chacune ou un seul pour toutes"
    override val implausiblePace = "L’allure semble irréaliste. Vérifiez la distance et le temps"
    override val timeAndPaceDiffer = "Le temps et l’allure ne concordent pas. Gardez l’un des deux"
    override val aiNotUnderstood = "L’IA n’a pas pu analyser la séance. Indiquez les répétitions et les temps"
    override val aiUnavailable = "Le service d’IA est indisponible pour le moment"

    override val planDistanceNeeded = "Le plan contient des répétitions de longueurs différentes, précisez laquelle"
    override val planTimeNeeded = "Ajoutez le temps de la répétition"
    override val planSeriesNeeded = "Il n’y a pas de répétitions dans la phrase"

    override val workoutExists = "Une séance avec cet id existe déjà"
    override val workoutNotFound = "Cette séance n’existe pas"
    override val templateExists = "Un modèle avec cet id existe déjà"
    override val templateNotFound = "Modèle introuvable"
    override val templateIdMismatch = "L’id de l’adresse ne correspond pas à celui du modèle"
    override fun tooManyTemplates(max: Int) = "Vous pouvez avoir au maximum $max modèles personnels"
    override fun tooManyPlanned(max: Int) = "Vous pouvez prévoir au maximum $max séances par jour"
    override val templateTitleNeeded = "Saisissez le titre du modèle"

    override val stepTitleNeeded = "saisissez un titre"
    override fun stepDuration(max: String) = "indiquez le temps comme 1:30 ou 5, maximum $max"
    override fun stepDistance(max: Int) = "la distance doit être de 1 à $max mètres"
    override fun stepCount(max: Int) = "les mouvements doivent être de 1 à $max"
    override fun stepReps(max: Int) = "les répétitions doivent être de 1 à $max"
    override fun stepRest(max: String) = "indiquez le repos comme 1:30 ou 2, maximum $max"

    override val routesNotConfigured = "Les parcours ne sont pas encore connectés : il manque la clé OpenRouteService sur le serveur"
    override val routesUnavailable = "Le service de parcours est indisponible pour le moment"
    override val routesLimitReached = "Le service de parcours a reçu trop de demandes. Réessayez plus tard"
    override val routeNotFound = "Impossible de créer un parcours d’ici. Choisissez un point plus proche d’une route ou une autre distance"
    override val placeNotFound = "Lieu introuvable. Précisez l’adresse"

    override fun onlyFormats(formats: String) = "Seuls les fichiers $formats peuvent être importés"
    override val importOff = "L’import de fichiers est désactivé"
    override val fileTooLarge = "Le fichier dépasse 10 Mo"
    override val fileUnreadable = "Impossible de lire le fichier"
    override val notGpx = "Ce n’est pas un fichier GPX, ou il est endommagé"
    override val notFit = "Ce n’est pas un fichier FIT, ou il est endommagé"
    override val notRunning = "La montre a enregistré un autre sport. Seules les courses peuvent être importées"
    override val gpxSeveralTracks = "Le fichier contient plusieurs séances. Importez-les une par une"
    override val gpxNoTime =
        "Le fichier ne contient pas d’heures. Il s’agit sans doute d’un itinéraire, pas d’une course enregistrée"
    override val gpxWrongTime = "Le fichier contient une heure incorrecte"
    override val gpxWrongPosition = "Le fichier contient des coordonnées incorrectes"
    override val gpxNoRun = "Aucune course enregistrée dans le fichier"
    override val gpxTimeDisorder = "Les heures des points sont dans le désordre"
    override val gpxWrongDate = "La date de la course dans le fichier est incorrecte"
    override val gpxTooLong = "L’enregistrement dure plus de deux jours"
    override val gpxNoMovement = "Aucun déplacement dans le fichier"
    override fun gpxTooFar(limit: String) = "La distance dépasse $limit"
    override val gpxTooFast = "Trop rapide pour de la course. Vérifiez que le fichier contient bien une course"

    override val typeLabel = "Type"
    override val segmentsLabel = "Fractions"
    override val planLabel = "Plan"
    override val exportDiary = "Télécharger le journal en CSV"
    override val downloadReport = "Télécharger le rapport"
    override val reportTitle = "Rapport d’entraînement"
    override val reportPrintHint = "Pour obtenir un PDF, ouvrez Imprimer dans le navigateur et choisissez d’enregistrer en PDF."
    override val fileNotSaved = "Le fichier n’a pas été enregistré"
    override val tryAgain = "Réessayez."
}
