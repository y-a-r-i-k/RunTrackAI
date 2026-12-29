package com.runtrack.server.repository

import org.postgresql.ds.PGSimpleDataSource
import org.slf4j.LoggerFactory

/** Выбирает хранилище: если задана переменная окружения DATABASE_URL, то PostgreSQL, иначе память. */
fun createWorkoutRepository(env: Map<String, String>): WorkoutRepository {
    val databaseUrl = env["DATABASE_URL"]
    if (databaseUrl.isNullOrBlank()) {
        LoggerFactory.getLogger("Repository")
            .warn("DATABASE_URL не задан: тренировки хранятся в памяти и пропадут после перезапуска")
        return InMemoryWorkoutRepository()
    }

    val dataSource = PGSimpleDataSource().apply {
        setURL(databaseUrl)
        user = env["POSTGRES_USER"] ?: "runtrack"
        password = env["POSTGRES_PASSWORD"] ?: error("Задан DATABASE_URL, но не задан POSTGRES_PASSWORD")
    }
    return PostgresWorkoutRepository(dataSource)
}
