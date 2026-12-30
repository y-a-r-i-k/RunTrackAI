package com.runtrack.server.repository

import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.server.auth.UserId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid
import kotlinx.coroutines.runBlocking

class InMemoryTemplateRepositoryTest {
    @Test
    fun followsContract() = runBlocking {
        checkTemplateRepository(InMemoryTemplateRepository(), UserId(Uuid.random()), UserId(Uuid.random()))
    }
}

class PostgresTemplateRepositoryTest : PostgresTest() {
    @Test
    fun followsContract() = runBlocking {
        val storage = newStorage()
        checkTemplateRepository(storage.templates, storage.newUser("anna@example.com"), storage.newUser("boris@example.com"))
    }

    @Test
    fun deletingUserDeletesTemplates() = runBlocking {
        val storage = newStorage()
        val anna = storage.newUser()
        storage.templates.save(anna, template)

        execute("DELETE FROM users")

        assertEquals(emptyList(), storage.templates.findAll(anna))
    }
}

// SQL и HTML в тексте намеренно: они должны сохраниться как обычные буквы
private val template = WorkoutTemplate(
    id = "own-1",
    title = "'; DROP TABLE users CASCADE; --",
    description = "<script>alert(1)</script>",
    category = TemplateCategory.INTERVALS,
    level = TemplateLevel.ADVANCED,
    steps = listOf(
        TemplateStep("Бег", 200, StepUnit.METERS, reps = 8, restSec = 90, hint = "Быстро"),
        TemplateStep("Приседания", 10, StepUnit.TIMES),
        TemplateStep("Ходьба", 300, StepUnit.SECONDS),
    ),
)

/** Один набор проверок на обе реализации: память и база обязаны вести себя одинаково. */
private suspend fun checkTemplateRepository(templates: TemplateRepository, anna: UserId, boris: UserId) {
    val second = template.copy(id = "own-2", title = "Второй")
    assertTrue(templates.save(anna, template))
    assertTrue(templates.save(anna, second))

    // Все поля, порядок шагов и порядок шаблонов сохранились
    assertEquals(listOf(template, second), templates.findAll(anna))
    assertEquals(emptyList(), templates.findAll(boris))

    assertFalse(templates.save(boris, template.copy(title = "Чужой", steps = template.steps.take(1))), "id занят")
    assertFalse(templates.delete(boris, template.id), "чужой шаблон")
    assertEquals(listOf(template, second), templates.findAll(anna))
    assertEquals(emptyList(), templates.findAll(boris))

    // Правка меняет и сам шаблон, и шаги, но не место в списке. Второй шаблон не задет
    val changed = template.copy(title = "Правка", level = TemplateLevel.ANY, steps = template.steps.reversed().take(2))
    assertTrue(templates.save(anna, changed))
    assertEquals(listOf(changed, second), templates.findAll(anna))

    assertTrue(templates.delete(anna, template.id))
    assertFalse(templates.delete(anna, template.id), "уже удалён")
    assertEquals(listOf(second), templates.findAll(anna))
}
