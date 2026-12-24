package app.prism.ui.variant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.prism.core.model.AuthMethod
import app.prism.core.model.LaneStatus
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId
import app.prism.core.model.suggestedModels
import app.prism.ui.glass.*
import dev.supergooey.materialglass.components.GlassButtonGroup
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassCorners
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor

/** Holder set to the tournament-winning VariantEntry in production. */
object AppShell {
    var winningEntry: VariantEntry? = null
}

/**
 * Clean, complete fallback shell used until the winning variant is wired in.
 * Also ensures MainActivity always compiles independently of variant experiments.
 */
object CleanFallbackShell : VariantEntry {
    override val id = "fallback"

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        if (data.page == VariantPage.Connect) {
            ConnectFallback(data, callbacks, modifier)
        } else {
            CompareFallback(data, callbacks, modifier)
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    private fun CompareFallback(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        var draft by remember { mutableStateOf("") }
        var focused by remember { mutableStateOf(-1) }
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                PrismBackdrop()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 64.dp,
                        bottom = 160.dp,
                        start = 16.dp,
                        end = 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (data.prompt.isNotBlank()) {
                        item {
                            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(20.dp)) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("Your question", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(4.dp))
                                    Text(data.prompt, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                    items(data.lanes.size) { idx ->
                        val lane = data.lanes[idx]
                        if (focused >= 0 && focused != idx) return@items
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ProviderMark(lane.provider, size = 20.dp)
                                    Text(lane.provider.displayName, style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        when (lane.status) {
                                            LaneStatus.DONE -> formatSeconds(lane.elapsedMs)
                                            LaneStatus.STREAMING -> "Streaming…"
                                            LaneStatus.CONNECTING -> "Connecting…"
                                            LaneStatus.ERROR -> "Error"
                                            LaneStatus.CANCELLED -> "Stopped"
                                            LaneStatus.IDLE -> if (lane.connected) "Ready" else "Not connected"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (lane.isActive) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                                if (lane.errorMessage != null) {
                                    Text(lane.errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                                }
                                if (lane.text.isNotEmpty()) {
                                    MarkdownText(
                                        lane.text,
                                        onCopyCode = { callbacks.onCopy(it) },
                                        showCursor = lane.status == LaneStatus.STREAMING,
                                    )
                                } else if (!lane.connected) {
                                    TextButton(onClick = callbacks.onOpenConnect) { Text("Connect ${lane.provider.displayName}") }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(end = 12.dp, top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GlassIconButton(onClick = callbacks.onOpenConnect, size = GlassButtonSize.Small) {
                        Text("Accounts", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GlassButtonGroup(
                        checked = listOf(focused == -1 || focused == 0, focused == -1 || focused == 1, focused == -1 || focused == 2),
                        onCheckedChange = { i, _ -> focused = if (focused == i) -1 else i },
                        size = GlassButtonSize.Small,
                    ) { i ->
                        Text(listOf("ChatGPT", "Claude", "Gemini")[i], style = MaterialTheme.typography.labelMedium)
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .glass(
                                corners = GlassCorners(29.dp),
                                tint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                                appearance = GlassAppearance().sizedFor(58.dp),
                            )
                            .padding(start = 18.dp, end = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextField(
                                value = draft,
                                onValueChange = { draft = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Ask all three…") },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                ),
                            )
                            GlassIconButton(
                                onClick = {
                                    if (data.streaming) callbacks.onStopAll() else if (draft.isNotBlank()) { callbacks.onSend(draft); draft = "" }
                                },
                                size = GlassButtonSize.Small,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                                Icon(if (data.streaming) Icons.Filled.Close else Icons.Filled.Send, contentDescription = if (data.streaming) "Stop" else "Send")
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ConnectFallback(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        Surface(color = MaterialTheme.colorScheme.surface, modifier = modifier.fillMaxSize()) {
            Column(
                Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = callbacks.onBackFromConnect) { Text("Back") }
                    Spacer(Modifier.width(8.dp))
                    Text("Connections", style = MaterialTheme.typography.headlineSmall)
                }
                Text("Sign in with your subscription account or use a standard API key.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                data.connections.forEach { conn ->
                    ConnectionItem(conn, callbacks)
                }
            }
        }
    }

    @Composable
    private fun ConnectionItem(conn: ProviderConnection, callbacks: VariantCallbacks) {
        var apiKey by remember { mutableStateOf("") }
        var showKey by remember { mutableStateOf(false) }
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProviderMark(conn.provider, size = 22.dp)
                    Column(Modifier.weight(1f)) {
                        Text(conn.provider.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (conn.isConnected) conn.accountLabel else "Not connected",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (conn.isConnected) {
                        TextButton(onClick = { callbacks.onDisconnect(conn.provider) }) { Text("Disconnect") }
                    }
                }
                if (conn.isConnected) {
                    Text("Model: ${conn.modelId}", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        suggestedModels(conn.provider).take(3).forEach { m ->
                            FilterChip(selected = conn.modelId == m, onClick = { callbacks.onModelChange(conn.provider, m) }, label = { Text(m, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                } else {
                    Button(onClick = { callbacks.onSignInOAuth(conn.provider) }) {
                        Text("Sign in with ${conn.provider.displayName}")
                    }
                    TextButton(onClick = { showKey = !showKey }) { Text(if (showKey) "Hide API key field" else "Use API key instead") }
                    if (showKey) {
                        OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, modifier = Modifier.fillMaxWidth(), label = { Text("API key") }, singleLine = true)
                        Button(onClick = { callbacks.onSaveApiKey(conn.provider, apiKey); apiKey = "" }) { Text("Save key") }
                    }
                }
            }
        }
    }
}
