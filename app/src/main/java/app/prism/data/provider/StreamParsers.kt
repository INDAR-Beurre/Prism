package app.prism.data.provider

import com.google.gson.Gson
import com.google.gson.JsonObject

/** Accumulates streaming deltas and token usage across SSE events for one provider. */
class StreamAccumulator {
    val text = StringBuilder()
    var outputTokens: Int = 0
    var inputTokens: Int = 0

    fun append(piece: String): String {
        text.append(piece)
        return piece
    }

    fun toOutcome(): StreamOutcome = StreamOutcome(text.toString(), outputTokens, inputTokens)
}

/**
 * Pure JSON/SSE event parsers for OpenAI Responses, Anthropic Messages, and Gemini
 * (both Code Assist wrapped `response` payloads and AI Studio top-level payloads).
 * Separated from networking so exact wire-format behavior is unit-tested.
 */
object StreamParsers {
    private val gson = Gson()

    /** Returns non-null error message if the stream reported a fatal error; emits text deltas via [emit]. */
    fun feedOpenAi(obj: JsonObject, eventName: String?, emit: (String) -> Unit, acc: StreamAccumulator): String? {
        val type = obj.get("type")?.asString ?: eventName.orEmpty()
        return when {
            type == "response.output_text.delta" || type.endsWith(".output_text.delta") -> {
                obj.get("delta")?.asString?.let { emit(it) }
                null
            }
            type == "response.failed" -> {
                obj.getAsJsonObject("response")?.getAsJsonObject("error")?.get("message")?.asString
                    ?: obj.getAsJsonObject("error")?.get("message")?.asString
                    ?: "OpenAI response failed"
            }
            type == "error" -> {
                obj.get("message")?.asString
                    ?: obj.getAsJsonObject("error")?.get("message")?.asString
                    ?: "OpenAI stream error"
            }
            type == "response.completed" || type == "response.done" -> {
                val usage = obj.getAsJsonObject("response")?.getAsJsonObject("usage")
                acc.outputTokens = usage?.get("output_tokens")?.asInt ?: acc.outputTokens
                acc.inputTokens = usage?.get("input_tokens")?.asInt ?: acc.inputTokens
                null
            }
            else -> null
        }
    }

    fun feedClaude(obj: JsonObject, eventName: String?, emit: (String) -> Unit, acc: StreamAccumulator): String? {
        val type = obj.get("type")?.asString ?: eventName.orEmpty()
        return when (type) {
            "content_block_delta" -> {
                val delta = obj.getAsJsonObject("delta")
                if (delta?.get("type")?.asString == "text_delta") {
                    delta.get("text")?.asString?.let { emit(it) }
                }
                null
            }
            "message_start" -> {
                acc.inputTokens = obj.getAsJsonObject("message")?.getAsJsonObject("usage")?.get("input_tokens")?.asInt ?: acc.inputTokens
                null
            }
            "message_delta" -> {
                acc.outputTokens = obj.getAsJsonObject("usage")?.get("output_tokens")?.asInt ?: acc.outputTokens
                null
            }
            "error" -> obj.getAsJsonObject("error")?.get("message")?.asString ?: "Anthropic stream error"
            else -> null
        }
    }

    /** Emits non-thought text parts from Gemini or Code Assist SSE chunks. */
    fun feedGemini(obj: JsonObject, emit: (String) -> Unit, acc: StreamAccumulator): String? {
        val inner = obj.getAsJsonObject("response") ?: obj
        val cands = inner.getAsJsonArray("candidates")
        if (cands != null && cands.size() > 0) {
            val cand = cands[0].asJsonObject
            val parts = cand.getAsJsonObject("content")?.getAsJsonArray("parts")
            if (parts != null) {
                for (p in parts) {
                    val part = p.asJsonObject
                    if (part.get("thought")?.asBoolean == true) continue
                    val piece = part.get("text")?.asString
                    if (!piece.isNullOrEmpty()) emit(piece)
                }
            }
        }
        val usage = inner.getAsJsonObject("usageMetadata")
        if (usage != null) {
            acc.outputTokens = usage.get("candidatesTokenCount")?.asInt ?: acc.outputTokens
            acc.inputTokens = usage.get("promptTokenCount")?.asInt ?: acc.inputTokens
        }
        return null
    }

    /** Emits text deltas from DeepSeek's OpenAI-compatible chat-completions SSE stream. */
    fun feedDeepSeek(obj: JsonObject, emit: (String) -> Unit, acc: StreamAccumulator): String? {
        obj.get("error")?.let { err ->
            if (err.isJsonObject) {
                val msg = err.asJsonObject.get("message")?.asString
                if (!msg.isNullOrBlank()) return msg
            } else if (err.isJsonPrimitive) {
                return err.asString
            }
        }
        val choices = obj.getAsJsonArray("choices")
        if (choices != null && choices.size() > 0) {
            val choice = choices[0].asJsonObject
            val delta = choice.getAsJsonObject("delta")
            val piece = delta?.get("content")?.asString
            if (!piece.isNullOrEmpty()) emit(piece)
        }
        val usage = obj.getAsJsonObject("usage")
        if (usage != null) {
            acc.outputTokens = usage.get("completion_tokens")?.asInt ?: acc.outputTokens
            acc.inputTokens = usage.get("prompt_tokens")?.asInt ?: acc.inputTokens
        }
        return null
    }

    fun fromJsonOrNull(data: String): JsonObject? {
        val d = data.trim()
        if (d.isEmpty() || d == "[DONE]") return null
        return runCatching { gson.fromJson(d, JsonObject::class.java) }.getOrNull()
    }
}
