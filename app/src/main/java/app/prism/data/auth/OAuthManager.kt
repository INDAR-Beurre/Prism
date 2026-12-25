package app.prism.data.auth

import app.prism.core.model.ProviderId
import app.prism.data.security.CredentialStore
import app.prism.data.security.StoredOAuth
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Subscription OAuth flows verified against each provider's official CLI and public client contracts:
 * - ChatGPT (Codex public client `app_EMoamEEZ73f0CkXaXp7hrann`) -> ChatGPT plan Codex Responses backend
 * - Claude Pro/Max (`9d1c250a-e61b-44d9-88ed-5944d1962f5e`) -> Anthropic Messages with OAuth beta
 * - Google (installed-app OAuth client configured via local.properties -> BuildConfig) -> Code Assist / Gemini
 *
 * PKCE S256 everywhere, state verified, refresh tokens rotated and persisted atomically under a Mutex.
 */
class OAuthManager(private val credentials: CredentialStore) {
    private val gson = Gson()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .build()

    private val refreshMutexes = mapOf(
        ProviderId.CHATGPT to Mutex(),
        ProviderId.CLAUDE to Mutex(),
        ProviderId.GEMINI to Mutex(),
    )

    class PendingFlow(
        val provider: ProviderId,
        val verifier: String,
        val state: String,
        val redirectUri: String,
        val useCopyCodeRedirect: Boolean,
        val authUrl: String,
        internal val server: LoopbackCallbackServer?,
    ) {
        fun close() { server?.close() }
    }

    fun openFlow(
        provider: ProviderId,
        copyCodeOnly: Boolean = false,
        scope: CoroutineScope,
    ): PendingFlow {
        val verifier = Pkce.generateVerifier()
        val challenge = Pkce.challengeS256(verifier)
        val state = Pkce.randomUrlSafe(24)

        when (provider) {
            ProviderId.CHATGPT -> {
                val server = try { LoopbackCallbackServer(1455, "127.0.0.1", "/auth/callback", expectedState = state) } catch (_: Exception) { null }
                val redirect = server?.boundRedirectUri ?: "http://127.0.0.1:1455/auth/callback"
                server?.startListening(scope)
                val params = linkedMapOf(
                    "response_type" to "code",
                    "client_id" to OPENAI_CLIENT_ID,
                    "redirect_uri" to redirect,
                    "scope" to "openid profile email offline_access",
                    "code_challenge" to challenge,
                    "code_challenge_method" to "S256",
                    "state" to state,
                    "codex_cli_simplified_flow" to "true",
                    "id_token_add_organizations" to "true",
                    "originator" to "codex_cli_rs",
                )
                return PendingFlow(
                    provider, verifier, state, redirect, useCopyCodeRedirect = false,
                    authUrl = "https://auth.openai.com/oauth/authorize?" + toQuery(params),
                    server = server,
                )
            }
            ProviderId.CLAUDE -> {
                if (copyCodeOnly) {
                    val redirect = CLAUDE_COPY_CODE_REDIRECT
                    val params = linkedMapOf(
                        "code" to "true",
                        "client_id" to CLAUDE_CLIENT_ID,
                        "response_type" to "code",
                        "redirect_uri" to redirect,
                        "scope" to CLAUDE_SCOPES,
                        "code_challenge" to challenge,
                        "code_challenge_method" to "S256",
                        "state" to state,
                    )
                    return PendingFlow(
                        provider, verifier, state, redirect, useCopyCodeRedirect = true,
                        authUrl = "https://claude.ai/oauth/authorize?" + toQuery(params),
                        server = null,
                    )
                } else {
                    val server = try { LoopbackCallbackServer(53692, "localhost", "/callback", expectedState = state) } catch (_: Exception) {
                        LoopbackCallbackServer(0, "localhost", "/callback", expectedState = state)
                    }
                    server.startListening(scope)
                    val redirect = server.boundRedirectUri
                    val params = linkedMapOf(
                        "code" to "true",
                        "client_id" to CLAUDE_CLIENT_ID,
                        "response_type" to "code",
                        "redirect_uri" to redirect,
                        "scope" to CLAUDE_SCOPES,
                        "code_challenge" to challenge,
                        "code_challenge_method" to "S256",
                        "state" to state,
                    )
                    return PendingFlow(
                        provider, verifier, state, redirect, useCopyCodeRedirect = false,
                        authUrl = "https://claude.ai/oauth/authorize?" + toQuery(params),
                        server = server,
                    )
                }
            }
            ProviderId.DEEPSEEK -> throw IllegalStateException("DeepSeek has no account sign-in here. Add an API key or use the DeepSeek web app.")
            ProviderId.GEMINI -> {
                val server = LoopbackCallbackServer(0, "127.0.0.1", "/oauth2callback", expectedState = state)
                server.startListening(scope)
                val redirect = server.boundRedirectUri
                val params = linkedMapOf(
                    "client_id" to GOOGLE_CLIENT_ID,
                    "redirect_uri" to redirect,
                    "response_type" to "code",
                    "scope" to "https://www.googleapis.com/auth/cloud-platform https://www.googleapis.com/auth/userinfo.email https://www.googleapis.com/auth/userinfo.profile",
                    "code_challenge" to challenge,
                    "code_challenge_method" to "S256",
                    "state" to state,
                    "access_type" to "offline",
                    "prompt" to "consent",
                )
                return PendingFlow(
                    provider, verifier, state, redirect, useCopyCodeRedirect = false,
                    authUrl = "https://accounts.google.com/o/oauth2/v2/auth?" + toQuery(params),
                    server = server,
                )
            }
        }
    }

