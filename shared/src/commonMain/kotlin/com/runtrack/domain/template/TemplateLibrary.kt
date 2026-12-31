package com.runtrack.domain.template

import kotlinx.serialization.Serializable

/**
 * Все шаблоны, доступные бегуну. Свои отделены от готовых, потому что менять и удалять можно только свои.
 * Признака «мой» в самом шаблоне нет намеренно: его пришлось бы проверять, ведь запрос можно подделать.
 */
@Serializable
data class TemplateLibrary(val builtIn: List<WorkoutTemplate>, val own: List<WorkoutTemplate>) {
    /** null, если такого шаблона нет, например его удалили. */
    fun find(id: String): WorkoutTemplate? = (own + builtIn).find { it.id == id }

    companion object {
        /** Без границы один аккаунт мог бы заполнить всю базу. */
        const val MAX_OWN_TEMPLATES = 100
    }
}
