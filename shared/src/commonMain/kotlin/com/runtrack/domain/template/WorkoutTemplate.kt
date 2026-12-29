package com.runtrack.domain.template

import kotlinx.serialization.Serializable

// Те же безопасные символы, что и в id тренировки
private val TEMPLATE_ID = Regex("[A-Za-z0-9_-]{1,64}")

/**
 * План тренировки, который ещё предстоит выполнить. Этим он отличается от Workout: у того есть дата и результат.
 * Готовые и собственные шаблоны бегуна устроены одинаково, поэтому экрану всё равно, откуда шаблон пришёл.
 */
@Serializable
data class WorkoutTemplate(
    val id: String,
    val title: String,
    val description: String,
    val category: TemplateCategory,
    val level: TemplateLevel,
    val steps: List<TemplateStep>,
) {
    // Свои шаблоны будет присылать пользователь, поэтому границы проверяет сама модель:
    // мимо неё данные не пройдут ни из запроса, ни из базы
    init {
        require(isValidId(id)) { "Недопустимый id шаблона" }
        require(title.isNotBlank() && title.length <= MAX_TITLE_LENGTH) { "Название: от 1 до $MAX_TITLE_LENGTH символов" }
        require(description.length <= MAX_TEXT_LENGTH) { "Описание: не длиннее $MAX_TEXT_LENGTH символов" }
        require(title.isCleanText() && description.isCleanText()) { "В тексте есть недопустимые символы" }
        require(steps.size in 1..MAX_STEPS) { "Шагов должно быть от 1 до $MAX_STEPS" }
    }

    companion object {
        const val MAX_ID_LENGTH = 64
        const val MAX_TITLE_LENGTH = 100
        const val MAX_TEXT_LENGTH = 500
        const val MAX_STEPS = 50

        /** Нужна отдельно от модели: при удалении приходит один id, без самого шаблона. */
        fun isValidId(id: String): Boolean = TEMPLATE_ID.matches(id)
    }
}

/**
 * Один шаг плана. «8 раз по 1 минуте бега, между ними 1,5 минуты ходьбы» — это один шаг:
 * reps = 8, amount = 60, unit = SECONDS, restSec = 90.
 */
@Serializable
data class TemplateStep(
    val title: String,
    val amount: Int,
    val unit: StepUnit,
    val reps: Int = 1,
    val restSec: Int = 0,
    /** Подсказка, как выполнять. Пустая, если всё понятно из названия. */
    val hint: String = "",
) {
    init {
        require(title.isNotBlank() && title.length <= WorkoutTemplate.MAX_TITLE_LENGTH) { "Неверное название шага" }
        require(hint.length <= WorkoutTemplate.MAX_TEXT_LENGTH) { "Подсказка слишком длинная" }
        require(title.isCleanText() && hint.isCleanText()) { "В тексте есть недопустимые символы" }
        require(amount in 1..MAX_AMOUNT) { "Объём шага: от 1 до $MAX_AMOUNT" }
        require(reps in 1..MAX_REPS) { "Повторов должно быть от 1 до $MAX_REPS" }
        require(restSec in 0..MAX_REST_SEC) { "Отдых: от 0 до $MAX_REST_SEC секунд" }
    }

    companion object {
        /** Хватает и на 100 км в метрах, и на сутки бега в секундах. */
        const val MAX_AMOUNT = 100_000
        const val MAX_REPS = 100
        const val MAX_REST_SEC = 3_600
    }
}

/** В чём измеряется шаг: время, расстояние или число движений в упражнении. */
enum class StepUnit { SECONDS, METERS, TIMES }

enum class TemplateCategory { WARM_UP, COOL_DOWN, RUN_WALK, EASY_RUN, INTERVALS, TEMPO }

/** ANY подходит всем: разминка и заминка нужны на любом уровне. */
enum class TemplateLevel { ANY, BEGINNER, INTERMEDIATE, ADVANCED }

fun WorkoutTemplate.suits(chosen: TemplateLevel): Boolean =
    chosen == TemplateLevel.ANY || level == TemplateLevel.ANY || level == chosen

/**
 * Время тренировки, если каждый шаг задан временем. Иначе null: сколько займут «200 метров»
 * или «10 махов», зависит от бегуна, а придумывать числа мы не хотим.
 */
fun WorkoutTemplate.totalDurationSec(): Int? =
    if (steps.all { it.unit == StepUnit.SECONDS }) {
        // После последнего повтора отдыха нет: дальше идёт следующий шаг
        steps.sumOf { it.reps * it.amount + (it.reps - 1) * it.restSec }
    } else {
        null
    }

// Управляющие символы невидимы на экране, а нулевой символ PostgreSQL вообще не принимает
internal fun String.isCleanText(): Boolean = none { it.isISOControl() && it != '\n' }
