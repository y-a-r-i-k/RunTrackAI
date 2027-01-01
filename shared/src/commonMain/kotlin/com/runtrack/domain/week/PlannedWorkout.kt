package com.runtrack.domain.week

import com.runtrack.domain.model.WORKOUT_YEARS
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.template.isCleanText
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

/**
 * Тренировка, которую бегун поставил на день.
 *
 * Шаги не копируем, их берём из шаблона по [templateId]: пока тренировка впереди, правка шаблона должна быть видна в плане.
 * [title] нужен на случай, когда шаблон удалили: тогда в плане останется хотя бы название.
 */
@Serializable
data class PlannedWorkout(
    val id: String,
    val date: LocalDate,
    val templateId: String,
    val title: String,
    val isDone: Boolean = false,
) {
    // Как и в других моделях: проверка здесь не пропустит неверные данные в обход экрана
    init {
        require(isValidId(id)) { "Недопустимый id тренировки в плане" }
        require(date.year in WORKOUT_YEARS) { "Недопустимая дата в плане" }
        require(WorkoutTemplate.isValidId(templateId)) { "Недопустимый id шаблона" }
        require(title.isNotBlank() && title.length <= WorkoutTemplate.MAX_TITLE_LENGTH) { "Неверное название" }
        require(title.isCleanText()) { "В названии есть недопустимые символы" }
    }

    /**
     * Отметить можно сегодняшнюю или прошедшую. Проверяет экран, а не сервер:
     * сервер не знает часовой пояс бегуна, и «сегодня» у них может отличаться.
     */
    fun canBeDone(today: LocalDate): Boolean = date <= today

    /** На будущий день переезжает уже без отметки: там тренировка ещё не сделана. */
    fun movedTo(day: LocalDate, today: LocalDate): PlannedWorkout = copy(date = day, isDone = isDone && day <= today)

    companion object {
        /** Разминка, бег, заминка и ещё запас. Без границы один аккаунт мог бы заполнить всю базу. */
        const val MAX_PER_DAY = 5

        /** Правила те же, что у id шаблона. */
        fun isValidId(id: String): Boolean = WorkoutTemplate.isValidId(id)
    }
}
