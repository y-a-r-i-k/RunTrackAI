package com.runtrack.server.templates

import com.runtrack.domain.template.StepUnit.METERS
import com.runtrack.domain.template.StepUnit.SECONDS
import com.runtrack.domain.template.StepUnit.TIMES
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateStep
import com.runtrack.domain.template.WorkoutTemplate

private const val MINUTE = 60

private val warmUpWalk = TemplateStep("Быстрая ходьба", 5 * MINUTE, SECONDS, hint = "Разминка: идите бодро, но дышите свободно")
private val coolDownWalk = TemplateStep("Спокойная ходьба", 5 * MINUTE, SECONDS, hint = "Дайте пульсу опуститься")
private val warmUpJog = TemplateStep("Лёгкий бег", 10 * MINUTE, SECONDS, hint = "Разминка: темп, при котором можно говорить фразами")
private val coolDownJog = TemplateStep("Очень лёгкий бег", 10 * MINUTE, SECONDS, hint = "Заминка: не останавливайтесь резко")

/**
 * Готовые шаблоны. Лежат в коде, а не в базе: они одинаковы для всех, меняются вместе с версией сервера
 * и доступны даже без PostgreSQL. В базе хранятся только собственные шаблоны бегунов.
 *
 * «Бег и ходьба» повторяет недели 1, 2 и 5 программы NHS Couch to 5K:
 * https://www.nhs.uk/better-health/get-active/get-running-with-couch-to-5k/couch-to-5k-running-plan
 */
