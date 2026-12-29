package com.runtrack.server.repository

import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.server.module
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import java.sql.DriverManager
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.testcontainers.DockerClientFactory
import org.testcontainers.postgresql.PostgreSQLContainer

// Проверяем на настоящем PostgreSQL: подделка не заметила бы ошибку в SQL или в миграции
class PostgresWorkoutRepositoryTest {

    // Версия та же, что в docker-compose.yml
    private val postgres = PostgreSQLContainer("postgres:17-alpine")

    private val intervals = Workout(
        id = "intervals",
        date = LocalDate(2026, 12, 20),
        type = WorkoutType.INTERVALS,
        distanceMeters = 2200,
        durationSec = 1000,
        segments = listOf(Segment(6, 200, 28, 29, 120), Segment(1, 1000, 210, 210)),
        feeling = 4,
    )

    @BeforeTest
    fun startDatabase() {
        // Без Docker на своём компьютере тест пропускаем. На GitHub (там задана CI) пропускать нельзя:
        // зелёная галочка должна означать, что база действительно проверена
        assumeTrue(System.getenv("CI") != null || DockerClientFactory.instance().isDockerAvailable, "Нужен Docker")
        postgres.start()
    }

    @AfterTest
    fun stopDatabase() = postgres.stop()

    @Test
    fun workoutSurvivesServerRestart() {
        val body = """{"id":"1","date":"2026-12-20","type":"EASY","distanceMeters":5000,"durationSec":1500}"""

        testApplication {
            application { module(FakeWorkoutParser(), newRepository()) }
            val response = client.post("/workouts") {
                contentType(ContentType.Application.Json)
                setBody(body)
            }
            assertEquals(HttpStatusCode.Created, response.status)
        }

        // Второй сервер с новым хранилищем: общего с первым у него только база
        testApplication {
            application { module(FakeWorkoutParser(), newRepository()) }
            assertContains(client.get("/workouts").bodyAsText(), """"id":"1"""")
        }
    }

    @Test
    fun keepsAllFieldsAndSegmentOrder() = runBlocking {
        val repository = newRepository()

        repository.save(intervals)

        assertEquals(listOf(intervals), repository.findAll())
    }

    @Test
    fun savingSameIdReplacesWorkout() = runBlocking {
        val repository = newRepository()
        val corrected = intervals.copy(segments = intervals.segments.take(1), distanceMeters = 1200, feeling = null)

        repository.save(intervals)
        repository.save(corrected)

        assertEquals(listOf(corrected), repository.findAll())
    }

    @Test
    fun newestWorkoutsComeFirst() = runBlocking {
        val repository = newRepository()
        val today = LocalDate(2026, 12, 28)

        repository.save(intervals.copy(id = "morning", date = today))
        repository.save(intervals.copy(id = "evening", date = today))
        repository.save(intervals.copy(id = "last week", date = LocalDate(2026, 12, 21)))

        assertEquals(listOf("evening", "morning", "last week"), repository.findAll().map { it.id })
    }

    @Test
    fun failedSaveLeavesNoHalfSavedWorkout() = runBlocking {
        val repository = newRepository()
        // Ломаем вторую таблицу, чтобы сохранение упало посередине
        execute("ALTER TABLE workout_segments ADD CONSTRAINT always_fails CHECK (reps < 0) NOT VALID")

        assertEquals(true, runCatching { repository.save(intervals) }.isFailure)

        assertEquals(emptyList(), repository.findAll())
    }

    // Через фабрику, чтобы заодно проверить чтение переменных окружения
    private fun newRepository(): WorkoutRepository = createWorkoutRepository(
        mapOf(
            "DATABASE_URL" to postgres.jdbcUrl,
            "POSTGRES_USER" to postgres.username,
            "POSTGRES_PASSWORD" to postgres.password,
        ),
    )

    private fun execute(sql: String) {
        DriverManager.getConnection(postgres.jdbcUrl, postgres.username, postgres.password).use { connection ->
            connection.createStatement().use { it.execute(sql) }
        }
    }
}
