package com.runtrack.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.domain.model.GeoPoint
import com.runtrack.domain.model.Route
import kotlin.math.log2
import kotlin.math.roundToInt

// Готовой карты для Compose сразу под Android и Web нет, а нам нужно немного: картинки, линия и точка. Поэтому рисуем сами

/** Карта с маршрутом. Её можно двигать и приближать, а нажатие выбирает старт. */
@Composable
internal fun RouteMap(route: Route?, start: GeoPoint?, onPick: (GeoPoint) -> Unit, modifier: Modifier = Modifier) {
    val tiles = rememberMapTiles()
    var view by remember { mutableStateOf(MapView()) }
    // Обработчик касаний запускается один раз, а вызывать он должен всегда свежую функцию
    val currentOnPick by rememberUpdatedState(onPick)
    val colors = MaterialTheme.colorScheme
    // Картинки карты светлые и в тёмной теме, поэтому для линии берём тот цвет, что темнее
    val routeColor = listOf(colors.primary, colors.onPrimary).minBy { it.luminance() }

    BoxWithConstraints(modifier.clipToBounds().background(colors.surfaceVariant)) {
        val width = maxWidth.value.toDouble()
        val height = maxHeight.value.toDouble()

        LaunchedEffect(route) { if (route != null) view = MapView.fit(route.points, width, height) }
        LaunchedEffect(start) {
            // Точку на уже приближённой карте выбрали нажатием, она и так видна. Найденную по адресу нужно показать
            if (start != null && route == null) {
                view = MapView(start.toWorld(), view.zoom.coerceAtLeast(MapView.STREET_ZOOM))
            }
        }
        val visible = view.visibleTiles(width, height)
        LaunchedEffect(visible) { tiles.load(visible) }

        Canvas(
            Modifier.fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val fromCenter = centroid - Offset(size.width / 2f, size.height / 2f)
                        view = view.pan(pan.x.toDp().value.toDouble(), pan.y.toDp().value.toDouble())
                            .zoomBy(log2(zoom.toDouble()), fromCenter.x.toDp().value.toDouble(), fromCenter.y.toDp().value.toDouble())
                    }
                }
                .pointerInput(Unit) {
                    // Колесо мыши в браузере
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type != PointerEventType.Scroll) continue
                            val change = event.changes.first()
                            val fromCenter = change.position - Offset(size.width / 2f, size.height / 2f)
                            view = view.zoomBy(
                                if (change.scrollDelta.y < 0) 0.5 else -0.5,
                                fromCenter.x.toDp().value.toDouble(),
                                fromCenter.y.toDp().value.toDouble(),
                            )
                            change.consume()
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val dx = (tap.x - size.width / 2f).toDp().value.toDouble()
                        val dy = (tap.y - size.height / 2f).toDp().value.toDouble()
                        // Точка под пальцем оказалась бы в центре, если сдвинуть карту в обратную сторону
                        currentOnPick(view.pan(-dx, -dy).center.toGeoPoint())
                    }
                },
        ) {
            drawTiles(view, visible, tiles)
            if (route != null) drawRoute(view, route, routeColor)
            if (start != null) {
                val center = position(view, start.toWorld())
                drawCircle(Color.White, radius = 10.dp.toPx(), center = center)
                drawCircle(routeColor, radius = 7.dp.toPx(), center = center)
            }
        }

        Column(Modifier.align(Alignment.TopEnd).padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FilledTonalIconButton(onClick = { view = view.zoomBy(1.0) }) { Icon(AppIcons.Add, contentDescription = strings.zoomIn) }
            FilledTonalIconButton(onClick = { view = view.zoomBy(-1.0) }) { Icon(AppIcons.Remove, contentDescription = strings.zoomOut) }
        }
        Attribution(Modifier.align(Alignment.BottomEnd))
    }
}

/** Условие, на котором OpenStreetMap и OpenRouteService дают карту и маршруты бесплатно. Поэтому не переводим и не прячем. */
@Composable
private fun Attribution(modifier: Modifier) {
    val uriHandler = LocalUriHandler.current
    Text(
        "© openrouteservice.org by HeiGIT | © OpenStreetMap contributors",
        modifier
            .background(Color.White.copy(alpha = 0.8f))
            .clickable { uriHandler.openUri("https://www.openstreetmap.org/copyright") }
            .padding(horizontal = 6.dp, vertical = 2.dp),
        color = Color.Black,
        style = MaterialTheme.typography.labelSmall,
    )
}

/** Где на экране находится точка карты. */
private fun DrawScope.position(view: MapView, point: WorldPoint): Offset {
    val scale = view.worldSize * density
    return Offset(
        (size.width / 2 + (point.x - view.center.x) * scale).toFloat(),
        (size.height / 2 + (point.y - view.center.y) * scale).toFloat(),
    )
}

private fun DrawScope.drawTiles(view: MapView, visible: List<Tile>, tiles: MapTiles) {
    val perSide = (1 shl view.tileZoom).toDouble()
    visible.forEach { tile ->
        val image = tiles[tile] ?: return@forEach
        val from = position(view, WorldPoint(tile.x / perSide, tile.y / perSide))
        val to = position(view, WorldPoint((tile.x + 1) / perSide, (tile.y + 1) / perSide))
        // Округляем края, а не размер: тогда между соседними картинками не появится щель
        val topLeft = IntOffset(from.x.roundToInt(), from.y.roundToInt())
        drawImage(image, dstOffset = topLeft, dstSize = IntSize(to.x.roundToInt() - topLeft.x, to.y.roundToInt() - topLeft.y))
    }
}

private fun DrawScope.drawRoute(view: MapView, route: Route, color: Color) {
    val path = Path()
    route.points.forEachIndexed { index, point ->
        val offset = position(view, point.toWorld())
        if (index == 0) path.moveTo(offset.x, offset.y) else path.lineTo(offset.x, offset.y)
    }
    // Белая кайма отделяет линию от дорог похожего цвета
    drawPath(path, Color.White, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, color, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}
