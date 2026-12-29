package com.runtrack.server.repository

import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.plan.PlannedSeries
import com.runtrack.domain.plan.WorkoutPlan
import com.runtrack.server.browser
import com.runtrack.server.postJson
import com.runtrack.server.serverTest
import com.runtrack.server.signedInBrowser
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.flywaydb.core.Flyway

class PostgresWorkoutRepositoryTest : PostgresTest() {

    private val intervals = Workout(
        id = "intervals",
        date = LocalDate(2026, 12, 20),
        type = WorkoutType.INTERVALS,
        distanceMeters = 2200,
        durationSec = 1000,
        segments = listOf(Segment(6, 200, 28, 29, 120), Segment(3, 1000, 210, 215, repTimesSec = listOf(215, 210, 212))),
        feeling = 4,
        plan = WorkoutPlan("План 'с кавычкой'", listOf(PlannedSeries(8, 200, 90), PlannedSeries(3, 1000))),
    )

    @Test
    fun accountAndWorkoutSurviveServerRestart() {
        val body = """{"id":"1","date":"2026-12-20","type":"EASY","distanceMeters":5000,"durationSec":1500}"""
        serverTest(newStorage()) {
            assertEquals(HttpStatusCode.Created, signedInBrowser().postJson("/workouts", body).status)
        }

        // Второй сервер с новым хранилищем: общего с первым у него только база
        serverTest(newStorage()) {
            val browser = browser()
            browser.postJson("/auth/login", """{"email":"runner@example.com","password":"correct horse"}""")
            assertContains(browser.get("/workouts").bodyAsText(), """"id":"1"""")
        }
    }

    @Test
    fun ownersDoNotSeeOrOverwriteEachOther() = runBlocking {
        val storage = newStorage()
        val anna = storage.newUser("anna@example.com")
        val boris = storage.newUser("boris@example.com")

        assertEquals(true, storage.workouts.save(anna, intervals))
        assertEquals(false, storage.workouts.save(boris, intervals.copy(segments = emptyList(), feeling = 1)))

        assertEquals(listOf(intervals), storage.workouts.findAll(anna))
        assertEquals(emptyList(), storage.workouts.findAll(boris))
    }

    @Test
    fun workoutsSavedBeforeAccountsStayInDatabaseButAreHidden() = runBlocking {
        // База в том виде, в каком она была до аккаунтов: применена только первая миграция
        Flyway.configure().dataSource(postgres.jdbcUrl, postgres.username, postgres.password)
            .target("1").load().migrate()
        execute("INSERT INTO workouts VALUES ('old', '2026-12-28', 'EASY', 5000, 1500, NULL)")

        val storage = newStorage()
        val owner = storage.newUser()

        assertEquals(emptyList(), storage.workouts.findAll(owner))
        assertEquals(false, storage.workouts.save(owner, intervals.copy(id = "old")))
    }

    @Test
    fun workoutsSavedBeforePlansStayReadable() = runBlocking {
        Flyway.configure().dataSource(postgres.jdbcUrl, postgres.username, postgres.password)
            .target("3").load().migrate()
        execute("INSERT INTO users (id, email) VALUES ('00000000-0000-0000-0000-000000000001', 'old@example.com')")
        execute(
            "INSERT INTO workouts (id, date, type, distance_meters, duration_sec, owner_id) " +
                "VALUES ('old', '2026-12-28', 'INTERVALS', 1200, 180, '00000000-0000-0000-0000-000000000001')",
        )
        execute("INSERT INTO workout_segments VALUES ('old', 0, 6, 200, 30, 30, 0)")

        val storage = newStorage()
        val owner = checkNotNull(storage.accounts.findByEmail("old@example.com")).user.id

        val old = storage.workouts.findAll(owner).single()
        assertEquals(listOf(Segment(6, 200, 30, 30)), old.segments)
        assertEquals(null, old.plan)
    }

    @Test
    fun keepsAllFieldsAndSegmentOrder() = runBlocking {
        val storage = newStorage()
        val repository = storage.workouts
        val owner = storage.newUser()

        repository.save(owner, intervals)

        assertEquals(listOf(intervals), repository.findAll(owner))
    }

    @Test
    fun savingSameIdReplacesWorkout() = runBlocking {
        val storage = newStorage()
        val repository = storage.workouts
        val owner = storage.newUser()
        val corrected = intervals.copy(segments = intervals.segments.take(1), distanceMeters = 1200, feeling = null, plan = null)

        repository.save(owner, intervals)
        repository.save(owner, corrected)

        assertEquals(listOf(corrected), repository.findAll(owner))
    }

    @Test
    fun deletesOnlyOwnWorkoutWithItsSegments() = runBlocking {
        val storage = newStorage()
        val anna = storage.newUser("anna@example.com")
        val boris = storage.newUser("boris@example.com")
        val other = intervals.copy(id = "other")
        storage.workouts.save(anna, intervals)
        storage.workouts.save(anna, other)

        assertEquals(false, storage.workouts.delete(boris, intervals.id))
        assertEquals(true, storage.workouts.delete(anna, intervals.id))
        assertEquals(false, storage.workouts.delete(anna, intervals.id))
        assertEquals(listOf(other), storage.workouts.findAll(anna))

        // Тот же id можно сохранить снова: от старых отрезков ничего не осталось
        val empty = intervals.copy(segments = emptyList(), plan = null)
        storage.workouts.save(anna, empty)
        assertEquals(empty, storage.workouts.findAll(anna).first { it.id == intervals.id })
    }

    @Test
    fun newestWorkoutsComeFirst() = runBlocking {
        val storage = newStorage()
        val repository = storage.workouts
        val owner = storage.newUser()
        val today = LocalDate(2026, 12, 28)

        repository.save(owner, intervals.copy(id = "morning", date = today))
        repository.save(owner, intervals.copy(id = "evening", date = today))
        repository.save(owner, intervals.copy(id = "last-week", date = LocalDate(2026, 12, 21)))

        assertEquals(listOf("evening", "morning", "last-week"), repository.findAll(owner).map { it.id })
    }

    @Test
    fun failedSaveLeavesNoHalfSavedWorkout() = runBlocking {
        val storage = newStorage()
        val repository = storage.workouts
        val owner = storage.newUser()
        // Ломаем вторую таблицу, чтобы сохранение упало посередине
        execute("ALTER TABLE workout_segments ADD CONSTRAINT always_fails CHECK (reps < 0) NOT VALID")

        assertEquals(true, runCatching { repository.save(owner, intervals) }.isFailure)

        assertEquals(emptyList(), repository.findAll(owner))
    }
}
