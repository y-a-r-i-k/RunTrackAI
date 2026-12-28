package com.runtrack.server.repository

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class RepositoryFactoryTest {

    @Test
    fun usesMemoryWithoutDatabaseUrl() {
        assertIs<InMemoryWorkoutRepository>(createWorkoutRepository(emptyMap()))
    }

    @Test
    fun requiresPasswordForDatabase() {
        val env = mapOf("DATABASE_URL" to "jdbc:postgresql://localhost:5432/runtrack")

        assertFailsWith<IllegalStateException> { createWorkoutRepository(env) }
    }
}
