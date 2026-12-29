package com.runtrack.server.templates

import com.runtrack.domain.template.StepUnit.METERS
import com.runtrack.domain.template.StepUnit.SECONDS
import com.runtrack.domain.template.StepUnit.TIMES
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.i18n.Language
import com.runtrack.server.templates.texts.templateTexts

private const val MINUTE = 60

/**
 * Готовые шаблоны. Лежат в коде, а не в базе: они одинаковы для всех, меняются вместе с версией сервера
 * и доступны даже без PostgreSQL. В базе хранятся только собственные шаблоны бегунов.
 *
 * Здесь план и числа, а слова на каждом языке в templates/texts.
 *
 * «Бег и ходьба» повторяет недели 1, 2 и 5 программы NHS Couch to 5K:
 * https://www.nhs.uk/better-health/get-active/get-running-with-couch-to-5k/couch-to-5k-running-plan
 */
fun builtInTemplates(language: Language): List<WorkoutTemplate> {
    val texts = language.templateTexts
    val warmUpWalk = TemplateStep(texts.briskWalk, 5 * MINUTE, SECONDS, hint = texts.warmUpWalkHint)
    val coolDownWalk = TemplateStep(texts.relaxedWalk, 5 * MINUTE, SECONDS, hint = texts.coolDownWalkHint)
    val warmUpJog = TemplateStep(texts.easyRun, 10 * MINUTE, SECONDS, hint = texts.warmUpRunHint)
    val coolDownJog = TemplateStep(texts.veryEasyRun, 10 * MINUTE, SECONDS, hint = texts.coolDownRunHint)

    return listOf(
        WorkoutTemplate(
            id = "warm-up-easy",
            title = texts.warmUpEasy.title,
            description = texts.warmUpEasy.description,
            category = TemplateCategory.WARM_UP,
            level = TemplateLevel.ANY,
            steps = listOf(
                TemplateStep(texts.briskWalk, 3 * MINUTE, SECONDS),
                TemplateStep(texts.ankleCircles, 30, SECONDS, reps = 2, hint = texts.setPerLegHint),
                TemplateStep(texts.legSwings, 30, SECONDS, reps = 2, hint = texts.holdSupportHint),
                TemplateStep(texts.veryEasyRun, 2 * MINUTE, SECONDS, hint = texts.startRunHint),
            ),
        ),
        WorkoutTemplate(
            id = "warm-up-speed",
            title = texts.warmUpSpeed.title,
            description = texts.warmUpSpeed.description,
            category = TemplateCategory.WARM_UP,
            level = TemplateLevel.INTERMEDIATE,
            steps = listOf(
                warmUpJog,
                TemplateStep(texts.legSwings, 10, TIMES, reps = 2, hint = texts.setPerLegHint),
                TemplateStep(texts.highKnees, 30, METERS, reps = 2, restSec = 30),
                TemplateStep(texts.buttKicks, 30, METERS, reps = 2, restSec = 30),
                TemplateStep(texts.strides, 80, METERS, reps = 4, restSec = 60, hint = texts.stridesHint),
            ),
        ),
        WorkoutTemplate(
            id = "cool-down",
            title = texts.coolDown.title,
            description = texts.coolDown.description,
            category = TemplateCategory.COOL_DOWN,
            level = TemplateLevel.ANY,
            steps = listOf(
                coolDownWalk,
                TemplateStep(texts.calfStretch, 30, SECONDS, reps = 2, hint = texts.calfStretchHint),
                TemplateStep(texts.quadStretch, 30, SECONDS, reps = 2, hint = texts.quadStretchHint),
                TemplateStep(texts.hamstringStretch, 30, SECONDS, reps = 2, hint = texts.hamstringStretchHint),
            ),
        ),
        WorkoutTemplate(
            id = "run-walk-1",
            title = texts.runWalk1.title,
            description = texts.runWalk1.description,
            category = TemplateCategory.RUN_WALK,
            level = TemplateLevel.BEGINNER,
            steps = listOf(
                warmUpWalk,
                TemplateStep(texts.easyRun, MINUTE, SECONDS, reps = 8, restSec = 90, hint = texts.walkDuringRestHint),
                coolDownWalk,
            ),
        ),
        WorkoutTemplate(
            id = "run-walk-2",
            title = texts.runWalk2.title,
            description = texts.runWalk2.description,
            category = TemplateCategory.RUN_WALK,
            level = TemplateLevel.BEGINNER,
            steps = listOf(
                warmUpWalk,
                TemplateStep(texts.easyRun, 90, SECONDS, reps = 6, restSec = 2 * MINUTE, hint = texts.walkDuringRestHint),
                coolDownWalk,
            ),
        ),
        WorkoutTemplate(
            id = "run-walk-3",
            title = texts.runWalk3.title,
            description = texts.runWalk3.description,
            category = TemplateCategory.RUN_WALK,
            level = TemplateLevel.BEGINNER,
            steps = listOf(
                warmUpWalk,
                TemplateStep(texts.easyRun, 5 * MINUTE, SECONDS, reps = 3, restSec = 3 * MINUTE, hint = texts.walkDuringRestHint),
                coolDownWalk,
            ),
        ),
        WorkoutTemplate(
            id = "easy-20",
            title = texts.easy20.title,
            description = texts.easy20.description,
            category = TemplateCategory.EASY_RUN,
            level = TemplateLevel.BEGINNER,
            steps = listOf(
                warmUpWalk,
                TemplateStep(texts.easyRun, 20 * MINUTE, SECONDS, hint = texts.talkingPaceHint),
                coolDownWalk,
            ),
        ),
        WorkoutTemplate(
            id = "easy-40",
            title = texts.easy40.title,
            description = texts.easy40.description,
            category = TemplateCategory.EASY_RUN,
            level = TemplateLevel.INTERMEDIATE,
            steps = listOf(
                TemplateStep(texts.easyRun, 40 * MINUTE, SECONDS, hint = texts.talkingPaceHint),
                coolDownWalk,
            ),
        ),
        WorkoutTemplate(
            id = "intervals-200",
            title = texts.intervals200.title,
            description = texts.intervals200.description,
            category = TemplateCategory.INTERVALS,
            level = TemplateLevel.INTERMEDIATE,
            steps = listOf(
                warmUpJog,
                TemplateStep(texts.fastRun, 200, METERS, reps = 8, restSec = 90, hint = texts.evenPaceHint),
                coolDownJog,
            ),
        ),
        WorkoutTemplate(
            id = "tempo-20",
            title = texts.tempo20.title,
            description = texts.tempo20.description,
            category = TemplateCategory.TEMPO,
            level = TemplateLevel.ADVANCED,
            steps = listOf(
                warmUpJog,
                TemplateStep(texts.tempoRun, 20 * MINUTE, SECONDS, hint = texts.tempoHint),
                coolDownJog,
            ),
        ),
        WorkoutTemplate(
            id = "intervals-1000",
            title = texts.intervals1000.title,
            description = texts.intervals1000.description,
            category = TemplateCategory.INTERVALS,
            level = TemplateLevel.ADVANCED,
            steps = listOf(
                warmUpJog,
                TemplateStep(texts.fastRun, 1000, METERS, reps = 5, restSec = 3 * MINUTE, hint = texts.race5kPaceHint),
                coolDownJog,
            ),
        ),
    )
}
