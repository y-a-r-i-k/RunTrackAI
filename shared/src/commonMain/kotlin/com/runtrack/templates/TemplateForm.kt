package com.runtrack.templates

import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.error.AppError
import com.runtrack.error.StepProblem
import kotlin.uuid.Uuid

/**
 * Шаблон, пока его заполняют. Отдельный тип нужен потому, что WorkoutTemplate не бывает неверным,
 * а недописанная форма бывает: пустое название или «1:» вместо «1:30».
 */
data class TemplateForm(
    val id: String,
    val title: String = "",
    val description: String = "",
    val category: TemplateCategory = TemplateCategory.EASY_RUN,
    val level: TemplateLevel = TemplateLevel.ANY,
    val steps: List<StepForm> = listOf(StepForm(key = 0)),
) {
    val canAddStep: Boolean get() = steps.size < WorkoutTemplate.MAX_STEPS

    fun withTitle(text: String) = copy(title = text.cleanLine(WorkoutTemplate.MAX_TITLE_LENGTH))

    fun withDescription(text: String) = copy(description = text.cleanText(WorkoutTemplate.MAX_TEXT_LENGTH))

    fun addStep(): TemplateForm =
        if (canAddStep) copy(steps = steps + StepForm(key = steps.maxOf { it.key } + 1)) else this

    // Шаблон без шагов не бывает, поэтому последний шаг не удаляем
    fun removeStep(key: Int): TemplateForm =
        if (steps.size > 1) copy(steps = steps.filterNot { it.key == key }) else this

    fun changeStep(key: Int, change: (StepForm) -> StepForm): TemplateForm =
        copy(steps = steps.map { if (it.key == key) change(it) else it })

    /** [offset] = -1 поднимает шаг на одно место, 1 опускает. */
    fun moveStep(key: Int, offset: Int): TemplateForm {
        val from = steps.indexOfFirst { it.key == key }
        val to = from + offset
        if (from !in steps.indices || to !in steps.indices) return this
        return copy(steps = steps.toMutableList().apply { add(to, removeAt(from)) })
    }

    /** Проверяет форму и называет первую ошибку. */
    fun check(): FormResult<WorkoutTemplate> {
        if (title.isBlank()) return FormResult.Invalid(AppError.TemplateTitleNeeded)
        val readySteps = steps.mapIndexed { index, step ->
            when (val result = step.check(number = index + 1)) {
                is FormResult.Valid -> result.value
                is FormResult.Invalid -> return result
            }
        }
        return FormResult.Valid(WorkoutTemplate(id, title.trim(), description.trim(), category, level, readySteps))
    }

    companion object {
        fun empty() = TemplateForm(id = newId())

        fun edit(template: WorkoutTemplate) = TemplateForm(
            id = template.id,
            title = template.title,
            description = template.description,
            category = template.category,
            level = template.level,
            steps = template.steps.mapIndexed { index, step -> StepForm.from(key = index, step) },
        )

        /** Новый id делает копию самостоятельной: её правка не затронет исходный шаблон. */
        fun copyOf(template: WorkoutTemplate) = edit(template).copy(id = newId())

        private fun newId() = Uuid.random().toString()
    }
}

