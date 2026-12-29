package com.runtrack.templates

import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.error.AppError
import com.runtrack.error.StepProblem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals

class TemplateFormTest {
    private val template = WorkoutTemplate(
        id = "own-1",
        title = "Интервалы",
        description = "По четвергам\nна стадионе",
        category = TemplateCategory.INTERVALS,
        level = TemplateLevel.INTERMEDIATE,
        steps = listOf(
            TemplateStep("Лёгкий бег", 605, StepUnit.SECONDS, hint = "Спокойно"),
            TemplateStep("Быстро", 400, StepUnit.METERS, reps = 6, restSec = 90),
            TemplateStep("Приседания", 10, StepUnit.TIMES, reps = 2),
            TemplateStep("Очень долго", TemplateStep.MAX_AMOUNT, StepUnit.SECONDS),
        ),
    )
    private val step = StepForm(key = 0, title = "Бег", amount = "5")

    @Test
    fun editingWithoutChangesKeepsTemplate() {
        assertEquals(FormResult.Valid(template), TemplateForm.edit(template).check())
    }

    @Test
    fun copyDiffersOnlyInId() {
        val copy = assertIs<FormResult.Valid<WorkoutTemplate>>(TemplateForm.copyOf(template).check()).value

        assertNotEquals(template.id, copy.id)
        assertEquals(template, copy.copy(id = template.id))
    }

    @Test
    fun readsTimeAsMinutesAndSeconds() {
        mapOf("1:30" to 90, "5" to 300, "0:05" to 5, " 90:00 " to 5_400).forEach { (text, seconds) ->
            assertEquals(seconds, valid(step.withAmount(text)).amount, text)
        }
        listOf("", "0", "0:00", "1:60", "1:5", "1:", ":30", "-1", "1.30", "1:30:00", "пять", "٥", "1667", "9999999")
            .forEach { assertIs<FormResult.Invalid>(step.withAmount(it).check(number = 1), it) }
    }

    @Test
    fun checksNumbers() {
        val meters = step.withUnit(StepUnit.METERS)
        assertEquals(100_000, valid(meters.withAmount("100000")).amount)
        listOf("", "0", "-5", "1.5", "1e3", "1:30", "100001").forEach {
            assertIs<FormResult.Invalid>(meters.withAmount(it).check(number = 1), it)
        }
        assertEquals(100, valid(step.withReps("100")).reps)
        listOf("", "0", "101", "-1", "два").forEach { assertIs<FormResult.Invalid>(step.withReps(it).check(number = 1), it) }
    }

    @Test
    fun checksRestOnlyBetweenReps() {
        val series = step.withReps("8")
        assertEquals(90, valid(series.withRest("1:30")).restSec)
        assertEquals(0, valid(series.withRest("")).restSec)
        assertEquals(3_600, valid(series.withRest("60")).restSec)
        listOf("60:01", "-1", "минута").forEach { assertIs<FormResult.Invalid>(series.withRest(it).check(number = 1), it) }

        // Поле отдыха при одном повторе скрыто, поэтому его содержимое не должно ни мешать, ни сохраняться
        assertEquals(0, valid(step.withRest("минута")).restSec)
    }

    @Test
    fun namesStepWithProblem() {
        val form = TemplateForm.edit(template).changeStep(1) { it.withTitle(" ") }

        assertEquals(FormResult.Invalid(AppError.WrongTemplateStep(2, StepProblem.NO_TITLE)), form.check())
        assertIs<FormResult.Invalid>(TemplateForm.edit(template).withTitle("  ").check())
        assertIs<FormResult.Invalid>(TemplateForm.empty().check())
    }

    @Test
    fun anyPastedTextFitsModel() {
        val nasty = listOf(
            "\u0000\u001B[31m\tБег\r\n\u007F", "a".repeat(10_000), "😀".repeat(1_000), "a" + "😀".repeat(1_000),
            "<script>alert(1)</script>", "'; DROP TABLE users; --",
        )
        nasty.forEach { text ->
            val form = TemplateForm.empty().withTitle(text).withDescription(text)
                .changeStep(0) { it.withTitle(text).withHint(text).withAmount("5") }
            val result = assertIs<FormResult.Valid<WorkoutTemplate>>(form.check(), text.take(30)).value
            // Половина эмодзи превратилась бы на сервере в знак вопроса
            listOf(result.title, result.description, result.steps.single().hint).forEach {
                assertEquals(it, it.encodeToByteArray().decodeToString())
            }
        }
    }

    @Test
    fun movesAddsAndRemovesSteps() {
        val form = TemplateForm.edit(template)
        fun TemplateForm.keys() = steps.map { it.key }

        assertEquals(listOf(1, 0, 2, 3), form.moveStep(key = 1, offset = -1).keys())
        assertEquals(listOf(0, 2, 1, 3), form.moveStep(key = 1, offset = 1).keys())
        assertEquals(form, form.moveStep(key = 0, offset = -1))
        assertEquals(form, form.moveStep(key = 3, offset = 1))
        assertEquals(form, form.moveStep(key = 42, offset = 1))

        assertEquals(listOf(0, 2, 3), form.removeStep(1).keys())
        assertEquals(listOf(0, 2, 3, 4), form.removeStep(1).addStep().keys())

        val single = TemplateForm.empty()
        assertEquals(single, single.removeStep(0))
        val full = (1..100).fold(single) { current, _ -> current.addStep() }
        assertEquals(WorkoutTemplate.MAX_STEPS, full.steps.size)
    }

    @Test
    fun changingUnitClearsAmount() {
        assertEquals("", step.withUnit(StepUnit.METERS).amount)
        assertEquals(step, step.withUnit(step.unit))
    }

    private fun valid(form: StepForm): TemplateStep = assertIs<FormResult.Valid<TemplateStep>>(form.check(number = 1)).value
}
