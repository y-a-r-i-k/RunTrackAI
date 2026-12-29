package com.runtrack.server.templates

import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.template.suits
import com.runtrack.server.repository.inMemoryStorage
import com.runtrack.server.serverTest
import com.runtrack.server.signedInBrowser
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

class TemplateRoutesTest {

    @Test
    fun templatesRequireSignIn() = serverTest {
        assertEquals(HttpStatusCode.Unauthorized, client.get("/templates").status)
    }

    @Test
    fun signedInUserGetsBuiltInTemplates() = serverTest {
        val body = signedInBrowser().get("/templates").bodyAsText()

        assertEquals(builtInTemplates, Json.decodeFromString<List<WorkoutTemplate>>(body))
    }

    @Test
    fun ownTemplatesAreVisibleOnlyToOwner() {
        val storage = inMemoryStorage()
        serverTest(storage) {
            val anna = signedInBrowser("anna@example.com")
            val boris = signedInBrowser("boris@example.com")
            val annaId = assertNotNull(storage.accounts.findByEmail("anna@example.com")).user.id
            val own = builtInTemplates.first().copy(id = "own", title = "Моя разминка")
            storage.templates.add(annaId, own)

            fun parse(body: String) = Json.decodeFromString<List<WorkoutTemplate>>(body)
            assertEquals(builtInTemplates + own, parse(anna.get("/templates").bodyAsText()))
            assertEquals(builtInTemplates, parse(boris.get("/templates").bodyAsText()))
        }
    }

    @Test
    fun builtInTemplatesHaveUniqueIdsAndCoverEveryLevel() {
        assertEquals(builtInTemplates.size, builtInTemplates.map { it.id }.toSet().size)
        TemplateLevel.entries.forEach { level ->
            assertTrue(builtInTemplates.count { it.suits(level) } >= 4, "Мало шаблонов: $level")
        }
    }
}
