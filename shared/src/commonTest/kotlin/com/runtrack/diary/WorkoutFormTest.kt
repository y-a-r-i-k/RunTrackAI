package com.runtrack.diary

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate

class WorkoutFormTest {
    private val workout = Workout("1", LocalDate(2026, 12, 9), WorkoutType.EASY, distanceMeters = 5_001, durationSec = 1_509)
    private val form = WorkoutForm(workout, isSaved = true, Language.RUSSIAN, DistanceUnit.KILOMETERS)

    @Test
    fun untouchedFormChangesNothing() {
        listOf(1, 999, 1_000, 5_001, 10_500, 42_195, 1_000_000).forEach { meters ->
            listOf(1, 59, 3_330, 3_600, 3_900, 2_592_000).forEach { seconds ->
                val source = workout.copy(distanceMeters = meters, durationSec = seconds)
                assertEquals(source, WorkoutForm(source, isSaved = true, Language.RUSSIAN, DistanceUnit.KILOMETERS).toWorkout())
            }
        }
        assertEquals(listOf("09.12.2026", "5,001", "25:09"), listOf(form.date, form.distance, form.duration))
    }

    @Test
    fun readsWhatPeopleType() {
        val corrected = form.copy(date = " 1.2.2026 ", distance = "10.5", duration = "1:05:00", feeling = 2).toWorkout()

        assertEquals(
            workout.copy(date = LocalDate(2026, 2, 1), distanceMeters = 10_500, durationSec = 3_900, feeling = 2),
            corrected,
        )
    }

    @Test
    fun formUsesFormatsOfItsLanguage() {
        val english = WorkoutForm(workout, isSaved = true, Language.ENGLISH, DistanceUnit.KILOMETERS)

        assertEquals(listOf("2026-12-09", "5.001"), listOf(english.date, english.distance))
        assertEquals(workout, english.toWorkout())
        // 09/12 в США и в Европе разные дни, поэтому такую дату не угадываем
        assertNull(english.copy(date = "09/12/2026").toWorkout())
    }

    @Test
    fun openingInMilesDoesNotMoveDistance() {
        listOf(1, 999, 5_001, 10_000, 10_500, 42_195, 1_000_000).forEach { meters ->
            val source = workout.copy(distanceMeters = meters)
            assertEquals(source, WorkoutForm(source, isSaved = true, Language.ENGLISH, DistanceUnit.MILES).toWorkout())
        }
    }

    @Test
    fun readsMiles() {
        val miles = WorkoutForm(workout, isSaved = true, Language.ENGLISH, DistanceUnit.MILES)

        assertEquals("3.107", miles.distance)
        assertEquals(9_978, miles.copy(distance = "6,2").toWorkout()?.distanceMeters)
        // 1000 км это предел модели, а 700 миль уже больше
        assertNull(miles.copy(distance = "700").toWorkout())
    }

    @Test
    fun wrongFieldsAreExplainedAndNotSaved() {
        listOf("", "31.02.2026", "2026-12-29", "01.01.1969", "01.01.2101", "1.13.2026", "вчера").forEach {
            val wrong = form.copy(date = it)
            assertFalse(wrong.isDateValid, it)
            assertNull(wrong.toWorkout(), it)
        }
        listOf("", "0", "0,000", "-5", "5,", "5,0001", "1001", "много", "<b>5</b>", "1e3").forEach {
            val wrong = form.copy(distance = it)
            assertFalse(wrong.isDistanceValid, it)
            assertNull(wrong.toWorkout(), it)
        }
        listOf("", "0:00", "55", "5:", "5:60", "1:60:00", "721:00:00", "-5:00", "'; DROP").forEach {
            val wrong = form.copy(duration = it)
            assertFalse(wrong.isDurationValid, it)
            assertNull(wrong.toWorkout(), it)
        }
    }
}
