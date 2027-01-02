package com.runtrack.server.ai

import com.runtrack.domain.ai.FakeWorkoutParser
import com.runtrack.domain.ai.FallbackWorkoutParser
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.analysis.TrainingAnalyst

/** Включает разбор фраз с ИИ по переменной AI_PARSER. Простые фразы и тогда разбираются без модели. */
fun createWorkoutParser(env: Map<String, String>): WorkoutParser =
    when (val name = env["AI_PARSER"]?.ifBlank { null } ?: "off") {
        "off" -> FakeWorkoutParser()
        "ollama" -> FallbackWorkoutParser(rules = FakeWorkoutParser(), ai = OllamaWorkoutParser(ollamaClient(env, timeoutMillis = 60_000)))
        // Опечатка в настройке должна быть видна сразу при запуске, а не при первом запросе
        else -> error("Неизвестный AI_PARSER: $name. Допустимо: off, ollama")
    }

/** Выбирает, кто объясняет тренировки, по переменной AI_ANALYST. null, если ИИ не включён: приложение работает и без него. */
fun createTrainingAnalyst(env: Map<String, String>): TrainingAnalyst? =
    when (val name = env["AI_ANALYST"]?.ifBlank { null } ?: "off") {
        "off" -> null
        "ollama" -> OllamaTrainingAnalyst(ollamaClient(env, OllamaTrainingAnalyst.TOTAL_TIMEOUT_MILLIS))
        else -> error("Неизвестный AI_ANALYST: $name. Допустимо: off, ollama")
    }

// Модель одна на обе задачи: две сразу не поместились бы в память обычной видеокарты
private fun ollamaClient(env: Map<String, String>, timeoutMillis: Long) = OllamaClient(
    baseUrl = env["OLLAMA_URL"]?.ifBlank { null } ?: "http://localhost:11434",
    model = env["OLLAMA_MODEL"]?.ifBlank { null } ?: "qwen3.5:9b",
    timeoutMillis = timeoutMillis,
)
