package com.runtrack.templates

import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.template.suits

/** Всё, что видно в разделе «Тренировки». */
data class TemplatesState(
    val templates: List<WorkoutTemplate> = emptyList(),
    /** Выбранный в фильтре уровень. ANY значит «показать все». */
    val level: TemplateLevel = TemplateLevel.ANY,
    /** Открытый шаблон. null, если показываем список. */
    val opened: WorkoutTemplate? = null,
    val error: String? = null,
    val isBusy: Boolean = false,
) {
    // Вычисляем, а не храним: так список не может разойтись с фильтром
    val visibleTemplates: List<WorkoutTemplate>
        get() = templates.filter { it.suits(level) }
}
