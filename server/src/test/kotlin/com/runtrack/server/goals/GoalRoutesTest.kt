package com.runtrack.server.goals

import com.runtrack.domain.goal.Goal
import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.server.putJson
import com.runtrack.server.serverTest
import com.runtrack.server.signedInBrowser
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json

class GoalRoutesTest {
    private val week = """{"period":"WEEK","distanceMeters":30000}"""

    @Test
    fun goalsRequireSignIn() = serverTest {
        assertEquals(HttpStatusCode.Unauthorized, client.get("/goals").status)
        assertEquals(HttpStatusCode.Unauthorized, client.putJson("/goals", week).status)
        assertEquals(HttpStatusCode.Unauthorized, client.delete("/goals/WEEK").status)
    }

    @Test
    fun everyoneChangesOnlyOwnGoals() = serverTest {
        val anna = signedInBrowser("anna@example.com")
        val boris = signedInBrowser("boris@example.com")

        // Повтор того же запроса не создаёт вторую цель
        repeat(2) { assertEquals(HttpStatusCode.OK, anna.putJson("/goals", week).status) }
        assertEquals(HttpStatusCode.NoContent, boris.delete("/goals/WEEK").status)
        assertEquals(emptyList(), boris.goals())
        assertEquals(listOf(Goal(GoalPeriod.WEEK, 30_000)), anna.goals())

        repeat(2) { assertEquals(HttpStatusCode.NoContent, anna.delete("/goals/WEEK").status) }
        assertEquals(emptyList(), anna.goals())
    }

    @Test
    fun rejectsWrongGoals() = serverTest {
        val anna = signedInBrowser()

        listOf(
            "", "{", "[]", "null", "{}", """{"period":"WEEK"}""",
            week.replace("30000", "0"), week.replace("30000", "-5"), week.replace("30000", "1000001"),
            week.replace("30000", "1.5"), week.replace("30000", "99999999999"), week.replace("30000", "null"),
            week.replace("WEEK", "YEAR"), week.replace("WEEK", "'; DROP TABLE goals; --"),
            week.replace("}", ""","ownerId":"2"}"""),
        ).forEach { assertEquals(HttpStatusCode.BadRequest, anna.putJson("/goals", it).status, it) }
        listOf("YEAR", "%00", "1'--").forEach {
            assertEquals(HttpStatusCode.BadRequest, anna.delete("/goals/$it").status, it)
        }
        assertEquals(emptyList(), anna.goals())
    }

    private suspend fun HttpClient.goals(): List<Goal> = Json.decodeFromString(get("/goals").bodyAsText())
}