val builtInTemplates: List<WorkoutTemplate> = listOf(
    WorkoutTemplate(
        id = "warm-up-easy",
        title = "Разминка перед лёгким бегом",
        description = "Короткая подготовка мышц и суставов. Подходит перед любой спокойной пробежкой.",
        category = TemplateCategory.WARM_UP,
        level = TemplateLevel.ANY,
        steps = listOf(
            TemplateStep("Быстрая ходьба", 3 * MINUTE, SECONDS),
            TemplateStep("Вращения стопой", 30, SECONDS, reps = 2, hint = "По одному подходу на каждую ногу"),
            TemplateStep("Махи ногой вперёд и назад", 30, SECONDS, reps = 2, hint = "Держитесь за опору, по подходу на каждую ногу"),
            TemplateStep("Очень лёгкий бег", 2 * MINUTE, SECONDS, hint = "Плавно переходите к пробежке"),
        ),
    ),
    WorkoutTemplate(
        id = "warm-up-speed",
        title = "Разминка перед быстрой тренировкой",
        description = "Перед интервалами и темповым бегом: разогрев, упражнения и короткие ускорения.",
        category = TemplateCategory.WARM_UP,
        level = TemplateLevel.INTERMEDIATE,
        steps = listOf(
            warmUpJog,
            TemplateStep("Махи ногой вперёд и назад", 10, TIMES, reps = 2, hint = "По подходу на каждую ногу"),
            TemplateStep("Бег с высоким подниманием бедра", 30, METERS, reps = 2, restSec = 30),
            TemplateStep("Бег с захлёстом голени", 30, METERS, reps = 2, restSec = 30),
            TemplateStep("Ускорения", 80, METERS, reps = 4, restSec = 60, hint = "Быстро, но свободно, не в полную силу"),
        ),
    ),
    WorkoutTemplate(
        id = "cool-down",
        title = "Заминка после бега",
        description = "Помогает плавно закончить тренировку и расслабить мышцы.",
        category = TemplateCategory.COOL_DOWN,
        level = TemplateLevel.ANY,
        steps = listOf(
            coolDownWalk,
            TemplateStep("Растяжка икр", 30, SECONDS, reps = 2, hint = "По подходу на каждую ногу, без боли и рывков"),
            TemplateStep("Растяжка передней поверхности бедра", 30, SECONDS, reps = 2, hint = "Пятку к ягодице, держитесь за опору"),
            TemplateStep("Растяжка задней поверхности бедра", 30, SECONDS, reps = 2, hint = "Нога вперёд на пятку, наклон с прямой спиной"),
        ),
    ),
    WorkoutTemplate(
        id = "run-walk-1",
        title = "Бег и ходьба, ступень 1",
        description = "Для тех, кто раньше не бегал. Три раза в неделю с днём отдыха между занятиями.",
        category = TemplateCategory.RUN_WALK,
        level = TemplateLevel.BEGINNER,
        steps = listOf(
            warmUpWalk,
            TemplateStep("Лёгкий бег", MINUTE, SECONDS, reps = 8, restSec = 90, hint = "Во время отдыха идите шагом"),
            coolDownWalk,
        ),
    ),
    WorkoutTemplate(
        id = "run-walk-2",
        title = "Бег и ходьба, ступень 2",
        description = "Переходите сюда, когда первая ступень даётся легко.",
        category = TemplateCategory.RUN_WALK,
        level = TemplateLevel.BEGINNER,
        steps = listOf(
            warmUpWalk,
            TemplateStep("Лёгкий бег", 90, SECONDS, reps = 6, restSec = 2 * MINUTE, hint = "Во время отдыха идите шагом"),
            coolDownWalk,
        ),
    ),
    WorkoutTemplate(
        id = "run-walk-3",
        title = "Бег и ходьба, ступень 3",
        description = "Отрезки уже по 5 минут. Если тяжело, вернитесь на ступень назад, это нормально.",
        category = TemplateCategory.RUN_WALK,
        level = TemplateLevel.BEGINNER,
        steps = listOf(
            warmUpWalk,
            TemplateStep("Лёгкий бег", 5 * MINUTE, SECONDS, reps = 3, restSec = 3 * MINUTE, hint = "Во время отдыха идите шагом"),
            coolDownWalk,
        ),
    ),
    WorkoutTemplate(
        id = "easy-20",
        title = "Лёгкий бег 20 минут",
        description = "Первая пробежка без остановок. Главное не темп, а спокойное дыхание.",
        category = TemplateCategory.EASY_RUN,
        level = TemplateLevel.BEGINNER,
        steps = listOf(
            warmUpWalk,
            TemplateStep("Лёгкий бег", 20 * MINUTE, SECONDS, hint = "Темп, при котором можно говорить фразами"),
            coolDownWalk,
        ),
    ),
    WorkoutTemplate(
        id = "easy-40",
        title = "Лёгкий бег 40 минут",
        description = "Развивает выносливость. Таких тренировок в неделе должно быть больше всего.",
        category = TemplateCategory.EASY_RUN,
        level = TemplateLevel.INTERMEDIATE,
        steps = listOf(
            TemplateStep("Лёгкий бег", 40 * MINUTE, SECONDS, hint = "Темп, при котором можно говорить фразами"),
            coolDownWalk,
        ),
    ),
    WorkoutTemplate(
        id = "intervals-200",
        title = "Интервалы 8 × 200 м",
        description = "Короткие быстрые отрезки: скорость и техника.",
        category = TemplateCategory.INTERVALS,
        level = TemplateLevel.INTERMEDIATE,
        steps = listOf(
            warmUpJog,
            TemplateStep("Быстрый бег", 200, METERS, reps = 8, restSec = 90, hint = "Ровно: последний отрезок не медленнее первого"),
            coolDownJog,
        ),
    ),
    WorkoutTemplate(
        id = "tempo-20",
        title = "Темповый бег 20 минут",
        description = "Учит долго держать высокий темп.",
        category = TemplateCategory.TEMPO,
        level = TemplateLevel.ADVANCED,
        steps = listOf(
            warmUpJog,
            TemplateStep("Темповый бег", 20 * MINUTE, SECONDS, hint = "Тяжело, но ровно: можете сказать пару слов, но не фразу"),
            coolDownJog,
        ),
    ),
    WorkoutTemplate(
        id = "intervals-1000",
        title = "Интервалы 5 × 1000 м",
        description = "Длинные отрезки для подготовки к 5 и 10 км. Не чаще раза в неделю.",
        category = TemplateCategory.INTERVALS,
        level = TemplateLevel.ADVANCED,
        steps = listOf(
            warmUpJog,
            TemplateStep("Быстрый бег", 1000, METERS, reps = 5, restSec = 3 * MINUTE, hint = "Примерно в темпе соревнования на 5 км"),
            coolDownJog,
        ),
    ),
)
