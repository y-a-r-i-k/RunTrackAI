package com.runtrack.server.ai

import com.runtrack.domain.ai.ParseResult
import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.ai.workoutFromSegments
import com.runtrack.domain.model.Segment
import com.runtrack.domain.model.WorkoutType
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.slf4j.LoggerFactory

/**
 * Адаптер порта WorkoutParser к Ollama. Лежит в server, чтобы ядро не знало про HTTP и LLM.
 * Это заготовка: промпт ещё предстоит подобрать.
 */
class OllamaWorkoutParser internal constructor(private val ollama: OllamaClient) : WorkoutParser {

    private val log = LoggerFactory.getLogger(OllamaWorkoutParser::class.java)

    // Язык модели не называем: она определяет его сама
    override suspend fun parse(text: String, language: Language): ParseResult =
        try {
            val reply = askModel(text)
            ParseResult.Success(workoutFromSegments(reply.type, reply.segments, reply.feeling))
        } catch (e: CancellationException) {
            // Отмену корутины глотать нельзя: иначе отменённый запрос продолжит работать
            throw e
        } catch (e: IllegalArgumentException) {
            // Модель ответила, но JSON неверный или числа не прошли проверку в домене
            log.warn("Непригодный ответ модели: {}", e.message)
            ParseResult.Failure(AppError.AiNotUnderstood)
        } catch (e: Exception) {
            log.warn("Ollama недоступна: {}", e.message)
            ParseResult.Failure(AppError.AiUnavailable)
        }

    private suspend fun askModel(text: String): ModelReply {
        val content = ollama.ask(listOf(ChatMessage("system", SYSTEM_PROMPT), ChatMessage("user", text)), replySchema)
        return ollama.decode(content, ModelReply.serializer())
    }

    /** То, что просим у модели. Итоговых сумм здесь нет намеренно: их считает код. */
    @Serializable
    private data class ModelReply(
        val type: WorkoutType,
        val segments: List<Segment>,
        val feeling: Int? = null,
    )

    private companion object {
        const val SYSTEM_PROMPT = """
Ты разбираешь записи бегуна в JSON. Запись может быть на любом языке. Не считай итоговые суммы и ничего не придумывай.
segments: серии отрезков. reps - повторы, distanceMeters - длина одного отрезка в метрах,
timeSecMin и timeSecMax - время одного отрезка в секундах, restSec - отдых в секундах (0, если не указан).
Обычная пробежка - это один отрезок с reps = 1.
Если время не указано, поставь timeSecMin и timeSecMax равными 0.
feeling: самочувствие от 1 до 5 или null, если о нём не сказано.
"""

        val replySchema: JsonObject = Json.decodeFromString(
            """
            {
              "type": "object",
              "properties": {
                "type": {"type": "string", "enum": ["EASY", "LONG", "INTERVALS", "TEMPO", "RACE"]},
                "segments": {
                  "type": "array",
                  "items": {
                    "type": "object",
                    "properties": {
                      "reps": {"type": "integer"},
                      "distanceMeters": {"type": "integer"},
                      "timeSecMin": {"type": "integer"},
                      "timeSecMax": {"type": "integer"},
                      "restSec": {"type": "integer"}
                    },
                    "required": ["reps", "distanceMeters", "timeSecMin", "timeSecMax", "restSec"]
                  }
                },
                "feeling": {"type": ["integer", "null"]}
              },
              "required": ["type", "segments", "feeling"]
            }
            """,
        )
    }
}
