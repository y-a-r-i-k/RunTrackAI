package com.runtrack.templates

import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.template.suits
import com.runtrack.error.AppError

/** Всё, что видно в разделе «Тренировки». */
data class TemplatesState(
    val library: TemplateLibrary = TemplateLibrary(builtIn = emptyList(), own = emptyList()),
    /** Выбранный в фильтре уровень. ANY значит «показать все». */
    val level: TemplateLevel = TemplateLevel.ANY,
    /** Открытый шаблон. null, если показываем список. */
    val opened: WorkoutTemplate? = null,
    /** Открытая форма. null, если сейчас ничего не создают и не меняют. */
    val editor: TemplateEditor? = null,
    val error: AppError? = null,
    val isBusy: Boolean = false,
) {
    // Вычисляем, а не храним: так список не может разойтись с фильтром
    val visibleOwn: List<WorkoutTemplate> get() = library.own.filter { it.suits(level) }
    val visibleBuiltIn: List<WorkoutTemplate> get() = library.builtIn.filter { it.suits(level) }

    /** Менять и удалять можно только свой шаблон. */
    val isOpenedOwn: Boolean get() = library.own.any { it.id == opened?.id }
}

/** Помнит, с чего начали, чтобы не дать случайно потерять введённое. */
data class TemplateEditor(val isNew: Boolean, val initial: TemplateForm, val form: TemplateForm = initial) {
    val hasChanges: Boolean get() = form != initial
}
