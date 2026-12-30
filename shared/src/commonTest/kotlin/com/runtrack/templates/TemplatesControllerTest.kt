package com.runtrack.templates

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class TemplatesControllerTest {
    private val templates = listOf(
        template("warm-up", TemplateLevel.ANY),
        template("first-run", TemplateLevel.BEGINNER),
        template("intervals", TemplateLevel.ADVANCED),
    )
    private var reply: GatewayResult<List<WorkoutTemplate>> = GatewayResult.Success(templates)
    private val controller = TemplatesController(
        object : TemplateGateway {
            override suspend fun loadTemplates() = reply
        },
    )

    @Test
    fun filterShowsChosenLevelAndCommonTemplates() = runTest {
        controller.refresh()
        assertEquals(templates, controller.state.value.visibleTemplates)

        controller.chooseLevel(TemplateLevel.BEGINNER)
        assertEquals(listOf("warm-up", "first-run"), controller.state.value.visibleTemplates.map { it.id })
    }

    @Test
    fun opensAndClosesTemplateKeepingFilter() = runTest {
        controller.refresh()
        controller.chooseLevel(TemplateLevel.ADVANCED)

        controller.open(templates.last())
        assertEquals(templates.last(), controller.state.value.opened)

        controller.close()
        assertNull(controller.state.value.opened)
        assertEquals(TemplateLevel.ADVANCED, controller.state.value.level)
    }

    @Test
    fun failedRefreshShowsErrorAndKeepsOldList() = runTest {
        controller.refresh()
        reply = GatewayResult.Failure("нет сети")
        controller.refresh()

        assertNotNull(controller.state.value.error)
        assertEquals(templates, controller.state.value.templates)
        assertEquals(false, controller.state.value.isBusy)
    }

    private fun template(id: String, level: TemplateLevel) = WorkoutTemplate(
        id = id,
        title = id,
        description = "",
        category = TemplateCategory.EASY_RUN,
        level = level,
        steps = listOf(TemplateStep("Бег", 600, StepUnit.SECONDS)),
    )
}
