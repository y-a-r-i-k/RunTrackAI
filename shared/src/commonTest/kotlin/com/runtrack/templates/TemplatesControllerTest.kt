package com.runtrack.templates

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

class TemplatesControllerTest {
    private val builtIn = listOf(template("warm-up", TemplateLevel.ANY), template("first-run", TemplateLevel.BEGINNER))
    private val own = listOf(template("own-1", TemplateLevel.ADVANCED), template("own-2", TemplateLevel.BEGINNER))
    private val gateway = FakeGateway(TemplateLibrary(builtIn, own))
    private val controller = TemplatesController(gateway, language = { language })
    private var language = Language.ENGLISH
    private val state get() = controller.state.value

    @Test
    fun languageChangeTranslatesListAndOpenedTemplate() = runTest {
        controller.refresh()
        controller.open(controller.state.value.library.builtIn.first())

        language = Language.RUSSIAN
        controller.onLanguageChange()

        assertEquals("по-русски", controller.state.value.opened?.description)
        assertEquals(controller.state.value.library.builtIn.first(), controller.state.value.opened)
    }

    @Test
    fun filterShowsChosenLevelAndCommonTemplates() = runTest {
        controller.refresh()
        assertEquals(builtIn, state.visibleBuiltIn)
        assertEquals(own, state.visibleOwn)

        controller.chooseLevel(TemplateLevel.ADVANCED)
        assertEquals(listOf("warm-up"), state.visibleBuiltIn.map { it.id })
        assertEquals(listOf("own-1"), state.visibleOwn.map { it.id })
    }

    @Test
    fun opensAndClosesTemplateKeepingFilter() = runTest {
        controller.refresh()
        controller.chooseLevel(TemplateLevel.ADVANCED)

        controller.open(own.first())
        assertEquals(own.first(), state.opened)

        controller.close()
        assertNull(state.opened)
        assertEquals(TemplateLevel.ADVANCED, state.level)
    }

    @Test
    fun failedRefreshShowsErrorAndKeepsOldList() = runTest {
        controller.refresh()
        gateway.failure = GatewayResult.Failure(AppError.NoConnection)
        controller.refresh()

        assertEquals(AppError.NoConnection, state.error)
        assertEquals(own, state.library.own)
        assertFalse(state.isBusy)
    }

    @Test
    fun createsTemplateAndOpensIt() = runTest {
        controller.refresh()
        controller.startNew()
        assertFalse(assertNotNull(state.editor).hasChanges)
        fillForm("Моя пробежка")
        assertTrue(assertNotNull(state.editor).hasChanges)
        controller.save()

        val saved = gateway.saved.single()
        assertEquals("Моя пробежка", saved.title)
        assertEquals(own + saved, state.library.own)
        assertEquals(saved, state.opened)
        assertTrue(state.isOpenedOwn)
        assertNull(state.editor)
    }

    @Test
    fun invalidFormIsNotSent() = runTest {
        controller.startNew()
        controller.save()

        assertNotNull(state.error)
        assertNotNull(state.editor)
        assertEquals(emptyList(), gateway.saved)

        // Как только бегун начал исправлять, старая ошибка уходит
        controller.changeForm { it.withTitle("Бег") }
        assertNull(state.error)
    }

    @Test
    fun failedSaveKeepsFormAndRetryUsesSameId() = runTest {
        controller.startNew()
        fillForm("Моя пробежка")
        val editor = state.editor
        gateway.failure = GatewayResult.Failure(AppError.NoConnection)
        controller.save()

        assertEquals(AppError.NoConnection, state.error)
        assertEquals(editor, state.editor)

        gateway.failure = null
        controller.save()
        // Одинаковый id не даст повтору создать на сервере второй такой же шаблон
        assertEquals(1, gateway.saved.map { it.id }.toSet().size)
        assertEquals(1, state.library.own.size)
    }

    @Test
    fun editedTemplateKeepsIdAndPlace() = runTest {
        controller.refresh()
        controller.open(own.first())
        controller.startEdit()
        controller.changeForm { it.withTitle("Новое имя") }
        controller.save()

        assertEquals(listOf(own.first().copy(title = "Новое имя"), own.last()), state.library.own)
    }

    @Test
    fun builtInTemplateCanOnlyBeCopied() = runTest {
        controller.refresh()
        controller.open(builtIn.first())

        controller.startEdit()
        assertNull(state.editor)
        controller.delete()
        assertEquals(emptyList(), gateway.deleted)

        controller.startCopy()
        controller.save()
        assertNotEquals(builtIn.first().id, gateway.saved.single().id)
        assertEquals(builtIn, state.library.builtIn)
        assertEquals(3, state.library.own.size)
    }

    @Test
    fun deletesOwnTemplateOnlyAfterServerAgrees() = runTest {
        controller.refresh()
        controller.open(own.first())

        gateway.failure = GatewayResult.Failure(AppError.NoConnection)
        controller.delete()
        assertEquals(AppError.NoConnection, state.error)
        assertEquals(own, state.library.own)
        assertEquals(own.first(), state.opened)

        gateway.failure = null
        controller.delete()
        assertEquals(listOf(own.last()), state.library.own)
        assertNull(state.opened)
    }

    @Test
    fun formIsFrozenWhileSaving() = runTest {
        controller.startNew()
        fillForm("Моя пробежка")
        val gate = CompletableDeferred<Unit>()
        gateway.gate = gate
        // UNDISPATCHED: сохранение сразу доходит до запроса и ждёт ответа
        val saving = launch(start = CoroutineStart.UNDISPATCHED) { controller.save() }

        controller.changeForm { it.withTitle("Поздняя правка") }
        controller.closeEditor()
        controller.save()
        assertEquals("Моя пробежка", state.editor?.form?.title)

        gate.complete(Unit)
        saving.join()
        assertEquals("Моя пробежка", gateway.saved.single().title)
    }

    private fun fillForm(title: String) = controller.changeForm { form ->
        form.withTitle(title).changeStep(0) { it.withTitle("Бег").withAmount("20") }
    }

    private class FakeGateway(private val library: TemplateLibrary) : TemplateGateway {
        var failure: GatewayResult.Failure? = null
        var gate: CompletableDeferred<Unit>? = null
        val saved = mutableListOf<WorkoutTemplate>()
        val deleted = mutableListOf<String>()

        override suspend fun loadTemplates(language: Language): GatewayResult<TemplateLibrary> {
            val translated = library.builtIn.map { if (language == Language.RUSSIAN) it.copy(description = "по-русски") else it }
            return failure ?: GatewayResult.Success(library.copy(builtIn = translated))
        }

        override suspend fun save(template: WorkoutTemplate): GatewayResult<WorkoutTemplate> {
            gate?.await()
            saved += template
            return failure ?: GatewayResult.Success(template)
        }

        override suspend fun delete(id: String): GatewayResult<Unit> {
            deleted += id
            return failure ?: GatewayResult.Success(Unit)
        }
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
