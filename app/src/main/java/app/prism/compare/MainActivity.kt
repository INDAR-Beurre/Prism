package app.prism.compare

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.prism.PrismViewModel
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.data.TtsController
import app.prism.ui.final.FinalShell
import app.prism.ui.web.WebRelayHost
import app.prism.ui.final.LocalReduceMotion
import app.prism.ui.sheets.AppSettingsSheet
import app.prism.ui.sheets.OAuthSheet
import app.prism.ui.theme.PrismTheme
import app.prism.ui.variant.AppShell
import app.prism.ui.variant.CleanFallbackShell
import app.prism.ui.variant.FeatureCallbacks
import app.prism.ui.variant.TurnData
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantPage
import java.io.ByteArrayOutputStream
import java.util.UUID

class MainActivity : ComponentActivity() {
    private val intentState = androidx.compose.runtime.mutableStateOf<Intent?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intentState.value = intent
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intentState.value = intent
        enableEdgeToEdge()
        AppShell.winningEntry = FinalShell

        setContent {
            val vm: PrismViewModel = viewModel()
            val state by vm.uiState.collectAsState()
            val context = LocalContext.current
            val clipboard = LocalClipboardManager.current
            val snackbar = remember { SnackbarHostState() }
            var showSettings by remember { mutableStateOf(false) }
            var pendingExportText by remember { mutableStateOf("") }

            // Feature 5: native Android TextToSpeech controller
            val tts = remember {
                TtsController(context.applicationContext) { provider -> vm.setSpeaking(provider) }
            }
            DisposableEffect(Unit) { onDispose { tts.shutdown() } }

            // Feature 11: Android Photo Picker (up to 3 images)
            val imagePicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickMultipleVisualMedia(3),
            ) { uris ->
                if (uris.isNotEmpty()) {
                    val added = addPickedImages(context, uris, vm)
                    if (added > 0) vm.emitEvent("Attached $added image${if (added == 1) "" else "s"} — sent with next question")
                }
            }

