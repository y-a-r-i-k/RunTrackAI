package com.runtrack.app

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLocale
import com.runtrack.analysis.AnalysisController
import com.runtrack.analysis.AnalysisSubject
import com.runtrack.app.community.CommunitySection
import com.runtrack.app.export.rememberExport
import com.runtrack.app.i18n.LocalStrings
import com.runtrack.app.i18n.strings
import com.runtrack.app.i18n.stringsFor
import com.runtrack.app.leaderboard.rememberLeaderboardTab
import com.runtrack.auth.Account
import com.runtrack.auth.AuthController
import com.runtrack.auth.AuthState
import com.runtrack.community.CommunityController
import com.runtrack.diary.DiaryController
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.error.AppError
import com.runtrack.goals.GoalsController
import com.runtrack.i18n.Language
import com.runtrack.integration.SourceImportController
import com.runtrack.leaderboard.LeaderboardController
import com.runtrack.network.KtorAnalysisGateway
import com.runtrack.network.KtorAuthGateway
import com.runtrack.network.KtorCommunityGateway
import com.runtrack.network.KtorGoalGateway
import com.runtrack.network.KtorLeaderboardGateway
import com.runtrack.network.KtorProfileGateway
import com.runtrack.network.KtorRouteGateway
import com.runtrack.network.KtorTemplateGateway
import com.runtrack.network.KtorWeekPlanGateway
import com.runtrack.network.KtorWorkoutGateway
import com.runtrack.network.onUnauthorized
import com.runtrack.profile.ProfileController
import com.runtrack.routes.RoutesController
import com.runtrack.templates.TemplatesController
import com.runtrack.week.WeekPlanController
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Общее приложение для Android и Web. Здесь выбираются конкретные реализации, экраны о них не знают.
 * Адрес сервера приходит снаружи: из браузера и из эмулятора он выглядит по-разному.
 */
@Composable
fun App(serverUrl: String) {
    val storage = rememberSettingsStorage()
    val systemLanguage = LocalLocale.current.language
    var language by remember { mutableStateOf(storage.loadLanguage(systemLanguage)) }
    var unit by remember { mutableStateOf(storage.loadUnit()) }
    var appearance by remember { mutableStateOf(storage.loadAppearance()) }
    LaunchedEffect(language) { announceLanguage(language) }

    val httpClient = rememberHttpClient()
    val auth = remember(serverUrl) { AuthController(KtorAuthGateway(serverUrl, httpClient)) }
    val state by auth.state.collectAsState()

    LaunchedEffect(auth) { auth.restore() }

    val changeLanguage = { chosen: Language ->
        language = chosen
        storage.saveLanguage(chosen)
    }
    val changeUnit = { chosen: DistanceUnit ->
        unit = chosen
        storage.saveUnit(chosen)
    }
    val changeAppearance = { chosen: Appearance ->
        appearance = chosen
        storage.saveAppearance(chosen)
    }

    CompositionLocalProvider(LocalStrings provides remember(language, unit) { stringsFor(language, unit) }) {
        RunTrackTheme(appearance) {
            AppContent(state, auth, httpClient, serverUrl, language, changeLanguage) { account, onSignOut, profile, onClose ->
                SettingsScreen(account, appearance, changeAppearance, changeUnit, changeLanguage, onSignOut, profile, onClose)
            }
        }
    }
}

@Composable
private fun AppContent(
    state: AuthState,
    auth: AuthController,
    httpClient: HttpClient,
    serverUrl: String,
    language: Language,
    onLanguageChange: (Language) -> Unit,
    settings: @Composable (Account, onSignOut: () -> Unit, profile: @Composable () -> Unit, onClose: (() -> Unit)?) -> Unit,
) {
    // Запросы живут не дольше экрана: закрыли экран, и они отменились
    val scope = rememberCoroutineScope()

    when (val current = state) {
        AuthState.Checking -> LoadingScreen()
        is AuthState.CheckFailed -> CheckFailedScreen(current.error, onRetry = { scope.launch { auth.restore() } })
        is AuthState.SignedOut -> AuthScreen(
            state = current,
            languageMenu = { LanguageMenu(onLanguageChange) },
            onSignIn = { email, password -> scope.launch { auth.signIn(email, password) } },
            onRegister = { email, password -> scope.launch { auth.register(email, password) } },
        )
        is AuthState.SignedIn -> {
            // Если вход истечёт, любой запрос отсюда вернёт пользователя на экран входа
            val client = remember(auth) { httpClient.onUnauthorized(auth::onSessionExpired) }
            SignedInContent(serverUrl, client, language, current.account) { profile, onClose ->
                settings(current.account, { scope.launch { auth.signOut() } }, profile, onClose)
            }
            current.signOutError?.let { SignOutErrorDialog(it, onDismiss = auth::dismissSignOutError) }
        }
    }
}

