package com.runtrack.app

import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.template.totalDurationSec

internal fun TemplateLevel.title(): String = when (this) {
    TemplateLevel.ANY -> "Для всех"
    TemplateLevel.BEGINNER -> "Начинающий"
    TemplateLevel.INTERMEDIATE -> "Средний"
    TemplateLevel.ADVANCED -> "Опытный"
}

internal fun TemplateCategory.title(): String = when (this) {
    TemplateCategory.WARM_UP -> "Разминка"
    TemplateCategory.COOL_DOWN -> "Заминка"
    TemplateCategory.RUN_WALK -> "Бег и ходьба"
    TemplateCategory.EASY_RUN -> "Лёгкий бег"
    TemplateCategory.INTERVALS -> "Интервалы"
    TemplateCategory.TEMPO -> "Темповая"
}

internal fun StepUnit.title(): String = when (this) {
    StepUnit.SECONDS -> "Время"
    StepUnit.METERS -> "Расстояние"
    StepUnit.TIMES -> "Число движений"
}

internal fun StepUnit.amountLabel(): String = when (this) {
    StepUnit.SECONDS -> "Минуты:секунды"
    StepUnit.METERS -> "Метры"
    StepUnit.TIMES -> "Сколько раз"
}

/** «Бег и ходьба · Начинающий · 28:30». */
internal fun WorkoutTemplate.summary(): String =
    listOfNotNull(category.title(), level.title(), totalDurationSec()?.let { "всего ${formatDuration(it)}" })
        .joinToString(" · ")

/** «8 × 1:00, отдых 1:30». */
internal fun TemplateStep.describe(): String {
    val amountText = when (unit) {
        StepUnit.SECONDS -> "${formatDuration(amount)} мин"
        StepUnit.METERS -> "$amount м"
        StepUnit.TIMES -> "$amount раз"
    }
    val series = if (reps > 1) "$reps × " else ""
    val rest = if (restSec > 0) ", отдых ${formatDuration(restSec)}" else ""
    return "$series$amountText$rest"
}
