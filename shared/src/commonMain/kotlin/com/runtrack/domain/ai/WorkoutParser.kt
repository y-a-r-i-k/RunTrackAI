package com.runtrack.domain.ai

/**
 * Порт ИИ: превращает фразу бегуна в тренировку.
 *
 * Ядро знает только этот интерфейс. Кто за ним стоит (регулярка, модель на устройстве,
 * Ollama или облако), решает внешний слой, поэтому модель меняется без правок в домене.
 */
interface WorkoutParser {
    suspend fun parse(text: String): ParseResult
}