    /**
     * Waits for either the loopback callback or the user's manual paste (via [manualInputs] channel),
     * exchanges the authorization code, and persists encrypted tokens. Never leaks tokens in errors.
     */
    suspend fun awaitAndExchange(
        flow: PendingFlow,
        manualInputs: kotlinx.coroutines.channels.ReceiveChannel<String>,
        timeoutMs: Long = 5 * 60 * 1000,
    ): StoredOAuth = withContext(Dispatchers.IO) {
        try {
            var rawCode = ""
            var rawState: String? = null
            var cameFromLoopback = false
            var manualWasUrl = false
            val loopServer = flow.server
            if (loopServer != null) {
                val race = kotlinx.coroutines.channels.Channel<Triple<OAuthCallbackResult, Boolean, Boolean>>(capacity = 4)
                val result: Triple<OAuthCallbackResult, Boolean, Boolean> = coroutineScope {
                    val mJob = launch {
                        try {
                            val text = manualInputs.receive()
                            val isUrl = text.contains("://") || text.contains("code=")
                            val (code, st) = Pkce.parseAuthorizationInput(text)
                            if (code == null) {
                                race.trySend(Triple(OAuthCallbackResult(null, null, "parse", emptyMap()), false, true))
                            } else {
                                race.trySend(Triple(OAuthCallbackResult(code, st, null, emptyMap()), false, isUrl))
                            }
                        } catch (e: Exception) {
                            race.trySend(Triple(OAuthCallbackResult(null, null, e.message ?: "cancelled", emptyMap()), false, false))
                        }
                    }
                    val lJob = launch {
                        try {
                            val res = loopServer.awaitCallback(timeoutMs)
                            race.trySend(Triple(res, true, true))
                        } catch (e: Exception) {
                            race.trySend(Triple(OAuthCallbackResult(null, null, e.message, emptyMap()), true, true))
                        }
                    }
                    try {
                        var winner: Triple<OAuthCallbackResult, Boolean, Boolean>? = null
                        while (winner == null) {
                            val item = race.receive()
                            val res = item.first
                            if (res.error != "parse" && res.code != null) {
                                winner = item
                            } else if (res.error != "parse") {
                                throw IllegalStateException("Sign-in failed: ${res.error ?: "no code returned"}")
                            } else {
                                // Malformed manual paste — throw clear input error for user feedback.
                                throw IllegalArgumentException("Couldn't find an authorization code in that text. Paste the full URL from your browser's address bar, or the code shown by the provider.")
                            }
                        }
                        winner!!
                    } finally {
                        mJob.cancel()
                        lJob.cancel()
                    }
                }
                rawCode = result.first.code!!
                rawState = result.first.state
                cameFromLoopback = result.second
                manualWasUrl = result.third
            } else {
                val text = kotlinx.coroutines.withTimeout(timeoutMs) { manualInputs.receive() }
                manualWasUrl = text.contains("://") || text.contains("code=")
                cameFromLoopback = false
                val (code, st) = Pkce.parseAuthorizationInput(text)
                if (code == null) throw IllegalArgumentException("No authorization code found in pasted text.")
                rawCode = code
                rawState = st
            }

            val redirectForExchange = flow.redirectUri
            if (cameFromLoopback || manualWasUrl) {
                if (rawState != flow.state) {
                    throw IllegalStateException("OAuth state missing or mismatched in callback. Return to the app and start a fresh sign-in to protect your account.")
                }
            } else if (rawState != null && rawState != flow.state) {
                throw IllegalStateException("OAuth state mismatch — this code belongs to a different sign-in attempt. Please try signing in again.")
            }

            val token = when (flow.provider) {
                ProviderId.CHATGPT -> exchangeOpenAi(rawCode, flow.verifier, redirectForExchange)
                ProviderId.CLAUDE -> exchangeClaude(rawCode, rawState ?: flow.state, flow.verifier, redirectForExchange)
                ProviderId.GEMINI -> exchangeGoogle(rawCode, flow.verifier, redirectForExchange)
                ProviderId.DEEPSEEK -> throw IllegalStateException("DeepSeek uses an API key, not OAuth.")
            }
            credentials.saveOAuth(flow.provider, token)
            token
        } finally {
            flow.close()
        }
    }

