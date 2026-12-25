package app.prism.data.provider

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject

/**
 * Pure JSON request body builders for OpenAI (Codex Responses + Responses API),
 * Anthropic Messages, and Gemini (Code Assist `request` + AI Studio body), including
 * multimodal base64 JPEG image blocks.
 * Kept pure so unit tests verify exact wire payloads without network.
 */
object ProviderPayloads {
    private val gson = Gson()

    fun buildOpenAiBody(model: String, systemPrompt: String, messages: List<ChatMessage>, images: List<String>): String {
        val input = JsonArray()
        val lastUserIndex = messages.indexOfLast { it.role == "user" }
        messages.forEachIndexed { idx, m ->
            val content = JsonArray()
            if (m.role == "user" && idx == lastUserIndex) {
                for (b64 in images) {
                    content.add(JsonObject().apply {
                        addProperty("type", "input_image")
                        addProperty("image_url", "data:image/jpeg;base64,$b64")
                    })
                }
            }
            content.add(JsonObject().apply {
                addProperty("type", if (m.role == "user") "input_text" else "output_text")
                addProperty("text", m.text)
            })
            input.add(JsonObject().apply {
                addProperty("type", "message")
                addProperty("role", m.role)
                add("content", content)
            })
        }
        return gson.toJson(JsonObject().apply {
            addProperty("model", model)
            addProperty("store", false)
            addProperty("stream", true)
            addProperty("instructions", systemPrompt)
            add("input", input)
            add("text", JsonObject().apply { addProperty("verbosity", "medium") })
        })
    }

    fun buildClaudeBody(model: String, systemPrompt: String, messages: List<ChatMessage>, images: List<String>, useOAuth: Boolean): String {
        val msgArr = JsonArray()
        val lastUserIndex = messages.indexOfLast { it.role == "user" }
        messages.forEachIndexed { idx, m ->
            val content = JsonArray()
            if (m.role == "user" && idx == lastUserIndex) {
                for (b64 in images) {
                    content.add(JsonObject().apply {
                        addProperty("type", "image")
                        add("source", JsonObject().apply {
                            addProperty("type", "base64")
                            addProperty("media_type", "image/jpeg")
                            addProperty("data", b64)
                        })
                    })
                }
            }
            content.add(JsonObject().apply {
                addProperty("type", "text")
                addProperty("text", m.text)
            })
            msgArr.add(JsonObject().apply {
                addProperty("role", m.role)
                add("content", content)
            })
        }
        return gson.toJson(JsonObject().apply {
            addProperty("model", model)
            addProperty("max_tokens", 8192)
            addProperty("stream", true)
            if (useOAuth) {
                add("system", JsonArray().apply {
                    add(JsonObject().apply {
                        addProperty("type", "text")
                        addProperty("text", "You are Claude Code, Anthropic's official CLI for Claude.")
                    })
                    if (systemPrompt.isNotBlank()) {
                        add(JsonObject().apply {
                            addProperty("type", "text")
                            addProperty("text", systemPrompt)
                        })
                    }
                })
            } else {
                addProperty("system", systemPrompt)
            }
            add("messages", msgArr)
        })
    }

    /** OpenAI-compatible chat-completions body used by DeepSeek's API. */
    fun buildDeepSeekBody(model: String, systemPrompt: String, messages: List<ChatMessage>, images: List<String>): String {
        val arr = JsonArray()
        if (systemPrompt.isNotBlank()) {
            arr.add(JsonObject().apply {
                addProperty("role", "system")
                addProperty("content", systemPrompt)
            })
        }
        messages.forEach { m ->
            arr.add(JsonObject().apply {
                addProperty("role", m.role)
                addProperty("content", m.text)
            })
        }
        return gson.toJson(JsonObject().apply {
            addProperty("model", model)
            addProperty("stream", true)
            add("messages", arr)
        })
    }

    /** Returns inner `request` object shared by AI Studio and Code Assist (`request` field). */
    fun buildGeminiInnerRequest(systemPrompt: String, messages: List<ChatMessage>, images: List<String>): JsonObject {
        val contents = JsonArray()
        val lastUserIndex = messages.indexOfLast { it.role == "user" }
        messages.forEachIndexed { idx, m ->
            val parts = JsonArray()
            if (m.role == "user" && idx == lastUserIndex) {
                for (b64 in images) {
                    parts.add(JsonObject().apply {
                        add("inlineData", JsonObject().apply {
                            addProperty("mimeType", "image/jpeg")
                            addProperty("data", b64)
                        })
                    })
                }
            }
            parts.add(JsonObject().apply { addProperty("text", m.text) })
            contents.add(JsonObject().apply {
                addProperty("role", m.role)
                add("parts", parts)
            })
        }
        return JsonObject().apply {
            add("contents", contents)
            if (systemPrompt.isNotBlank()) {
                add("systemInstruction", JsonObject().apply {
                    addProperty("role", "user")
                    add("parts", JsonArray().apply {
                        add(JsonObject().apply { addProperty("text", systemPrompt) })
                    })
                })
            }
            add("generationConfig", JsonObject().apply { addProperty("maxOutputTokens", 8192) })
        }
    }
}
