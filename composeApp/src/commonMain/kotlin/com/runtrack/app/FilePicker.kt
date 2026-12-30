package com.runtrack.app

import androidx.compose.runtime.Composable
import com.runtrack.domain.gpx.PickedFile

/**
 * Возвращает функцию, которая открывает окно выбора файла: у каждой платформы оно своё.
 * [onPick] вызывается, только если файл выбран.
 */
@Composable
internal expect fun rememberFilePicker(onPick: (PickedFile) -> Unit): () -> Unit