    private fun exchangeOpenAi(code: String, verifier: String, redirectUri: String): StoredOAuth {
        val body = FormBody.Builder()
            .add("grant_type", "authorization_code")
            .add("client_id", OPENAI_CLIENT_ID)
            .add("code", code)
            .add("code_verifier", verifier)
            .add("redirect_uri", redirectUri)
            .build()
        val json = postForm("https://auth.openai.com/oauth/token", body)
        val access = json.get("access_token")?.asString ?: throw IllegalStateException("OpenAI token response missing access_token")
        val refresh = json.get("refresh_token")?.asString.orEmpty()
        val expiresIn = json.get("expires_in")?.asLong ?: 3600L
        val accountId = extractChatGptAccountId(access).orEmpty()
        val email = json.get("id_token")?.asString?.let { decodeJwtPayload(it)?.get("email")?.asString }.orEmpty()
        return StoredOAuth(
            accessToken = access,
            refreshToken = refresh,
            expiresAtMs = System.currentTimeMillis() + expiresIn * 1000L - 3 * 60 * 1000L,
            clientId = OPENAI_CLIENT_ID,
            accountId = accountId,
            email = email,
            planLabel = "ChatGPT subscription",
        )
    }

    private fun exchangeClaude(code: String, state: String, verifier: String, redirectUri: String): StoredOAuth {
        val payload = JsonObject().apply {
            addProperty("grant_type", "authorization_code")
            addProperty("client_id", CLAUDE_CLIENT_ID)
            addProperty("code", code)
            addProperty("state", state)
            addProperty("redirect_uri", redirectUri)
            addProperty("code_verifier", verifier)
        }
        val json = postJson(CLAUDE_TOKEN_URL, payload)
        val access = json.get("access_token")?.asString ?: throw IllegalStateException("Anthropic token response missing access_token")
        val refresh = json.get("refresh_token")?.asString.orEmpty()
        val expiresIn = json.get("expires_in")?.asLong ?: 3600L
        return StoredOAuth(
            accessToken = access,
            refreshToken = refresh,
            expiresAtMs = System.currentTimeMillis() + expiresIn * 1000L - 5 * 60 * 1000L,
            clientId = CLAUDE_CLIENT_ID,
            planLabel = "Claude subscription",
        )
    }

