package com.runtrack.domain.plan

import com.runtrack.domain.ai.workoutFromSegments
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class WorkoutPlanTest {
    private val plan = WorkoutPlan("8 × 200", listOf(PlannedSeries(8, 200, 90)))
    private val ladder = WorkoutPlan("Лесенка", listOf(PlannedSeries(1, 400), PlannedSeries(1, 800)))

    @Test
    fun planTakesOnlySeriesInMeters() {
        val jog = TemplateStep("Бег трусцой", 600, StepUnit.SECONDS)
        val warmUp = TemplateStep("Лёгкий бег", 2_000, StepUnit.METERS)
        val fast = TemplateStep("Быстрый бег", 200, StepUnit.METERS, reps = 8, restSec = 90)

        assertEquals(plan.series, template(jog, warmUp, fast).toPlan()?.series)
        // Повторов нет, значит, это лесенка
        assertEquals(
            ladder.series,
            template(jog, TemplateStep("400", 400, StepUnit.METERS), TemplateStep("800", 800, StepUnit.METERS)).toPlan()?.series,
        )
        assertNull(template(jog, TemplateStep("Бег", 60, StepUnit.SECONDS, reps = 8)).toPlan())
        assertNull(template(fast).copy(category = TemplateCategory.WARM_UP).toPlan())
    }

    @Test
    fun planFieldsHaveLimits() {
        listOf<() -> Any>(
            { WorkoutPlan(" ", plan.series) }, { WorkoutPlan("a".repeat(101), plan.series) }, { WorkoutPlan("\u0000", plan.series) },
            { WorkoutPlan("План", emptyList()) }, { WorkoutPlan("План", List(51) { PlannedSeries(1, 200) }) },
            { PlannedSeries(0, 200) }, { PlannedSeries(101, 200) }, { PlannedSeries(1, 0) }, { PlannedSeries(1, 100_001) },
            { PlannedSeries(1, 200, -1) }, { PlannedSeries(1, 200, 3_601) },
        ).forEach { assertFailsWith<IllegalArgumentException> { it() } }
    }

    @Test
    fun shortPhraseGetsDistanceFromPlan() {
        mapOf(
            "Сделал 6 по 30" to "сделал 6x200: 30",
            "6 по 29, 30, 31" to "6x200: 29, 30, 31",
            "6: 29 30 31" to "6x200: 29 30 31",
            "6 из 8 по 30" to "6x200: 30",
            "6 раз по 30" to "6x200: 30",
            "все по 30" to "8x200: 30",
            "всё по 30" to "8x200: 30",
            "4 по 29 и 2 по 32" to "4x200: 29 и 2x200: 32",
            "6 по 200 за 30" to "6x200: 30",
            "6 по 200 м по 30" to "6x200: 30",
            // Длина уже названа, или это вообще не отрезки
            "6x400 по 80" to "6x400 по 80",
            "10 км за 55 минут" to "10 км за 55 минут",
            // В плане 8, а не 10: пусть парсер откажет
            "6 из 10 по 30" to "6 из 10 по 30",
        ).forEach { (typed, expected) ->
            assertEquals(expected, assertIs<ResultPhrase.Ready>(plan.completePhrase(typed, Language.RUSSIAN), typed).text)
        }
    }

    @Test
    fun unclearPhraseIsExplained() {
        assertIs<ResultPhrase.Problem>(ladder.completePhrase("2 по 90", Language.RUSSIAN))
        assertIs<ResultPhrase.Problem>(plan.completePhrase("сделал 6 по 200", Language.RUSSIAN))
    }

    @Test
    fun restComesFromPlanOnlyWhenNotNamed() {
        val done = workoutFromSegments(WorkoutType.INTERVALS, listOf(Segment(6, 200, 30, 30)))

        val planned = assertNotNull(done.withPlan(plan, hasRest = false))
        assertEquals(90, planned.segments.single().restSec)
        assertEquals(6 * 30 + 5 * 90, planned.durationSec)
        assertEquals(done.copy(plan = plan), done.withPlan(plan, hasRest = true))
        assertNull(done.copy(segments = emptyList()).withPlan(plan, hasRest = true))
    }

    @Test
    fun findsMissedAndSlowReps() {
        val result = compare(plan, Segment(6, 200, 29, 35, 90, listOf(29, 29, 30, 31, 33, 35)))

        assertEquals(6 to 8, result.doneReps to result.plannedReps)
        assertEquals(30, result.usualSec)
        assertEquals(listOf(5, 6), result.slowReps)
        assertEquals(31, result.averageSec)
        assertEquals(155, result.paceSec(DistanceUnit.KILOMETERS))
    }

    @Test
    fun slowRepIsMoreThanFivePercentBehindUsual() {
        assertEquals(emptyList(), compare(plan, Segment(3, 200, 100, 105, 0, listOf(100, 100, 105))).slowReps)
        assertEquals(listOf(3), compare(plan, Segment(3, 200, 100, 106, 0, listOf(100, 100, 106))).slowReps)
        assertEquals(emptyList(), compare(plan, Segment(1, 200, 30, 30, 0, listOf(30))).slowReps)
    }

    @Test
    fun severalSeriesOfSameDistanceAreOneRow() {
        val result = compare(plan, Segment(4, 200, 29, 29), Segment(2, 200, 32, 32))

        assertEquals(6, result.doneReps)
        assertEquals(listOf(5, 6), result.slowReps)
    }

    @Test
    fun commonTimeSaysNothingAboutSlowReps() {
        assertEquals(emptyList(), compare(plan, Segment(6, 200, 30, 30)).repTimesSec)
        assertEquals(emptyList(), compare(plan, Segment(6, 200, 28, 35)).repTimesSec)
        assertNull(compare(plan, Segment(6, 200, 28, 35)).usualSec)
    }

    @Test
    fun skippedAndExtraDistancesAreShown() {
        val done = workoutFromSegments(WorkoutType.INTERVALS, listOf(Segment(1, 400, 80, 80), Segment(2, 100, 15, 15)))
        val comparison = assertNotNull(done.copy(plan = ladder).comparePlan())

        assertEquals(listOf(1, 0), comparison.distances.map { it.doneReps })
        assertNull(comparison.distances.last().averageSec)
        assertNull(comparison.distances.last().paceSec(DistanceUnit.KILOMETERS))
        assertEquals(listOf(Segment(2, 100, 15, 15)), comparison.extra)
        assertNull(done.comparePlan())
    }

    private fun compare(plan: WorkoutPlan, vararg done: Segment): DistanceComparison =
        assertNotNull(workoutFromSegments(WorkoutType.INTERVALS, done.toList()).copy(plan = plan).comparePlan()).distances.single()

    private fun template(vararg steps: TemplateStep) =
        WorkoutTemplate("t", "План", "", TemplateCategory.INTERVALS, TemplateLevel.ANY, steps.toList())
}
