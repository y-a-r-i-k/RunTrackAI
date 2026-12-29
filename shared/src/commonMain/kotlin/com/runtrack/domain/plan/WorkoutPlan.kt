package com.runtrack.domain.plan

import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.template.isCleanText
import kotlinx.serialization.Serializable

/**
 * План, с которым сравнивают результат. Хранится вместе с тренировкой копией, а не ссылкой на шаблон:
 * шаблон позже могут изменить или удалить, а старое сравнение меняться не должно.
 */
@Serializable
data class WorkoutPlan(val title: String, val series: List<PlannedSeries>) {
    init {
        require(title.isNotBlank() && title.length <= WorkoutTemplate.MAX_TITLE_LENGTH) { "Неверное название плана" }
        require(title.isCleanText()) { "В названии плана есть недопустимые символы" }
        require(series.size in 1..WorkoutTemplate.MAX_STEPS) { "Серий в плане должно быть от 1 до ${WorkoutTemplate.MAX_STEPS}" }
    }
}

/** «8 × 200 м, отдых 1:30». Времени здесь нет: шаблон его не задаёт. */
@Serializable
data class PlannedSeries(val reps: Int, val distanceMeters: Int, val restSec: Int = 0) {
    init {
        require(reps in 1..TemplateStep.MAX_REPS) { "Повторов в плане должно быть от 1 до ${TemplateStep.MAX_REPS}" }
        require(distanceMeters in 1..TemplateStep.MAX_AMOUNT) { "Неверная длина отрезка в плане" }
        require(restSec in 0..TemplateStep.MAX_REST_SEC) { "Неверный отдых в плане" }
    }
}

/**
 * Отрезки шаблона, которые можно сравнить с результатом. null, если таких нет.
 *
 * Берём только шаги в метрах: у шага «1 минута бега» неизвестна дистанция, а без неё нет ни темпа, ни записи в дневнике.
 * Если в шаблоне есть повторы, одиночные шаги считаем разминкой и заминкой.
 */
fun WorkoutTemplate.toPlan(): WorkoutPlan? {
    if (category == TemplateCategory.WARM_UP || category == TemplateCategory.COOL_DOWN) return null
    val inMeters = steps.filter { it.unit == StepUnit.METERS }
    val main = inMeters.filter { it.reps > 1 }.ifEmpty { inMeters }
    if (main.isEmpty()) return null
    return WorkoutPlan(title, main.map { PlannedSeries(it.reps, it.amount, it.restSec) })
}
