package com.runtrack.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Значки приложения. Их мало, поэтому рисуем линиями сами, а не подключаем библиотеку с тысячами чужих. */
internal object AppIcons {
    val Diary = lineIcon("Diary", "M4 6h16M4 12h16M4 18h10")
    val Statistics = lineIcon("Statistics", "M5 20v-8M12 20V5M19 20v-11")
    val Workouts = lineIcon("Workouts", "M12 21a7.5 7.5 0 1 0 0-15a7.5 7.5 0 0 0 0 15zM12 13.5v-4M9.5 3h5")
    val Routes = lineIcon("Routes", "M6 21a2 2 0 1 0 0-4a2 2 0 0 0 0 4zM18 7a2 2 0 1 0 0-4a2 2 0 0 0 0 4zM8 19h7.5a3.5 3.5 0 0 0 0-7h-7a3.5 3.5 0 0 1 0-7h7.5")
    val Community = lineIcon("Community", "M9 11a3.5 3.5 0 1 0 0-7a3.5 3.5 0 0 0 0 7zM2.5 20a6.5 6.5 0 0 1 13 0M16 4.3a3.5 3.5 0 0 1 0 6.4M18.5 14.5a6.5 6.5 0 0 1 3 5.5")
    val Settings = lineIcon("Settings", "M4 7h8M18 7h2M15 10a3 3 0 1 0 0-6a3 3 0 0 0 0 6zM4 17h2M12 17h8M9 20a3 3 0 1 0 0-6a3 3 0 0 0 0 6z")
    val Check = lineIcon("Check", "M5 12.5l4.5 4.5l9.5-10")
    val Add = lineIcon("Add", "M12 5v14M5 12h14")
    val Remove = lineIcon("Remove", "M5 12h14")
    val Search = lineIcon("Search", "M10.5 17a6.5 6.5 0 1 0 0-13a6.5 6.5 0 0 0 0 13zM15.5 15.5l5 5")
    val Refresh = lineIcon("Refresh", "M19.5 12a7.5 7.5 0 1 1-2.2-5.3l2.7 2.7M20 4.5v5h-5")
    val Download = lineIcon("Download", "M12 4v11M7 10.5l5 5l5-5M5 20h14")
    val Previous = lineIcon("Previous", "M15 5l-7 7l7 7")
    val Next = lineIcon("Next", "M9 5l7 7l-7 7")
    val Expand = lineIcon("Expand", "M5 9l7 7l7-7")
    val More = lineIcon("More", "M12 5h.01M12 12h.01M12 19h.01")
    val Send = lineIcon("Send", "M4 12l16-8l-6 16l-3-6.5zM11 13.5l9-9.5")
    val Back = lineIcon("Back", "M20 12h-15M11 6l-6 6l6 6")
}

/** [path] записан как в SVG, на поле 24 на 24. Цвет подставит Icon, чёрный здесь только для формы. */
private fun lineIcon(name: String, path: String): ImageVector =
    ImageVector.Builder(name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(
            pathData = addPathNodes(path),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
        .build()
