package com.runtrack.app

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

internal val defaultMenuWidth = 256.dp

/** Уже этого самые длинные названия разделов перестают помещаться в одну строку. */
internal val minMenuWidth = 220.dp

/**
 * Меню занимает не больше пятой части окна, чтобы главным оставался экран справа.
 * В окне уже 1100 dp пятая часть меньше минимума, там ширина не меняется.
 */
internal fun maxMenuWidth(window: Dp): Dp = (window / 5).coerceAtLeast(minMenuWidth)

/**
 * Ширина, которую меню займёт на самом деле. Выбранная может не подойти:
 * её выбрали в большом окне, а потом окно уменьшили.
 */
internal fun fitMenuWidth(chosen: Dp, window: Dp): Dp = chosen.coerceIn(minMenuWidth, maxMenuWidth(window))

private const val MENU_WIDTH = "menu_width"

/** Непонятное сохранённое значение заменяем обычным, как и остальные настройки. */
internal fun SettingsStorage.loadMenuWidth(): Dp =
    load(MENU_WIDTH)?.toIntOrNull()?.dp?.takeIf { it >= minMenuWidth } ?: defaultMenuWidth

internal fun SettingsStorage.saveMenuWidth(width: Dp) = save(MENU_WIDTH, width.value.roundToInt().toString())

/** Курсор со стрелками влево и вправо. В общем наборе Compose его нет, поэтому каждая платформа берёт свой. */
internal expect val resizePointerIcon: PointerIcon

/** Край меню, за который его тянут. Полоса шире видимой линии, чтобы в неё было легко попасть мышью. */
@Composable
internal fun MenuEdge(onStart: () -> Unit, onDrag: (Dp) -> Unit, onStop: () -> Unit, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val interactions = remember { MutableInteractionSource() }
    val isHovered by interactions.collectIsHoveredAsState()
    val isDragged by interactions.collectIsDraggedAsState()
    Box(
        modifier
            .fillMaxHeight()
            .width(12.dp)
            .pointerHoverIcon(resizePointerIcon)
            .hoverable(interactions)
            .draggable(
                state = rememberDraggableState { pixels -> onDrag(with(density) { pixels.toDp() }) },
                orientation = Orientation.Horizontal,
                interactionSource = interactions,
                // Без этого первые пиксели движения терялись бы и край отставал бы от курсора
                startDragImmediately = true,
                onDragStarted = { onStart() },
                onDragStopped = { onStop() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Подсветка подсказывает, что край можно взять
        if (isHovered || isDragged) Box(Modifier.fillMaxHeight().width(3.dp).background(MaterialTheme.colorScheme.primary))
    }
}
