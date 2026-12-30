package com.runtrack.server.repository

import com.runtrack.server.auth.Credential
import com.runtrack.server.auth.UserId
import java.sql.DriverManager
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.testcontainers.DockerClientFactory
import org.testcontainers.postgresql.PostgreSQLContainer

/** Основа для тестов на настоящем PostgreSQL: подделка не заметила бы ошибку в SQL или в миграции. */
abstract class PostgresTest {

    // Версия та же, что в docker-compose.yml
    protected val postgres = PostgreSQLContainer("postgres:17-alpine")

    @BeforeTest
    fun startDatabase() {
        // Без Docker на своём компьютере тест пропускаем. На GitHub (там задана CI) пропускать нельзя:
        // зелёная галочка должна означать, что база действительно проверена
        assumeTrue(System.getenv("CI") != null || DockerClientFactory.instance().isDockerAvailable, "Нужен Docker")
        postgres.start()
    }

    @AfterTest
    fun stopDatabase() = postgres.stop()

    // Через фабрику, чтобы заодно проверить чтение переменных окружения
    protected fun newStorage(): Storage = createStorage(
        mapOf(
            "DATABASE_URL" to postgres.jdbcUrl,
            "POSTGRES_USER" to postgres.username,
            "POSTGRES_PASSWORD" to postgres.password,
        ),
    )

    protected suspend fun Storage.newUser(email: String = "runner@example.com"): UserId =
        checkNotNull(accounts.create(email, Credential.PasswordHash("хеш"))).id

    protected fun execute(sql: String) {
        DriverManager.getConnection(postgres.jdbcUrl, postgres.username, postgres.password).use { connection ->
            connection.createStatement().use { it.execute(sql) }
        }
    }
}
