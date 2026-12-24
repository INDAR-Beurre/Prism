package app.prism

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.prism.core.model.AuthMethod
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId
import app.prism.data.auth.OAuthManager
import app.prism.data.provider.ChatMessage
import app.prism.data.provider.DemoStreamClient
import app.prism.data.provider.NetworkProviderClients
import app.prism.data.provider.StreamRequest
import app.prism.data.provider.Transcript
import app.prism.data.provider.testConnection
import app.prism.data.security.CredentialStore
import app.prism.data.store.ChatSummary
import app.prism.data.store.ConversationStore
import app.prism.data.store.PersistedChat
import app.prism.data.store.PersistedLane
import app.prism.data.store.PersistedTurn
import app.prism.ui.variant.VariantPage
import com.materialkolor.PaletteStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import java.util.UUID

enum class OAuthPhase { WAITING, EXCHANGING, ERROR }

data class OAuthUiState(
    val provider: ProviderId,
    val authUrl: String,
    val copyCodeOnly: Boolean,
    val phase: OAuthPhase,
    val message: String,
)

data class TurnRecord(
    val id: String,
    val prompt: String,
    val lanes: List<LaneUi>,
    val createdAtMs: Long = System.currentTimeMillis(),
)

data class ThemeConfig(
    val darkModePref: Int = 0, // 0 system, 1 light, 2 dark
    val seedIndex: Int = 1,
    val useWallpaper: Boolean = false,
    val styleIndex: Int = 0,
) {
    fun paletteStyle(): PaletteStyle = if (styleIndex == 1) PaletteStyle.Expressive else PaletteStyle.TonalSpot
}

data class PrismUiState(
    val page: VariantPage = VariantPage.Compare,
    val connections: List<ProviderConnection> = emptyList(),
    val lanes: List<LaneUi> = emptyList(),
    val prompt: String = "",
    val conversationTitle: String = "",
    val turns: List<TurnRecord> = emptyList(),
    val streaming: Boolean = false,
    val demoMode: Boolean = false,
    val enabledProviders: Set<ProviderId> = ProviderId.entries.toSet(),
    val systemPrompt: String = "Answer directly and specifically. Use clear Markdown formatting and code blocks when helpful. Keep responses well-structured and concise enough to compare.",
    val oauth: OAuthUiState? = null,
    val history: List<ChatSummary> = emptyList(),
    val chatId: String? = null,
    val theme: ThemeConfig = ThemeConfig(),
    val testingProvider: ProviderId? = null,
)

class PrismViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("prism_prefs", Application.MODE_PRIVATE)
    private val credentialStore = CredentialStore(app)
    private val oauthManager = OAuthManager(credentialStore)
    private val networkClients = NetworkProviderClients(credentialStore, oauthManager)
    private val demoClient = DemoStreamClient()
    private val chatStore = ConversationStore(app)

    private val _uiState = MutableStateFlow(loadLightInitialState())
    val uiState: StateFlow<PrismUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _customTabUrls = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val customTabUrls: SharedFlow<String> = _customTabUrls.asSharedFlow()

    private val laneJobs = mutableMapOf<ProviderId, Job>()
    private var turnSupervisor: Job? = null
    private var activeTurnId: String = ""
    private var turnToken: String = UUID.randomUUID().toString()
    private var oauthJob: Job? = null
    private var manualChannel: Channel<String>? = null

    init {
        // Load Keystore-encrypted credentials and disk chat summaries off the main thread
        // so cold startup never blocks on TEE decryption or file IO.
        viewModelScope.launch(Dispatchers.IO) {
            val conns = credentialStore.allConnections()
            val hist = chatStore.listSummaries()
            val demo = prefs.getBoolean("demo_mode", false)
            val savedEnabled = prefs.getStringSet("enabled_providers", null)?.mapNotNull { runCatching { ProviderId.valueOf(it) }.getOrNull() }?.toSet()
            val latestChat = hist.firstOrNull()?.let { summary -> runCatching { chatStore.load(summary.id) }.getOrNull() }
            _uiState.update { s ->
                if (s.prompt.isNotBlank() || s.streaming) {
                    s.copy(connections = conns, history = hist, demoMode = demo)
                } else if (latestChat != null && latestChat.turns.isNotEmpty()) {
                    val last = latestChat.turns.last()
                    activeTurnId = last.id
                    s.copy(
                        connections = conns,
                        history = hist,
                        demoMode = demo,
                        enabledProviders = savedEnabled ?: s.enabledProviders,
                        chatId = latestChat.id,
                        conversationTitle = latestChat.title,
                        turns = latestChat.turns.dropLast(1).map { t -> t.toRecord() },
                        prompt = last.prompt,
                        lanes = last.lanes.map { l -> l.toUi() },
                        page = VariantPage.Compare,
                    )
                } else {
                    s.copy(
                        connections = conns,
                        history = hist,
                        demoMode = demo,
                        enabledProviders = savedEnabled ?: s.enabledProviders,
                        page = if (conns.none { it.isConnected } && !demo) VariantPage.Connect else s.page,
                    )
                }
            }
        }
    }

    private fun loadLightInitialState(): PrismUiState = PrismUiState(
        theme = ThemeConfig(
            darkModePref = prefs.getInt("dark_mode_pref", 0),
            seedIndex = prefs.getInt("seed_index", 1),
            useWallpaper = prefs.getBoolean("use_wallpaper", false),
            styleIndex = prefs.getInt("style_index", 0),
        ),
    )

    fun refreshConnections() {
        viewModelScope.launch(Dispatchers.IO) {
            val conns = credentialStore.allConnections()
            _uiState.update { it.copy(connections = conns) }
        }
    }

    fun setPage(page: VariantPage) {
        _uiState.update { it.copy(page = page) }
    }

    fun setEnabledProvider(provider: ProviderId, enabled: Boolean) {
        _uiState.update { s ->
            val next = if (enabled) s.enabledProviders + provider else s.enabledProviders - provider
            prefs.edit().putStringSet("enabled_providers", next.map { it.name }.toSet()).apply()
            s.copy(enabledProviders = next)
        }
    }

    fun setDemoMode(enabled: Boolean) {
        prefs.edit().putBoolean("demo_mode", enabled).apply()
        _uiState.update { it.copy(demoMode = enabled) }
        emitEvent(if (enabled) "Demo mode on — unconnected models stream labeled offline samples" else "Demo mode off — only connected accounts will answer")
    }

    fun setSystemPrompt(prompt: String) {
        _uiState.update { it.copy(systemPrompt = prompt) }
    }

    fun updateTheme(theme: ThemeConfig) {
        prefs.edit()
            .putInt("dark_mode_pref", theme.darkModePref)
            .putInt("seed_index", theme.seedIndex)
            .putBoolean("use_wallpaper", theme.useWallpaper)
            .putInt("style_index", theme.styleIndex)
            .apply()
        _uiState.update { it.copy(theme = theme) }
    }

    fun onModelChange(provider: ProviderId, modelId: String) {
        credentialStore.setModelId(provider, modelId)
        refreshConnections()
        emitEvent("${provider.displayName} model set to $modelId")
    }

    fun disconnect(provider: ProviderId) {
        credentialStore.disconnect(provider)
        refreshConnections()
        emitEvent("Disconnected ${provider.displayName}")
    }

    fun saveApiKey(provider: ProviderId, key: String) {
        val trimmed = key.trim()
        if (trimmed.length < 10) {
            emitEvent("That key looks too short. Paste the full API key.")
            return
        }
        credentialStore.saveApiKey(provider, trimmed)
        refreshConnections()
        emitEvent("Saved ${provider.displayName} API key in Android Keystore vault")
    }

    fun testConnection(provider: ProviderId) {
        if (_uiState.value.testingProvider != null) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(testingProvider = provider) }
            try {
                val model = credentialStore.modelId(provider)
                val reply = networkClients.testConnection(provider, model)
                emitEvent("${provider.displayName} verified on $model")
            } catch (e: Exception) {
                emitEvent("${provider.displayName} test failed: ${conciseReason(e.message ?: "error")}")
            } finally {
                _uiState.update { it.copy(testingProvider = null) }
            }
        }
    }

    fun startOAuth(provider: ProviderId, copyCodeOnly: Boolean = false) {
        cancelOAuth()
        val manual = Channel<String>(Channel.BUFFERED)
        manualChannel = manual
        val flow = try {
            oauthManager.openFlow(provider, copyCodeOnly, viewModelScope)
        } catch (e: Exception) {
            emitEvent("Couldn't start sign-in: ${e.message}")
            return
        }
        val message = when {
            provider == ProviderId.CHATGPT && flow.server == null ->
                "Local callback port 1455 is busy on this device. Sign in in your browser, then paste the final address-bar URL (http://127.0.0.1:1455/auth/callback?...) below."
            flow.useCopyCodeRedirect ->
                "Sign in in your browser, then paste the code shown on the confirmation page below."
            else ->
                "Complete sign-in in the browser tab — this window closes automatically when it returns. You can also paste the final redirect URL or code here."
        }
        _uiState.update {
            it.copy(
                oauth = OAuthUiState(
                    provider = provider,
                    authUrl = flow.authUrl,
                    copyCodeOnly = flow.useCopyCodeRedirect,
                    phase = OAuthPhase.WAITING,
                    message = message,
                ),
            )
        }
        oauthJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                delay(120)
                _customTabUrls.emit(flow.authUrl)
                val updatedToken = oauthManager.awaitAndExchange(flow, manual)
                _uiState.update { s ->
                    s.copy(oauth = s.oauth?.copy(phase = OAuthPhase.EXCHANGING, message = "Verifying account…"))
                }
                if (provider == ProviderId.GEMINI && updatedToken.projectId.isBlank()) {
                    runCatching { oauthManager.ensureCodeAssistProject(updatedToken.accessToken) }
                        .onSuccess { pid ->
                            if (pid.isNotBlank()) credentialStore.saveOAuth(provider, updatedToken.copy(projectId = pid))
                        }
                }
                credentialStore.setPreferredAuth(provider, AuthMethod.OAUTH_SUBSCRIPTION)
                val conns = credentialStore.allConnections()
                _uiState.update { s -> s.copy(connections = conns, oauth = null) }
                emitEvent("Connected ${provider.displayName}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { s ->
                    s.copy(
                        oauth = s.oauth?.copy(
                            phase = OAuthPhase.ERROR,
                            message = e.message ?: "Sign-in failed. Try again or paste the code manually.",
                        ),
                    )
                }
            } finally {
                flow.close()
            }
        }
    }

    fun submitManualOAuthCode(input: String) {
        val ch = manualChannel
        if (ch == null) {
            emitEvent("Start sign-in first, then paste the code.")
            return
        }
        val sent = ch.trySend(input)
        if (!sent.isSuccess) {
            emitEvent("This sign-in attempt already finished. Tap Try again to start a new one.")
        }
    }

    fun switchOAuthToCopyCode(provider: ProviderId) {
        startOAuth(provider, copyCodeOnly = true)
    }

    fun cancelOAuth() {
        oauthJob?.cancel()
        oauthJob = null
        manualChannel?.close()
        manualChannel = null
        _uiState.update { it.copy(oauth = null) }
    }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _uiState.value.streaming) return
        val targets = ProviderId.entries.filter { it in _uiState.value.enabledProviders }
        val usable = targets.filter { credentialStore.isConnected(it) || _uiState.value.demoMode }
        if (usable.isEmpty()) {
            _uiState.update { it.copy(page = VariantPage.Connect) }
            emitEvent("Connect at least one account or enable Demo mode first")
            return
        }

        // Cancel and clear ALL previous lane jobs (including retries) before starting a new generation.
        cancelAllLaneJobs()

        val priorTurns = _uiState.value.turns.toMutableList()
        if (_uiState.value.prompt.isNotBlank() && _uiState.value.lanes.any { it.text.isNotBlank() }) {
            priorTurns += TurnRecord(
                id = activeTurnId.ifBlank { UUID.randomUUID().toString() },
                prompt = _uiState.value.prompt,
                lanes = _uiState.value.lanes.map { l ->
                    if (l.isActive) l.copy(status = LaneStatus.CANCELLED) else l
                },
            )
        }
        val newTurnId = UUID.randomUUID().toString()
        activeTurnId = newTurnId
        val newToken = UUID.randomUUID().toString()
        turnToken = newToken

        val initialLanes = ProviderId.entries.map { p ->
            LaneUi(
                provider = p,
                status = if (p !in usable) LaneStatus.IDLE else LaneStatus.CONNECTING,
                excluded = p !in usable,
                text = "",
                modelId = credentialStore.modelId(p),
                authLabel = if (!credentialStore.isConnected(p) && _uiState.value.demoMode) "Demo (offline sample)"
                    else if (credentialStore.preferredAuth(p) == AuthMethod.OAUTH_SUBSCRIPTION) "Account sign-in" else "API key",
                connected = credentialStore.isConnected(p) || _uiState.value.demoMode,
            )
        }

        _uiState.update {
            it.copy(
                page = VariantPage.Compare,
                prompt = trimmed,
                lanes = initialLanes,
                turns = priorTurns,
                streaming = true,
                conversationTitle = "",
            )
        }

        val transcriptPairs = priorTurns.map { t ->
            t.prompt to t.lanes.map { Triple(it.provider, it.text, it.status == LaneStatus.DONE) }
        }

        val parent = viewModelScope.launch {
            supervisorScope {
                val children = usable.map { p ->
                    launch {
                        laneJobs[p] = currentCoroutineContext().job
                        try {
                            runLane(p, trimmed, transcriptPairs, credentialStore.modelId(p), newToken)
                        } finally {
                            laneJobs.remove(p)
                            syncStreamingFlag()
                        }
                    }
                }
                children.joinAll()
            }
            if (tokenCurrent(newToken)) {
                persistActiveTurn(priorTurns, newTurnId)
                _uiState.update { it.copy(streaming = false) }
            }
        }
        turnSupervisor = parent
    }

    private fun tokenCurrent(token: String): Boolean = token == turnToken

    private fun syncStreamingFlag() {
        _uiState.update { s -> s.copy(streaming = s.lanes.any { it.isActive }) }
    }

    private suspend fun runLane(
        provider: ProviderId,
        prompt: String,
        priorTurns: List<Pair<String, List<Triple<ProviderId, String, Boolean>>>>,
        modelId: String,
        token: String,
    ) {
        val startMs = System.currentTimeMillis()
        var ttft: Long? = null
        val sb = StringBuilder()
        var lastEmitMs = 0L

        fun push(status: LaneStatus, tokens: Int = 0, error: String? = null) {
            if (!tokenCurrent(token)) return
            val now = System.currentTimeMillis()
            val elapsed = now - startMs
            val textSnapshot = sb.toString()
            _uiState.update { s ->
                s.copy(
                    lanes = s.lanes.map { l ->
                        if (l.provider == provider) {
                            l.copy(
                                status = status,
                                text = textSnapshot,
                                elapsedMs = elapsed,
                                ttftMs = ttft,
                                tokensOut = tokens.ifPositive(l.tokensOut),
                                errorMessage = error,
                            )
                        } else l
                    },
                )
            }
        }

        try {
            val messages: List<ChatMessage> = Transcript.forProvider(priorTurns, provider, prompt)
            val useNetwork = credentialStore.isConnected(provider)
            val req = StreamRequest(modelId = modelId, systemPrompt = _uiState.value.systemPrompt, messages = messages)
            val outcome = if (useNetwork) {
                networkClients.stream(provider, req) { delta ->
                    if (ttft == null) ttft = System.currentTimeMillis() - startMs
                    sb.append(delta)
                    val now = System.currentTimeMillis()
                    if (now - lastEmitMs > 95L) {
                        lastEmitMs = now
                        push(LaneStatus.STREAMING, sb.length / 4)
                    }
                }
            } else {
                kotlinx.coroutines.withContext(Dispatchers.Default) {
                    demoClient.stream(provider, req) { delta ->
                        if (ttft == null) ttft = System.currentTimeMillis() - startMs
                        sb.append(delta)
                        val now = System.currentTimeMillis()
                        if (now - lastEmitMs > 95L) {
                            lastEmitMs = now
                            push(LaneStatus.STREAMING, sb.length / 4)
                        }
                    }
                }
            }
            if (outcome.text.length >= sb.length) {
                sb.setLength(0)
                sb.append(outcome.text)
            }
            push(LaneStatus.DONE, outcome.outputTokens.ifPositive(sb.length / 4))
        } catch (e: CancellationException) {
            push(LaneStatus.CANCELLED)
            throw e
        } catch (e: Exception) {
            push(LaneStatus.ERROR, error = friendly(provider, e.message ?: "Request failed"))
        }
    }

    private fun Int.ifPositive(fallback: Int): Int = if (this > 0) this else fallback

    private fun cancelAllLaneJobs() {
        networkClients.cancelAll()
        turnSupervisor?.cancel()
        turnSupervisor = null
        laneJobs.values.forEach { it.cancel() }
        laneJobs.clear()
        turnToken = UUID.randomUUID().toString()
    }

    fun stopAll() {
        // Persist partial/stopped answers synchronously BEFORE cancelling jobs so a
        // subsequent process kill never loses a stopped turn on disk.
        persistActiveTurn(_uiState.value.turns, activeTurnId)
        cancelAllLaneJobs()
        _uiState.update { s ->
            s.copy(
                streaming = false,
                lanes = s.lanes.map { l -> if (l.isActive) l.copy(status = LaneStatus.CANCELLED) else l },
            )
        }
        persistActiveTurn(_uiState.value.turns, activeTurnId)
    }

    fun stopLane(provider: ProviderId) {
        networkClients.cancelProvider(provider)
        laneJobs[provider]?.cancel()
        _uiState.update { s ->
            s.copy(
                lanes = s.lanes.map { l ->
                    if (l.provider == provider && l.isActive) l.copy(status = LaneStatus.CANCELLED) else l
                },
            )
        }
        if (_uiState.value.lanes.none { it.isActive }) {
            _uiState.update { it.copy(streaming = false) }
            persistActiveTurn(_uiState.value.turns, activeTurnId)
        }
    }

    fun retryLane(provider: ProviderId) {
        if (_uiState.value.prompt.isBlank()) return
        if (!credentialStore.isConnected(provider) && !_uiState.value.demoMode) {
            _uiState.update { it.copy(page = VariantPage.Connect) }
            emitEvent("Connect ${provider.displayName} first")
            return
        }
        laneJobs[provider]?.cancel()
        networkClients.cancelProvider(provider)

        val priorTurns = _uiState.value.turns
        val transcriptPairs = priorTurns.map { t ->
            t.prompt to t.lanes.map { Triple(it.provider, it.text, it.status == LaneStatus.DONE) }
        }
        val capturedToken = turnToken
        val capturedTurnId = activeTurnId
        _uiState.update { s ->
            s.copy(
                streaming = true,
                lanes = s.lanes.map { l ->
                    if (l.provider == provider) l.copy(status = LaneStatus.CONNECTING, text = "", errorMessage = null, elapsedMs = 0) else l
                },
            )
        }
        val modelId = credentialStore.modelId(provider)
        val job = viewModelScope.launch {
            runLane(provider, _uiState.value.prompt, transcriptPairs, modelId, capturedToken)
            if (tokenCurrent(capturedToken)) {
                syncStreamingFlag()
                if (_uiState.value.lanes.none { it.isActive }) {
                    persistActiveTurn(priorTurns, capturedTurnId)
                }
            }
            laneJobs.remove(provider)
        }
        laneJobs[provider] = job
    }

    private fun persistActiveTurn(priorTurns: List<TurnRecord>, turnId: String) {
        val id = turnId.ifBlank { return }
        if (_uiState.value.prompt.isBlank()) return
        val currentLanes = _uiState.value.lanes.filter { it.status != LaneStatus.IDLE || it.text.isNotBlank() || it.errorMessage != null }
        if (currentLanes.none { it.text.isNotBlank() || it.errorMessage != null }) return

        val updatedTurn = TurnRecord(id, _uiState.value.prompt, currentLanes)
        val allTurns = (priorTurns.filter { it.id != id } + updatedTurn).sortedBy { it.createdAtMs }
        val chatId = _uiState.value.chatId ?: UUID.randomUUID().toString().also { newId ->
            _uiState.update { it.copy(chatId = newId) }
        }
        val title = _uiState.value.conversationTitle.ifBlank { _uiState.value.prompt.take(36) }
        val now = System.currentTimeMillis()
        val chat = PersistedChat(
            id = chatId,
            title = title,
            createdAtMs = allTurns.firstOrNull()?.createdAtMs ?: now,
            updatedAtMs = now,
            turns = allTurns.map { t ->
                PersistedTurn(
                    id = t.id,
                    prompt = t.prompt,
                    createdAtMs = t.createdAtMs,
                    lanes = t.lanes.map { l ->
                        PersistedLane(l.provider, l.text, l.modelId, l.status, l.elapsedMs, l.tokensOut, l.authLabel, l.errorMessage)
                    },
                )
            },
        )
        runCatching { chatStore.save(chat) }
        viewModelScope.launch(Dispatchers.IO) {
            val hist = chatStore.listSummaries()
            _uiState.update { it.copy(history = hist) }
        }
    }

    fun newChat() {
        stopAll()
        _uiState.update {
            it.copy(
                chatId = null,
                turns = emptyList(),
                prompt = "",
                lanes = emptyList(),
                conversationTitle = "",
                page = VariantPage.Compare,
            )
        }
    }

    fun openChat(id: String) {
        stopAll()
        val chat = chatStore.load(id) ?: return
        val lastTurn = chat.turns.lastOrNull()
        _uiState.update {
            it.copy(
                chatId = chat.id,
                conversationTitle = chat.title,
                turns = chat.turns.dropLast(1).map { t -> t.toRecord() },
                prompt = lastTurn?.prompt.orEmpty(),
                lanes = lastTurn?.lanes?.map { l -> l.toUi() } ?: emptyList(),
                page = VariantPage.Compare,
            )
        }
        activeTurnId = lastTurn?.id ?: UUID.randomUUID().toString()
    }

    fun deleteChat(id: String) {
        if (_uiState.value.chatId == id) newChat()
        chatStore.delete(id)
        _uiState.update { it.copy(history = chatStore.listSummaries()) }
    }

    private fun PersistedTurn.toRecord() = TurnRecord(id, prompt, lanes.map { it.toUi() }, createdAtMs)
    private fun PersistedLane.toUi() = LaneUi(
        provider = provider,
        status = if (status == LaneStatus.STREAMING || status == LaneStatus.CONNECTING) LaneStatus.CANCELLED else status,
        text = text,
        modelId = modelId,
        elapsedMs = elapsedMs,
        tokensOut = tokensOut,
        authLabel = authLabel,
        errorMessage = errorMessage,
        excluded = status == LaneStatus.IDLE && text.isBlank(),
    )

    fun copyTextFeedback() {
        emitEvent("Copied to clipboard")
    }

    fun emitEvent(message: String) {
        _events.tryEmit(message)
    }

    override fun onCleared() {
        networkClients.cancelAll()
        cancelOAuth()
        super.onCleared()
    }

    private fun friendly(provider: ProviderId, raw: String): String {
        val lower = raw.lowercase()
        return when {
            "HTTP 401" in raw || "HTTP 403" in raw || "invalid x-api-key" in lower || "invalid_grant" in lower || "unauthorized" in lower ->
                "Key or sign-in rejected (HTTP 401/403). Update credentials in Accounts."
            "HTTP 429" in raw || "rate_limit" in lower || "quota" in lower ->
                "Rate limit on ${provider.displayName}. Wait a moment or switch model."
            "HTTP 404" in raw || ("model" in lower && ("not found" in lower || "not_found" in lower)) ->
                "Model not found. Pick or enter another model in Accounts."
            "Unable to resolve host" in raw || "Failed to connect" in raw -> "Network unreachable. Check connection and retry."
            "timeout" in lower -> "Request timed out. Tap Retry."
            else -> conciseReason(raw)
        }
    }

    private fun conciseReason(raw: String): String {
        val clean = raw.replace(Regex("https?://\\S+"), "").replace(Regex("\\s+"), " ").trim()
        return clean.take(110)
    }
}