/**
 * Всё, что доступно после входа. Состояние разделов хранится здесь, выше вкладок, поэтому не теряется при переключении.
 * После выхода исчезает вместе с ним, поэтому следующий пользователь не увидит чужой список.
 */
@Composable
private fun SignedInContent(
    serverUrl: String,
    client: HttpClient,
    language: Language,
    account: Account,
    settings: @Composable (profile: @Composable () -> Unit, onClose: (() -> Unit)?) -> Unit,
) {
    // Контроллеры создаются один раз, а язык и единицы должны видеть всегда свежие
    val currentLanguage by rememberUpdatedState(language)
    val currentUnit by rememberUpdatedState(strings.unit)
    val controller = remember(client) { DiaryController(KtorWorkoutGateway(serverUrl, client), language = { currentLanguage }, unit = { currentUnit }) }
    val community = remember(client) { CommunityController(KtorCommunityGateway(serverUrl, client)) }
    val state by controller.state.collectAsState()
    val templates = remember(client) { TemplatesController(KtorTemplateGateway(serverUrl, client), language = { currentLanguage }) }
    val routes = remember(client) { RoutesController(KtorRouteGateway(serverUrl, client), language = { currentLanguage }) }
    val goals = remember(client) { GoalsController(KtorGoalGateway(serverUrl, client)) }
    val goalsState by goals.state.collectAsState()
    val leaderboard = remember(client) { LeaderboardController(KtorLeaderboardGateway(serverUrl, client), today = ::today) }
    val profile = remember(client) { ProfileController(KtorProfileGateway(serverUrl, client), language = { currentLanguage }) }
    val profileState by profile.state.collectAsState()
    val analysis = remember(client) { AnalysisController(KtorAnalysisGateway(serverUrl, client)) }
    var period by rememberSaveable { mutableStateOf(StatisticsPeriod.QUARTER) }
    var statisticsView by rememberSaveable { mutableStateOf(StatisticsView.TOTALS) }
    val weekPlan = remember(client) { WeekPlanController(KtorWeekPlanGateway(serverUrl, client), today = ::today) }
    var workoutsView by rememberSaveable { mutableStateOf(WorkoutsView.PLAN) }
    var section by rememberSaveable { mutableStateOf(Section.DIARY) }
    // Сюда возвращает «Назад» из «Настроек» на телефоне
    var sectionBeforeSettings by rememberSaveable { mutableStateOf(Section.DIARY) }
    var openedWorkoutId by rememberSaveable { mutableStateOf<String?>(null) }
    // Экран записи открывается поверх любого раздела, а «Назад» возвращает туда, откуда его открыли
    var isRecording by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val openSettings = {
        sectionBeforeSettings = section
        section = Section.SETTINGS
    }

    LaunchedEffect(controller) { controller.refresh() }
    LaunchedEffect(goals) { goals.refresh() }
    LaunchedEffect(profile) { profile.load() }
    LaunchedEffect(analysis) { analysis.check() }
    LaunchedEffect(weekPlan) { weekPlan.refresh() }
    // Готовые шаблоны переводит сервер, поэтому при смене языка запрашиваем их заново
    LaunchedEffect(templates, language) { templates.onLanguageChange() }

    // Пока окно выбора открыто, экран не блокируем: файл могут и не выбрать
    val pickFile = rememberFilePicker { file ->
        scope.launch {
            // Android мог за это время создать экран заново, и тогда список ещё загружается. Ждём, а не теряем файл
            controller.state.first { !it.isBusy }
            controller.importFile(file)
        }
    }

    val export = rememberExport(controller, period)

    val saveWorkout: () -> Unit = {
        scope.launch {
            val id = controller.state.value.draft?.source?.id
            controller.saveDraft()
            // Черновик исчезает только после успешного сохранения. Тогда показываем, что получилось
            if (controller.state.value.draft == null) {
                openedWorkoutId = id
                section = Section.DIARY
                isRecording = false
            }
        }
    }

    val phoneSource = rememberPhoneSource()
    val phoneImport = remember(controller, phoneSource, account) {
        phoneSource?.let { SourceImportController(it, controller, accountKey = account.email) }
    }

    MainScreen(
        selected = section.takeUnless { isRecording },
        onSelect = {
            // Повторное нажатие на «Дневник» возвращает к списку
            if (it == section && !isRecording) openedWorkoutId = null
            if (it == Section.SETTINGS && section != Section.SETTINGS) openSettings() else section = it
            isRecording = false
        },
        onRecord = { isRecording = true },
    ) { isWide ->
        if (isRecording) {
            RecordScreen(
                state = state,
                onTextChange = controller::onTextChange,
                onParse = { scope.launch { controller.parse() } },
                onImportFile = pickFile,
                onCancelPlan = controller::cancelResult,
                onDraftChange = controller::onDraftChange,
                onSave = saveWorkout,
                onDiscard = controller::discardDraft,
                onClose = { isRecording = false },
                fromPhone = {
                    if (phoneSource != null && phoneImport != null) PhoneCard(
                        source = phoneSource,
                        controller = phoneImport,
                        diary = state.workouts,
                        isDiaryBusy = state.isBusy,
                        onAdded = {
                            openedWorkoutId = null
                            section = Section.DIARY
                            isRecording = false
                        },
                    )
                },
            )
        } else when (section) {
            Section.DIARY -> DiaryScreen(
                state = state,
                isWide = isWide,
                openedId = openedWorkoutId,
                onOpen = { openedWorkoutId = it.id },
                onClose = { openedWorkoutId = null },
                onRecord = { isRecording = true },
                onRefresh = { scope.launch { controller.refresh() } },
                onExport = export.saveDiary,
                actions = WorkoutActions(
                    onEdit = controller::edit,
                    onDelete = { scope.launch { controller.delete(it) } },
                    onDraftChange = controller::onDraftChange,
                    onSave = saveWorkout,
                    onDiscard = controller::discardDraft,
                    onFillProfile = openSettings,
                ),
                profile = profileState.profile,
                analysis = { workout ->
                    AnalysisCard(analysis, AnalysisSubject.OneWorkout(workout.id), state.workouts, strings.analysis.explainWorkout, scope)
                },
            )
            // Отдельный запрос не нужен: статистика считается из тех же тренировок, что и в дневнике
            Section.STATISTICS -> StatisticsScreen(
                onExport = export.saveReport,
                state = state,
                isWide = isWide,
                period = period,
                onPeriodChange = { period = it },
                view = statisticsView,
                onViewChange = { statisticsView = it },
                goals = goalsState,
                profile = profileState.profile,
                goalActions = GoalActions(
                    onSave = { goal, onDone -> scope.launch { if (goals.save(goal)) onDone() } },
                    onRemove = { period, onDone -> scope.launch { if (goals.delete(period)) onDone() } },
                    onDismissError = goals::dismissError,
                ),
                leaderboard = rememberLeaderboardTab(
                    controller = leaderboard,
                    isOpen = statisticsView == StatisticsView.LEADERBOARD,
                    onChooseNickname = { section = Section.COMMUNITY },
                ),
                analysis = { weeks -> WeekAnalysisCard(analysis, weeks, state.workouts, scope) },
                onOpenWorkout = {
                    openedWorkoutId = it.id
                    section = Section.DIARY
                },
                onRefresh = {
                    scope.launch { controller.refresh() }
                    scope.launch { goals.refresh() }
                    if (statisticsView == StatisticsView.LEADERBOARD) scope.launch { leaderboard.refresh() }
                },
            )
            Section.TEMPLATES -> TemplatesSection(
                controller = templates,
                weekPlan = weekPlan,
                isWide = isWide,
                view = workoutsView,
                onViewChange = { workoutsView = it },
                onRecord = { plan ->
                    controller.startResult(plan)
                    isRecording = true
                },
            )
            Section.ROUTES -> RoutesSection(routes, isWide)
            Section.COMMUNITY -> CommunitySection(community, isWide)
            Section.SETTINGS -> settings({ ProfileCard(profile) }, if (isWide) null else ({ section = sectionBeforeSettings }))
        }
    }
}

