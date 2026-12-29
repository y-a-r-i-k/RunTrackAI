package com.runtrack.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.runtrack.diary.DiaryController
import com.runtrack.network.KtorWorkoutGateway
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch

/**
 * Общее приложение для Android и Web. Здесь выбираются конкретные реализации, экран о них не знает.
 * Адрес сервера приходит снаружи: из браузера и из эмулятора он выглядит по-разному.
 */
@Composable
fun App(serverUrl: String) {
    val controller = remember(serverUrl) { DiaryController(KtorWorkoutGateway(serverUrl, HttpClient())) }
    val state by controller.state.collectAsState()
    // Запросы живут не дольше экрана: закрыли экран, и они отменились
    val scope = rememberCoroutineScope()

    LaunchedEffect(controller) { controller.refresh() }

    MaterialTheme {
        DiaryScreen(
            state = state,
            onTextChange = controller::onTextChange,
            onParse = { scope.launch { controller.parse() } },
            onSave = { scope.launch { controller.saveDraft() } },
            onDiscard = controller::discardDraft,
            onRefresh = { scope.launch { controller.refresh() } },
        )
    }
}
