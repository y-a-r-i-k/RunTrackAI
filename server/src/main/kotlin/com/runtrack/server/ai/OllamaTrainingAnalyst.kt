package com.runtrack.server.ai

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.analysis.TrainingAnalysis
import com.runtrack.domain.analysis.TrainingAnalyst
import com.runtrack.domain.analysis.TrainingFacts
import com.runtrack.domain.analysis.inventedNumbers
import com.runtrack.domain.analysis.toFactSheet
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.slf4j.LoggerFactory

/** Адаптер порта TrainingAnalyst к Ollama: даёт модели готовые факты и проверяет, что она ничего не выдумала. */
class OllamaTrainingAnalyst internal constructor(private val ollama: OllamaClient) : TrainingAnalyst {

    private val log = LoggerFactory.getLogger(OllamaTrainingAnalyst::class.java)

    override suspend fun explain(facts: TrainingFacts, language: Language): GatewayResult<TrainingAnalysis> =
        try {
            // Граница общая на все попытки: приложение ждёт ответа лишь немногим дольше
            withTimeoutOrNull(TOTAL_TIMEOUT_MILLIS) { askUntilReliable(facts.toFactSheet(language), language) }
                ?: GatewayResult.Failure(AppError.AiUnavailable)
        } catch (e: CancellationException) {
            // Отмену корутины глотать нельзя: иначе отменённый запрос продолжит работать
            throw e
        } catch (e: Exception) {
            log.warn("Ollama недоступна: {}", e.message)
            GatewayResult.Failure(AppError.AiUnavailable)
        }

    private suspend fun askUntilReliable(factSheet: String, language: Language): GatewayResult<TrainingAnalysis> {
        val question = listOf(ChatMessage("system", systemPrompt(language)), ChatMessage("user", factSheet))
        var messages = question
        repeat(ATTEMPTS) {
            val content = ollama.ask(messages, replySchema)
            val problem = when (val checked = check(content, factSheet)) {
                is Checked.Good -> return GatewayResult.Success(checked.analysis)
                is Checked.Bad -> checked.problem
            }
            // Сам ответ в лог не пишем: в нём тренировка бегуна
            log.warn("Ответ модели не прошёл проверку: {}", problem)
            // Показываем модели её ошибку: со второго раза она обычно исправляется
            messages = question + ChatMessage("assistant", content) + ChatMessage("user", "$problem Rewrite the whole answer.")
        }
        return GatewayResult.Failure(AppError.AnalysisUnreliable)
    }

    private sealed interface Checked {
        data class Good(val analysis: TrainingAnalysis) : Checked
        data class Bad(val problem: String) : Checked
    }

    private fun check(content: String, factSheet: String): Checked {
        val analysis = try {
            ollama.decode(content, TrainingAnalysis.serializer())
        } catch (_: SerializationException) {
            return Checked.Bad("The answer is not valid JSON.")
        }
        val parts = listOf(analysis.summary, analysis.pace, analysis.attention)
        if (parts.any { it.isBlank() || it.length > MAX_PART_LENGTH }) return Checked.Bad("Every field needs one or two short sentences.")
        val invented = inventedNumbers(parts.joinToString("\n"), factSheet)
        if (invented.isNotEmpty()) return Checked.Bad("These numbers are not in the facts: ${invented.joinToString()}.")
        return Checked.Good(analysis)
    }

    internal companion object {
        const val TOTAL_TIMEOUT_MILLIS = 120_000L
        private const val ATTEMPTS = 2
        private const val MAX_PART_LENGTH = 600

        // «RUSSIAN» → «Russian»: так язык понятен и маленькой модели
        private fun systemPrompt(language: Language) = """
You explain running data to an amateur runner in simple, friendly words. Write only in ${language.name.lowercase().replaceFirstChar(Char::uppercase)}.
The user message is a list of facts that were calculated by a program. They are all correct.
The facts are in English. Translate every word of them, including units such as min/km and feelings such as hard.

Rules:
- Use only these facts. Never calculate, estimate or round anything. Copy every number exactly as it is written, for example 5:25, not 5 minutes 25 seconds.
- Never mention a number that is not in the facts, not even in words such as twice or three times.
- Heart rate, weather, route, sleep, health and the reasons for anything are unknown. Do not guess them.
- Do not exaggerate: if the facts say hard, do not write very hard.
- No medical advice, no training advice, no target distances, times or paces.
- Address the runner directly and politely. No greetings, no lists, no markdown.

Fields, one or two short sentences each:
- summary: what was done and what went well.
- pace: what happened with the pace: even, slower in some repeats, faster or slower than before. If the facts say nothing about it, just name the average pace.
- attention: one thing from the facts worth noticing next time. Only name the fact, do not explain why it happened. If nothing stands out, say so.
""".trim()

        private val replySchema: JsonObject = Json.decodeFromString(
            """
            {
              "type": "object",
              "properties": {
                "summary": {"type": "string"},
                "pace": {"type": "string"},
                "attention": {"type": "string"}
              },
              "required": ["summary", "pace", "attention"]
            }
            """,
        )
    }
}
