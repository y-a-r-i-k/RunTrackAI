package com.runtrack.domain.ai

import com.runtrack.i18n.Language

/**
 * Порт ИИ: превращает фразу бегуна в тренировку.
 *
 * Ядро знает только этот интерфейс. Кто за ним стоит (регулярка, модель на устройстве,
 * Ollama или облако), решает внешний слой, поэтому модель меняется без правок в домене.
 */
interface WorkoutParser {
    /** [language] язык интерфейса. Это подсказка: бегун может написать и на другом. */
    suspend fun parse(text: String, language: Language): ParseResult
}
