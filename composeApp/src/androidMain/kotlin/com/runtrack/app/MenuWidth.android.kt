package com.runtrack.app

import androidx.compose.ui.input.pointer.PointerIcon
import android.view.PointerIcon as AndroidPointerIcon

/** Пригодится на планшете с мышью: там экран тоже широкий. */
internal actual val resizePointerIcon: PointerIcon = PointerIcon(AndroidPointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW)
