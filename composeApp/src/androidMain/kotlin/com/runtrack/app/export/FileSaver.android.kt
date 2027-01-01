package com.runtrack.app.export

import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Место выбирает человек в системном окне, поэтому разрешение на запись в память телефона не нужно. */
@Composable
internal actual fun rememberFileSaver(
    format: ExportFormat,
    content: suspend () -> String?,
    onFailure: () -> Unit,
): (fileName: String) -> Unit {
    val resolver = LocalContext.current.applicationContext.contentResolver
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(format.mimeType)) { uri ->
        // null значит, что окно закрыли, не выбрав место
        if (uri != null) {
            scope.launch {
                val text = content()
                if (text == null || !resolver.write(uri, text)) onFailure()
            }
        }
    }
    return { fileName -> launcher.launch(fileName) }
}

/** Файл может лежать в облаке, основной поток на время записи занимать нельзя. */
private suspend fun ContentResolver.write(uri: Uri, text: String): Boolean = withContext(Dispatchers.IO) {
    try {
        // t значит «сначала очистить»: иначе от старого, более длинного файла остался бы хвост
        val stream = openOutputStream(uri, "wt") ?: return@withContext false
        stream.use { it.write(text.encodeToByteArray()) }
        true
    } catch (_: IOException) {
        false
    } catch (_: SecurityException) {
        // Доступ к папке могли отозвать
        false
    }
}
