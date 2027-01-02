package com.runtrack.server.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/** Реплика в разговоре с моделью: system это задание, user вопрос, assistant прошлый ответ самой модели. */
@Serializable
internal data class ChatMessage(val role: String, val content: String)

/** Общая для всех адаптеров часть: как поговорить с Ollama. О тренировках ничего не знает. */
internal class OllamaClient(
    private val baseUrl: String,
    private val model: String,
    engine: HttpClientEngine = CIO.create(),
    /** Сюда входит и очередь: модель отвечает по одному, а первый запрос ещё и загружает её в память. */
    timeoutMillis: Long = 60_000,
) {
    // Ollama присылает и служебные поля, они нам не нужны
    private val json = Json { ignoreUnknownKeys = true }

    private val client = HttpClient(engine) {
        // Ответ с кодом ошибки (например, модель не скачана) превращается в исключение
        expectSuccess = true
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) { requestTimeoutMillis = timeoutMillis }
    }

    /** Возвращает JSON модели как есть. [schema] это JSON Schema: Ollama не даст модели ответить в другом формате. */
    suspend fun ask(messages: List<ChatMessage>, schema: JsonObject): String =
        client.post("$baseUrl/api/chat") {
            contentType(ContentType.Application.Json)
            setBody(
                ChatRequest(
                    model = model,
                    messages = messages,
                    format = schema,
                    stream = false,
                    think = false,
                    options = Options(temperature = 0.2, maxTokens = MAX_TOKENS),
                ),
            )
        }.body<ChatResponse>().message.content

    fun <T> decode(content: String, serializer: KSerializer<T>): T = json.decodeFromString(serializer, content)

    // Значений по умолчанию здесь нет намеренно: такие поля kotlinx.serialization не пишет в JSON
    @Serializable
    private data class ChatRequest(
        val model: String,
        val messages: List<ChatMessage>,
        val format: JsonObject,
        /** false, иначе Ollama пришлёт ответ по кусочкам. */
        val stream: Boolean,
        /** false: Qwen иначе долго рассуждает вслух, а ответ от этого почти не меняется. */
        val think: Boolean,
        val options: Options,
    )

    @Serializable
    private data class Options(
        /** Близко к нулю: нужен точный пересказ, а не фантазия. */
        val temperature: Double,
        /** Сколько модель может написать. Зациклившись, она иначе занимала бы видеокарту до таймаута. */
        @SerialName("num_predict") val maxTokens: Int,
    )

    @Serializable
    private data class ChatResponse(val message: ChatMessage)

    private companion object {
        const val MAX_TOKENS = 1_500
    }
}
