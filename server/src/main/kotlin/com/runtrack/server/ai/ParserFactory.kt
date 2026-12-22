package com.runtrack.server.ai

import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.ai.WorkoutParser

/** Выбирает реализацию парсера по переменной окружения AI_PARSER. */
fun createWorkoutParser(env: Map<String, String>): WorkoutParser =
    when (val name = env["AI_PARSER"] ?: "fake") {
        "fake" -> FakeWorkoutParser()
        "ollama" -> OllamaWorkoutParser(
            baseUrl = env["OLLAMA_URL"] ?: "http://localhost:11434",
            model = env["OLLAMA_MODEL"] ?: "qwen2.5:3b",
        )
        // Опечатка в настройке должна быть видна сразу при запуске, а не при первом запросе
        else -> error("Неизвестный AI_PARSER: $name. Допустимо: fake, ollama")
    }
