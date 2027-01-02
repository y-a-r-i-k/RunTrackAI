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

internal class PortugueseStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.PORTUGUESE
    override val community = PortugueseCommunityStrings
    override val leaderboard = PortugueseLeaderboardStrings
    override val analysis = PortugueseAnalysisStrings
    override val profile = PortugueseProfileStrings

    override val languageLabel = "Idioma"
    override val refresh = "Atualizar"
    override val back = "Voltar"
    override val cancel = "Cancelar"
    override val save = "Salvar"
    override val edit = "Editar"
    override val delete = "Excluir"
    override val signOut = "Sair"
    override val ok = "Entendi"

    override val signUpTitle = "Cadastro"
    override val signInTitle = "Entrar"
    override val email = "E-mail"
    override val password = "Senha"
    override fun passwordHint(min: Int) = "Pelo menos $min caracteres"
    override val createAccount = "Criar conta"
    override val signIn = "Entrar"
    override val haveAccount = "Já tem conta? Entre"
    override val noAccount = "Não tem conta? Cadastre-se"
    override val signOutFailed = "Não foi possível sair"
    override val stillSignedIn = "Você ainda está na conta, tente de novo."

    override val diary = "Diário"
    override val statistics = "Estatísticas"
    override val workouts = "Treinos"
    override val routes = "Rotas"
    override val settings = "Ajustes"

    override val theme = "Tema"
    override val themeSystem = "Como no sistema"
    override val themeLight = "Claro"
    override val themeDark = "Escuro"
    override val mainColor = "Cor principal"
    override val mainColorHint = "As outras cores se adaptam a ela."
    override val anyHue = "Qualquer tom"
    override val account = "Conta"
    override val unitLabel = "Unidades de distância"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Quilômetros"
        DistanceUnit.MILES -> "Milhas"
    }

    override val howWasRun = "Como foi a corrida?"
    override fun phrasePlaceholder(run: String, series: String) = "$run ou $series"
    override val parse = "Interpretar"
    override val uploadGpx = "Enviar GPX / FIT"
    override val recordWorkout = "Registrar treino"
    override val inWords = "Descreva em palavras"
    override val fromFile = "Ou envie um arquivo"
    override val gpxHint = "Um arquivo GPX / FIT do relógio ou aplicativo, de até 10 MB. Você pode conferir tudo antes de salvar."
    override val fromPhone = "Ou pegue do telefone"
    override fun healthHint(days: Int) = "Corridas dos últimos $days dias de relógios e aplicativos que compartilham dados com o Health Connect. Você escolhe quais adicionar."
    override val showRuns = "Mostrar corridas"
    override fun noNewRuns(days: Int) = "Nenhuma corrida nova nos últimos $days dias. Verifique se o seu aplicativo compartilha dados com o Health Connect."
    override val similarInDiary = "Já existe uma parecida no diário"
    override fun skippedRuns(count: Int) = "Registros ignorados: $count. Não têm distância ou os dados não são plausíveis."
    override fun addSelected(count: Int) = "Adicionar ao diário: $count"
    override val changeLaterHint = "Todas serão salvas como leves. Você pode mudar o tipo e a sensação no diário."
    override val healthNoAccess = "Sem acesso às corridas. Permita que o RunTrack AI leia exercício e distância no Health Connect."
    override val healthNotInstalled = "O Health Connect não está instalado ou está desatualizado. Instale-o pelo Google Play."
    override val healthReadFailed = "Não foi possível ler os dados do Health Connect. Tente novamente."
    override val openHealthConnect = "Abrir Health Connect"
    override val healthPrivacyTitle = "Por que o acesso ao Health Connect é necessário"
    override fun healthPrivacy(days: Int) =
        "O RunTrack AI lê apenas os treinos e sua distância dos últimos $days dias, e só quando você toca em “Mostrar corridas”. Só as corridas que você adiciona ao diário são enviadas ao servidor: data, distância e tempo. O aplicativo não grava nada no Health Connect. Você pode retirar o acesso a qualquer momento nas configurações do Health Connect."
    override val noWorkouts = "Ainda não há treinos. Registre o primeiro!"
    override val editWorkout = "Editar treino"
    override val checkDraft = "Confira se está tudo certo"
    override val distance = "Distância"
    override val time = "Tempo"
    override val date = "Data"
    override val feeling = "Como se sentiu"
    override val deleteWorkoutQuestion = "Excluir este treino?"
    override val workoutCannotBeRestored = "Não será possível recuperá-lo."
    override fun forExample(value: String) = "Por exemplo: $value"

    override fun planResult(title: String) = "Resultado do plano: $title"
    override val planHint =
        "Para ver onde o ritmo caiu, escreva o tempo de cada repetição separado por vírgulas. Se não informar o descanso, usaremos o do plano."
    override val recordWithoutPlan = "Registrar sem plano"

    override val kilometers = "km"
    override val miles = "mi"
    override val meters = "m"
    override val minutes = "min"
    override val hours = "h"

    override fun distanceInTime(distance: String, time: String) = "$distance em $time"
    override fun seriesInTime(series: String, time: String) = "$series em $time"
    override fun rest(time: String) = "descanso $time"
    override fun times(count: Int) = "$count vezes"
    override fun total(time: String) = "$time no total"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Leve"
        WorkoutType.LONG -> "Longo"
        WorkoutType.INTERVALS -> "Tiros"
        WorkoutType.TEMPO -> "Ritmo forte"
        WorkoutType.RACE -> "Prova"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Muito difícil"
        2 -> "Difícil"
        3 -> "Normal"
        4 -> "Fácil"
        else -> "Muito fácil"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Para todos"
        TemplateLevel.BEGINNER -> "Iniciante"
        TemplateLevel.INTERMEDIATE -> "Intermediário"
        TemplateLevel.ADVANCED -> "Avançado"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Aquecimento"
        TemplateCategory.COOL_DOWN -> "Desaquecimento"
        TemplateCategory.RUN_WALK -> "Correr e caminhar"
        TemplateCategory.EASY_RUN -> "Corrida leve"
        TemplateCategory.INTERVALS -> "Tiros"
        TemplateCategory.TEMPO -> "Ritmo forte"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Tempo"
        StepUnit.METERS -> "Distância"
        StepUnit.TIMES -> "Movimentos"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Minutos:segundos"
        StepUnit.METERS -> "Metros"
        StepUnit.TIMES -> "Quantas vezes"
    }

    override val allLevels = "Todos"
    override val createTemplate = "Criar modelo"
    override val myTemplates = "Meus"
    override val readyTemplates = "Prontos"
    override val deleteTemplateQuestion = "Excluir este modelo?"
    override val templateCannotBeRestored = "Não será possível recuperá-lo."
    override val recordResult = "Registrar resultado"
    override val duplicate = "Duplicar"
    override val copyToMine = "Copiar para os meus"

    override val weekPlan = "Plano semanal"
    override val templates = "Modelos"
    override val weekdays =
        listOf("Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado", "Domingo")
    override val today = "hoje"
    override val thisWeek = "Esta semana"
    override val previousWeek = "Semana anterior"
    override val nextWeek = "Próxima semana"
    override val emptyWeekHint =
        "Ainda não há nada planejado para esta semana. Toque em “+” ao lado de um dia e escolha um treino."
    override val chooseWorkout = "Escolha um treino"
    override val done = "Concluído"
    override val moveTo = "Mover para"
    override val removeFromPlan = "Remover do plano"

    override val newTemplate = "Novo modelo"
    override val editTemplate = "Editar modelo"
    override val leaveQuestion = "Sair sem salvar?"
    override val leaveWarning = "O que você digitou será perdido."
    override val leave = "Sair"
    override val addStep = "Adicionar etapa"
    override val templateTitle = "Título"
    override val templateDescription = "Descrição, se precisar"
    override val categoryLabel = "Tipo"
    override val levelLabel = "Nível"
    override fun step(number: Int) = "Etapa $number"
    override val whatToDo = "O que fazer"
    override val whatToDoExample = "Corrida leve"
    override val repsLabel = "Repetições"
    override val restBetweenReps = "Descanso entre repetições, min:s"
    override val hintLabel = "Dica, se precisar"
    override val moveUp = "Subir"
    override val moveDown = "Descer"
    override val removeStep = "Remover etapa"

    override fun plan(title: String) = "Plano: $title"
    override fun beyondPlan(series: String) = "Além do plano: $series"
    override fun byPlan(series: String) = "Planejado: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: $done de $planned feitos"
    override fun averageRep(time: String, pace: String) = "Média $time, ritmo $pace"
    override fun paceHeld(usual: String) =
        "O ritmo não caiu: todas as repetições ficaram perto do seu tempo habitual de $usual ou foram mais rápidas"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "O ritmo caiu: ${if (reps.size == 1) "repetição" else "repetições"} ${reps.joinToString()}. Tempo habitual $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 semanas"
        StatisticsPeriod.QUARTER -> "12 semanas"
        StatisticsPeriod.HALF_YEAR -> "26 semanas"
    }

    override val totals = "Totais"
    override val thenAndNow = "Antes e agora"
    override val byWeeks = "Por semana"
    override val noWorkoutsInPeriod =
        "Não há treinos neste período. Registre uma corrida no diário e os gráficos aparecerão aqui."
    override val volume = "Volume"
    override val averagePace = "Ritmo médio"
    override val pace = "Ritmo"
    override val week = "Semana"
    override val showCalculation = "Mostrar o cálculo"
    override val tapNumberHint = "Toque em um número sublinhado para ver a fórmula e os treinos que o formam."
    override val volumeByWeek get() = "Volume semanal, $distanceUnit"
    override val paceByWeek get() = "Ritmo, $paceUnit (mais alto é mais rápido)"
    override val noData = "sem dados"

    override val nothingToCompareYet = "ainda não há com o que comparar"
    override fun volumeMore(percent: Int) = "$percent% a mais que antes"
    override fun volumeLess(percent: Int) = "$percent% a menos que antes"
    override val volumeSame = "igual a antes"
    override fun paceFaster(difference: String) = "$difference mais rápido que antes"
    override fun paceSlower(difference: String) = "$difference mais lento que antes"
    override val paceSame = "igual a antes"

    override val comparisonRules =
        "Comparamos a primeira e a última vez de todo o histórico. Corridas iguais: mesmo tipo e distância com diferença de até 5%. Tiros iguais: mesmas repetições, distância e descanso; o tempo e o ritmo são calculados sem o descanso. Clima, terreno e cansaço também influenciam."
    override val nothingRepeated =
        "Ainda não há o que comparar. Repita em outro dia uma corrida da mesma distância ou os mesmos tiros e aqui você verá o que mudou."
    override val earlier = "Antes"
    override val between = "Entre eles"
    override val now = "Agora"
    override val addFeelingHint = "Informe como se sentiu nos dois treinos para ver se ficou mais fácil."
    override val collapse = "Recolher"
    override fun showAll(count: Int) = "Mostrar todos: $count"
    override val paceUnchanged = "Mesmo ritmo"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "por quilômetro"
        DistanceUnit.MILES -> "por milha"
    }
    override fun paceFasterPerUnit(difference: String) = "Ritmo $difference $perUnit mais rápido"
    override fun paceSlowerPerUnit(difference: String) = "Ritmo $difference $perUnit mais lento"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Mais rápido e mais fácil"
            Change.SAME -> "Mais fácil no mesmo ritmo"
            Change.WORSE -> "Mais fácil, mas mais lento"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Mais rápido com o mesmo esforço"
            Change.SAME -> "Sem mudanças"
            Change.WORSE -> "Mais lento com o mesmo esforço"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Mais rápido, mas mais difícil"
            Change.SAME -> "Mais difícil no mesmo ritmo"
            Change.WORSE -> "Desta vez mais lento e mais difícil"
        }
        null -> when (speed) {
            Change.BETTER -> "Mais rápido"
            Change.SAME -> "O ritmo quase não mudou"
            Change.WORSE -> "Desta vez mais lento"
        }
    }

    override val goalsAndRecords = "Metas e recordes"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Meta semanal"
        GoalPeriod.MONTH -> "Meta mensal"
    }
    override val setGoal = "Definir meta"
    override val removeGoal = "Remover meta"
    override fun doneOf(done: String, target: String) = "$done de $target"
    override fun goalLeft(distance: String) = "faltam $distance"
    override val goalReached = "Meta cumprida"
    override fun goalLimits(min: Int, max: Int) = "De $min a $max $distanceUnit"
    override val personalRecords = "Recordes pessoais"
    override val longestRun = "Corrida mais longa"
    override val bestWeek = "Melhor semana"
    override val bestMonth = "Melhor mês"
    override val noRecords = "Seus recordes aparecerão aqui depois da primeira corrida."
    override val recordRules =
        "Os melhores tempos vêm de corridas de distância quase igual (até 1% mais curtas ou 5% mais longas) e de tiros individuais. Treinos intervalados registrados sem os tiros não contam, porque o tempo inclui o descanso."

    override val whereFrom = "De onde vem o número"
    override val after = "Agora"
    override val before = "Antes"
    override val notInPace = "Fora do cálculo do ritmo"
    override val notInPaceReason = "O tempo deles inclui descanso, e o ritmo médio pareceria mais lento do que é."
    override val volumeChange = "Mudança de volume"
    override val paceChange = "Mudança de ritmo"
    override fun sumOfDistances(total: String) = "Soma das distâncias de todos os treinos abaixo = $total"
    override fun sumOfTimes(total: String) = "Soma dos tempos de todos os treinos abaixo = $total"
    override val timeByDistance = "Tempo ÷ distância"
    override val percentFormula = "(agora − antes) ÷ antes × 100%"
    override val differenceFormula = "Agora − antes"
    override fun roundedInStatistics(value: String) = "Nas estatísticas, arredondado para $value."
    override fun roundedToMinutes(value: String) = "Nas estatísticas, arredondado para minutos: $value."
    override val paceIsNotAveraged get() = "Somamos tempo e distância, não ritmos: senão 1 $distanceUnit influenciaria a média tanto quanto 30 $distanceUnit."
    override val secondsDropped = "As frações de segundo são descartadas."
    override val milesRounded =
        "As milhas são calculadas a partir de metros e arredondadas, por isso o último dígito pode variar um pouco."
    override val percentsRounded = "As porcentagens são arredondadas para inteiros."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "O sinal de menos significa mais rápido: cada quilômetro leva menos tempo."
        DistanceUnit.MILES -> "O sinal de menos significa mais rápido: cada milha leva menos tempo."
    }
    override val samePeriodLength = "Os dois períodos têm a mesma duração e terminam no mesmo dia da semana."

    override val startAddress = "Endereço ou local de partida"
    override val startHint = "Ou toque no mapa"
    override val startPoint = "Partida"
    override val pointOnMap = "ponto no mapa"
    override val findPlace = "Buscar"
    override val fewerHills = "Menos subidas"
    override val withoutStairs = "Sem escadas"
    override val buildRoute = "Criar rota"
    override val anotherRoute = "Outra opção"
    override val climb = "Subida"
    override val routeHint = "A rota é circular: começa e termina no mesmo ponto. A distância pode variar um pouco. O endereço e o ponto de partida são enviados ao OpenRouteService."
    override val zoomIn = "Aproximar"
    override val zoomOut = "Afastar"

    override val invalidEmail = "Confira o e-mail"
    override fun passwordTooShort(min: Int) = "A senha deve ter pelo menos $min caracteres"
    override fun passwordTooLong(max: Int) = "A senha deve ter no máximo $max caracteres"
    override val passwordBlank = "A senha não pode ter só espaços"
    override val emailTaken = "Este e-mail já está cadastrado. Tente entrar"
    override val wrongCredentials = "E-mail ou senha incorretos"
    override val sessionExpired = "A sessão expirou. Entre novamente"

    override val noConnection = "Não foi possível conectar ao servidor"
    override val tooManyAttempts = "Muitas tentativas. Espere um minuto"
    override val invalidRequest = "O servidor não aceitou a solicitação"
    override val requestTooLarge = "A solicitação é grande demais"
    override val unsupportedContent = "Tipo de dados não aceito"
    override val internalError = "Erro interno do servidor"
    override fun serverStatus(status: Int) = "O servidor respondeu com o erro $status"

    override val phraseNotUnderstood = "Não foi possível entender a frase"
    override val phraseTooLong = "A frase é longa demais"
    override fun unknownNumber(number: String) = "Não entendi o número $number"
    override val numbersTooBig = "Os números são grandes demais. Confira a distância e o tempo"
    override val restNotInTime = "Informe o descanso em tempo, não em distância"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "São $reps repetições, mas $times tempos. Informe o tempo de cada uma ou um só para todas"
    override val implausiblePace = "O ritmo não parece realista. Confira a distância e o tempo"
    override val timeAndPaceDiffer = "O tempo e o ritmo não batem. Deixe só um deles"
    override val aiNotUnderstood = "A IA não conseguiu interpretar o treino. Informe as repetições e os tempos"
    override val aiUnavailable = "O serviço de IA não está disponível agora"

    override val planDistanceNeeded = "O plano tem repetições de distâncias diferentes, informe qual"
    override val planTimeNeeded = "Adicione o tempo da repetição"
    override val planSeriesNeeded = "Não há repetições na frase"

    override val workoutExists = "Já existe um treino com esse id"
    override val workoutNotFound = "Esse treino não existe"
    override val templateExists = "Já existe um modelo com esse id"
    override val templateNotFound = "Modelo não encontrado"
    override val templateIdMismatch = "O id do endereço não corresponde ao do modelo"
    override fun tooManyTemplates(max: Int) = "Você pode ter no máximo $max modelos próprios"
    override fun tooManyPlanned(max: Int) = "Você pode planejar no máximo $max treinos por dia"
    override val templateTitleNeeded = "Digite o título do modelo"

    override val stepTitleNeeded = "digite um título"
    override fun stepDuration(max: String) = "informe o tempo como 1:30 ou 5, no máximo $max"
    override fun stepDistance(max: Int) = "a distância deve ser de 1 a $max metros"
    override fun stepCount(max: Int) = "os movimentos devem ser de 1 a $max"
    override fun stepReps(max: Int) = "as repetições devem ser de 1 a $max"
    override fun stepRest(max: String) = "informe o descanso como 1:30 ou 2, no máximo $max"

    override val routesNotConfigured = "As rotas ainda não estão conectadas: falta a chave do OpenRouteService no servidor"
    override val routesUnavailable = "O serviço de rotas não está disponível agora"
    override val routesLimitReached = "O serviço de rotas recebeu solicitações demais. Tente mais tarde"
    override val routeNotFound = "Não dá para criar uma rota daqui. Escolha um ponto mais perto de uma rua ou outra distância"
    override val placeNotFound = "Lugar não encontrado. Detalhe o endereço"

    override fun onlyFormats(formats: String) = "Só é possível enviar arquivos $formats"
    override val importOff = "A importação de arquivos está desativada"
    override val fileTooLarge = "O arquivo tem mais de 10 MB"
    override val fileUnreadable = "Não foi possível ler o arquivo"
    override val notGpx = "Isto não é um arquivo GPX ou ele está danificado"
    override val notFit = "Isto não é um arquivo FIT ou ele está danificado"
    override val notRunning = "O relógio gravou outro esporte. Só é possível importar corridas"
    override val gpxSeveralTracks = "O arquivo contém vários treinos. Envie um de cada vez"
    override val gpxNoTime = "O arquivo não tem horários. Parece uma rota, não uma corrida gravada"
    override val gpxWrongTime = "O arquivo contém um horário inválido"
    override val gpxWrongPosition = "O arquivo contém coordenadas inválidas"
    override val gpxNoRun = "Não há corrida gravada no arquivo"
    override val gpxTimeDisorder = "Os horários dos pontos estão fora de ordem"
    override val gpxWrongDate = "A data da corrida no arquivo está errada"
    override val gpxTooLong = "A gravação tem mais de dois dias"
    override val gpxNoMovement = "Não há movimento no arquivo"
    override fun gpxTooFar(limit: String) = "A distância passa de $limit"
    override val gpxTooFast = "Rápido demais para corrida. Confira se o arquivo contém uma corrida"

    override val typeLabel = "Tipo"
    override val segmentsLabel = "Séries"
    override val planLabel = "Plano"
    override val exportDiary = "Baixar o diário em CSV"
    override val downloadReport = "Baixar relatório"
    override val reportTitle = "Relatório de treinos"
    override val reportPrintHint = "Para obter um PDF, abra Imprimir no navegador e escolha salvar como PDF."
    override val fileNotSaved = "O arquivo não foi salvo"
    override val tryAgain = "Tente novamente."
}
