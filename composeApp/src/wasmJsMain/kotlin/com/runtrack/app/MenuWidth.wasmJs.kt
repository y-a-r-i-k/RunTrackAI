package com.runtrack.app

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.pointer.PointerIcon

/** ew-resize это имя курсора из CSS: east-west, то есть вправо и влево. */
@OptIn(ExperimentalComposeUiApi::class)
internal actual val resizePointerIcon: PointerIcon = PointerIcon("ew-resize")
