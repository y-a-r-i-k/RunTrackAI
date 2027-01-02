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

internal class PolishStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.POLISH
    override val community = PolishCommunityStrings
    override val leaderboard = PolishLeaderboardStrings
    override val analysis = PolishAnalysisStrings
    override val profile = PolishProfileStrings

    override val languageLabel = "Język"
    override val refresh = "Odśwież"
    override val back = "Wstecz"
    override val cancel = "Anuluj"
    override val save = "Zapisz"
    override val edit = "Edytuj"
    override val delete = "Usuń"
    override val signOut = "Wyloguj"
    override val ok = "OK"

    override val signUpTitle = "Rejestracja"
    override val signInTitle = "Logowanie"
    override val email = "E-mail"
    override val password = "Hasło"
    override fun passwordHint(min: Int) = "Co najmniej $min znaków"
    override val createAccount = "Utwórz konto"
    override val signIn = "Zaloguj się"
    override val haveAccount = "Masz już konto? Zaloguj się"
    override val noAccount = "Nie masz konta? Zarejestruj się"
    override val signOutFailed = "Nie udało się wylogować"
    override val stillSignedIn = "Nadal jesteś na swoim koncie, spróbuj ponownie."

    override val diary = "Dziennik"
    override val statistics = "Statystyki"
    override val workouts = "Treningi"
    override val routes = "Trasy"
    override val settings = "Ustawienia"

    override val theme = "Motyw"
    override val themeSystem = "Jak w systemie"
    override val themeLight = "Jasny"
    override val themeDark = "Ciemny"
    override val mainColor = "Kolor główny"
    override val mainColorHint = "Pozostałe kolory się dopasują."
    override val anyHue = "Dowolny odcień"
    override val account = "Konto"
    override val unitLabel = "Jednostki dystansu"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Kilometry"
        DistanceUnit.MILES -> "Mile"
    }

    override val howWasRun = "Jak się biegało?"
    override fun phrasePlaceholder(run: String, series: String) = "$run lub $series"
    override val parse = "Odczytaj"
    override val uploadGpx = "Wczytaj GPX / FIT"
    override val recordWorkout = "Zapisz trening"
    override val inWords = "Opisz słowami"
    override val fromFile = "Albo wczytaj plik"
    override val gpxHint = "Plik GPX / FIT z zegarka lub aplikacji, do 10 MB. Przed zapisaniem wszystko można sprawdzić."
    override val fromPhone = "Albo pobierz z telefonu"
    override fun healthHint(days: Int) = "Biegi z ostatnich $days dni z zegarków i aplikacji, które udostępniają dane w Health Connect. Wybierasz, które dodać."
    override val showRuns = "Pokaż biegi"
    override fun noNewRuns(days: Int) = "Brak nowych biegów z ostatnich $days dni. Sprawdź, czy Twoja aplikacja udostępnia dane w Health Connect."
    override val similarInDiary = "Podobny jest już w dzienniku"
    override fun skippedRuns(count: Int) = "Pominięte zapisy: $count. Brakuje w nich dystansu lub dane są niewiarygodne."
    override fun addSelected(count: Int) = "Dodaj do dziennika: $count"
    override val changeLaterHint = "Wszystkie zapiszą się jako lekkie. Rodzaj i samopoczucie zmienisz w dzienniku."
    override val healthNoAccess = "Brak dostępu do biegów. Zezwól RunTrack AI na odczyt ćwiczeń i dystansu w Health Connect."
    override val healthNotInstalled = "Brak Health Connect lub jest nieaktualny. Zainstaluj go z Google Play."
    override val healthReadFailed = "Nie udało się odczytać danych Health Connect. Spróbuj ponownie."
    override val openHealthConnect = "Otwórz Health Connect"
    override val healthPrivacyTitle = "Po co dostęp do Health Connect"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI czyta tylko treningi i ich dystans z ostatnich $days dni i tylko wtedy, gdy naciśniesz „Pokaż biegi”. Na serwer trafiają wyłącznie biegi dodane do dziennika: data, dystans i czas. Aplikacja niczego nie zapisuje w Health Connect. Dostęp możesz cofnąć w każdej chwili w ustawieniach Health Connect."
    override val noWorkouts = "Nie ma jeszcze żadnych treningów. Zapisz pierwszy!"
    override val editWorkout = "Edytuj trening"
    override val checkDraft = "Sprawdź, czy wszystko się zgadza"
    override val distance = "Dystans"
    override val time = "Czas"
    override val date = "Data"
    override val feeling = "Samopoczucie"
    override val deleteWorkoutQuestion = "Usunąć ten trening?"
    override val workoutCannotBeRestored = "Nie będzie można go przywrócić."
    override fun forExample(value: String) = "Na przykład: $value"

    override fun planResult(title: String) = "Wynik według planu: $title"
    override val planHint =
        "Aby zobaczyć, gdzie spadło tempo, podaj czas każdego powtórzenia po przecinku. Jeśli nie podasz przerwy, weźmiemy ją z planu."
    override val recordWithoutPlan = "Zapisz bez planu"

    override val kilometers = "km"
    override val miles = "mi"
    override val meters = "m"
    override val minutes = "min"
    override val hours = "h"

    override fun distanceInTime(distance: String, time: String) = "$distance w $time"
    override fun seriesInTime(series: String, time: String) = "$series po $time"
    override fun rest(time: String) = "przerwa $time"
    override fun times(count: Int) = "$count razy"
    override fun total(time: String) = "razem $time"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Lekki"
        WorkoutType.LONG -> "Długi"
        WorkoutType.INTERVALS -> "Interwały"
        WorkoutType.TEMPO -> "Tempowy"
        WorkoutType.RACE -> "Zawody"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Bardzo ciężko"
        2 -> "Ciężko"
        3 -> "Normalnie"
        4 -> "Lekko"
        else -> "Bardzo lekko"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Dla wszystkich"
        TemplateLevel.BEGINNER -> "Początkujący"
        TemplateLevel.INTERMEDIATE -> "Średni"
        TemplateLevel.ADVANCED -> "Zaawansowany"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Rozgrzewka"
        TemplateCategory.COOL_DOWN -> "Schłodzenie"
        TemplateCategory.RUN_WALK -> "Bieg i marsz"
        TemplateCategory.EASY_RUN -> "Lekki bieg"
        TemplateCategory.INTERVALS -> "Interwały"
        TemplateCategory.TEMPO -> "Tempowy"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Czas"
        StepUnit.METERS -> "Dystans"
        StepUnit.TIMES -> "Liczba ruchów"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Minuty:sekundy"
        StepUnit.METERS -> "Metry"
        StepUnit.TIMES -> "Ile razy"
    }

    override val allLevels = "Wszystkie"
    override val createTemplate = "Utwórz szablon"
    override val myTemplates = "Moje"
    override val readyTemplates = "Gotowe"
    override val deleteTemplateQuestion = "Usunąć ten szablon?"
    override val templateCannotBeRestored = "Nie będzie można go przywrócić."
    override val recordResult = "Zapisz wynik"
    override val duplicate = "Duplikuj"
    override val copyToMine = "Skopiuj do moich"

    override val weekPlan = "Plan tygodnia"
    override val templates = "Szablony"
    override val weekdays = listOf("Poniedziałek", "Wtorek", "Środa", "Czwartek", "Piątek", "Sobota", "Niedziela")
    override val today = "dzisiaj"
    override val thisWeek = "Ten tydzień"
    override val previousWeek = "Poprzedni tydzień"
    override val nextWeek = "Następny tydzień"
    override val emptyWeekHint = "Na ten tydzień nic jeszcze nie zaplanowano. Naciśnij „+” przy wybranym dniu i wybierz trening."
    override val chooseWorkout = "Wybierz trening"
    override val done = "Wykonano"
    override val moveTo = "Przenieś na"
    override val removeFromPlan = "Usuń z planu"

    override val newTemplate = "Nowy szablon"
    override val editTemplate = "Edytuj szablon"
    override val leaveQuestion = "Wyjść bez zapisywania?"
    override val leaveWarning = "Wpisane dane przepadną."
    override val leave = "Wyjdź"
    override val addStep = "Dodaj krok"
    override val templateTitle = "Nazwa"
    override val templateDescription = "Opis, jeśli potrzebny"
    override val categoryLabel = "Rodzaj"
    override val levelLabel = "Poziom"
    override fun step(number: Int) = "Krok $number"
    override val whatToDo = "Co robić"
    override val whatToDoExample = "Lekki bieg"
    override val repsLabel = "Powtórzenia"
    override val restBetweenReps = "Przerwa między powtórzeniami, min:s"
    override val hintLabel = "Wskazówka, jeśli potrzebna"
    override val moveUp = "Wyżej"
    override val moveDown = "Niżej"
    override val removeStep = "Usuń krok"

    override fun plan(title: String) = "Plan: $title"
    override fun beyondPlan(series: String) = "Poza planem: $series"
    override fun byPlan(series: String) = "Według planu: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: wykonano $done z $planned"
    override fun averageRep(time: String, pace: String) = "Średnio $time, tempo $pace"
    override fun paceHeld(usual: String) = "Tempo nie spadło: wszystkie powtórzenia były blisko zwykłego czasu $usual lub szybsze"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "Tempo spadło: ${if (reps.size == 1) "powtórzenie" else "powtórzenia"} ${reps.joinToString()}. Zwykły czas $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 tygodnie"
        StatisticsPeriod.QUARTER -> "12 tygodni"
        StatisticsPeriod.HALF_YEAR -> "26 tygodni"
    }

    override val totals = "Podsumowanie"
    override val thenAndNow = "Kiedyś i teraz"
    override val byWeeks = "Tygodniami"
    override val noWorkoutsInPeriod = "W tym okresie nie ma treningów. Zapisz bieg w dzienniku, a pojawią się tu wykresy."
    override val volume = "Objętość"
    override val averagePace = "Średnie tempo"
    override val pace = "Tempo"
    override val week = "Tydzień"
    override val showCalculation = "Pokaż obliczenia"
    override val tapNumberHint = "Naciśnij podkreśloną liczbę, aby zobaczyć wzór i treningi, z których powstała."
    override val volumeByWeek get() = "Objętość w tygodniach, $distanceUnit"
    override val paceByWeek get() = "Tempo, $paceUnit (wyżej znaczy szybciej)"
    override val noData = "brak danych"

    override val nothingToCompareYet = "na razie nie ma z czym porównać"
    override fun volumeMore(percent: Int) = "o $percent% więcej niż wcześniej"
    override fun volumeLess(percent: Int) = "o $percent% mniej niż wcześniej"
    override val volumeSame = "tyle samo co wcześniej"
    override fun paceFaster(difference: String) = "o $difference szybciej niż wcześniej"
    override fun paceSlower(difference: String) = "o $difference wolniej niż wcześniej"
    override val paceSame = "takie samo jak wcześniej"

    override val comparisonRules =
        "Porównujemy pierwszy i ostatni raz z całego okresu. Takie same biegi: ten sam rodzaj, dystans różni się najwyżej o 5%. Takie same interwały: te same powtórzenia, długość i przerwa, a czas i tempo liczymy bez przerwy. Na wynik wpływają też pogoda, teren i zmęczenie."
    override val nothingRepeated =
        "Nie ma jeszcze czego porównać. Powtórz innego dnia bieg na tym samym dystansie lub te same interwały, a zobaczysz tu, co się zmieniło."
    override val earlier = "Kiedyś"
    override val between = "Pomiędzy"
    override val now = "Teraz"
    override val addFeelingHint = "Podaj samopoczucie w obu treningach, a zobaczysz, czy było lżej."
    override val collapse = "Zwiń"
    override fun showAll(count: Int) = "Pokaż wszystkie: $count"
    override val paceUnchanged = "Tempo bez zmian"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "na kilometr"
        DistanceUnit.MILES -> "na milę"
    }
    override fun paceFasterPerUnit(difference: String) = "Tempo szybsze o $difference $perUnit"
    override fun paceSlowerPerUnit(difference: String) = "Tempo wolniejsze o $difference $perUnit"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Szybciej i lżej"
            Change.SAME -> "Lżej w tym samym tempie"
            Change.WORSE -> "Lżej, ale wolniej"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Szybciej przy tym samym samopoczuciu"
            Change.SAME -> "Bez zmian"
            Change.WORSE -> "Wolniej przy tym samym samopoczuciu"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Szybciej, ale ciężej"
            Change.SAME -> "Ciężej w tym samym tempie"
            Change.WORSE -> "Tym razem wolniej i ciężej"
        }
        null -> when (speed) {
            Change.BETTER -> "Szybciej"
            Change.SAME -> "Tempo prawie się nie zmieniło"
            Change.WORSE -> "Tym razem wolniej"
        }
    }

    override val goalsAndRecords = "Cele i rekordy"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Cel tygodniowy"
        GoalPeriod.MONTH -> "Cel miesięczny"
    }
    override val setGoal = "Ustaw cel"
    override val removeGoal = "Usuń cel"
    override fun doneOf(done: String, target: String) = "$done z $target"
    override fun goalLeft(distance: String) = "zostało $distance"
    override val goalReached = "Cel osiągnięty"
    override fun goalLimits(min: Int, max: Int) = "Od $min do $max $distanceUnit"
    override val personalRecords = "Rekordy życiowe"
    override val longestRun = "Najdłuższy bieg"
    override val bestWeek = "Najlepszy tydzień"
    override val bestMonth = "Najlepszy miesiąc"
    override val noRecords = "Rekordy pojawią się tutaj po pierwszym biegu."
    override val recordRules =
        "Najlepsze czasy pochodzą z biegów o prawie tej samej długości (najwyżej 1% krótszych lub 5% dłuższych) i z pojedynczych powtórzeń. Interwały zapisane bez powtórzeń pomijamy, bo ich czas obejmuje odpoczynek."

    override val whereFrom = "Skąd ta liczba"
    override val after = "Teraz"
    override val before = "Wcześniej"
    override val notInPace = "Nieuwzględnione w tempie"
    override val notInPaceReason = "Ich czas zawiera przerwy, więc średnie tempo wyszłoby wolniejsze niż naprawdę."
    override val volumeChange = "Zmiana objętości"
    override val paceChange = "Zmiana tempa"
    override fun sumOfDistances(total: String) = "Suma dystansów wszystkich treningów poniżej = $total"
    override fun sumOfTimes(total: String) = "Suma czasów wszystkich treningów poniżej = $total"
    override val timeByDistance = "Czas ÷ dystans"
    override val percentFormula = "(teraz − wcześniej) ÷ wcześniej × 100%"
    override val differenceFormula = "Teraz − wcześniej"
    override fun roundedInStatistics(value: String) = "W statystykach zaokrąglono do $value."
    override fun roundedToMinutes(value: String) = "W statystykach zaokrąglono do minut: $value."
    override val paceIsNotAveraged get() = "Sumujemy czas i dystans, a nie tempa: inaczej 1 $distanceUnit wpływałby na średnią tak samo jak 30 $distanceUnit."
    override val secondsDropped = "Ułamki sekund pomijamy."
    override val milesRounded =
        "Mile są przeliczane z metrów i zaokrąglane, więc ostatnia cyfra może się nieco różnić."
    override val percentsRounded = "Procenty zaokrąglamy do całości."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Minus oznacza szybciej: kilometr zajmuje mniej czasu."
        DistanceUnit.MILES -> "Minus oznacza szybciej: mila zajmuje mniej czasu."
    }
    override val samePeriodLength = "Oba okresy są tej samej długości i kończą się tego samego dnia tygodnia."

    override val startAddress = "Adres lub miejsce startu"
    override val startHint = "Albo dotknij mapy"
    override val startPoint = "Start"
    override val pointOnMap = "punkt na mapie"
    override val findPlace = "Szukaj"
    override val fewerHills = "Mniej podbiegów"
    override val withoutStairs = "Bez schodów"
    override val buildRoute = "Wyznacz trasę"
    override val anotherRoute = "Inny wariant"
    override val climb = "Suma podejść"
    override val routeHint = "Trasa jest pętlą: zaczyna się i kończy w tym samym miejscu. Długość może się nieco różnić. Adres i punkt startu są wysyłane do OpenRouteService."
    override val zoomIn = "Przybliż"
    override val zoomOut = "Oddal"

    override val invalidEmail = "Sprawdź adres e-mail"
    override fun passwordTooShort(min: Int) = "Hasło musi mieć co najmniej $min znaków"
    override fun passwordTooLong(max: Int) = "Hasło może mieć najwyżej $max znaków"
    override val passwordBlank = "Hasło nie może składać się z samych spacji"
    override val emailTaken = "Ten e-mail jest już zarejestrowany. Spróbuj się zalogować"
    override val wrongCredentials = "Błędny e-mail lub hasło"
    override val sessionExpired = "Sesja wygasła. Zaloguj się ponownie"

    override val noConnection = "Nie udało się połączyć z serwerem"
    override val tooManyAttempts = "Za dużo prób. Poczekaj minutę"
    override val invalidRequest = "Serwer nie przyjął żądania"
    override val requestTooLarge = "Żądanie jest za duże"
    override val unsupportedContent = "Nieobsługiwany typ danych"
    override val internalError = "Wewnętrzny błąd serwera"
    override fun serverStatus(status: Int) = "Serwer odpowiedział błędem $status"

    override val phraseNotUnderstood = "Nie udało się zrozumieć zdania"
    override val phraseTooLong = "Zdanie jest za długie"
    override fun unknownNumber(number: String) = "Niezrozumiała liczba: $number"
    override val numbersTooBig = "Liczby są za duże. Sprawdź dystans i czas"
    override val restNotInTime = "Podaj przerwę jako czas, nie dystans"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "Liczba powtórzeń: $reps, a czasów: $times. Podaj czas każdego albo jeden wspólny"
    override val implausiblePace = "Tempo wygląda nierealnie. Sprawdź dystans i czas"
    override val timeAndPaceDiffer = "Czas i tempo się nie zgadzają. Zostaw tylko jedno"
    override val aiNotUnderstood = "AI nie odczytała treningu. Podaj powtórzenia i czasy"
    override val aiUnavailable = "Usługa AI jest teraz niedostępna"

    override val planDistanceNeeded = "W planie są odcinki różnej długości, podaj długość"
    override val planTimeNeeded = "Dodaj czas odcinka"
    override val planSeriesNeeded = "W zdaniu nie ma odcinków"

    override val workoutExists = "Trening o tym id już istnieje"
    override val workoutNotFound = "Nie ma takiego treningu"
    override val templateExists = "Szablon o tym id już istnieje"
    override val templateNotFound = "Nie znaleziono szablonu"
    override val templateIdMismatch = "Id w adresie nie zgadza się z id szablonu"
    override fun tooManyTemplates(max: Int) = "Możesz mieć najwyżej $max własnych szablonów"
    override fun tooManyPlanned(max: Int) = "Na jeden dzień można zaplanować najwyżej $max treningów"
    override val templateTitleNeeded = "Wpisz nazwę szablonu"

    override val stepTitleNeeded = "wpisz nazwę"
    override fun stepDuration(max: String) = "podaj czas jako 1:30 lub 5, najwyżej $max"
    override fun stepDistance(max: Int) = "dystans od 1 do $max metrów"
    override fun stepCount(max: Int) = "liczba ruchów od 1 do $max"
    override fun stepReps(max: Int) = "powtórzeń od 1 do $max"
    override fun stepRest(max: String) = "podaj przerwę jako 1:30 lub 2, najwyżej $max"

    override val routesNotConfigured = "Trasy nie są jeszcze podłączone: na serwerze brakuje klucza OpenRouteService"
    override val routesUnavailable = "Usługa tras jest teraz niedostępna"
    override val routesLimitReached = "Usługa tras otrzymała zbyt wiele zapytań. Spróbuj później"
    override val routeNotFound = "Stąd nie da się wyznaczyć trasy. Wybierz punkt bliżej drogi albo inną długość"
    override val placeNotFound = "Nie znaleziono takiego miejsca. Podaj dokładniejszy adres"

    override fun onlyFormats(formats: String) = "Można wczytać tylko pliki $formats"
    override val importOff = "Import plików jest wyłączony"
    override val fileTooLarge = "Plik jest większy niż 10 MB"
    override val fileUnreadable = "Nie udało się odczytać pliku"
    override val notGpx = "To nie jest plik GPX albo jest uszkodzony"
    override val notFit = "To nie jest plik FIT albo jest uszkodzony"
    override val notRunning = "Zegarek zapisał inny sport. Można importować tylko biegi"
    override val gpxSeveralTracks = "Plik zawiera kilka treningów. Wczytaj je pojedynczo"
    override val gpxNoTime = "W pliku nie ma czasu. Wygląda na trasę, a nie zapis biegu"
    override val gpxWrongTime = "Plik zawiera błędny czas"
    override val gpxWrongPosition = "Plik zawiera błędne współrzędne"
    override val gpxNoRun = "W pliku nie ma zapisu biegu"
    override val gpxTimeDisorder = "Czasy punktów są w złej kolejności"
    override val gpxWrongDate = "Data biegu w pliku jest błędna"
    override val gpxTooLong = "Zapis trwa dłużej niż dwie doby"
    override val gpxNoMovement = "W pliku nie ma ruchu"
    override fun gpxTooFar(limit: String) = "Dystans przekracza $limit"
    override val gpxTooFast = "Za szybko jak na bieg. Sprawdź, czy plik zawiera bieg"

    override val typeLabel = "Rodzaj"
    override val segmentsLabel = "Odcinki"
    override val planLabel = "Plan"
    override val exportDiary = "Pobierz dziennik jako CSV"
    override val downloadReport = "Pobierz raport"
    override val reportTitle = "Raport z treningów"
    override val reportPrintHint = "Aby uzyskać PDF, otwórz drukowanie w przeglądarce i wybierz zapis do PDF."
    override val fileNotSaved = "Plik nie został zapisany"
    override val tryAgain = "Spróbuj ponownie."
}