/** Числа хранятся текстом, как их ввели: иначе поле нельзя было бы очистить и набрать заново. */
data class StepForm(
    /** Отличает шаги друг от друга, когда их переставляют. На сервер не уходит. */
    val key: Int,
    val title: String = "",
    val unit: StepUnit = StepUnit.SECONDS,
    val amount: String = "",
    val reps: String = "1",
    val rest: String = "",
    val hint: String = "",
) {
    /** Отдых бывает только между повторами. */
    val hasRest: Boolean get() = reps.trim() != "1"

    fun withTitle(text: String) = copy(title = text.cleanLine(WorkoutTemplate.MAX_TITLE_LENGTH))

    fun withHint(text: String) = copy(hint = text.cleanText(WorkoutTemplate.MAX_TEXT_LENGTH))

    // «400» метров и «400» минут совсем разные вещи, поэтому старое число не оставляем
    fun withUnit(newUnit: StepUnit) = if (newUnit == unit) this else copy(unit = newUnit, amount = "")

    fun withAmount(text: String) = copy(amount = text.cleanLine(MAX_NUMBER_LENGTH))

    fun withReps(text: String) = copy(reps = text.cleanLine(MAX_NUMBER_LENGTH))

    fun withRest(text: String) = copy(rest = text.cleanLine(MAX_NUMBER_LENGTH))

    /** [number] место шага в шаблоне, чтобы в ошибке было видно, какой шаг исправить. */
    fun check(number: Int): FormResult<TemplateStep> {
        fun invalid(problem: StepProblem) = FormResult.Invalid(AppError.WrongTemplateStep(number, problem))

        if (title.isBlank()) return invalid(StepProblem.NO_TITLE)

        val readyAmount = if (unit == StepUnit.SECONDS) parseMinutes(amount) else parseNumber(amount)
        if (readyAmount == null || readyAmount !in 1..TemplateStep.MAX_AMOUNT) {
            return invalid(
                when (unit) {
                    StepUnit.SECONDS -> StepProblem.WRONG_DURATION
                    StepUnit.METERS -> StepProblem.WRONG_DISTANCE
                    StepUnit.TIMES -> StepProblem.WRONG_COUNT
                },
            )
        }
        val readyReps = parseNumber(reps)
        if (readyReps == null || readyReps !in 1..TemplateStep.MAX_REPS) {
            return invalid(StepProblem.WRONG_REPS)
        }
        // Пустой отдых значит «без отдыха»
        val readyRest = if (readyReps == 1 || rest.isBlank()) 0 else parseMinutes(rest)
        if (readyRest == null || readyRest > TemplateStep.MAX_REST_SEC) {
            return invalid(StepProblem.WRONG_REST)
        }
        return FormResult.Valid(TemplateStep(title.trim(), readyAmount, unit, readyReps, readyRest, hint.trim()))
    }

    companion object {
        private const val MAX_NUMBER_LENGTH = 7

        fun from(key: Int, step: TemplateStep) = StepForm(
            key = key,
            title = step.title,
            unit = step.unit,
            amount = if (step.unit == StepUnit.SECONDS) formatMinutes(step.amount) else step.amount.toString(),
            reps = step.reps.toString(),
            rest = if (step.restSec > 0) formatMinutes(step.restSec) else "",
            hint = step.hint,
        )
    }
}

sealed interface FormResult<out T> {
    data class Valid<T>(val value: T) : FormResult<T>
    data class Invalid(val reason: AppError) : FormResult<Nothing>
}

private val NUMBER = Regex("[0-9]{1,7}")
private val MINUTES = Regex("([0-9]{1,4})(?::([0-5][0-9]))?")

private fun parseNumber(text: String): Int? = text.trim().takeIf { NUMBER.matches(it) }?.toInt()

/** «1:30» → 90 секунд, «5» → 300: число без двоеточия значит минуты. null, если это не время. */
private fun parseMinutes(text: String): Int? {
    val (minutes, seconds) = MINUTES.matchEntire(text.trim())?.destructured ?: return null
    return minutes.toInt() * 60 + (seconds.toIntOrNull() ?: 0)
}

private fun formatMinutes(totalSec: Int): String = "${totalSec / 60}:${(totalSec % 60).toString().padStart(2, '0')}"

/** Вместе с вставленным текстом приходят табуляции и невидимые символы, а модель их не принимает. */
internal fun String.cleanText(maxLength: Int): String =
    map { if (it.isISOControl() && it != '\n') ' ' else it }.joinToString("").cutTo(maxLength)

internal fun String.cleanLine(maxLength: Int): String = replace('\n', ' ').cleanText(maxLength)

// Эмодзи занимает два символа Char. Если граница пришлась на середину, убираем его целиком
private fun String.cutTo(maxLength: Int): String =
    take(maxLength).let { if (it.lastOrNull()?.isHighSurrogate() == true) it.dropLast(1) else it }
