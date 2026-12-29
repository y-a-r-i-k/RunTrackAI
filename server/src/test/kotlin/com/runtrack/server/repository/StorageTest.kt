package com.runtrack.server.repository

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class StorageTest {

    @Test
    fun usesMemoryWithoutDatabaseUrl() {
        assertIs<InMemoryWorkoutRepository>(createStorage(emptyMap()).workouts)
    }

    @Test
    fun requiresPasswordForDatabase() {
        val env = mapOf("DATABASE_URL" to "jdbc:postgresql://localhost:5432/runtrack")

        assertFailsWith<IllegalStateException> { createStorage(env) }
    }
}
