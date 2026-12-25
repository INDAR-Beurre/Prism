package app.prism

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.prism.core.features.BlindLabeler
import app.prism.core.features.JudgePromptBuilder
import app.prism.core.features.PromptPresets
import app.prism.core.features.PromptTemplate
import app.prism.core.features.PromptTemplates
import app.prism.core.features.ProviderUsage
import app.prism.core.features.SearchHighlighter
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
import app.prism.ui.variant.FeatureUiState
import app.prism.ui.web.WebRelayBus
import app.prism.ui.web.WebRelayRequest
import app.prism.ui.web.WebRelayUpdate
import app.prism.ui.web.WebReply
import app.prism.ui.web.WebReplyBus
import app.prism.ui.variant.ImageAttachmentUi
import app.prism.ui.variant.JudgeUiState
import app.prism.ui.variant.VariantPage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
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
    val darkModePref: Int = 0,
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
    val features: FeatureUiState = FeatureUiState(),
    val templates: List<PromptTemplate> = PromptTemplates.curated,
    val selectedTurnId: String = "",
)

class PrismViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("prism_prefs", Application.MODE_PRIVATE)
    private val credentialStore = CredentialStore(app)
    private val oauthManager = OAuthManager(credentialStore)
    private val networkClients = NetworkProviderClients(credentialStore, oauthManager)
    private val demoClient = DemoStreamClient()
    private val chatStore = ConversationStore(app)
    private val gson = Gson()

    private val _uiState = MutableStateFlow(loadLightInitialState())
    val uiState: StateFlow<PrismUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _customTabUrls = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val customTabUrls: SharedFlow<String> = _customTabUrls.asSharedFlow()

    /** One-shot UI intents handled by MainActivity (share sheet, export file, photo picker, voice). */
    private val _uiCommands = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val uiCommands: SharedFlow<String> = _uiCommands.asSharedFlow()

    private val laneJobs = mutableMapOf<ProviderId, Job>()
    private var turnSupervisor: Job? = null
    private var judgeJob: Job? = null
    private val rewriteJobs = mutableMapOf<ProviderId, Job>()
    private var activeTurnId: String = ""
    private var turnToken: String = UUID.randomUUID().toString()
    private var turnStartedAtMs: Long = 0L
    private var oauthJob: Job? = null
    private var manualChannel: Channel<String>? = null
    private val imageBase64 = mutableMapOf<String, String>()

    init {
        viewModelScope.launch {
            WebReplyBus.replies.collect { reply -> ingestWebReply(reply) }
        }
        viewModelScope.launch {
            WebRelayBus.updates.collect { update -> onRelayUpdate(update) }
        }
        viewModelScope.launch(Dispatchers.IO) {
            val conns = credentialStore.allConnections()
            val hist = chatStore.listSummaries()
            val demo = prefs.getBoolean("demo_mode", false)
            val savedEnabled = prefs.getStringSet("enabled_providers", null)?.mapNotNull { runCatching { ProviderId.valueOf(it) }.getOrNull() }?.toSet()
            val usage = loadUsage()
            val templates = PromptTemplates.merge(PromptTemplates.curated, prefs.getString("custom_templates_json", null))
            val fx = FeatureUiState(
                blindMode = prefs.getBoolean("blind_mode", false),
                promptPreset = prefs.getString("prompt_preset", "balanced") ?: "balanced",
                fontScaleIndex = prefs.getInt("font_scale_index", 1),
                contextMemory = prefs.getBoolean("context_memory", true),
                syncScroll = prefs.getBoolean("sync_scroll", false),
                hapticsEnabled = prefs.getBoolean("haptics_enabled", true),
                usageStats = usage,
                draft = prefs.getString("draft_text", "") ?: "",
            )
            val latestChat = hist.firstOrNull()?.let { summary -> runCatching { chatStore.load(summary.id) }.getOrNull() }
            _uiState.update { s ->
                if (s.prompt.isNotBlank() || s.streaming) {
                    s.copy(connections = conns, history = hist, demoMode = demo, enabledProviders = savedEnabled ?: s.enabledProviders, features = s.features.copy(usageStats = usage), templates = templates)
                } else if (latestChat != null && latestChat.turns.isNotEmpty()) {
                    val last = latestChat.turns.last()
                    activeTurnId = last.id
                    val restored = last.lanes.map { l -> l.toUi() }
                    s.copy(
                        connections = conns, history = hist, demoMode = demo,
                        enabledProviders = savedEnabled ?: s.enabledProviders,
                        features = fx.copy(
                            usageStats = usage,
                            blindLabels = BlindLabeler.assign(last.id.hashCode().toLong()),
                            searchCounts = computeSearchCounts(restored, fx.searchQuery),
                        ),
                        templates = templates,
                        chatId = latestChat.id, conversationTitle = latestChat.title,
                        turns = latestChat.turns.dropLast(1).map { t -> t.toRecord() },
                        prompt = last.prompt, lanes = restored, page = VariantPage.Compare,
                    )
                } else {
                    s.copy(
                        connections = conns, history = hist, demoMode = demo,
                        enabledProviders = savedEnabled ?: s.enabledProviders,
                        features = fx.copy(usageStats = usage),
                        templates = templates,
                        page = s.page,
                    )
                }
            }
        }
    }

    private fun loadUsage(): Map<ProviderId, ProviderUsage> {
        val json = prefs.getString("usage_stats_json", null) ?: return emptyMap()
        return try {
            val type = object : TypeToken<Map<String, ProviderUsage>>() {}.type
            val raw: Map<String, ProviderUsage>? = gson.fromJson(json, type)
            raw?.mapNotNull { (k, v) -> runCatching { ProviderId.valueOf(k) to v }.getOrNull() }?.toMap() ?: emptyMap()
        } catch (_: Exception) { emptyMap() }
    }

    private fun saveUsage(stats: Map<ProviderId, ProviderUsage>) {
        prefs.edit().putString("usage_stats_json", gson.toJson(stats.mapKeys { it.key.name })).apply()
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

    fun setPage(page: VariantPage) { _uiState.update { it.copy(page = page) } }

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
        emitEvent(if (enabled) "Demo mode on" else "Demo mode off")
    }

    fun setSystemPrompt(prompt: String) { _uiState.update { it.copy(systemPrompt = prompt) } }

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
        if (trimmed.length < 10) { emitEvent("That key looks too short. Paste the full API key."); return }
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
                networkClients.testConnection(provider, model)
                emitEvent("${provider.displayName} verified on $model")
            } catch (e: Exception) {
                emitEvent("${provider.displayName} test failed: ${conciseReason(e.message ?: "error")}")
            } finally {
                _uiState.update { it.copy(testingProvider = null) }
            }
        }
    }

    /* ----------------------- OAuth ----------------------- */

    fun startOAuth(provider: ProviderId, copyCodeOnly: Boolean = false) {
        if (provider == ProviderId.DEEPSEEK) {
            emitEvent("DeepSeek uses an API key or the embedded Web app — no account sign-in here.")
            return
        }
        cancelOAuth()
        val manual = Channel<String>(Channel.BUFFERED)
        manualChannel = manual
        val flow = try { oauthManager.openFlow(provider, copyCodeOnly, viewModelScope) } catch (e: Exception) {
            emitEvent("Couldn't start sign-in: ${e.message}"); return
        }
        val message = when {
            provider == ProviderId.CHATGPT && flow.server == null ->
                "Local callback port 1455 is busy on this device. Sign in in your browser, then paste the final address-bar URL (http://127.0.0.1:1455/auth/callback?...) below."
            flow.useCopyCodeRedirect -> "Sign in in your browser, then paste the code shown on the confirmation page below."
            else -> "Complete sign-in in the browser tab — this window closes automatically when it returns. You can also paste the final redirect URL or code here."
        }
        _uiState.update { it.copy(oauth = OAuthUiState(provider, flow.authUrl, flow.useCopyCodeRedirect, OAuthPhase.WAITING, message)) }
        oauthJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                delay(120)
                _customTabUrls.emit(flow.authUrl)
                val updatedToken = oauthManager.awaitAndExchange(flow, manual)
                _uiState.update { s -> s.copy(oauth = s.oauth?.copy(phase = OAuthPhase.EXCHANGING, message = "Verifying account…")) }
                if (provider == ProviderId.GEMINI && updatedToken.projectId.isBlank()) {
                    runCatching { oauthManager.ensureCodeAssistProject(updatedToken.accessToken) }
                        .onSuccess { pid -> if (pid.isNotBlank()) credentialStore.saveOAuth(provider, updatedToken.copy(projectId = pid)) }
                }
                credentialStore.setPreferredAuth(provider, AuthMethod.OAUTH_SUBSCRIPTION)
                val conns = credentialStore.allConnections()
                _uiState.update { s -> s.copy(connections = conns, oauth = null) }
                emitEvent("Connected ${provider.displayName}")
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                _uiState.update { s -> s.copy(oauth = s.oauth?.copy(phase = OAuthPhase.ERROR, message = e.message ?: "Sign-in failed. Try again or paste the code manually.")) }
            } finally { flow.close() }
        }
    }

    fun submitManualOAuthCode(input: String) {
        val ch = manualChannel
        if (ch == null) { emitEvent("Start sign-in first, then paste the code."); return }
        if (!ch.trySend(input).isSuccess) emitEvent("This sign-in attempt already finished. Tap Try again to start a new one.")
    }

    fun switchOAuthToCopyCode(provider: ProviderId) { startOAuth(provider, copyCodeOnly = true) }

    fun cancelOAuth() {
        oauthJob?.cancel(); oauthJob = null
        manualChannel?.close(); manualChannel = null
        _uiState.update { it.copy(oauth = null) }
    }

    /* ----------------------- Core send / stream ----------------------- */

    fun send(text: String, useMemory: Boolean = _uiState.value.features.contextMemory) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _uiState.value.streaming) return
        val targets = ProviderId.entries.filter { it in _uiState.value.enabledProviders }
        if (targets.isEmpty()) {
            _uiState.update { it.copy(page = VariantPage.Connect) }
            emitEvent("Enable at least one model first")
            return
        }
        val demo = _uiState.value.demoMode
        // Connected providers stream natively (API/OAuth). Everything else answers through its
        // embedded web app, unless Demo mode is on (demo samples for unconnected providers).
        val relayTargets = if (demo) emptyList() else targets.filter { !credentialStore.isConnected(it) }
        val streamTargets = targets.filter { it !in relayTargets }

        cancelAllLaneJobs()
        val imagesSnapshot = _uiState.value.features.attachedImages.mapNotNull { img -> imageBase64[img.id] }

        val priorTurns = _uiState.value.turns.toMutableList()
        if (_uiState.value.prompt.isNotBlank() && _uiState.value.lanes.any { it.text.isNotBlank() }) {
            priorTurns += TurnRecord(
                id = activeTurnId.ifBlank { UUID.randomUUID().toString() },
                prompt = _uiState.value.prompt,
                lanes = _uiState.value.lanes.map { l -> if (l.isActive) l.copy(status = LaneStatus.CANCELLED) else l },
            )
        }
        val newTurnId = UUID.randomUUID().toString()
        activeTurnId = newTurnId
        val newToken = UUID.randomUUID().toString()
        turnToken = newToken
        turnStartedAtMs = System.currentTimeMillis()
        val blindLabels = BlindLabeler.assign(newTurnId.hashCode().toLong())

        val initialLanes = ProviderId.entries.map { p ->
            when {
                p !in targets -> LaneUi(
                    provider = p,
                    status = LaneStatus.IDLE,
                    excluded = true,
                    text = "",
                    modelId = credentialStore.modelId(p),
                    connected = credentialStore.isConnected(p),
                )
                p in relayTargets -> LaneUi(
                    provider = p,
                    status = LaneStatus.CONNECTING,
                    excluded = false,
                    text = "",
                    modelId = "web",
                    authLabel = "Web app",
                    connected = true,
                )
                else -> LaneUi(
                    provider = p,
                    status = LaneStatus.CONNECTING,
                    excluded = false,
                    text = "",
                    modelId = credentialStore.modelId(p),
                    authLabel = if (!credentialStore.isConnected(p) && demo) "Demo (offline sample)"
                        else if (credentialStore.preferredAuth(p) == AuthMethod.OAUTH_SUBSCRIPTION) "Account sign-in" else "API key",
                    connected = credentialStore.isConnected(p) || demo,
                )
            }
        }

        prefs.edit().remove("draft_text").apply()
        _uiState.update { s ->
            s.copy(
                page = VariantPage.Compare,
                prompt = trimmed,
                lanes = initialLanes,
                turns = priorTurns,
                streaming = true,
                conversationTitle = "",
                selectedTurnId = "",
                features = s.features.copy(
                    draft = "",
                    blindLabels = blindLabels,
                    searchQuery = "",
                    searchOpen = false,
                    searchCounts = emptyMap(),
                    statsExpanded = false,
                    insightsOpen = false,
                    attachedImages = emptyList(),
                    judge = JudgeUiState(),
                ),
            )
        }
        imageBase64.clear()

        val historyForContext = if (useMemory) priorTurns else emptyList()
        val transcriptPairs = historyForContext.map { t ->
            t.prompt to t.lanes.map { Triple(it.provider, it.text, it.status == LaneStatus.DONE) }
        }

        val parent = viewModelScope.launch {
            supervisorScope {
                val children = streamTargets.map { p ->
                    launch {
                        laneJobs[p] = currentCoroutineContext().job
                        try {
                            runLane(p, trimmed, transcriptPairs, credentialStore.modelId(p), newToken, imagesSnapshot)
                        } finally {
                            laneJobs.remove(p)
                            syncStreamingFlag()
                        }
                    }
                }
                children.joinAll()
            }
            if (tokenCurrent(newToken)) {
                // Web-relay lanes finish asynchronously through onRelayUpdate.
                if (_uiState.value.lanes.none { it.isActive }) {
                    persistActiveTurn(priorTurns, newTurnId)
                    _uiState.update { it.copy(streaming = false) }
                } else {
                    syncStreamingFlag()
                }
            }
        }
        turnSupervisor = parent
        if (relayTargets.isNotEmpty()) {
            WebRelayBus.submit(WebRelayRequest(id = newToken, prompt = trimmed, providers = relayTargets))
        }
    }

    /** Applies a web-relay lane update (connecting / streaming / done / error) to the active turn. */
    private fun onRelayUpdate(u: WebRelayUpdate) {
        if (u.id != turnToken) return
        val elapsed = (System.currentTimeMillis() - turnStartedAtMs).coerceAtLeast(0L)
        _uiState.update { s ->
            val lanes = s.lanes.map { l ->
                if (l.provider != u.provider) l else when (u.status) {
                    LaneStatus.CONNECTING -> l.copy(
                        status = LaneStatus.CONNECTING, authLabel = "Web app", modelId = "web",
                        errorMessage = null, excluded = false, connected = true,
                    )
                    LaneStatus.STREAMING -> l.copy(
                        status = LaneStatus.STREAMING, text = u.text, authLabel = "Web app", modelId = "web",
                        errorMessage = null, tokensOut = u.text.length / 4, elapsedMs = elapsed,
                    )
                    LaneStatus.DONE -> l.copy(
                        status = LaneStatus.DONE, text = u.text, authLabel = "Web app", modelId = "web",
                        errorMessage = null, tokensOut = u.text.length / 4, elapsedMs = elapsed,
                    )
                    LaneStatus.ERROR -> l.copy(
                        status = LaneStatus.ERROR, authLabel = "Web app", modelId = "web",
                        errorMessage = u.error ?: "${u.provider.displayName} web didn't answer.",
                        elapsedMs = elapsed,
                    )
                    else -> l
                }
            }
            s.copy(lanes = lanes, streaming = lanes.any { it.isActive })
        }
        val state = _uiState.value
        if (state.lanes.none { it.isActive }) {
            persistActiveTurn(state.turns, activeTurnId)
            _uiState.update { it.copy(streaming = false) }
        }
    }

    private fun tokenCurrent(token: String): Boolean = token == turnToken
    private fun syncStreamingFlag() { _uiState.update { s -> s.copy(streaming = s.lanes.any { it.isActive }) } }

    private suspend fun runLane(
        provider: ProviderId,
        prompt: String,
        priorTurns: List<Pair<String, List<Triple<ProviderId, String, Boolean>>>>,
        modelId: String,
        token: String,
        images: List<String> = emptyList(),
    ) {
        val startMs = System.currentTimeMillis()
        var ttft: Long? = null
        val sb = StringBuilder()
        var lastEmitMs = 0L
        val useNetwork = credentialStore.isConnected(provider)

        fun push(status: LaneStatus, tokens: Int = 0, error: String? = null) {
            if (!tokenCurrent(token)) return
            val now = System.currentTimeMillis()
            val elapsed = now - startMs
            val snapshot = sb.toString()
            _uiState.update { s ->
                s.copy(lanes = s.lanes.map { l ->
                    if (l.provider == provider) l.copy(
                        status = status, text = snapshot, elapsedMs = elapsed, ttftMs = ttft,
                        tokensOut = tokens.ifPositive(l.tokensOut), errorMessage = error,
                    ) else l
                })
            }
        }

        try {
            val messages: List<ChatMessage> = Transcript.forProvider(priorTurns, provider, prompt)
            val effectiveSystem = PromptPresets.composeSystemPrompt(_uiState.value.features.promptPreset, _uiState.value.systemPrompt)
            val req = StreamRequest(modelId = modelId, systemPrompt = effectiveSystem, messages = messages, images = images)
            val outcome = if (useNetwork) {
                networkClients.stream(provider, req) { delta ->
                    if (ttft == null) ttft = System.currentTimeMillis() - startMs
                    sb.append(delta)
                    val now = System.currentTimeMillis()
                    if (now - lastEmitMs > 180L) { lastEmitMs = now; push(LaneStatus.STREAMING, sb.length / 4) }
                }
            } else {
                withContext(Dispatchers.Default) {
                    demoClient.stream(provider, req) { delta ->
                        if (ttft == null) ttft = System.currentTimeMillis() - startMs
                        sb.append(delta)
                        val now = System.currentTimeMillis()
                        if (now - lastEmitMs > 180L) { lastEmitMs = now; push(LaneStatus.STREAMING, sb.length / 4) }
                    }
                }
            }
            if (outcome.text.length >= sb.length) { sb.setLength(0); sb.append(outcome.text) }
            val outTok = outcome.outputTokens.ifPositive(sb.length / 4)
            push(LaneStatus.DONE, outTok)
            if (useNetwork) recordUsage(provider, outTok, outcome.inputTokens, System.currentTimeMillis() - startMs, ttft ?: 0L)
        } catch (e: CancellationException) {
            push(LaneStatus.CANCELLED); throw e
        } catch (e: Exception) {
            push(LaneStatus.ERROR, error = friendly(provider, e.message ?: "Request failed"))
        }
    }

    private fun recordUsage(provider: ProviderId, outputTokens: Int, inputTokens: Int, elapsedMs: Long, ttftMs: Long) {
        _uiState.update { s ->
            val updated = ProviderUsage.record(s.features.usageStats[provider], outputTokens, inputTokens, elapsedMs, ttftMs)
            val map = s.features.usageStats + (provider to updated)
            saveUsage(map)
            s.copy(features = s.features.copy(usageStats = map))
        }
    }

    private fun Int.ifPositive(fallback: Int): Int = if (this > 0) this else fallback

    private fun cancelAllLaneJobs() {
        networkClients.cancelAll()
        rewriteJobs.values.forEach { it.cancel() }
        rewriteJobs.clear()
        turnSupervisor?.cancel(); turnSupervisor = null
        laneJobs.values.forEach { it.cancel() }; laneJobs.clear()
        turnToken = UUID.randomUUID().toString()
    }

    fun stopAll() {
        val token = turnToken
        persistActiveTurn(_uiState.value.turns, activeTurnId)
        WebRelayBus.cancel(token)
        cancelAllLaneJobs()
        _uiState.update { s -> s.copy(streaming = false, lanes = s.lanes.map { l -> if (l.isActive) l.copy(status = LaneStatus.CANCELLED) else l }) }
        persistActiveTurn(_uiState.value.turns, activeTurnId)
    }

    fun stopLane(provider: ProviderId) {
        val lane = _uiState.value.lanes.firstOrNull { it.provider == provider }
        if (lane?.authLabel == "Web app") {
            WebRelayBus.cancel(turnToken, provider)
            _uiState.update { s -> s.copy(lanes = s.lanes.map { l -> if (l.provider == provider && l.isActive) l.copy(status = LaneStatus.CANCELLED) else l }) }
            if (_uiState.value.lanes.none { it.isActive }) {
                _uiState.update { it.copy(streaming = false) }
                persistActiveTurn(_uiState.value.turns, activeTurnId)
            }
            return
        }
        networkClients.cancelProvider(provider)
        laneJobs[provider]?.cancel()
        _uiState.update { s -> s.copy(lanes = s.lanes.map { l -> if (l.provider == provider && l.isActive) l.copy(status = LaneStatus.CANCELLED) else l }) }
        if (_uiState.value.lanes.none { it.isActive }) {
            _uiState.update { it.copy(streaming = false) }
            persistActiveTurn(_uiState.value.turns, activeTurnId)
        }
    }

    fun retryLane(provider: ProviderId) {
        if (_uiState.value.prompt.isBlank()) return
        val currentLane = _uiState.value.lanes.firstOrNull { it.provider == provider }
        val useWebRelay = currentLane?.authLabel == "Web app" ||
            (!credentialStore.isConnected(provider) && !_uiState.value.demoMode)
        if (useWebRelay) {
            val token = turnToken
            WebRelayBus.cancel(token, provider)
            turnStartedAtMs = System.currentTimeMillis()
            _uiState.update { s ->
                s.copy(streaming = true, lanes = s.lanes.map { l ->
                    if (l.provider == provider) l.copy(
                        status = LaneStatus.CONNECTING, text = "", errorMessage = null, elapsedMs = 0,
                        authLabel = "Web app", modelId = "web", excluded = false, connected = true,
                    ) else l
                })
            }
            WebRelayBus.submit(WebRelayRequest(id = token, prompt = _uiState.value.prompt, providers = listOf(provider)))
            return
        }
        laneJobs[provider]?.cancel()
        networkClients.cancelProvider(provider)
        val priorTurns = _uiState.value.turns
        val transcriptPairs = priorTurns.map { t -> t.prompt to t.lanes.map { Triple(it.provider, it.text, it.status == LaneStatus.DONE) } }
        val capturedToken = turnToken
        val capturedTurnId = activeTurnId
        _uiState.update { s ->
            s.copy(streaming = true, lanes = s.lanes.map { l ->
                if (l.provider == provider) l.copy(status = LaneStatus.CONNECTING, text = "", errorMessage = null, elapsedMs = 0) else l
            })
        }
        val modelId = credentialStore.modelId(provider)
        val job = viewModelScope.launch {
            runLane(provider, _uiState.value.prompt, transcriptPairs, modelId, capturedToken)
            if (tokenCurrent(capturedToken)) {
                syncStreamingFlag()
                if (_uiState.value.lanes.none { it.isActive }) persistActiveTurn(priorTurns, capturedTurnId)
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
        val chatId = _uiState.value.chatId ?: UUID.randomUUID().toString().also { newId -> _uiState.update { it.copy(chatId = newId) } }
        val existingPinned = chatStore.load(chatId)?.pinned == true
        val title = _uiState.value.conversationTitle.ifBlank { _uiState.value.prompt.take(36) }
        val now = System.currentTimeMillis()
        val chat = PersistedChat(
            id = chatId, title = title, createdAtMs = allTurns.firstOrNull()?.createdAtMs ?: now, updatedAtMs = now,
            turns = allTurns.map { t ->
                PersistedTurn(t.id, t.prompt, t.createdAtMs, t.lanes.map { l ->
                    PersistedLane(l.provider, l.text, l.modelId, l.status, l.elapsedMs, l.tokensOut, l.authLabel, l.errorMessage, l.vote, l.isBest)
                })
            },
            pinned = existingPinned,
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
                chatId = null, turns = emptyList(), prompt = "", lanes = emptyList(), conversationTitle = "",
                page = VariantPage.Compare, selectedTurnId = "", streaming = false,
                features = it.features.copy(
                    judge = JudgeUiState(), insightsOpen = false, statsExpanded = false,
                    searchOpen = false, searchQuery = "", searchCounts = emptyMap(),
                    editPromptOpen = false, historyOpen = false, speakingProvider = null,
                    attachedImages = emptyList(),
                ),
            )
        }
        activeTurnId = ""
        imageBase64.clear()
        WebRelayBus.resetAll()
        emitEvent("New chat")
    }

    /**
     * Merge a reply captured from a provider's embedded web app into Compare.
     * - Same question (or an empty Prism turn): fill that provider's lane in the active turn.
     * - Different question: close out the current turn and start a new one for the web prompt.
     * Progressively updated reply text simply overwrites the same lane.
     */
    fun ingestWebReply(reply: WebReply) {
        val provider = reply.provider
        val text = reply.text.trim()
        if (text.isBlank()) return
        val replyPrompt = reply.prompt.trim()
        val s = _uiState.value

        if (!app.prism.core.features.WebReplyMerge.shouldMergeIntoCurrent(s.prompt, replyPrompt)) {
            // Different conversation in the web app: bank the current turn (if it has answers) and
            // start a fresh turn for the question asked on the web page.
            val priorTurns = s.turns.toMutableList()
            val currentHasAnswers = s.lanes.any { it.text.isNotBlank() || it.errorMessage != null || it.isActive }
            if (s.prompt.isNotBlank() && currentHasAnswers) {
                priorTurns += TurnRecord(
                    id = activeTurnId.ifBlank { UUID.randomUUID().toString() },
                    prompt = s.prompt,
                    lanes = s.lanes.map { l -> if (l.isActive) l.copy(status = LaneStatus.CANCELLED) else l },
                )
            }
            if (s.streaming) cancelAllLaneJobs()
            val newTurnId = UUID.randomUUID().toString()
            activeTurnId = newTurnId
            val lanes = buildWebLanes(s, provider, text)
            _uiState.update { state ->
                state.copy(
                    page = VariantPage.Compare,
                    prompt = replyPrompt,
                    lanes = lanes,
                    turns = priorTurns,
                    streaming = false,
                    conversationTitle = "",
                    selectedTurnId = "",
                    chatId = null,
                    features = state.features.copy(
                        blindLabels = BlindLabeler.assign(newTurnId.hashCode().toLong()),
                        judge = JudgeUiState(),
                        insightsOpen = false,
                        statsExpanded = false,
                    ),
                )
            }
            persistActiveTurn(priorTurns, newTurnId)
            emitEvent("${provider.displayName} web reply added")
            return
        }

        // Same question (or nothing asked in Prism yet): update this provider's lane in place.
        val existingLane = s.lanes.firstOrNull { it.provider == provider }
        if (existingLane != null && app.prism.core.features.WebReplyMerge.shouldKeepNativeLane(existingLane.isActive, existingLane.text.length, text.length)) {
            // A longer native stream is already running; let it own the lane.
            return
        }
        val baseLanes = if (s.lanes.any { it.provider == provider }) s.lanes else buildWebLanes(s, provider, text)
        val updated = baseLanes.map { l ->
            if (l.provider != provider) l else l.copy(
                status = LaneStatus.DONE,
                text = text,
                connected = true,
                authLabel = "Web app",
                errorMessage = null,
                excluded = false,
                elapsedMs = l.elapsedMs,
                tokensOut = text.length / 4,
            )
        }
        val mergedPrompt = s.prompt.ifBlank { replyPrompt }
        if (mergedPrompt.isBlank()) return
        val turnId = activeTurnId.ifBlank { UUID.randomUUID().toString() }
        activeTurnId = turnId
        val labels = if (s.prompt.isBlank() || s.features.blindLabels.isEmpty()) BlindLabeler.assign(turnId.hashCode().toLong()) else s.features.blindLabels
        _uiState.update { state ->
            state.copy(
                page = VariantPage.Compare,
                prompt = mergedPrompt,
                lanes = updated,
                selectedTurnId = "",
                features = state.features.copy(
                    blindLabels = labels,
                    searchCounts = computeSearchCounts(updated, state.features.searchQuery),
                ),
            )
        }
        persistActiveTurn(s.turns, turnId)
    }

    private fun buildWebLanes(state: PrismUiState, provider: ProviderId, text: String): List<LaneUi> =
        ProviderId.entries.map { p ->
            if (p == provider) {
                LaneUi(
                    provider = p,
                    status = LaneStatus.DONE,
                    text = text,
                    modelId = "web",
                    authLabel = "Web app",
                    connected = true,
                    tokensOut = text.length / 4,
                )
            } else {
                LaneUi(
                    provider = p,
                    status = LaneStatus.IDLE,
                    text = "",
                    excluded = true,
                    connected = state.connections.firstOrNull { it.provider == p }?.isConnected == true,
                )
            }
        }

    fun openChat(id: String) {
        stopAll()
        WebRelayBus.resetAll()
        val chat = chatStore.load(id) ?: return
        val lastTurn = chat.turns.lastOrNull()
        val restored = lastTurn?.lanes?.map { it.toUi() } ?: emptyList()
        _uiState.update {
            it.copy(
                chatId = chat.id, conversationTitle = chat.title,
                turns = chat.turns.dropLast(1).map { t -> t.toRecord() },
                prompt = lastTurn?.prompt.orEmpty(), lanes = restored, page = VariantPage.Compare,
                selectedTurnId = "",
                features = it.features.copy(
                    blindLabels = BlindLabeler.assign((lastTurn?.id ?: "x").hashCode().toLong()),
                    searchCounts = computeSearchCounts(restored, it.features.searchQuery),
                    judge = JudgeUiState(),
                    historyOpen = false,
                ),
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
        text = text, modelId = modelId, elapsedMs = elapsedMs, tokensOut = tokensOut,
        authLabel = authLabel, errorMessage = errorMessage,
        excluded = status == LaneStatus.IDLE && text.isBlank(),
        vote = vote, isBest = isBest,
    )

    fun copyTextFeedback() { emitEvent("Copied to clipboard") }
    fun emitEvent(message: String) { _events.tryEmit(message) }

    override fun onCleared() {
        networkClients.cancelAll(); cancelOAuth(); judgeJob?.cancel()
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

    /* ======================= PRISM 2.0 FEATURES ======================= */

    fun setDraft(text: String) {
        prefs.edit().putString("draft_text", text).apply()
        _uiState.update { it.copy(features = it.features.copy(draft = text)) }
    }

    fun appendDraft(text: String) {
        val cur = _uiState.value.features.draft
        val next = if (cur.isBlank()) text else "$cur $text"
        setDraft(next)
    }

    // 1. Blind mode
    fun toggleBlindMode() {
        _uiState.update { s ->
            val next = !s.features.blindMode
            s.copy(features = s.features.copy(blindMode = next))
        }
        prefs.edit().putBoolean("blind_mode", _uiState.value.features.blindMode).apply()
        emitEvent(if (_uiState.value.features.blindMode) "Blind mode on — model names are hidden" else "Blind mode off — showing model names")
    }

    fun revealBlind() {
        // Session-only reveal: does not flip the saved preference.
        _uiState.update { it.copy(features = it.features.copy(blindMode = false)) }
        emitEvent("Names revealed for this session")
    }

    // 2. Judge & Synthesize
    fun openJudge() {
        val hasAnswers = _uiState.value.lanes.any { it.text.isNotBlank() }
        if (!hasAnswers) { emitEvent("Ask a question first, then run the judge"); return }
        _uiState.update { it.copy(features = it.features.copy(judge = JudgeUiState(open = true))) }
    }

    fun closeJudge() {
        judgeJob?.cancel(); judgeJob = null
        _uiState.update { s -> s.copy(features = s.features.copy(judge = s.features.judge.copy(open = false, running = false))) }
    }

    fun runJudge(judgeProvider: ProviderId? = null) {
        val state = _uiState.value
        val lanes = displayedLanes(state).filter { it.text.isNotBlank() }
        if (lanes.isEmpty()) { emitEvent("No answers to judge yet"); return }
        val usable = ProviderId.entries.filter { it in state.enabledProviders && (credentialStore.isConnected(it) || state.demoMode) }
        val chosen = judgeProvider ?: usable.firstOrNull { credentialStore.isConnected(it) } ?: usable.firstOrNull()
        if (chosen == null) { emitEvent("Connect a provider or enable Demo mode to run the judge"); return }
        val useNetwork = credentialStore.isConnected(chosen)
        val labels = state.features.blindLabels
        val prompt = JudgePromptBuilder.build(displayedPrompt(state), lanes, labels)

        judgeJob?.cancel()
        _uiState.update { s ->
            s.copy(features = s.features.copy(judge = JudgeUiState(
                open = true, running = true, text = "",
                isDemo = !useNetwork,
                judgeLabel = if (useNetwork) chosen.displayName else "Demo judge",
            )))
        }
        judgeJob = viewModelScope.launch {
            val sb = StringBuilder()
            var last = 0L
            fun push() {
                val text = sb.toString()
                _uiState.update { s -> s.copy(features = s.features.copy(judge = s.features.judge.copy(text = text))) }
            }
            try {
                if (useNetwork) {
                    val req = StreamRequest(
                        modelId = credentialStore.modelId(chosen),
                        systemPrompt = "You are a rigorous, impartial model-response judge. Be concise and concrete.",
                        messages = listOf(ChatMessage("user", prompt)),
                    )
                    networkClients.stream(chosen, req) { delta ->
                        sb.append(delta)
                        val now = System.currentTimeMillis()
                        if (now - last > 180L) { last = now; push() }
                    }
                    push()
                } else {
                    // Deterministic offline demo judge — clearly labeled as Demo judge.
                    val demoText = buildDemoJudgeText(lanes, labels, state.prompt)
                    withContext(Dispatchers.Default) {
                        val chunks = demoText.split("(?<=\\s)|(?=[,\\n])".toRegex()).filter { it.isNotEmpty() }
                        for (chunk in chunks) {
                            sb.append(chunk)
                            val now = System.currentTimeMillis()
                            if (now - last > 70L) { last = now; push() }
                            delay(18)
                        }
                    }
                    push()
                }
                _uiState.update { s -> s.copy(features = s.features.copy(judge = s.features.judge.copy(running = false, error = null))) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { s -> s.copy(features = s.features.copy(judge = s.features.judge.copy(running = false, error = friendly(chosen, e.message ?: "Judge failed")))) }
            }
        }
    }

    private fun buildDemoJudgeText(lanes: List<LaneUi>, labels: Map<ProviderId, String>, question: String): String {
        val insights = app.prism.core.features.AnswerInsights.analyze(lanes)
        val sb = StringBuilder()
        sb.appendLine("*Demo judge — illustrative format only; scores are not computed from the sample text. Connect an account and tap Run judge for a live evaluation.*")
        sb.appendLine()
        sb.appendLine("| Response | Accuracy | Usefulness | Clarity | Overall |")
        sb.appendLine("|---|---|---|---|---|")
        lanes.forEachIndexed { idx, lane ->
            val l = labels[lane.provider] ?: "?"
            // Deterministic heuristic sub-scores from observable text features (no index-based jitter).
            val text = lane.text
            val words = text.split(Regex("\\s+")).count { it.isNotBlank() }
            val hasStructure = text.contains("```") || text.contains(Regex("(?m)^\\d+\\. ")) || text.contains("**")
            val hasTable = text.contains('|')
            val hasList = text.contains(Regex("(?m)^[-*] "))
            val lengthFit = when { words < 40 -> 7; words <= 220 -> 9; words <= 380 -> 8; else -> 7 }
            val structure = (if (hasStructure) 9 else 7) + (if (hasList) 0 else 0)
            val clarity = if (hasTable || hasList) 9 else 8
            val accuracy = if (hasTable) 9 else 8
            val overall = ((lengthFit + structure + clarity + accuracy) / 4.0).toInt().coerceIn(1, 10)
            sb.appendLine("| Model $l | $accuracy/10 | $structure/10 | $clarity/10 | $overall/10 |")
        }
        sb.appendLine()
        lanes.forEachIndexed { idx, lane ->
            val l = labels[lane.provider] ?: "?"
            val traits = buildList {
                if (lane.text.contains("```")) add("includes a code snippet")
                if (lane.text.contains('|')) add("uses a comparison table")
                if (lane.text.startsWith("**") || lane.text.contains("**")) add("leads with a bold headline")
                if (lane.text.contains(Regex("(?m)^\\d+\\. "))) add("uses a numbered list")
            }
            val traitText = if (traits.isEmpty()) "gives a plain prose answer" else traits.joinToString(" and ")
            sb.appendLine("- **Model $l** $traitText.")
        }
        sb.appendLine()
        sb.appendLine("## Best combined answer")
        sb.appendLine()
        val topics = insights.commonTopics.take(3).joinToString(", ")
        sb.appendLine("Use the clearest recommendation as the opening line, keep any code or table that makes the answer easier to act on, and add the caveats the other responses raised" + if (topics.isNotBlank()) " around $topics." else ".")
        return sb.toString()
    }

    // 3. Insights
    fun toggleInsights() { _uiState.update { s -> s.copy(features = s.features.copy(insightsOpen = !s.features.insightsOpen)) } }

    // 4. Votes
    fun vote(provider: ProviderId, delta: Int) {
        _uiState.update { s ->
            s.copy(lanes = s.lanes.map { l ->
                if (l.provider == provider) {
                    val target = delta.coerceIn(-1, 1)
                    l.copy(vote = if (l.vote == target) 0 else target)
                } else l
            })
        }
        persistActiveTurn(_uiState.value.turns, activeTurnId)
    }

    fun voteBest(provider: ProviderId) {
        _uiState.update { s ->
            val already = s.lanes.firstOrNull { it.provider == provider }?.isBest == true
            s.copy(lanes = s.lanes.map { l -> l.copy(isBest = !already && l.provider == provider) })
        }
        persistActiveTurn(_uiState.value.turns, activeTurnId)
        emitEvent(if (_uiState.value.lanes.any { it.isBest }) "Marked best answer" else "Best answer cleared")
    }

    // 5. TTS speak handled in MainActivity (TtsController)
    fun setSpeaking(provider: ProviderId?) {
        _uiState.update { it.copy(features = it.features.copy(speakingProvider = provider)) }
    }

    // 6. Share / Export
    fun requestShare(provider: ProviderId?) {
        _uiCommands.tryEmit(if (provider != null) "share:${provider.name}" else "share:ALL")
    }

    fun requestExportFile() { _uiCommands.tryEmit("export_file") }

    // 7. Lane rewrites
    fun rewriteLane(provider: ProviderId, mode: String) {
        val lane = _uiState.value.lanes.firstOrNull { it.provider == provider } ?: return
        if (lane.text.isBlank() || lane.isActive) return
        if (!credentialStore.isConnected(provider) && !_uiState.value.demoMode) {
            emitEvent("Connect ${provider.displayName} to rewrite with the real model"); return
        }
        rewriteJobs[provider]?.cancel()
        val instruction = when (mode) {
            "shorter" -> "Rewrite your previous answer so it is at most half as long. Keep the core recommendation and the single most important code snippet or example. Be direct."
            "eli5" -> "Rewrite your previous answer so a smart beginner can follow it easily: simple analogies, short sentences, no unexplained jargon."
            else -> "Expand your previous answer with more concrete depth: edge cases, exact implementation details, and pitfalls to avoid."
        }
        val startMs = System.currentTimeMillis()
        val token = turnToken
        _uiState.update { s ->
            s.copy(lanes = s.lanes.map { l -> if (l.provider == provider) l.copy(status = LaneStatus.CONNECTING, text = "", errorMessage = null, elapsedMs = 0, tokensOut = 0) else l })
        }
        val job = viewModelScope.launch {
            val sb = StringBuilder()
            var last = 0L
            var ttft: Long? = null
            fun push(status: LaneStatus, tokens: Int = 0, error: String? = null) {
                if (!tokenCurrent(token)) return
                val elapsed = System.currentTimeMillis() - startMs
                val snapshot = sb.toString()
                _uiState.update { s ->
                    s.copy(lanes = s.lanes.map { l ->
                        if (l.provider == provider) l.copy(status = status, text = snapshot, elapsedMs = elapsed, ttftMs = ttft, tokensOut = tokens, errorMessage = error) else l
                    })
                }
            }
            try {
                val req = StreamRequest(
                    modelId = credentialStore.modelId(provider),
                    systemPrompt = "You are a helpful assistant revising your own earlier answer.",
                    messages = listOf(
                        ChatMessage("user", _uiState.value.prompt),
                        ChatMessage("assistant", lane.text),
                        ChatMessage("user", instruction),
                    ),
                )
                val useNetwork = credentialStore.isConnected(provider)
                val outcome = if (useNetwork) {
                    networkClients.stream(provider, req) { delta ->
                        if (ttft == null) ttft = System.currentTimeMillis() - startMs
                        sb.append(delta)
                        val now = System.currentTimeMillis()
                        if (now - last > 180L) { last = now; push(LaneStatus.STREAMING, sb.length / 4) }
                    }
                } else {
                    withContext(Dispatchers.Default) {
                        demoClient.stream(provider, req) { delta ->
                            if (ttft == null) ttft = System.currentTimeMillis() - startMs
                            sb.append(delta)
                            val now = System.currentTimeMillis()
                            if (now - last > 180L) { last = now; push(LaneStatus.STREAMING, sb.length / 4) }
                        }
                    }
                }
                if (outcome.text.length >= sb.length) { sb.setLength(0); sb.append(outcome.text) }
                push(LaneStatus.DONE, outcome.outputTokens.ifPositive(sb.length / 4))
                syncStreamingFlag()
                persistActiveTurn(_uiState.value.turns, activeTurnId)
            } catch (e: CancellationException) {
                push(LaneStatus.CANCELLED); throw e
            } catch (e: Exception) {
                push(LaneStatus.ERROR, error = friendly(provider, e.message ?: "Rewrite failed"))
                syncStreamingFlag()
            } finally {
                rewriteJobs.remove(provider)
            }
        }
        rewriteJobs[provider] = job
        _uiState.update { it.copy(streaming = true) }
    }

    // 8. Prompt preset
    fun selectPreset(id: String) {
        prefs.edit().putString("prompt_preset", id).apply()
        _uiState.update { it.copy(features = it.features.copy(promptPreset = id)) }
    }

    // 9. Font scale
    fun setFontScale(index: Int) {
        val clamped = index.coerceIn(0, 3)
        prefs.edit().putInt("font_scale_index", clamped).apply()
        _uiState.update { it.copy(features = it.features.copy(fontScaleIndex = clamped)) }
    }

    // 10. Find in answers
    private fun computeSearchCounts(lanes: List<LaneUi>, query: String): Map<ProviderId, Int> {
        if (query.trim().length < 2) return emptyMap()
        return lanes.associate { l -> l.provider to SearchHighlighter.countMatches(l.text, query) }
    }

    fun toggleSearch() {
        _uiState.update { s ->
            val nextOpen = !s.features.searchOpen
            s.copy(features = s.features.copy(
                searchOpen = nextOpen,
                searchQuery = if (nextOpen) s.features.searchQuery else "",
                searchCounts = if (nextOpen) computeSearchCounts(s.lanes, s.features.searchQuery) else emptyMap(),
            ))
        }
    }

    fun setSearchQuery(q: String) {
        _uiState.update { s -> s.copy(features = s.features.copy(searchQuery = q, searchCounts = computeSearchCounts(displayedLanes(s), q))) }
    }

    // 11. Images (Photo Picker callback)
    fun addImage(id: String, bitmap: Bitmap, base64Jpeg: String) {
        imageBase64[id] = base64Jpeg
        val ui = ImageAttachmentUi(id = id, thumb = bitmap.asImageBitmap())
        _uiState.update { s -> s.copy(features = s.features.copy(attachedImages = (s.features.attachedImages + ui).take(3))) }
    }

    fun removeImage(id: String) {
        imageBase64.remove(id)
        _uiState.update { s -> s.copy(features = s.features.copy(attachedImages = s.features.attachedImages.filter { it.id != id })) }
    }

    fun requestPickImages() { _uiCommands.tryEmit("pick_images") }
    fun requestVoiceInput() { _uiCommands.tryEmit("voice_input") }

    // 13. Templates
    fun toggleTemplates() { _uiState.update { s -> s.copy(features = s.features.copy(templatesOpen = !s.features.templatesOpen)) } }

    fun useTemplate(id: String) {
        val t = _uiState.value.templates.firstOrNull { it.id == id } ?: return
        setDraft(t.body)
        _uiState.update { s -> s.copy(features = s.features.copy(templatesOpen = false)) }
        emitEvent("Template inserted — edit and send")
    }

    fun saveTemplate(title: String, body: String) {
        if (title.isBlank() || body.isBlank()) { emitEvent("Give the template a title and body"); return }
        val tpl = PromptTemplate("u-" + UUID.randomUUID().toString().take(8), title.trim(), "Custom template", body.trim(), isCustom = true)
        _uiState.update { s ->
            val next = listOf(tpl) + s.templates
            prefs.edit().putString("custom_templates_json", PromptTemplates.toCustomJson(next)).apply()
            s.copy(templates = next)
        }
        emitEvent("Saved template")
    }

    fun deleteTemplate(id: String) {
        _uiState.update { s ->
            val next = s.templates.filterNot { it.id == id && it.isCustom }
            prefs.edit().putString("custom_templates_json", PromptTemplates.toCustomJson(next)).apply()
            s.copy(templates = next)
        }
    }

    // 15. History
    fun toggleHistory() {
        _uiState.update { s -> s.copy(features = s.features.copy(historyOpen = !s.features.historyOpen)) }
    }

    private var historySearchJob: Job? = null
    fun searchHistory(q: String) {
        // Update the text field synchronously; debounce the disk scan and cancel stale queries.
        _uiState.update { s -> s.copy(features = s.features.copy(historyQuery = q)) }
        historySearchJob?.cancel()
        historySearchJob = viewModelScope.launch(Dispatchers.IO) {
            delay(180)
            val results = chatStore.search(q)
            if (currentCoroutineContext().isActive) {
                _uiState.update { s -> if (s.features.historyQuery == q) s.copy(features = s.features.copy(historyResults = results)) else s }
            }
        }
    }

    fun togglePinChat(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val cur = chatStore.load(id) ?: return@launch
            chatStore.setPinned(id, !(cur.pinned == true))
            val hist = chatStore.listSummaries()
            _uiState.update { it.copy(history = hist) }
        }
    }

    fun renameChat(id: String, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            chatStore.rename(id, newTitle)
            val hist = chatStore.listSummaries()
            _uiState.update { s -> s.copy(history = hist, conversationTitle = if (s.chatId == id) newTitle.trim() else s.conversationTitle) }
        }
    }

    // 14. Edit prompt / fork
    fun toggleEditPrompt() { _uiState.update { s -> s.copy(features = s.features.copy(editPromptOpen = !s.features.editPromptOpen)) } }

    fun submitEditedPrompt(text: String, useMemory: Boolean) {
        _uiState.update { s -> s.copy(features = s.features.copy(editPromptOpen = false)) }
        send(text, useMemory = useMemory)
    }

    fun toggleContextMemory() {
        _uiState.update { s ->
            val next = !s.features.contextMemory
            prefs.edit().putBoolean("context_memory", next).apply()
            s.copy(features = s.features.copy(contextMemory = next))
        }
    }

    // 17. Sync scroll
    fun toggleSyncScroll() {
        _uiState.update { s ->
            val next = !s.features.syncScroll
            prefs.edit().putBoolean("sync_scroll", next).apply()
            s.copy(features = s.features.copy(syncScroll = next))
        }
    }

    // 19. Haptics
    fun toggleHaptics() {
        _uiState.update { s ->
            val next = !s.features.hapticsEnabled
            prefs.edit().putBoolean("haptics_enabled", next).apply()
            s.copy(features = s.features.copy(hapticsEnabled = next))
        }
    }

    // 20. Round stats card
    fun toggleStats() { _uiState.update { s -> s.copy(features = s.features.copy(statsExpanded = !s.features.statsExpanded)) } }

    // Turn selection hoisted so actions (judge/share/export/search) match what is displayed
    fun selectTurn(turnId: String) {
        _uiState.update { s ->
            val displayed = s.turns.firstOrNull { it.id == turnId }?.lanes ?: s.lanes
            s.copy(selectedTurnId = turnId, features = s.features.copy(searchCounts = computeSearchCounts(displayed, s.features.searchQuery)))
        }
    }

    private fun displayedLanes(s: PrismUiState): List<LaneUi> =
        if (s.selectedTurnId.isNotBlank()) s.turns.firstOrNull { it.id == s.selectedTurnId }?.lanes ?: s.lanes else s.lanes

    private fun displayedPrompt(s: PrismUiState): String =
        if (s.selectedTurnId.isNotBlank()) s.turns.firstOrNull { it.id == s.selectedTurnId }?.prompt ?: s.prompt else s.prompt

    /** For MainActivity share/export: produce markdown content for current or specified provider. */
    fun buildShareText(providerName: String?): String {
        val s = _uiState.value
        val blind = s.features.blindMode
        val turnId = s.selectedTurnId.ifBlank { activeTurnId }
        val labels = if (s.selectedTurnId.isNotBlank()) BlindLabeler.assign(s.selectedTurnId.hashCode().toLong()) else s.features.blindLabels
        val lanes = displayedLanes(s)
        val prompt = displayedPrompt(s)
        return if (providerName != null && providerName != "ALL") {
            val p = runCatching { ProviderId.valueOf(providerName) }.getOrNull()
            val lane = lanes.firstOrNull { it.provider == p }
            if (lane != null) app.prism.core.features.ExportFormatter.singleAnswer(prompt, lane, blind, labels[p] ?: "?")
            else app.prism.core.features.ExportFormatter.fullComparison(prompt, lanes, blind, labels, s.conversationTitle.ifBlank { "Prism comparison" })
        } else {
            app.prism.core.features.ExportFormatter.fullComparison(prompt, lanes, blind, labels, s.conversationTitle.ifBlank { "Prism comparison" })
        }
    }
}
