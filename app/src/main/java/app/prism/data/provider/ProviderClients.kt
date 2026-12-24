package app.prism.data.provider

import app.prism.core.model.ProviderId
import app.prism.data.auth.OAuthManager
import app.prism.data.security.CredentialStore
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.job
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class StreamRequest(
    val modelId: String,
    val systemPrompt: String,
    val messages: List<ChatMessage>,
)

data class StreamOutcome(
    val text: String,
    val outputTokens: Int = 0,
    val inputTokens: Int = 0,
)

interface LlmClient {
    suspend fun stream(request: StreamRequest, onDelta: (String) -> Unit): StreamOutcome
}

/**
 * Executes real streaming HTTP calls for OpenAI (Responses + Codex backend), Anthropic (Messages),
 * and Google (Code Assist Gemini + AI Studio Generative Language), cancelling sockets immediately
 * when a coroutine is cancelled.
 */
class NetworkProviderClients(
    private val credentials: CredentialStore,
    private val oauth: OAuthManager,
) {
    private val gson = Gson()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    private val streamHttp = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS) // SSE streams can idle during model thinking
        .callTimeout(0, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val activeCalls = ConcurrentHashMap<ProviderId, MutableSet<Call>>()

    fun cancelAll() {
        activeCalls.values.flatten().forEach { it.cancel() }
        activeCalls.clear()
    }

    fun cancelProvider(provider: ProviderId) {
        activeCalls[provider]?.forEach { it.cancel() }
    }

    suspend fun stream(
        provider: ProviderId,
        request: StreamRequest,
        forceRefresh: Boolean = false,
        onDelta: (String) -> Unit,
    ): StreamOutcome = withContext(Dispatchers.IO) {
        val auth = credentials.preferredAuth(provider)
        var attempt = 0
        while (true) {
            attempt++
            try {
                return@withContext executeOnce(provider, auth == app.prism.core.model.AuthMethod.OAUTH_SUBSCRIPTION, request, onDelta, forceRefresh = forceRefresh || attempt > 1)
            } catch (e: AuthHttpException) {
                if (attempt == 1 && auth == app.prism.core.model.AuthMethod.OAUTH_SUBSCRIPTION) {
                    // Try one forced token refresh and retry transparently.
                    continue
                }
                throw IllegalStateException(e.message, e)
            }
        }
        throw IllegalStateException("Stream retry loop exited unexpectedly")
    }

    private class AuthHttpException(message: String) : Exception(message)

    private suspend fun executeOnce(
        provider: ProviderId,
        useOAuth: Boolean,
        req: StreamRequest,
        onDelta: (String) -> Unit,
        forceRefresh: Boolean,
    ): StreamOutcome = withContext(Dispatchers.IO) {
        val call: Call
        val url: String
        val body: String
        val headers = mutableMapOf<String, String>("Content-Type" to "application/json", "Accept" to "text/event-stream")

        when (provider) {
            ProviderId.CHATGPT -> {
                val messages = Transcript.normalizeAlternating(req.messages, "assistant")
                val input = JsonArray()
                for (m in messages) {
                    val item = JsonObject().apply {
                        addProperty("type", "message")
                        addProperty("role", m.role)
                        add("content", JsonArray().apply {
                            add(JsonObject().apply {
                                addProperty("type", if (m.role == "user") "input_text" else "output_text")
                                addProperty("text", m.text)
                            })
                        })
                    }
                    input.add(item)
                }
                val payload = JsonObject().apply {
                    addProperty("model", req.modelId)
                    addProperty("store", false)
                    addProperty("stream", true)
                    addProperty("instructions", req.systemPrompt)
                    add("input", input)
                    add("text", JsonObject().apply { addProperty("verbosity", "medium") })
                }
                body = gson.toJson(payload)
                if (useOAuth) {
                    val token = oauth.validAccessToken(provider, forceRefresh = forceRefresh)
                    url = "https://chatgpt.com/backend-api/codex/responses"
                    headers["Authorization"] = "Bearer $token"
                    val acct = oauth.accountIdForOpenAi()
                    if (acct.isNotBlank()) headers["chatgpt-account-id"] = acct
                    headers["OpenAI-Beta"] = "responses=experimental"
                    headers["originator"] = "codex_cli_rs"
                    headers["User-Agent"] = "codex_cli_rs/0.1.0"
                    headers["session-id"] = UUID.randomUUID().toString()
                } else {
                    val key = credentials.loadApiKey(provider)?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("OpenAI API key not set. Add it in Connections.")
                    url = "https://api.openai.com/v1/responses"
                    headers["Authorization"] = "Bearer $key"
                }
            }

            ProviderId.CLAUDE -> {
                val messages = Transcript.normalizeAlternating(req.messages, "assistant")
                val msgArr = JsonArray()
                for (m in messages) {
                    msgArr.add(JsonObject().apply {
                        addProperty("role", m.role)
                        add("content", JsonArray().apply {
                            add(JsonObject().apply {
                                addProperty("type", "text")
                                addProperty("text", m.text)
                            })
                        })
                    })
                }
                val payload = JsonObject().apply {
                    addProperty("model", req.modelId)
                    addProperty("max_tokens", 8192)
                    addProperty("stream", true)
                    if (useOAuth) {
                        add("system", JsonArray().apply {
                            add(JsonObject().apply {
                                addProperty("type", "text")
                                addProperty("text", "You are Claude Code, Anthropic's CLI for Claude.")
                            })
                            if (req.systemPrompt.isNotBlank()) {
                                add(JsonObject().apply {
                                    addProperty("type", "text")
                                    addProperty("text", req.systemPrompt)
                                })
                            }
                        })
                    } else {
                        addProperty("system", req.systemPrompt)
                    }
                    add("messages", msgArr)
                }
                body = gson.toJson(payload)
                url = "https://api.anthropic.com/v1/messages"
                headers["anthropic-version"] = "2023-06-01"
                if (useOAuth) {
                    val token = oauth.validAccessToken(provider, forceRefresh = forceRefresh)
                    headers["Authorization"] = "Bearer $token"
                    headers["anthropic-beta"] = "claude-code-20250219,oauth-2025-04-20"
                    headers["user-agent"] = "claude-cli/2.1.322"
                    headers["x-app"] = "cli"
                    headers["anthropic-dangerous-direct-browser-access"] = "true"
                } else {
                    val key = credentials.loadApiKey(provider)?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("Anthropic API key not set. Add it in Connections.")
                    headers["x-api-key"] = key
                }
            }

            ProviderId.GEMINI -> {
                val messages = Transcript.normalizeAlternating(req.messages, "model")
                val contents = JsonArray()
                for (m in messages) {
                    contents.add(JsonObject().apply {
                        addProperty("role", m.role)
                        add("parts", JsonArray().apply {
                            add(JsonObject().apply { addProperty("text", m.text) })
                        })
                    })
                }
                val genConfig = JsonObject().apply { addProperty("maxOutputTokens", 8192) }
                val vertexReq = JsonObject().apply {
                    add("contents", contents)
                    if (req.systemPrompt.isNotBlank()) {
                        add("systemInstruction", JsonObject().apply {
                            addProperty("role", "user")
                            add("parts", JsonArray().apply {
                                add(JsonObject().apply { addProperty("text", req.systemPrompt) })
                            })
                        })
                    }
                    add("generationConfig", genConfig)
                }
                val modelClean = req.modelId.removePrefix("models/")
                if (useOAuth) {
                    var token = oauth.validAccessToken(provider, forceRefresh = forceRefresh)
                    var projectId = credentials.loadOAuth(provider)?.projectId.orEmpty()
                    if (projectId.isBlank()) {
                        projectId = oauth.ensureCodeAssistProject(token)
                        val cur = credentials.loadOAuth(provider)
                        if (cur != null) credentials.saveOAuth(provider, cur.copy(projectId = projectId))
                    }
                    url = "https://cloudcode-pa.googleapis.com/v1internal:streamGenerateContent?alt=sse"
                    body = gson.toJson(JsonObject().apply {
                        addProperty("model", modelClean)
                        addProperty("project", projectId)
                        addProperty("user_prompt_id", UUID.randomUUID().toString())
                        add("request", vertexReq)
                    })
                    headers["Authorization"] = "Bearer $token"
                    headers["User-Agent"] = "GeminiCLI/1.0.0"
                } else {
                    val key = credentials.loadApiKey(provider)?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("Gemini API key not set. Add it in Connections.")
                    url = "https://generativelanguage.googleapis.com/v1beta/models/$modelClean:streamGenerateContent?alt=sse"
                    body = gson.toJson(vertexReq)
                    headers["x-goog-api-key"] = key
                }
            }
        }

        val builder = Request.Builder().url(url).post(body.toRequestBody(jsonType))
        for ((k, v) in headers) builder.header(k, v)
        call = streamHttp.newCall(builder.build())

        val set = activeCalls.getOrPut(provider) { ConcurrentHashMap.newKeySet() }
        set.add(call)
        val jobHandle = currentCoroutineContext().job.invokeOnCompletion { cause ->
            if (cause != null) call.cancel()
        }

        try {
            call.execute().use { resp ->
                if (resp.code == 401 && useOAuth && !forceRefresh) {
                    throw AuthHttpException("Authentication expired (HTTP 401)")
                }
                if (resp.code == 401 || resp.code == 403) {
                    throw AuthHttpException(OAuthManager.parseHttpError(resp.code, resp.body?.string().orEmpty()))
                }
                if (!resp.isSuccessful) {
                    throw IllegalStateException(OAuthManager.parseHttpError(resp.code, resp.body?.string().orEmpty()))
                }
                val src = resp.body?.source() ?: throw IllegalStateException("Empty response body from ${provider.displayName}")
                val fullText = StringBuilder()
                var outTokens = 0
                var inTokens = 0
                var stopMessage: String? = null

                val acc = StreamAccumulator()
                Sse.read(src) { ev ->
                    currentCoroutineContext().ensureActive()
                    val obj = StreamParsers.fromJsonOrNull(ev.data) ?: return@read
                    val err = when (provider) {
                        ProviderId.CHATGPT -> StreamParsers.feedOpenAi(obj, ev.event, { piece ->
                            acc.append(piece)
                            onDelta(piece)
                        }, acc)
                        ProviderId.CLAUDE -> StreamParsers.feedClaude(obj, ev.event, { piece ->
                            acc.append(piece)
                            onDelta(piece)
                        }, acc)
                        ProviderId.GEMINI -> StreamParsers.feedGemini(obj, { piece ->
                            acc.append(piece)
                            onDelta(piece)
                        }, acc)
                    }
                    if (err != null) throw IllegalStateException(err)
                }
                fullText.append(acc.text)
                outTokens = acc.outputTokens
                inTokens = acc.inputTokens

                if (fullText.isEmpty()) {
                    val msg = stopMessage ?: if (inTokens > 0) "The model returned no text (it may have refused or used thinking tokens). Try rephrasing." else "No text came back from ${provider.displayName}. Check model name and account access."
                    throw IllegalStateException(msg)
                }
                StreamOutcome(fullText.toString(), outTokens, inTokens)
            }
        } finally {
            jobHandle.dispose()
            set.remove(call)
            if (set.isEmpty()) activeCalls.remove(provider, set)
        }
    }
}

/** Quick non-streaming ping to verify a saved connection actually authenticates. */
suspend fun NetworkProviderClients.testConnection(provider: ProviderId, modelId: String): String {
    val out = stream(
        provider,
        StreamRequest(modelId = modelId, systemPrompt = "Reply with the single word: OK", messages = listOf(ChatMessage("user", "Ping"))),
        onDelta = {},
    )
    return out.text.trim().take(80).ifBlank { "OK" }
}
