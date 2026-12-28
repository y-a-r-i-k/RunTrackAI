package com.runtrack.server.repository

import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate

class InMemoryWorkoutRepositoryTest {

    @Test
    fun newestWorkoutsComeFirst() = runBlocking {
        val repository = InMemoryWorkoutRepository()
        val today = LocalDate(2026, 12, 28)

        repository.save(workout("morning", today))
        repository.save(workout("evening", today))
        repository.save(workout("last week", LocalDate(2026, 12, 21)))

        assertEquals(listOf("evening", "morning", "last week"), repository.findAll().map { it.id })
    }

    private fun workout(id: String, date: LocalDate) =
        Workout(id, date, WorkoutType.EASY, distanceMeters = 5000, durationSec = 1500)
}
