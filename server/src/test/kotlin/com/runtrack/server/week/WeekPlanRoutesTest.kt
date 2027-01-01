package com.runtrack.server.week

import com.runtrack.domain.week.PlannedWorkout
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
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json

class WeekPlanRoutesTest {
    private val workout = PlannedWorkout("p-1", LocalDate(2026, 12, 31), "easy", "Бег")
    private val json = """{"id":"p-1","date":"2026-12-31","templateId":"easy","title":"Бег"}"""

    @Test
    fun planRequiresSignIn() = serverTest {
        assertEquals(HttpStatusCode.Unauthorized, client.get("/plan?week=2026-12-31").status)
        assertEquals(HttpStatusCode.Unauthorized, client.putJson("/plan/p-1", json).status)
        assertEquals(HttpStatusCode.Unauthorized, client.delete("/plan/p-1").status)
    }

    @Test
    fun everyoneChangesOnlyOwnPlan() = serverTest {
        val anna = signedInBrowser("anna@example.com")
        val boris = signedInBrowser("boris@example.com")

        // Повтор того же запроса не добавляет вторую тренировку
        repeat(2) { assertEquals(HttpStatusCode.OK, anna.putJson("/plan/p-1", json).status) }
        // Тот же id у другого бегуна это другая тренировка
        assertEquals(emptyList(), boris.plan())
        assertEquals(HttpStatusCode.OK, boris.putJson("/plan/p-1", json.replace("Бег", "Чужая")).status)
        assertEquals(HttpStatusCode.NoContent, boris.delete("/plan/p-1").status)
        assertEquals(listOf(workout), anna.plan())

        assertEquals(HttpStatusCode.OK, anna.putJson("/plan/p-1", json.replace("}", ""","isDone":true}""")).status)
        assertEquals(listOf(workout.copy(isDone = true)), anna.plan())

        repeat(2) { assertEquals(HttpStatusCode.NoContent, anna.delete("/plan/p-1").status) }
        assertEquals(emptyList(), anna.plan())
    }

    @Test
    fun returnsWholeWeekForAnyItsDay() = serverTest {
        val anna = signedInBrowser()
        listOf("2026-12-27", "2026-12-28", "2027-01-03", "2027-01-04").forEach { date ->
            anna.putJson("/plan/d-$date", json.replace("p-1", "d-$date").replace("2026-12-31", date))
        }

        listOf("2026-12-28", "2026-12-31", "2027-01-03").forEach { day ->
            assertEquals(listOf("d-2026-12-28", "d-2027-01-03"), anna.plan(day).map { it.id }, day)
        }
    }

    @Test
    fun limitsWorkoutsPerDay() = serverTest {
        val anna = signedInBrowser()
        fun numbered(number: Int) = json.replace("p-1", "p-$number")

        (1..PlannedWorkout.MAX_PER_DAY).forEach { assertEquals(HttpStatusCode.OK, anna.putJson("/plan/p-$it", numbered(it)).status) }
        val extra = anna.putJson("/plan/p-9", numbered(9))
        assertEquals(HttpStatusCode.Conflict, extra.status)
        assertEquals("""{"error":{"type":"too_many_planned"}}""", extra.bodyAsText())

        // Заполненный день не мешает отметить тренировку и занять другой день
        assertEquals(HttpStatusCode.OK, anna.putJson("/plan/p-1", json.replace("}", ""","isDone":true}""")).status)
        assertEquals(HttpStatusCode.OK, anna.putJson("/plan/p-9", numbered(9).replace("12-31", "12-30")).status)
    }

    @Test
    fun rejectsWrongInput() = serverTest {
        val anna = signedInBrowser()

        listOf(
            "", "{", "[]", "null", "{}",
            json.replace("p-1", "p-2"), json.replace("p-1", "../p"),
            json.replace("2026-12-31", "2026-02-30"), json.replace("2026-12-31", "3000-01-01"), json.replace("2026-12-31", "31.12.2026"),
            json.replace("easy", "'; DROP TABLE users; --"), json.replace("Бег", ""), json.replace("Бег", "б".repeat(101)),
            json.replace("Бег", "\\u0000"), json.replace("}", ""","isDone":"да"}"""), json.replace("}", ""","ownerId":"2"}"""),
        ).forEach { assertEquals(HttpStatusCode.BadRequest, anna.putJson("/plan/p-1", it).status, it) }
        listOf("", "?week=", "?week=2026-13-01", "?week=1969-12-31", "?week=%2B999999999-12-31", "?week=1'--").forEach {
            assertEquals(HttpStatusCode.BadRequest, anna.get("/plan$it").status, it)
        }
        listOf("%00", "1'--", "a".repeat(65)).forEach {
            assertEquals(HttpStatusCode.BadRequest, anna.delete("/plan/$it").status, it)
        }
        assertEquals(emptyList(), anna.plan())
    }

    private suspend fun HttpClient.plan(day: String = "2026-12-31"): List<PlannedWorkout> =
        Json.decodeFromString(get("/plan?week=$day").bodyAsText())
}
