package com.runtrack.app

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.runtrack.domain.gpx.MAX_GPX_BYTES
import com.runtrack.domain.gpx.PickedFile
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Системное окно выбора. Приложение получает доступ только к выбранному файлу,
 * поэтому разрешение на чтение всей памяти телефона просить не нужно.
 */
@Composable
internal actual fun rememberFilePicker(onPick: (PickedFile) -> Unit): () -> Unit {
    val resolver = LocalContext.current.applicationContext.contentResolver
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        // null значит, что окно закрыли без выбора
        if (uri != null) onPick(resolver.pickedFile(uri))
    }
    // Android не знает типов GPX и FIT, и фильтр по типу скрыл бы нужные файлы.
    // Поэтому показываем все, а лишние отклонят проверка имени и сервер
    return { launcher.launch(arrayOf("*/*")) }
}

/** Вместо пути Android даёт ссылку content://, имя и размер по ней нужно спросить отдельно. */
private fun ContentResolver.pickedFile(uri: Uri): PickedFile {
    var name = ""
    var size: Long? = null
    query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            name = cursor.getString(0).orEmpty()
            if (!cursor.isNull(1)) size = cursor.getLong(1)
        }
    }
    return PickedFile(name, size) {
        // Файл может лежать в облаке и скачиваться при чтении, основной поток на это время занимать нельзя
        withContext(Dispatchers.IO) {
            val stream = openInputStream(uri) ?: throw IOException("Файл не открылся")
            stream.use { it.readAtMost(MAX_GPX_BYTES + 1) }
        }
    }
}

/** Лишний байт сверх лимита показывает, что файл слишком большой, а остальное в память не попадёт. */
private fun InputStream.readAtMost(limit: Int): ByteArray {
    val result = ByteArrayOutputStream()
    val buffer = ByteArray(64 * 1024)
    while (result.size() < limit) {
        val count = read(buffer, 0, minOf(buffer.size, limit - result.size()))
        if (count == -1) break
        result.write(buffer, 0, count)
    }
    return result.toByteArray()
}
