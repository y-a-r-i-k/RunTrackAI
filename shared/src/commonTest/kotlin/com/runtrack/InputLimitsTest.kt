package com.runtrack

import com.runtrack.auth.CredentialRules
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.Workout
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateStep
import com.runtrack.network.ParseRequest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate

/** Для каждого поля проверяем обе стороны границы: крайнее значение проходит, следующее за ним уже нет. */
class InputLimitsTest {

    @Test
    fun workoutFields() {
        accepts(
            { workout(id = "a") }, { workout(id = "A-z_9".padEnd(64, '0')) },
            { workout(date = LocalDate(1970, 1, 1)) }, { workout(date = LocalDate(2100, 12, 31)) },
            { workout(distance = 1) }, { workout(distance = 1_000_000) },
            { workout(duration = 1) }, { workout(duration = 2_592_000) },
            { workout(feeling = null) }, { workout(feeling = 1) }, { workout(feeling = 5) },
            { workout(segments = 0) }, { workout(segments = 50) },
        )
        rejects(
            { workout(id = "") }, { workout(id = "a".repeat(65)) }, { workout(id = "a b") }, { workout(id = "а") },
            { workout(id = "<b>") }, { workout(id = "1'--") }, { workout(id = "1\n") }, { workout(id = "../1") },
            { workout(date = LocalDate(1969, 12, 31)) }, { workout(date = LocalDate(2101, 1, 1)) },
            { workout(distance = 0) }, { workout(distance = 1_000_001) }, { workout(distance = Int.MIN_VALUE) },
            { workout(duration = 0) }, { workout(duration = 2_592_001) },
            { workout(feeling = 0) }, { workout(feeling = 6) },
            { workout(segments = 51) },
        )
    }

    @Test
    fun segmentFields() {
        accepts(
            { segment(reps = 1) }, { segment(reps = 200) },
            { segment(distance = 1) }, { segment(distance = 200_000) },
            { segment(min = 1, max = 1) }, { segment(min = 86_400, max = 86_400) },
            { segment(rest = 0) }, { segment(rest = 86_400) },
            { Segment(2, 200, 29, 30, 0, listOf(30, 29)) },
        )
        rejects(
            { segment(reps = 0) }, { segment(reps = 201) },
            { segment(distance = 0) }, { segment(distance = 200_001) },
            { segment(min = 0) }, { segment(min = 61, max = 60) }, { segment(max = 86_401) },
            { segment(rest = -1) }, { segment(rest = 86_401) },
            { Segment(2, 200, 29, 30, 0, listOf(29)) }, { Segment(2, 200, 29, 30, 0, listOf(29, 31)) },
        )
    }

    @Test
    fun templateStepFields() {
        accepts(
            { step(title = "a".repeat(100)) }, { step(hint = "a".repeat(500)) },
            { step(amount = 1) }, { step(amount = 100_000) }, { step(reps = 100) }, { step(rest = 3_600) },
        )
        rejects(
            { step(title = " ") }, { step(title = "a".repeat(101)) }, { step(title = "a\u0000") },
            { step(hint = "a".repeat(501)) }, { step(hint = "\u001B[31m") },
            { step(amount = 0) }, { step(amount = 100_001) },
            { step(reps = 0) }, { step(reps = 101) }, { step(rest = -1) }, { step(rest = 3_601) },
        )
    }

    @Test
    fun phraseLength() {
        accepts({ ParseRequest("a".repeat(500)) })
        rejects({ ParseRequest("a".repeat(501)) })
    }

    @Test
    fun email() {
        val longest = "a".repeat(CredentialRules.MAX_EMAIL_LENGTH - "@example.com".length) + "@example.com"
        listOf("anna@example.com", "a.b+run@mail.example.ru", longest).forEach {
            assertNull(CredentialRules.emailProblem(it), it)
        }
        listOf(
            "", "anna", "@example.com", "anna@", "anna@example", "anna@@example.com", "anna@example..com",
            "anna b@example.com", "anna@example.com\n", "anna@example.com;b@example.com", "\"a\"@example.com",
            "<b>@example.com", "' OR 1=1 --", "анна@example.com", "a$longest",
        ).forEach { assertNotNull(CredentialRules.emailProblem(it), it) }
    }

    @Test
    fun password() {
        // Любые символы разрешены: пароль нигде не показывается и хранится только хешем
        listOf("a".repeat(10), "a".repeat(128), "пароль с пробелом", "<script>'; DROP").forEach {
            assertNull(CredentialRules.passwordProblem(it), it)
        }
        listOf("", "a".repeat(9), "a".repeat(129), " ".repeat(10)).forEach {
            assertNotNull(CredentialRules.passwordProblem(it), it)
        }
    }

    private fun accepts(vararg inputs: () -> Any) = inputs.forEach { input -> assertNotNull(input()) }

    private fun rejects(vararg inputs: () -> Any) = inputs.forEachIndexed { index, input ->
        assertFailsWith<IllegalArgumentException>("Прошло неверное значение номер ${index + 1}") { input() }
    }

    private fun workout(
        id: String = "1",
        date: LocalDate = LocalDate(2026, 12, 20),
        distance: Int = 5_000,
        duration: Int = 1_500,
        feeling: Int? = null,
        segments: Int = 0,
    ) = Workout(id, date, WorkoutType.EASY, distance, duration, List(segments) { segment() }, feeling)

    private fun segment(reps: Int = 1, distance: Int = 200, min: Int = 29, max: Int = maxOf(min, 60), rest: Int = 0) =
        Segment(reps, distance, min, max, rest)

    private fun step(title: String = "Бег", amount: Int = 60, reps: Int = 1, rest: Int = 0, hint: String = "") =
        TemplateStep(title, amount, StepUnit.SECONDS, reps, rest, hint)
}
