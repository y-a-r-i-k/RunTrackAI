package com.runtrack.domain.template

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class WorkoutTemplateTest {
    private val walk = TemplateStep("Ходьба", 300, StepUnit.SECONDS)
    private val runs = TemplateStep("Бег", 60, StepUnit.SECONDS, reps = 8, restSec = 90)
    private val template = WorkoutTemplate(
        id = "1",
        title = "Бег и ходьба",
        description = "",
        category = TemplateCategory.RUN_WALK,
        level = TemplateLevel.BEGINNER,
        steps = listOf(walk, runs),
    )

    @Test
    fun totalDurationCountsRestOnlyBetweenReps() {
        assertEquals(300 + 8 * 60 + 7 * 90, template.totalDurationSec())
    }

    @Test
    fun totalDurationIsUnknownWhenStepIsInMeters() {
        val withMeters = template.copy(steps = listOf(walk, TemplateStep("Бег", 200, StepUnit.METERS)))

        assertNull(withMeters.totalDurationSec())
    }

    @Test
    fun filterKeepsChosenLevelAndTemplatesForEveryone() {
        assertEquals(true, template.suits(TemplateLevel.BEGINNER))
        assertEquals(true, template.suits(TemplateLevel.ANY))
        assertEquals(false, template.suits(TemplateLevel.ADVANCED))
        assertEquals(true, template.copy(level = TemplateLevel.ANY).suits(TemplateLevel.ADVANCED))
    }

    @Test
    fun rejectsDangerousOrHugeInput() {
        assertFailsWith<IllegalArgumentException> { template.copy(id = "<script>") }
        assertFailsWith<IllegalArgumentException> { template.copy(title = " ") }
        assertFailsWith<IllegalArgumentException> { template.copy(title = "а".repeat(101)) }
        assertFailsWith<IllegalArgumentException> { template.copy(title = "Бег\u0000") }
        assertFailsWith<IllegalArgumentException> { template.copy(description = "\u001B[31m") }
        assertFailsWith<IllegalArgumentException> { template.copy(steps = emptyList()) }
        assertFailsWith<IllegalArgumentException> { template.copy(steps = List(51) { walk }) }
        assertFailsWith<IllegalArgumentException> { walk.copy(amount = 0) }
        assertFailsWith<IllegalArgumentException> { walk.copy(reps = 101) }
        assertFailsWith<IllegalArgumentException> { walk.copy(restSec = -1) }
        assertFailsWith<IllegalArgumentException> { walk.copy(hint = "а".repeat(501)) }
    }
}
