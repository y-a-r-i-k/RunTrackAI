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
    val Profile = lineIcon("Profile", "M12 12a4 4 0 1 0 0-8a4 4 0 0 0 0 8zM4.5 20.5c1-4 4-5.5 7.5-5.5s6.5 1.5 7.5 5.5")
    val Add = lineIcon("Add", "M12 5v14M5 12h14")
    val Refresh = lineIcon("Refresh", "M19.5 12a7.5 7.5 0 1 1-2.2-5.3l2.7 2.7M20 4.5v5h-5")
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