/** Раздел «Тренировки»: план на неделю, список шаблонов, открытый шаблон или форма своего. */
@Composable
private fun TemplatesSection(
    controller: TemplatesController,
    weekPlan: WeekPlanController,
    isWide: Boolean,
    view: WorkoutsView,
    onViewChange: (WorkoutsView) -> Unit,
    onRecord: (WorkoutPlan) -> Unit,
) {
    val state by controller.state.collectAsState()
    val scope = rememberCoroutineScope()
    val editor = state.editor
    val tabs = @Composable { WorkoutsTabs(view, onViewChange) }
    if (editor != null) {
        TemplateFormScreen(
            editor = editor,
            error = state.error,
            isBusy = state.isBusy,
            onChange = controller::changeForm,
            onSave = { scope.launch { controller.save() } },
            onClose = controller::closeEditor,
        )
    } else if (view == WorkoutsView.PLAN && state.opened == null) {
        // Открытый из плана шаблон показывает ветка ниже, а «Назад» возвращает сюда
        val planState by weekPlan.state.collectAsState()
        WeekPlanScreen(
            state = planState,
            templates = state,
            tabs = tabs,
            actions = WeekPlanActions(
                onShowWeek = { scope.launch { weekPlan.showWeek(it) } },
                onRefresh = {
                    scope.launch { weekPlan.refresh() }
                    scope.launch { controller.refresh() }
                },
                onAdd = { template, day -> scope.launch { weekPlan.add(template, day) } },
                onDone = { workout, isDone -> scope.launch { weekPlan.setDone(workout, isDone) } },
                onMove = { workout, day -> scope.launch { weekPlan.move(workout, day) } },
                onRemove = { scope.launch { weekPlan.remove(it) } },
                onOpen = controller::open,
            ),
        )
    } else {
        TemplatesScreen(
            state = state,
            isWide = isWide,
            tabs = tabs,
            onLevelChange = controller::chooseLevel,
            onOpen = controller::open,
            onClose = controller::close,
            onRefresh = { scope.launch { controller.refresh() } },
            onCreate = controller::startNew,
            onEdit = controller::startEdit,
            onCopy = controller::startCopy,
            onRecord = onRecord,
            onDelete = { scope.launch { controller.delete() } },
        )
    }
}

