package com.runtrack.app

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import com.runtrack.app.i18n.LocalStrings
import com.runtrack.app.i18n.strings
import com.runtrack.app.i18n.stringsFor
import com.runtrack.auth.AuthController
import com.runtrack.auth.AuthState
import com.runtrack.diary.DiaryController
import com.runtrack.domain.gpx.PickedFile
import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import com.runtrack.network.KtorAuthGateway
import com.runtrack.network.KtorTemplateGateway
import com.runtrack.network.KtorWorkoutGateway
import com.runtrack.network.onUnauthorized
import com.runtrack.templates.TemplatesController
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch

/**
 * Общее приложение для Android и Web. Здесь выбираются конкретные реализации, экраны о них не знают.
 * Адрес сервера приходит снаружи: из браузера и из эмулятора он выглядит по-разному.
 *
 * [pickGpxFile] открывает окно выбора файла, у каждой платформы оно своё. null значит, что импорта
 * на платформе пока нет, и кнопка не показывается.
 */
@Composable
fun App(serverUrl: String, pickGpxFile: (suspend () -> PickedFile?)? = null) {
    val storage = rememberLanguageStorage()
    val systemLanguage = LocalLocale.current.language
    var language by remember { mutableStateOf(initialLanguage(storage.load(), systemLanguage)) }
    LaunchedEffect(language) { announceLanguage(language) }

    val httpClient = remember { createHttpClient() }
    val auth = remember(serverUrl) { AuthController(KtorAuthGateway(serverUrl, httpClient)) }
    val state by auth.state.collectAsState()

    LaunchedEffect(auth) { auth.restore() }

    val languageMenu = @Composable {
        LanguageMenu(onChange = {
            language = it
            storage.save(it)
        })
    }

    CompositionLocalProvider(LocalStrings provides stringsFor(language)) {
        MaterialTheme { AppContent(state, auth, httpClient, serverUrl, language, pickGpxFile, languageMenu) }
    }
}

@Composable
private fun AppContent(
    state: AuthState,
    auth: AuthController,
    httpClient: HttpClient,
    serverUrl: String,
    language: Language,
    pickGpxFile: (suspend () -> PickedFile?)?,
    languageMenu: @Composable () -> Unit,
) {
    // Запросы живут не дольше экрана: закрыли экран, и они отменились
    val scope = rememberCoroutineScope()

    when (val current = state) {
        AuthState.Checking -> LoadingScreen()
        is AuthState.SignedOut -> AuthScreen(
            state = current,
            languageMenu = languageMenu,
            onSignIn = { email, password -> scope.launch { auth.signIn(email, password) } },
            onRegister = { email, password -> scope.launch { auth.register(email, password) } },
        )
        is AuthState.SignedIn -> {
            // Если вход истечёт, любой запрос отсюда вернёт пользователя на экран входа
            val client = remember(auth) { httpClient.onUnauthorized(auth::onSessionExpired) }
            SignedInContent(serverUrl, client, language, pickGpxFile, languageMenu, onSignOut = { scope.launch { auth.signOut() } })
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
    pickGpxFile: (suspend () -> PickedFile?)?,
    languageMenu: @Composable () -> Unit,
    onSignOut: () -> Unit,
) {
    // Контроллеры создаются один раз, а язык должны видеть всегда свежий
    val currentLanguage by rememberUpdatedState(language)
    val controller = remember(client) { DiaryController(KtorWorkoutGateway(serverUrl, client), language = { currentLanguage }) }
    val state by controller.state.collectAsState()
    val templates = remember(client) { TemplatesController(KtorTemplateGateway(serverUrl, client), language = { currentLanguage }) }
    val templatesState by templates.state.collectAsState()
    var period by rememberSaveable { mutableStateOf(StatisticsPeriod.QUARTER) }
    var statisticsView by rememberSaveable { mutableStateOf(StatisticsView.TOTALS) }
    var section by rememberSaveable { mutableStateOf(Section.DIARY) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(controller) { controller.refresh() }
    // Готовые шаблоны переводит сервер, поэтому при смене языка запрашиваем их заново
    LaunchedEffect(templates, language) { templates.onLanguageChange() }

    MainScreen(
        section = section,
        onSectionChange = { section = it },
        diary = {
            DiaryScreen(
                state = state,
                onTextChange = controller::onTextChange,
                onParse = { scope.launch { controller.parse() } },
                onSave = { scope.launch { controller.saveDraft() } },
                onDiscard = controller::discardDraft,
                onDraftChange = controller::onDraftChange,
                onEdit = controller::edit,
                onDelete = { scope.launch { controller.delete(it) } },
                // Пока окно выбора открыто, экран не блокируем: файл могут и не выбрать
                onImportGpx = pickGpxFile?.let { pick ->
                    { scope.launch { pick()?.let { controller.importFile(it) } } }
                },
                onCancelResult = controller::cancelResult,
                onRefresh = { scope.launch { controller.refresh() } },
                onSignOut = onSignOut,
                languageMenu = languageMenu,
            )
        },
        statistics = {
            // Отдельный запрос не нужен: статистика считается из тех же тренировок, что и в дневнике
            StatisticsScreen(
                state = state,
                period = period,
                onPeriodChange = { period = it },
                view = statisticsView,
                onViewChange = { statisticsView = it },
                onRefresh = { scope.launch { controller.refresh() } },
            )
        },
        templates = {
            val editor = templatesState.editor
            if (editor != null) {
                TemplateFormScreen(
                    editor = editor,
                    error = templatesState.error,
                    isBusy = templatesState.isBusy,
                    onChange = templates::changeForm,
                    onSave = { scope.launch { templates.save() } },
                    onClose = templates::closeEditor,
                )
            } else {
                TemplatesScreen(
                    state = templatesState,
                    onLevelChange = templates::chooseLevel,
                    onOpen = templates::open,
                    onClose = templates::close,
                    onRefresh = { scope.launch { templates.refresh() } },
                    onCreate = templates::startNew,
                    onEdit = templates::startEdit,
                    onCopy = templates::startCopy,
                    // Результат вводят там же, где и любую тренировку, поэтому сразу открываем дневник
                    onRecord = { plan ->
                        controller.startResult(plan)
                        section = Section.DIARY
                    },
                    onDelete = { scope.launch { templates.delete() } },
                )
            }
        },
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
