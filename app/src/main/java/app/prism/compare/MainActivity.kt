package app.prism.compare

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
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
import app.prism.core.model.AuthMethod
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.ui.glass.GlassPill
import app.prism.ui.sheets.AppSettingsSheet
import app.prism.ui.sheets.OAuthSheet
import app.prism.ui.theme.PrismTheme
import app.prism.ui.production.ProductionShell
import app.prism.ui.variant.AppShell
import app.prism.ui.variant.CleanFallbackShell
import app.prism.ui.variant.TurnData
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantPage
import dev.supergooey.materialglass.glass.GlassScope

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
        AppShell.winningEntry = ProductionShell
        val openConnect = intent.getStringExtra("open") == "connect"
        val scenario = intent.getStringExtra("scenario")

        setContent {
            val vm: PrismViewModel = viewModel()
            val state by vm.uiState.collectAsState()
            val context = LocalContext.current
            val clipboard = LocalClipboardManager.current
            val snackbar = remember { SnackbarHostState() }
            var showSettings by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                vm.customTabUrls.collect { url ->
                    try {
                        val customTabs = CustomTabsIntent.Builder().setShowTitle(true).build()
                        customTabs.launchUrl(context, Uri.parse(url))
                    } catch (_: Exception) {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (e: Exception) {
                            Toast.makeText(context, "No browser available to open sign-in.", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }

            LaunchedEffect(Unit) {
                vm.events.collect { msg ->
                    snackbar.showSnackbar(msg)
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

            PrismTheme(
                darkTheme = dark,
                seedIndex = state.theme.seedIndex,
                useWallpaper = state.theme.useWallpaper,
                paletteStyle = state.theme.paletteStyle(),
            ) {
                BackHandler(enabled = state.oauth != null) { vm.cancelOAuth() }
                BackHandler(enabled = state.oauth == null && state.page == VariantPage.Connect) {
                    vm.setPage(VariantPage.Compare)
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    val entry = AppShell.winningEntry ?: CleanFallbackShell

                    val lanes3 = remember(state.lanes) {
                        ProviderId.entries.map { p ->
                            state.lanes.firstOrNull { it.provider == p } ?: LaneUi(
                                provider = p,
                                status = if (state.connections.firstOrNull { it.provider == p }?.isConnected == true) LaneStatus.IDLE else LaneStatus.IDLE,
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