/** Раздел «Маршруты». */
@Composable
private fun RoutesSection(controller: RoutesController, isWide: Boolean) {
    val state by controller.state.collectAsState()
    val scope = rememberCoroutineScope()
    // Спрашиваем при открытии раздела, а не приложения: многим маршруты не понадобятся
    LaunchedEffect(controller) { if (controller.state.value.isConfigured != true) controller.check() }
    val unit = strings.unit
    LaunchedEffect(controller, unit) { controller.onUnitChange(unit) }
    RoutesScreen(
        state = state,
        isWide = isWide,
        actions = RouteActions(
            onRefresh = { scope.launch { controller.check() } },
            onQueryChange = controller::onQueryChange,
            onSearch = { scope.launch { controller.search() } },
            onChoosePlace = controller::choosePlace,
            onChoosePoint = controller::choosePoint,
            onDistanceChange = controller::onDistanceChange,
            onAvoidHillsChange = controller::onAvoidHillsChange,
            onAvoidStepsChange = controller::onAvoidStepsChange,
            onBuild = { scope.launch { controller.build() } },
            onBuildAnother = { scope.launch { controller.buildAnother() } },
        ),
    )
}

@Composable
private fun SignOutErrorDialog(error: AppError, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.signOutFailed) },
        text = { Text("${strings.describe(error)}. ${strings.stillSignedIn}") },
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.ok) } },
    )
}
