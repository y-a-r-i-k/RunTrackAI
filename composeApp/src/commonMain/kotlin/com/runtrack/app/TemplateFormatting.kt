package com.runtrack.app

import com.runtrack.app.i18n.Strings
import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.template.totalDurationSec

/** «Бег и ходьба · Начинающий · всего 28:30». */
internal fun Strings.summary(template: WorkoutTemplate): String = listOfNotNull(
    category(template.category),
    level(template.level),
    template.totalDurationSec()?.let { total(formatDuration(it)) },
).joinToString(" · ")

/** «8 × 1:00 мин, отдых 1:30». */
internal fun Strings.describe(step: TemplateStep): String {
    val amount = when (step.unit) {
        StepUnit.SECONDS -> "${formatDuration(step.amount)} $minutes"
        StepUnit.METERS -> "${step.amount} $meters"
        StepUnit.TIMES -> times(step.amount)
    }
    val series = if (step.reps > 1) "${step.reps} × " else ""
    return "$series$amount${restPart(step.restSec)}"
}
