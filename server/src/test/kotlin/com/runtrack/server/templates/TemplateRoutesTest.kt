package com.runtrack.server.templates

import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.domain.template.suits
import com.runtrack.i18n.Language
import com.runtrack.server.DEFAULT_WEB_ORIGIN
import com.runtrack.server.putJson
import com.runtrack.server.serverTest
import com.runtrack.server.signedInBrowser
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.options
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

class TemplateRoutesTest {
    private val builtIns = builtInTemplates(Language.DEFAULT)
    private val own = builtIns.first().copy(id = "own", title = "Моя разминка")

    @Test
    fun templatesRequireSignIn() = serverTest {
        assertEquals(HttpStatusCode.Unauthorized, client.get("/templates").status)
        assertEquals(HttpStatusCode.Unauthorized, client.save(own).status)
        assertEquals(HttpStatusCode.Unauthorized, client.delete("/templates/own").status)
    }

    @Test
    fun ownerCreatesChangesAndDeletesTemplate() = serverTest {
        val anna = signedInBrowser()
        assertEquals(TemplateLibrary(builtIns, own = emptyList()), anna.library())

        // Повтор того же запроса не создаёт второй шаблон
        repeat(2) { assertEquals(HttpStatusCode.OK, anna.save(own).status) }
        assertEquals(listOf(own), anna.library().own)

        val changed = own.copy(title = "Новая", steps = own.steps.take(1))
        assertEquals(changed, Json.decodeFromString(anna.save(changed).bodyAsText()))
        assertEquals(listOf(changed), anna.library().own)

        assertEquals(HttpStatusCode.NoContent, anna.delete("/templates/own").status)
        assertEquals(HttpStatusCode.NotFound, anna.delete("/templates/own").status)
        assertEquals(TemplateLibrary(builtIns, own = emptyList()), anna.library())
    }

    @Test
    fun strangerCannotSeeChangeOrDeleteTemplate() = serverTest {
        val anna = signedInBrowser("anna@example.com")
        val boris = signedInBrowser("boris@example.com")
        anna.save(own)

        assertEquals(emptyList(), boris.library().own)
        assertEquals(HttpStatusCode.Conflict, boris.save(own.copy(title = "Взломано")).status)
        assertEquals(HttpStatusCode.NotFound, boris.delete("/templates/own").status)
        assertEquals(listOf(own), anna.library().own)
    }

    @Test
    fun builtInTemplateCannotBeChangedOrDeleted() = serverTest {
        val anna = signedInBrowser()
        val builtIn = builtIns.first()

        assertEquals(HttpStatusCode.Conflict, anna.save(builtIn.copy(title = "Взломано")).status)
        assertEquals(HttpStatusCode.NotFound, anna.delete("/templates/${builtIn.id}").status)
        assertEquals(TemplateLibrary(builtIns, own = emptyList()), anna.library())
    }

    @Test
    fun numberOfOwnTemplatesIsLimited() = serverTest {
        val anna = signedInBrowser()
        repeat(TemplateLibrary.MAX_OWN_TEMPLATES) {
            assertEquals(HttpStatusCode.OK, anna.save(own.copy(id = "own-$it")).status)
        }

        assertEquals(HttpStatusCode.Conflict, anna.save(own.copy(id = "extra")).status)
        // Менять уже созданные можно и на границе
        assertEquals(HttpStatusCode.OK, anna.save(own.copy(id = "own-0", title = "Правка")).status)
    }

    @Test
    fun largestAllowedTemplateFitsBodyLimit() = serverTest {
        // «動» занимает в UTF-8 три байта: больше на один символ не бывает
        val step = TemplateStep("動".repeat(100), 100_000, StepUnit.SECONDS, 100, 3_600, "動".repeat(500))
        val largest = own.copy(title = "動".repeat(100), description = "動".repeat(500), steps = List(50) { step })
        val anna = signedInBrowser()

        assertEquals(HttpStatusCode.OK, anna.save(largest).status)
        assertEquals(listOf(largest), anna.library().own)
        assertEquals(HttpStatusCode.PayloadTooLarge, anna.putJson("/templates/own", " ".repeat(200_000)).status)
    }

    @Test
    fun rejectsWrongIds() = serverTest {
        val anna = signedInBrowser()

        assertEquals(HttpStatusCode.BadRequest, anna.putJson("/templates/other", Json.encodeToString(own)).status)
        listOf("%00", "%3Cscript%3E", "1'--", "a".repeat(65)).forEach {
            assertEquals(HttpStatusCode.NotFound, anna.delete("/templates/$it").status, it)
        }
    }

    // Браузер сначала спрашивает разрешение отдельным запросом. Без него кнопки «Сохранить» и «Удалить» в Web не работали бы
    @Test
    fun browserMayChangeAndDeleteOnlyFromOurPage() = serverTest {
        listOf("PUT", "DELETE").forEach { method ->
            suspend fun ask(origin: String) = client.options("/templates/own") {
                header(HttpHeaders.Origin, origin)
                header(HttpHeaders.AccessControlRequestMethod, method)
                header(HttpHeaders.AccessControlRequestHeaders, "content-type")
            }.status
            assertEquals(HttpStatusCode.OK, ask(DEFAULT_WEB_ORIGIN), method)
            assertNotEquals(HttpStatusCode.OK, ask("https://evil.example"), method)
        }
    }

    @Test
    fun builtInTemplatesComeInRequestedLanguage() = serverTest {
        val anna = signedInBrowser()
        suspend fun titles(query: String) = Json.decodeFromString<TemplateLibrary>(anna.get("/templates$query").bodyAsText()).builtIn.map { it.title }

        assertEquals(builtInTemplates(Language.RUSSIAN).map { it.title }, titles("?language=ru"))
        // Неизвестный язык не ошибка: покажем английский
        listOf("", "?language=ja", "?language=%3Cscript%3E").forEach { assertEquals(builtIns.map { it.title }, titles(it), it) }
    }

    /** Заодно проверяет длину и символы: каждый шаблон проходит проверку модели. */
    @Test
    fun translationChangesOnlyWords() {
        Language.entries.forEach { language ->
            val translated = builtInTemplates(language)
            assertEquals(builtIns.map { it.id to it.level }, translated.map { it.id to it.level }, language.code)
            assertEquals(
                builtIns.flatMap { it.steps }.map { it.copy(title = "-", hint = "") },
                translated.flatMap { it.steps }.map { it.copy(title = "-", hint = "") },
                language.code,
            )
            assertEquals(builtIns.size, translated.map { it.title }.toSet().size, language.code)
        }
    }

    @Test
    fun builtInTemplatesHaveUniqueIdsAndCoverEveryLevel() {
        assertEquals(builtIns.size, builtIns.map { it.id }.toSet().size)
        TemplateLevel.entries.forEach { level ->
            assertTrue(builtIns.count { it.suits(level) } >= 4, "Мало шаблонов: $level")
        }
    }

    private suspend fun HttpClient.library(): TemplateLibrary = Json.decodeFromString(get("/templates").bodyAsText())

    private suspend fun HttpClient.save(template: WorkoutTemplate): HttpResponse =
        putJson("/templates/${template.id}", Json.encodeToString(template))
}
