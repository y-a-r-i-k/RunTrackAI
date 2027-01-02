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

internal class SpanishStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.SPANISH
    override val community = SpanishCommunityStrings
    override val leaderboard = SpanishLeaderboardStrings
    override val analysis = SpanishAnalysisStrings
    override val profile = SpanishProfileStrings

    override val languageLabel = "Idioma"
    override val refresh = "Actualizar"
    override val back = "Atrás"
    override val cancel = "Cancelar"
    override val save = "Guardar"
    override val edit = "Editar"
    override val delete = "Eliminar"
    override val signOut = "Salir"
    override val ok = "Entendido"

    override val signUpTitle = "Registro"
    override val signInTitle = "Iniciar sesión"
    override val email = "Correo"
    override val password = "Contraseña"
    override fun passwordHint(min: Int) = "Al menos $min caracteres"
    override val createAccount = "Crear cuenta"
    override val signIn = "Entrar"
    override val haveAccount = "¿Ya tienes cuenta? Entra"
    override val noAccount = "¿No tienes cuenta? Regístrate"
    override val signOutFailed = "No se pudo cerrar la sesión"
    override val stillSignedIn = "Sigues dentro de tu cuenta, inténtalo de nuevo."

    override val diary = "Diario"
    override val statistics = "Estadísticas"
    override val workouts = "Entrenos"
    override val routes = "Rutas"
    override val settings = "Ajustes"

    override val theme = "Tema"
    override val themeSystem = "Como el sistema"
    override val themeLight = "Claro"
    override val themeDark = "Oscuro"
    override val mainColor = "Color principal"
    override val mainColorHint = "Los demás colores se adaptarán a él."
    override val anyHue = "Cualquier tono"
    override val account = "Cuenta"
    override val unitLabel = "Unidades de distancia"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Kilómetros"
        DistanceUnit.MILES -> "Millas"
    }

    override val howWasRun = "¿Qué tal la carrera?"
    override fun phrasePlaceholder(run: String, series: String) = "$run o $series"
    override val parse = "Interpretar"
    override val uploadGpx = "Subir GPX / FIT"
    override val recordWorkout = "Anotar entreno"
    override val inWords = "Descríbelo con palabras"
    override val fromFile = "O sube un archivo"
    override val gpxHint = "Un archivo GPX / FIT de tu reloj o aplicación, de hasta 10 MB. Podrás revisarlo todo antes de guardar."
    override val fromPhone = "O tómalo del teléfono"
    override fun healthHint(days: Int) = "Carreras de los últimos $days días de relojes y aplicaciones que comparten datos con Health Connect. Tú eliges cuáles añadir."
    override val showRuns = "Mostrar carreras"
    override fun noNewRuns(days: Int) = "No hay carreras nuevas en los últimos $days días. Comprueba que tu aplicación comparte datos con Health Connect."
    override val similarInDiary = "Ya hay una parecida en el diario"
    override fun skippedRuns(count: Int) = "Registros omitidos: $count. No tienen distancia o los datos no son creíbles."
    override fun addSelected(count: Int) = "Añadir al diario: $count"
    override val changeLaterHint = "Todas se guardarán como suaves. Puedes cambiar el tipo y las sensaciones en el diario."
    override val healthNoAccess = "Sin acceso a tus carreras. Permite que RunTrack AI lea ejercicio y distancia en Health Connect."
    override val healthNotInstalled = "Health Connect no está instalado o está desactualizado. Instálalo desde Google Play."
    override val healthReadFailed = "No se pudieron leer los datos de Health Connect. Inténtalo de nuevo."
    override val openHealthConnect = "Abrir Health Connect"
    override val healthPrivacyTitle = "Por qué se necesita acceso a Health Connect"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI solo lee los entrenamientos y su distancia de los últimos $days días, y solo cuando pulsas «Mostrar carreras». Al servidor solo se envían las carreras que añades al diario: fecha, distancia y tiempo. La aplicación no escribe nada en Health Connect. Puedes retirar el acceso en cualquier momento en los ajustes de Health Connect."
    override val noWorkouts = "Aún no hay entrenamientos. ¡Anota el primero!"
    override val editWorkout = "Editar entrenamiento"
    override val checkDraft = "Comprueba que todo esté bien"
    override val distance = "Distancia"
    override val time = "Tiempo"
    override val date = "Fecha"
    override val feeling = "Sensaciones"
    override val deleteWorkoutQuestion = "¿Eliminar este entrenamiento?"
    override val workoutCannotBeRestored = "No se podrá recuperar."
    override fun forExample(value: String) = "Por ejemplo: $value"

    override fun planResult(title: String) = "Resultado del plan: $title"
    override val planHint =
        "Para ver dónde bajó el ritmo, escribe el tiempo de cada repetición separado por comas. Si no indicas el descanso, lo tomamos del plan."
    override val recordWithoutPlan = "Anotar sin plan"

    override val kilometers = "km"
    override val miles = "mi"
    override val meters = "m"
    override val minutes = "min"
    override val hours = "h"

    override fun distanceInTime(distance: String, time: String) = "$distance en $time"
    override fun seriesInTime(series: String, time: String) = "$series en $time"
    override fun rest(time: String) = "descanso $time"
    override fun times(count: Int) = "$count veces"
    override fun total(time: String) = "$time en total"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Suave"
        WorkoutType.LONG -> "Tirada larga"
        WorkoutType.INTERVALS -> "Series"
        WorkoutType.TEMPO -> "Ritmo"
        WorkoutType.RACE -> "Competición"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Muy duro"
        2 -> "Duro"
        3 -> "Normal"
        4 -> "Fácil"
        else -> "Muy fácil"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Para todos"
        TemplateLevel.BEGINNER -> "Principiante"
        TemplateLevel.INTERMEDIATE -> "Intermedio"
        TemplateLevel.ADVANCED -> "Avanzado"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Calentamiento"
        TemplateCategory.COOL_DOWN -> "Vuelta a la calma"
        TemplateCategory.RUN_WALK -> "Correr y caminar"
        TemplateCategory.EASY_RUN -> "Carrera suave"
        TemplateCategory.INTERVALS -> "Series"
        TemplateCategory.TEMPO -> "Ritmo"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Tiempo"
        StepUnit.METERS -> "Distancia"
        StepUnit.TIMES -> "Movimientos"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Minutos:segundos"
        StepUnit.METERS -> "Metros"
        StepUnit.TIMES -> "Cuántas veces"
    }

    override val allLevels = "Todos"
    override val createTemplate = "Crear plantilla"
    override val myTemplates = "Mías"
    override val readyTemplates = "Predefinidas"
    override val deleteTemplateQuestion = "¿Eliminar esta plantilla?"
    override val templateCannotBeRestored = "No se podrá recuperar."
    override val recordResult = "Anotar resultado"
    override val duplicate = "Duplicar"
    override val copyToMine = "Copiar a las mías"

    override val weekPlan = "Plan semanal"
    override val templates = "Plantillas"
    override val weekdays = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
    override val today = "hoy"
    override val thisWeek = "Esta semana"
    override val previousWeek = "Semana anterior"
    override val nextWeek = "Semana siguiente"
    override val emptyWeekHint = "Aún no hay nada planeado para esta semana. Pulsa «+» junto a un día y elige un entrenamiento."
    override val chooseWorkout = "Elige un entrenamiento"
    override val done = "Hecho"
    override val moveTo = "Mover a"
    override val removeFromPlan = "Quitar del plan"

    override val newTemplate = "Nueva plantilla"
    override val editTemplate = "Editar plantilla"
    override val leaveQuestion = "¿Salir sin guardar?"
    override val leaveWarning = "Se perderá lo que has escrito."
    override val leave = "Salir"
    override val addStep = "Añadir paso"
    override val templateTitle = "Título"
    override val templateDescription = "Descripción, si hace falta"
    override val categoryLabel = "Tipo"
    override val levelLabel = "Nivel"
    override fun step(number: Int) = "Paso $number"
    override val whatToDo = "Qué hacer"
    override val whatToDoExample = "Carrera suave"
    override val repsLabel = "Repeticiones"
    override val restBetweenReps = "Descanso entre repeticiones, min:s"
    override val hintLabel = "Consejo, si hace falta"
    override val moveUp = "Subir"
    override val moveDown = "Bajar"
    override val removeStep = "Quitar paso"

    override fun plan(title: String) = "Plan: $title"
    override fun beyondPlan(series: String) = "Fuera del plan: $series"
    override fun byPlan(series: String) = "Previsto: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: $done de $planned hechas"
    override fun averageRep(time: String, pace: String) = "Media $time, ritmo $pace"
    override fun paceHeld(usual: String) =
        "El ritmo no bajó: todas las repeticiones estuvieron cerca de tu tiempo habitual de $usual o fueron más rápidas"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "El ritmo bajó: ${if (reps.size == 1) "repetición" else "repeticiones"} ${reps.joinToString()}. Tiempo habitual $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 semanas"
        StatisticsPeriod.QUARTER -> "12 semanas"
        StatisticsPeriod.HALF_YEAR -> "26 semanas"
    }

    override val totals = "Totales"
    override val thenAndNow = "Antes y ahora"
    override val byWeeks = "Por semanas"
    override val noWorkoutsInPeriod =
        "No hay entrenamientos en este periodo. Anota una carrera en el diario y aquí aparecerán los gráficos."
    override val volume = "Volumen"
    override val averagePace = "Ritmo medio"
    override val pace = "Ritmo"
    override val week = "Semana"
    override val showCalculation = "Mostrar el cálculo"
    override val tapNumberHint = "Toca un número subrayado para ver la fórmula y los entrenamientos de los que sale."
    override val volumeByWeek get() = "Volumen semanal, $distanceUnit"
    override val paceByWeek get() = "Ritmo, $paceUnit (más arriba es más rápido)"
    override val noData = "sin datos"

    override val nothingToCompareYet = "aún no hay con qué comparar"
    override fun volumeMore(percent: Int) = "$percent% más que antes"
    override fun volumeLess(percent: Int) = "$percent% menos que antes"
    override val volumeSame = "igual que antes"
    override fun paceFaster(difference: String) = "$difference más rápido que antes"
    override fun paceSlower(difference: String) = "$difference más lento que antes"
    override val paceSame = "igual que antes"

    override val comparisonRules =
        "Comparamos la primera y la última vez de todo el historial. Carreras iguales: mismo tipo y distancia con una diferencia de hasta el 5%. Series iguales: mismas repeticiones, longitud y descanso; el tiempo y el ritmo se calculan sin descanso. También influyen el tiempo atmosférico, el terreno y el cansancio."
    override val nothingRepeated =
        "Todavía no hay nada que comparar. Repite otro día una carrera de la misma distancia o las mismas series y aquí verás qué ha cambiado."
    override val earlier = "Antes"
    override val between = "Entre medias"
    override val now = "Ahora"
    override val addFeelingHint = "Indica las sensaciones en ambos entrenamientos para ver si resultó más fácil."
    override val collapse = "Contraer"
    override fun showAll(count: Int) = "Mostrar todos: $count"
    override val paceUnchanged = "Mismo ritmo"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "por kilómetro"
        DistanceUnit.MILES -> "por milla"
    }
    override fun paceFasterPerUnit(difference: String) = "Ritmo $difference $perUnit más rápido"
    override fun paceSlowerPerUnit(difference: String) = "Ritmo $difference $perUnit más lento"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Más rápido y más fácil"
            Change.SAME -> "Más fácil al mismo ritmo"
            Change.WORSE -> "Más fácil, pero más lento"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Más rápido con las mismas sensaciones"
            Change.SAME -> "Sin cambios"
            Change.WORSE -> "Más lento con las mismas sensaciones"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Más rápido, pero más duro"
            Change.SAME -> "Más duro al mismo ritmo"
            Change.WORSE -> "Esta vez más lento y más duro"
        }
        null -> when (speed) {
            Change.BETTER -> "Más rápido"
            Change.SAME -> "El ritmo casi no ha cambiado"
            Change.WORSE -> "Esta vez más lento"
        }
    }

    override val goalsAndRecords = "Objetivos y récords"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Objetivo semanal"
        GoalPeriod.MONTH -> "Objetivo mensual"
    }
    override val setGoal = "Fijar un objetivo"
    override val removeGoal = "Quitar objetivo"
    override fun doneOf(done: String, target: String) = "$done de $target"
    override fun goalLeft(distance: String) = "faltan $distance"
    override val goalReached = "Objetivo cumplido"
    override fun goalLimits(min: Int, max: Int) = "De $min a $max $distanceUnit"
    override val personalRecords = "Récords personales"
    override val longestRun = "Carrera más larga"
    override val bestWeek = "Mejor semana"
    override val bestMonth = "Mejor mes"
    override val noRecords = "Tus récords aparecerán aquí después de tu primera carrera."
    override val recordRules =
        "Los mejores tiempos salen de carreras de casi la misma distancia (hasta un 1% más cortas o un 5% más largas) y de repeticiones sueltas. Los intervalos guardados sin repeticiones no cuentan, porque su tiempo incluye el descanso."

    override val whereFrom = "De dónde sale el número"
    override val after = "Ahora"
    override val before = "Antes"
    override val notInPace = "No incluidos en el ritmo"
    override val notInPaceReason = "Su tiempo incluye el descanso, y el ritmo medio parecería más lento de lo que es."
    override val volumeChange = "Cambio de volumen"
    override val paceChange = "Cambio de ritmo"
    override fun sumOfDistances(total: String) = "Suma de las distancias de los entrenamientos de abajo = $total"
    override fun sumOfTimes(total: String) = "Suma de los tiempos de los entrenamientos de abajo = $total"
    override val timeByDistance = "Tiempo ÷ distancia"
    override val percentFormula = "(ahora − antes) ÷ antes × 100%"
    override val differenceFormula = "Ahora − antes"
    override fun roundedInStatistics(value: String) = "En las estadísticas se redondea a $value."
    override fun roundedToMinutes(value: String) = "En las estadísticas se redondea a minutos: $value."
    override val paceIsNotAveraged get() = "Sumamos tiempo y distancia, no ritmos: si no, 1 $distanceUnit influiría en la media tanto como 30 $distanceUnit."
    override val secondsDropped = "Se descartan las fracciones de segundo."
    override val milesRounded =
        "Las millas se calculan a partir de metros y se redondean, así que la última cifra puede variar un poco."
    override val percentsRounded = "Los porcentajes se redondean a enteros."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "El signo menos significa más rápido: cada kilómetro lleva menos tiempo."
        DistanceUnit.MILES -> "El signo menos significa más rápido: cada milla lleva menos tiempo."
    }
    override val samePeriodLength = "Ambos periodos duran lo mismo y terminan el mismo día de la semana."

    override val startAddress = "Dirección o lugar de salida"
    override val startHint = "O toca el mapa"
    override val startPoint = "Salida"
    override val pointOnMap = "punto en el mapa"
    override val findPlace = "Buscar"
    override val fewerHills = "Menos cuestas"
    override val withoutStairs = "Sin escaleras"
    override val buildRoute = "Crear ruta"
    override val anotherRoute = "Otra opción"
    override val climb = "Desnivel"
    override val routeHint = "La ruta es circular: empieza y termina en el mismo punto. La distancia puede variar un poco. La dirección y el punto de salida se envían a OpenRouteService."
    override val zoomIn = "Acercar"
    override val zoomOut = "Alejar"

    override val invalidEmail = "Revisa el correo"
    override fun passwordTooShort(min: Int) = "La contraseña debe tener al menos $min caracteres"
    override fun passwordTooLong(max: Int) = "La contraseña no puede tener más de $max caracteres"
    override val passwordBlank = "La contraseña no puede estar formada solo por espacios"
    override val emailTaken = "Este correo ya está registrado. Prueba a entrar"
    override val wrongCredentials = "Correo o contraseña incorrectos"
    override val sessionExpired = "La sesión ha caducado. Entra de nuevo"

    override val noConnection = "No se pudo conectar con el servidor"
    override val tooManyAttempts = "Demasiados intentos. Espera un minuto"
    override val invalidRequest = "El servidor no aceptó la solicitud"
    override val requestTooLarge = "La solicitud es demasiado grande"
    override val unsupportedContent = "Tipo de datos no admitido"
    override val internalError = "Error interno del servidor"
    override fun serverStatus(status: Int) = "El servidor respondió con el error $status"

    override val phraseNotUnderstood = "No se pudo entender la frase"
    override val phraseTooLong = "La frase es demasiado larga"
    override fun unknownNumber(number: String) = "No se entiende el número $number"
    override val numbersTooBig = "Los números son demasiado grandes. Revisa la distancia y el tiempo"
    override val restNotInTime = "Indica el descanso en tiempo, no en distancia"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "Hay $reps repeticiones, pero $times tiempos. Indica el tiempo de cada una o uno común"
    override val implausiblePace = "El ritmo no parece realista. Revisa la distancia y el tiempo"
    override val timeAndPaceDiffer = "El tiempo y el ritmo no coinciden. Deja solo uno"
    override val aiNotUnderstood = "La IA no pudo interpretar el entrenamiento. Indica las repeticiones y los tiempos"
    override val aiUnavailable = "El servicio de IA no está disponible ahora"

    override val planDistanceNeeded = "El plan tiene repeticiones de distinta longitud, indica cuál"
    override val planTimeNeeded = "Añade el tiempo de la repetición"
    override val planSeriesNeeded = "No hay repeticiones en la frase"

    override val workoutExists = "Ya existe un entrenamiento con ese id"
    override val workoutNotFound = "Ese entrenamiento no existe"
    override val templateExists = "Ya existe una plantilla con ese id"
    override val templateNotFound = "No se encontró la plantilla"
    override val templateIdMismatch = "El id de la dirección no coincide con el de la plantilla"
    override fun tooManyTemplates(max: Int) = "Puedes tener como máximo $max plantillas propias"
    override fun tooManyPlanned(max: Int) = "Puedes planear como máximo $max entrenamientos por día"
    override val templateTitleNeeded = "Escribe el título de la plantilla"

    override val stepTitleNeeded = "escribe un título"
    override fun stepDuration(max: String) = "indica el tiempo como 1:30 o 5, máximo $max"
    override fun stepDistance(max: Int) = "la distancia debe ser de 1 a $max metros"
    override fun stepCount(max: Int) = "los movimientos deben ser de 1 a $max"
    override fun stepReps(max: Int) = "las repeticiones deben ser de 1 a $max"
    override fun stepRest(max: String) = "indica el descanso como 1:30 o 2, máximo $max"

    override val routesNotConfigured = "Las rutas aún no están conectadas: falta la clave de OpenRouteService en el servidor"
    override val routesUnavailable = "El servicio de rutas no está disponible ahora"
    override val routesLimitReached = "El servicio de rutas ha recibido demasiadas solicitudes. Inténtalo más tarde"
    override val routeNotFound = "No se puede crear una ruta desde aquí. Elige un punto más cerca de un camino u otra distancia"
    override val placeNotFound = "No se ha encontrado ese lugar. Precisa la dirección"

    override fun onlyFormats(formats: String) = "Solo se pueden subir archivos $formats"
    override val importOff = "La importación de archivos está desactivada"
    override val fileTooLarge = "El archivo supera los 10 MB"
    override val fileUnreadable = "No se pudo leer el archivo"
    override val notGpx = "No es un archivo GPX o está dañado"
    override val notFit = "No es un archivo FIT o está dañado"
    override val notRunning = "El reloj grabó otro deporte. Solo se pueden importar carreras"
    override val gpxSeveralTracks = "El archivo contiene varios entrenamientos. Súbelos de uno en uno"
    override val gpxNoTime = "El archivo no tiene tiempos. Parece una ruta, no una carrera grabada"
    override val gpxWrongTime = "El archivo contiene una hora incorrecta"
    override val gpxWrongPosition = "El archivo contiene coordenadas incorrectas"
    override val gpxNoRun = "No hay ninguna carrera grabada en el archivo"
    override val gpxTimeDisorder = "Los tiempos de los puntos están desordenados"
    override val gpxWrongDate = "La fecha de la carrera en el archivo es incorrecta"
    override val gpxTooLong = "La grabación dura más de dos días"
    override val gpxNoMovement = "No hay movimiento en el archivo"
    override fun gpxTooFar(limit: String) = "La distancia supera los $limit"
    override val gpxTooFast = "Demasiado rápido para correr. Comprueba que el archivo contiene una carrera"

    override val typeLabel = "Tipo"
    override val segmentsLabel = "Series"
    override val planLabel = "Plan"
    override val exportDiary = "Descargar el diario en CSV"
    override val downloadReport = "Descargar informe"
    override val reportTitle = "Informe de entrenamiento"
    override val reportPrintHint = "Para obtener un PDF, abre Imprimir en el navegador y elige guardar como PDF."
    override val fileNotSaved = "El archivo no se guardó"
    override val tryAgain = "Inténtalo de nuevo."
}
