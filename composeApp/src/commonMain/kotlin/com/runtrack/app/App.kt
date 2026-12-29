package com.runtrack.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.runtrack.diary.DiaryController
import com.runtrack.domain.gpx.PickedFile
import com.runtrack.network.KtorWorkoutGateway
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch

/**
 * Общее приложение для Android и Web. Здесь выбираются конкретные реализации, экран о них не знает.
 * Адрес сервера приходит снаружи: из браузера и из эмулятора он выглядит по-разному.
 *
 * [pickGpxFile] открывает окно выбора файла, у каждой платформы оно своё. null значит, что импорта
 * на платформе пока нет, и кнопка не показывается.
 */
@Composable
fun App(serverUrl: String, pickGpxFile: (suspend () -> PickedFile?)? = null) {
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
            onDraftTypeChange = controller::onDraftTypeChange,
            // Пока окно выбора открыто, экран не блокируем: файл могут и не выбрать
            onImportGpx = pickGpxFile?.let { pick ->
                { scope.launch { pick()?.let { controller.importGpx(it) } } }
            },
            onRefresh = { scope.launch { controller.refresh() } },
        )
    }
}
