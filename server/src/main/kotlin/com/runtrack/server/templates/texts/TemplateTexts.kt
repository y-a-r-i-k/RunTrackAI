package com.runtrack.server.templates.texts

import com.runtrack.i18n.Language

/**
 * Все слова готовых шаблонов на одном языке. Числа (минуты, метры, повторы) сюда не входят:
 * они общие и лежат в builtInTemplates, поэтому перевод не может изменить саму тренировку.
 * Значений по умолчанию нет намеренно: забытый перевод не скомпилируется.
 */
class TemplateTexts(
    val warmUpEasy: TitleAndDescription,
    val warmUpSpeed: TitleAndDescription,
    val coolDown: TitleAndDescription,
    val runWalk1: TitleAndDescription,
    val runWalk2: TitleAndDescription,
    val runWalk3: TitleAndDescription,
    val easy20: TitleAndDescription,
    val easy40: TitleAndDescription,
    val intervals200: TitleAndDescription,
    val tempo20: TitleAndDescription,
    val intervals1000: TitleAndDescription,
    // Что делать на шаге
    val briskWalk: String,
    val relaxedWalk: String,
    val easyRun: String,
    val veryEasyRun: String,
    val ankleCircles: String,
    val legSwings: String,
    val highKnees: String,
    val buttKicks: String,
    val strides: String,
    val calfStretch: String,
    val quadStretch: String,
    val hamstringStretch: String,
    val fastRun: String,
    val tempoRun: String,
    // Подсказки, как выполнять
    val warmUpWalkHint: String,
    val coolDownWalkHint: String,
    val warmUpRunHint: String,
    val coolDownRunHint: String,
    val setPerLegHint: String,
    val holdSupportHint: String,
    val startRunHint: String,
    val stridesHint: String,
    val calfStretchHint: String,
    val quadStretchHint: String,
    val hamstringStretchHint: String,
    val walkDuringRestHint: String,
    val talkingPaceHint: String,
    val evenPaceHint: String,
    val tempoHint: String,
    val race5kPaceHint: String,
)

class TitleAndDescription(val title: String, val description: String)

val Language.templateTexts: TemplateTexts
    get() = when (this) {
        Language.ENGLISH -> englishTemplates
        Language.RUSSIAN -> russianTemplates
        Language.SPANISH -> spanishTemplates
        Language.PORTUGUESE -> portugueseTemplates
        Language.FRENCH -> frenchTemplates
        Language.GERMAN -> germanTemplates
        Language.ITALIAN -> italianTemplates
        Language.POLISH -> polishTemplates
        Language.UKRAINIAN -> ukrainianTemplates
        Language.TURKISH -> turkishTemplates
        Language.DUTCH -> dutchTemplates
        Language.INDONESIAN -> indonesianTemplates
    }