    private suspend fun exchangeGoogle(code: String, verifier: String, redirectUri: String): StoredOAuth {
        val body = FormBody.Builder()
            .add("grant_type", "authorization_code")
            .add("client_id", GOOGLE_CLIENT_ID)
            .add("client_secret", GOOGLE_CLIENT_SECRET)
            .add("code", code)
            .add("code_verifier", verifier)
            .add("redirect_uri", redirectUri)
            .build()
        val json = postForm("https://oauth2.googleapis.com/token", body)
        val access = json.get("access_token")?.asString ?: throw IllegalStateException("Google token response missing access_token")
        val refresh = json.get("refresh_token")?.asString?.takeIf { it.isNotBlank() } ?: credentials.loadOAuth(ProviderId.GEMINI)?.refreshToken.orEmpty()
        val expiresIn = json.get("expires_in")?.asLong ?: 3600L
        val email = runCatching { fetchGoogleEmail(access) }.getOrDefault("")
        val projectId = runCatching { ensureCodeAssistProject(access) }.getOrDefault("")
        return StoredOAuth(
            accessToken = access,
            refreshToken = refresh,
            expiresAtMs = System.currentTimeMillis() + expiresIn * 1000L - 5 * 60 * 1000L,
            clientId = GOOGLE_CLIENT_ID,
            projectId = projectId,
            email = email,
            planLabel = "Google account",
        )
    }

