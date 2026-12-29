package com.runtrack.server.repository

import javax.sql.DataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/** Одно подключение к PostgreSQL на все хранилища. */
class AppDatabase(dataSource: DataSource) {

    private val database: Database

    init {
        // Сначала миграции: к первому запросу таблицы уже должны существовать
        Flyway.configure().dataSource(dataSource).load().migrate()
        database = Database.connect(dataSource)
    }

    /**
     * Выполняет запросы одной транзакцией: либо сохранится всё, либо ничего.
     * Драйвер PostgreSQL блокирует поток, пока ждёт базу. Уводим ожидание на Dispatchers.IO,
     * чтобы не занимать потоки, на которых Ktor принимает запросы.
     */
    suspend fun <T> query(block: () -> T): T =
        withContext(Dispatchers.IO) { transaction(database) { block() } }
}