            // Feature 12: Voice dictation via Android RecognizerIntent
            val voiceLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult(),
            ) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
                    if (!spoken.isNullOrBlank()) vm.appendDraft(spoken)
                }
            }

            // Feature 6: Export .md via Storage Access Framework
            val exportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("text/markdown"),
            ) { uri ->
                if (uri != null) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(pendingExportText.toByteArray(Charsets.UTF_8))
                        }
                    }.onSuccess { vm.emitEvent("Exported Markdown file") }
                        .onFailure { vm.emitEvent("Export failed: ${it.message?.take(60)}") }
                }
            }

            LaunchedEffect(Unit) {
                vm.customTabUrls.collect { url ->
                    try {
                        CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, Uri.parse(url))
                    } catch (_: Exception) {
                        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        catch (_: Exception) { Toast.makeText(context, "No browser available to open sign-in.", Toast.LENGTH_LONG).show() }
                    }
                }
            }

            LaunchedEffect(Unit) {
                vm.events.collect { msg -> snackbar.showSnackbar(msg) }
            }

            LaunchedEffect(Unit) {
                vm.uiCommands.collect { cmd ->
                    when {
                        cmd == "export_file" -> {
                            pendingExportText = vm.buildShareText("ALL")
                            exportLauncher.launch("prism-comparison.md")
                        }
                        cmd.startsWith("share:") -> {
                            val which = cmd.substringAfter("share:")
                            val content = vm.buildShareText(which)
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Prism comparison")
                                putExtra(Intent.EXTRA_TEXT, content)
                            }
                            try {
                                context.startActivity(Intent.createChooser(send, "Share answers"))
                            } catch (_: Exception) {
                                vm.emitEvent("No app available to share")
                            }
                        }
                        cmd == "pick_images" -> {
                            try { imagePicker.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                            catch (_: Exception) { vm.emitEvent("Photo picker unavailable on this device") }
                        }
                        cmd == "voice_input" -> {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your question")
                            }
                            try { voiceLauncher.launch(intent) }
                            catch (_: Exception) { vm.emitEvent("Voice input is not available on this device") }
                        }
                    }
                }
            }

            val currentIntent by intentState
            LaunchedEffect(currentIntent) {
                val actIntent = currentIntent ?: intent
                if (actIntent.getStringExtra("open") == "connect") vm.setPage(VariantPage.Connect)
                val sc = actIntent.getStringExtra("scenario")
                if (sc == "demo_stream" || sc == "demo_done") {
                    vm.setDemoMode(true)
                    kotlinx.coroutines.delay(500)
                    vm.send("I'm building a small CLI tool that syncs files between two laptops over Wi-Fi. Should I write it in Rust or Go?")
                }
            }

            val dark = when (state.theme.darkModePref) {
                1 -> false
                2 -> true
                else -> isSystemInDarkTheme()
            }

            val reduceMotion = remember(context) {
                runCatching {
                    android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
                }.getOrDefault(false)
            }
            PrismTheme(
                darkTheme = dark,
                seedIndex = state.theme.seedIndex,
                useWallpaper = state.theme.useWallpaper,
                paletteStyle = state.theme.paletteStyle(),
            ) {
              androidx.compose.runtime.CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
                BackHandler(enabled = state.oauth != null) { vm.cancelOAuth() }
                BackHandler(enabled = state.oauth == null && state.page == VariantPage.Connect) {
                    vm.setPage(VariantPage.Compare)
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    // Hidden web-app relay: sends prompts into each provider's real web UI and
                    // streams the replies back into Compare. Sits behind the opaque Prism UI.
                    WebRelayHost(modifier = Modifier.matchParentSize())

                    val entry = AppShell.winningEntry ?: CleanFallbackShell

                    val lanes3 = remember(state.lanes) {
                        ProviderId.entries.map { p ->
                            state.lanes.firstOrNull { it.provider == p } ?: LaneUi(
                                provider = p,
                                status = LaneStatus.IDLE,
                                text = "",
                                connected = state.connections.firstOrNull { it.provider == p }?.isConnected == true,
                                modelId = state.connections.firstOrNull { it.provider == p }?.modelId ?: "",
                            )
                        }
                    }

                    val data = VariantData(
                        page = state.page,
                        conversationTitle = state.conversationTitle,
                        prompt = state.prompt,
                        lanes = lanes3,
                        connections = state.connections,
                        streaming = state.streaming,
                        themeSeedIndex = state.theme.seedIndex,
                        demoMode = state.demoMode,
                        turns = state.turns.map { t -> TurnData(t.id, t.prompt, t.lanes) },
                        enabledProviders = state.enabledProviders,
                        features = state.features,
                        templates = state.templates,
                        history = state.history,
                        currentChatId = state.chatId,
                    )

                    val callbacks = remember(vm, clipboard) {
                        VariantCallbacks(
                            onSend = { text -> vm.send(text) },
                            onStopAll = { vm.stopAll() },
                            onStopLane = { p -> vm.stopLane(p) },
                            onRetryLane = { p -> vm.retryLane(p) },
                            onCopy = { text ->
                                clipboard.setText(AnnotatedString(text))
                                vm.copyTextFeedback()
                            },
                            onOpenConnect = { vm.setPage(VariantPage.Connect) },
                            onBackFromConnect = { vm.setPage(VariantPage.Compare) },
                            onNewChat = { vm.newChat() },
                            onSignInOAuth = { p -> vm.startOAuth(p) },
                            onSaveApiKey = { p, key -> vm.saveApiKey(p, key) },
                            onDisconnect = { p -> vm.disconnect(p) },
                            onModelChange = { p, m -> vm.onModelChange(p, m) },
                            onToggleLaneEnabled = { p, enabled -> vm.setEnabledProvider(p, enabled) },
                            onOpenSettings = { showSettings = true },
                            onTestConnection = { p -> vm.testConnection(p) },
                            onDemoModeChange = { enabled -> vm.setDemoMode(enabled) },
                            onToggleDarkTheme = {
                                val next = if (dark) 1 else 2
                                vm.updateTheme(state.theme.copy(darkModePref = next))
                            },
                            fx = FeatureCallbacks(
                                onDraftChange = { vm.setDraft(it) },
                                onToggleBlind = { vm.toggleBlindMode() },
                                onRevealBlind = { vm.revealBlind() },
                                onOpenJudge = { vm.openJudge() },
                                onCloseJudge = { vm.closeJudge() },
                                onRunJudge = { p -> vm.runJudge(p) },
                                onToggleInsights = { vm.toggleInsights() },
                                onVote = { p, delta -> vm.vote(p, delta) },
                                onVoteBest = { p -> vm.voteBest(p) },
                                onSpeak = { p ->
                                    val lane = state.lanes.firstOrNull { it.provider == p }
                                    if (lane != null) {
                                        tts.speakOrStop(p, app.prism.core.features.SpeechText.clean(lane.text))
                                    }
                                },
                                onShare = { p -> vm.requestShare(p) },
                                onExportFile = { vm.requestExportFile() },
                                onRewriteLane = { p, mode -> vm.rewriteLane(p, mode) },
                                onSelectPreset = { id -> vm.selectPreset(id) },
                                onFontScaleChange = { i -> vm.setFontScale(i) },
                                onToggleSearch = { vm.toggleSearch() },
                                onSearchChange = { q -> vm.setSearchQuery(q) },
                                onPickImages = { vm.requestPickImages() },
                                onRemoveImage = { id -> vm.removeImage(id) },
                                onVoiceInput = { vm.requestVoiceInput() },
                                onToggleTemplates = { vm.toggleTemplates() },
                                onUseTemplate = { id -> vm.useTemplate(id) },
                                onSaveTemplate = { title, body -> vm.saveTemplate(title, body) },
                                onDeleteTemplate = { id -> vm.deleteTemplate(id) },
                                onToggleHistory = { vm.toggleHistory() },
                                onOpenNewChat = { vm.newChat() },
                                onSelectChat = { id -> vm.openChat(id) },
                                onDeleteChatConfirmed = { id -> vm.deleteChat(id) },
                                onHistorySearch = { q -> vm.searchHistory(q) },
                                onTogglePinChat = { id -> vm.togglePinChat(id) },
                                onRenameChat = { id, title -> vm.renameChat(id, title) },
                                onToggleEditPrompt = { vm.toggleEditPrompt() },
                                onSubmitEditedPrompt = { text, useMemory -> vm.submitEditedPrompt(text, useMemory) },
                                onToggleContextMemory = { vm.toggleContextMemory() },
                                onToggleSyncScroll = { vm.toggleSyncScroll() },
                                onToggleHaptics = { vm.toggleHaptics() },
                                onToggleStats = { vm.toggleStats() },
                                onSelectTurn = { id -> vm.selectTurn(id) },
                            ),
                        )
                    }

                    entry.Content(
                        data = data,
                        callbacks = callbacks,
                        modifier = Modifier.fillMaxSize(),
                    )

                    if (showSettings) {
                        AppSettingsSheet(
                            state = state,
                            onClose = { showSettings = false },
                            onThemeChange = { vm.updateTheme(it) },
                            onDemoToggle = { vm.setDemoMode(it) },
                            onSystemPromptChange = { vm.setSystemPrompt(it) },
                            onNewChat = { vm.newChat() },
                            onOpenChat = { vm.openChat(it) },
                            onDeleteChat = { vm.deleteChat(it) },
                            onOpenConnect = { vm.setPage(VariantPage.Connect) },
                        )
                    }

                    Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 200.dp)) {
                        SnackbarHost(hostState = snackbar)
                    }
                }

                state.oauth?.let { oauthState ->
                    OAuthSheet(
                        state = oauthState,
                        onOpenUrl = { url ->
                            try {
                                CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(url))
                            } catch (_: Exception) {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        onSubmitCode = { vm.submitManualOAuthCode(it) },
                        onSwitchCopyCode = { vm.switchOAuthToCopyCode(it) },
                        onRetry = { p, c -> vm.startOAuth(p, c) },
                        onCancel = { vm.cancelOAuth() },
                    )
                }
              }
            }
        }
    }

    private fun addPickedImages(context: android.content.Context, uris: List<Uri>, vm: PrismViewModel): Int {
        var added = 0
        for (uri in uris) {
            try {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                var sample = 1
                while (opts.outWidth / sample > 1024 || opts.outHeight / sample > 1024) sample *= 2
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) } ?: continue
                val scaled = if (bmp.width > 1024 || bmp.height > 1024) {
                    val ratio = 1024f / maxOf(bmp.width, bmp.height)
                    Bitmap.createScaledBitmap(bmp, (bmp.width * ratio).toInt().coerceAtLeast(1), (bmp.height * ratio).toInt().coerceAtLeast(1), true)
                } else bmp
                val baos = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 78, baos)
                val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                vm.addImage(UUID.randomUUID().toString(), scaled, b64)
                added++
            } catch (_: Exception) { /* skip unreadable uri */ }
        }
        return added
    }
}
