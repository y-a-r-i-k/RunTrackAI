package com.runtrack.domain.ai

import com.runtrack.i18n.Language

/**
 * Сначала разбирает [rules], и только непонятую фразу получает [ai].
 * Обычная запись разбирается мгновенно и всегда одинаково, а модель занята лишь тем, с чем правила не справились.
 */
class FallbackWorkoutParser(private val rules: WorkoutParser, private val ai: WorkoutParser) : WorkoutParser {

    override suspend fun parse(text: String, language: Language): ParseResult {
        val byRules = rules.parse(text, language)
        if (byRules is ParseResult.Success) return byRules
        // Не помог и ИИ или он выключен: причину называют правила, в ней есть пример верной фразы
        return ai.parse(text, language) as? ParseResult.Success ?: byRules
    }
}