    private fun fetchGoogleEmail(accessToken: String): String {
        val req = Request.Builder()
            .url("https://openidconnect.googleapis.com/v1/userinfo")
            .header("Authorization", "Bearer $accessToken")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return ""
            val obj = gson.fromJson(resp.body?.string().orEmpty(), JsonObject::class.java)
            return obj?.get("email")?.asString.orEmpty()
        }
    }

    /** Ensures the Google account has a Code Assist project, onboarding free tier automatically. */
    suspend fun ensureCodeAssistProject(accessToken: String, forceRefreshIf401: Boolean = false): String {
        val meta = JsonObject().apply {
            addProperty("ideType", "IDE_UNSPECIFIED")
            addProperty("platform", "PLATFORM_UNSPECIFIED")
            addProperty("pluginType", "GEMINI")
        }
        val loadBody = JsonObject().apply { add("metadata", meta) }
        val loadJson = postJsonAuth(
            "https://cloudcode-pa.googleapis.com/v1internal:loadCodeAssist",
            loadBody,
            accessToken,
        )
        fun projectFrom(el: com.google.gson.JsonElement?): String {
            if (el == null || el.isJsonNull) return ""
            if (el.isJsonPrimitive) return el.asString.removePrefix("projects/").ifBlank { "" }
            if (el.isJsonObject) {
                el.asJsonObject.get("id")?.asString?.let { return it }
            }
            return ""
        }
        projectFrom(loadJson.get("cloudaicompanionProject")).let { if (it.isNotBlank()) return it }

        // Not onboarded: pick default allowed tier (free tier uses Google's managed project — omit project).
        val tiers = loadJson.getAsJsonArray("allowedTiers")
        var tierId = "free-tier"
        if (tiers != null && tiers.size() > 0) {
            val defaultTier = tiers.firstOrNull { it.asJsonObject.get("isDefault")?.asBoolean == true } ?: tiers[0]
            tierId = defaultTier.asJsonObject.get("id")?.asString ?: tierId
        }
        val onboardBody = JsonObject().apply {
            addProperty("tierId", tierId)
            add("metadata", meta)
        }
        var op = postJsonAuth("https://cloudcode-pa.googleapis.com/v1internal:onboardUser", onboardBody, accessToken)
        var guard = 0
        while (op.get("done")?.asBoolean != true && guard < 40) {
            val name = op.get("name")?.asString ?: break
            delay(3000)
            op = getJsonAuth("https://cloudcode-pa.googleapis.com/v1internal/$name", accessToken)
            guard++
        }
        val respObj = op.getAsJsonObject("response")
        val projectEl = respObj?.get("cloudaicompanionProject")
        val pid = projectFrom(projectEl)
        if (pid.isNotBlank()) return pid
        throw IllegalStateException("Google account didn't return a Code Assist project. You can still use an AI Studio API key for Gemini.")
    }

    /** Returns a non-expiring access token, refreshing via the provider's refresh grant under a per-provider Mutex. */
    suspend fun validAccessToken(provider: ProviderId, forceRefresh: Boolean = false): String = withContext(Dispatchers.IO) {
        val mutex = refreshMutexes.getValue(provider)
        mutex.withLock {
            val current = credentials.loadOAuth(provider)
                ?: throw IllegalStateException("Not signed in to ${provider.displayName}. Connect your account in Connections.")
            val needsRefresh = forceRefresh || System.currentTimeMillis() >= current.expiresAtMs
            if (!needsRefresh) return@withLock current.accessToken
            if (current.refreshToken.isBlank()) {
                throw IllegalStateException("Session expired and has no refresh token. Please reconnect ${provider.displayName}.")
            }
            val updated = try {
                when (provider) {
                    ProviderId.CHATGPT -> {
                        val body = FormBody.Builder()
                            .add("grant_type", "refresh_token")
                            .add("client_id", current.clientId.ifBlank { OPENAI_CLIENT_ID })
                            .add("refresh_token", current.refreshToken)
                            .build()
                        val json = postForm("https://auth.openai.com/oauth/token", body)
                        val access = json.get("access_token")?.asString ?: throw IllegalStateException("Refresh missing access_token")
                        current.copy(
                            accessToken = access,
                            refreshToken = json.get("refresh_token")?.asString ?: current.refreshToken,
                            expiresAtMs = System.currentTimeMillis() + (json.get("expires_in")?.asLong ?: 3600L) * 1000L - 3 * 60 * 1000L,
                            accountId = extractChatGptAccountId(access) ?: current.accountId,
                        )
                    }
                    ProviderId.CLAUDE -> {
                        val payload = JsonObject().apply {
                            addProperty("grant_type", "refresh_token")
                            addProperty("client_id", CLAUDE_CLIENT_ID)
                            addProperty("refresh_token", current.refreshToken)
                        }
                        val json = postJson(CLAUDE_TOKEN_URL, payload)
                        val access = json.get("access_token")?.asString ?: throw IllegalStateException("Refresh missing access_token")
                        current.copy(
                            accessToken = access,
                            refreshToken = json.get("refresh_token")?.asString ?: current.refreshToken,
                            expiresAtMs = System.currentTimeMillis() + (json.get("expires_in")?.asLong ?: 3600L) * 1000L - 5 * 60 * 1000L,
                        )
                    }
                    ProviderId.DEEPSEEK -> throw IllegalStateException("DeepSeek uses an API key, not OAuth.")
                    ProviderId.GEMINI -> {
                        val body = FormBody.Builder()
                            .add("grant_type", "refresh_token")
                            .add("client_id", GOOGLE_CLIENT_ID)
                            .add("client_secret", GOOGLE_CLIENT_SECRET)
                            .add("refresh_token", current.refreshToken)
                            .build()
                        val json = postForm("https://oauth2.googleapis.com/token", body)
                        val access = json.get("access_token")?.asString ?: throw IllegalStateException("Refresh missing access_token")
                        current.copy(
                            accessToken = access,
                            expiresAtMs = System.currentTimeMillis() + (json.get("expires_in")?.asLong ?: 3600L) * 1000L - 5 * 60 * 1000L,
                        )
                    }
                }
            } catch (e: Exception) {
                throw IllegalStateException("${provider.displayName} session couldn't refresh (${e.message}). Reconnect your account in Connections.", e)
            }
            credentials.saveOAuth(provider, updated)
            updated.accessToken
        }
    }

    fun accountIdForOpenAi(): String {
        val oauth = credentials.loadOAuth(ProviderId.CHATGPT)
        val fromToken = oauth?.accessToken?.let { extractChatGptAccountId(it) }
        return oauth?.accountId?.takeIf { it.isNotBlank() } ?: fromToken.orEmpty()
    }

    private fun postForm(url: String, form: FormBody): JsonObject {
        val req = Request.Builder().url(url)
            .header("Accept", "application/json")
            .post(form).build()
        http.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw IllegalStateException(parseHttpError(resp.code, text))
            return gson.fromJson(text, JsonObject::class.java)
        }
    }

    private fun postJson(url: String, jsonBody: JsonObject): JsonObject {
        val req = Request.Builder().url(url)
            .header("Accept", "application/json")
            .post(gson.toJson(jsonBody).toRequestBody(jsonMedia))
            .build()
        http.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw IllegalStateException(parseHttpError(resp.code, text))
            return gson.fromJson(text, JsonObject::class.java)
        }
    }

    private fun postJsonAuth(url: String, jsonBody: JsonObject, accessToken: String): JsonObject {
        val req = Request.Builder().url(url)
            .header("Accept", "application/json")
            .header("Authorization", "Bearer $accessToken")
            .header("Content-Type", "application/json")
            .post(gson.toJson(jsonBody).toRequestBody(jsonMedia))
            .build()
        http.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw IllegalStateException(parseHttpError(resp.code, text))
            return gson.fromJson(text, JsonObject::class.java)
        }
    }

    private fun getJsonAuth(url: String, accessToken: String): JsonObject {
        val req = Request.Builder().url(url)
            .header("Accept", "application/json")
            .header("Authorization", "Bearer $accessToken")
            .build()
        http.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw IllegalStateException(parseHttpError(resp.code, text))
            return gson.fromJson(text, JsonObject::class.java)
        }
    }

    companion object {
        const val OPENAI_CLIENT_ID = "app_EMoamEEZ73f0CkXaXp7hrann"
        const val CLAUDE_CLIENT_ID = "9d1c250a-e61b-44d9-88ed-5944d1962f5e"
        const val CLAUDE_TOKEN_URL = "https://platform.claude.com/v1/oauth/token"
        const val CLAUDE_COPY_CODE_REDIRECT = "https://platform.claude.com/oauth/code/callback"
        const val CLAUDE_SCOPES = "org:create_api_key user:profile user:inference user:sessions:claude_code user:mcp_servers user:file_upload"
        // Configured in local.properties (PRISM_GOOGLE_OAUTH_CLIENT_ID / PRISM_GOOGLE_OAUTH_CLIENT_SECRET)
        // and injected via BuildConfig — never committed to source control.
        val GOOGLE_CLIENT_ID: String get() = app.prism.compare.BuildConfig.GOOGLE_OAUTH_CLIENT_ID
        val GOOGLE_CLIENT_SECRET: String get() = app.prism.compare.BuildConfig.GOOGLE_OAUTH_CLIENT_SECRET

        fun toQuery(params: Map<String, String>): String =
            params.entries.joinToString("&") { "${Pkce.urlEncode(it.key)}=${Pkce.urlEncode(it.value)}" }

        fun decodeJwtPayload(jwt: String): JsonObject? {
            return try {
                val parts = jwt.split(".")
                if (parts.size < 2) return null
                val json = String(java.util.Base64.getUrlDecoder().decode(parts[1]), Charsets.UTF_8)
                Gson().fromJson(json, JsonObject::class.java)
            } catch (_: Exception) { null }
        }

        fun extractChatGptAccountId(accessToken: String): String? {
            val payload = decodeJwtPayload(accessToken) ?: return null
            val authClaim = payload.getAsJsonObject("https://api.openai.com/auth")
            val id = authClaim?.get("chatgpt_account_id")?.asString
            if (!id.isNullOrBlank()) return id
            return payload.get("chatgpt_account_id")?.asString
        }

        fun parseHttpError(code: Int, body: String): String {
            return try {
                val obj = Gson().fromJson(body, JsonObject::class.java)
                val err = obj.get("error")
                val msg = when {
                    err != null && err.isJsonObject -> err.asJsonObject.get("message")?.asString
                    err != null && err.isJsonPrimitive -> err.asString
                    obj.get("error_description") != null -> obj.get("error_description").asString
                    else -> obj.get("message")?.asString
                }
                if (!msg.isNullOrBlank()) "HTTP $code: $msg" else "HTTP $code: ${body.take(180)}"
            } catch (_: Exception) {
                "HTTP $code: ${body.take(180).ifBlank { "request failed" }}"
            }
        }
    }
}
