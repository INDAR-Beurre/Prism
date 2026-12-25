@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package app.prism.ui.variants.v6

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.model.AuthMethod
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId
import app.prism.core.model.suggestedModels
import app.prism.ui.glass.GlassPill
import app.prism.ui.glass.MarkdownText
import app.prism.ui.glass.PrismBackdrop
import app.prism.ui.glass.ProviderMark
import app.prism.ui.glass.formatSeconds
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage
import dev.supergooey.materialglass.components.GlassButtonGroup
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

/**
 * Variation 6 — "Precision Bench".
 * An instrument-grade benchmark console: a compact question block, an at-a-glance
 * comparison table, tabbed full-width answer sheets, and a floating glass composer.
 */
object VariantV6 : VariantEntry {
    override val id: String = "v6"

    @Composable
    override fun Content(
        data: VariantData,
        callbacks: VariantCallbacks,
        modifier: Modifier,
    ) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                PrismBackdrop()
                when (data.page) {
                    VariantPage.Compare -> CompareScreen(data = data, callbacks = callbacks)
                    VariantPage.Connect -> ConnectScreen(data = data, callbacks = callbacks)
                }
            }
        }
    }
}

private val BenchProviders = listOf(ProviderId.CHATGPT, ProviderId.CLAUDE, ProviderId.GEMINI)

private fun laneStatusLabel(lane: LaneUi): String = when (lane.status) {
    LaneStatus.STREAMING -> "Streaming"
    LaneStatus.CONNECTING -> "Connecting"
    LaneStatus.DONE -> "Done"
    LaneStatus.ERROR -> "Error"
    LaneStatus.CANCELLED -> "Stopped"
    LaneStatus.IDLE -> if (!lane.connected) "Off" else "Idle"
}

// ---------------------------------------------------------------------------
// Compare
// ---------------------------------------------------------------------------

@Composable
private fun GlassScope.CompareScreen(data: VariantData, callbacks: VariantCallbacks) {
    var mode by remember { mutableStateOf(0) } // 0 All, 1 GPT, 2 Claude, 3 Gemini
    var sendTo by remember { mutableStateOf(listOf(true, true, true)) }
    var draft by remember { mutableStateOf("") }
    var promptExpanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val selectedProvider = when (mode) {
        1 -> ProviderId.CHATGPT
        2 -> ProviderId.CLAUDE
        3 -> ProviderId.GEMINI
        else -> null
    }
    val visibleLanes = if (selectedProvider == null) {
        data.lanes
    } else {
        data.lanes.filter { it.provider == selectedProvider }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 6.dp, bottom = 232.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Quiet header row: conversation title + connections shortcut (and stop-all while live).
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = data.conversationTitle.ifBlank { "Comparison" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (data.streaming) {
                    IconButton(
                        onClick = callbacks.onStopAll,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Stop,
                            contentDescription = "Stop all",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(
                    onClick = callbacks.onOpenConnect,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        Icons.Outlined.Tune,
                        contentDescription = "Provider connections",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 1. Compact question block, 3-line limit with tap-to-expand.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { promptExpanded = !promptExpanded }
                    .animateContentSize(),
            ) {
                Text(
                    text = data.prompt,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 24.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (promptExpanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = if (promptExpanded) "Collapse question" else "Expand question",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(if (promptExpanded) 180f else 0f),
                    )
                }
            }

            // 2. Compact comparison summary table.
            SummaryStrip(lanes = data.lanes)

            // 3. Full answer sheets.
            if (visibleLanes.isEmpty()) {
                Text(
                    text = "No answer for this model yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                visibleLanes.forEach { lane ->
                    LaneSheet(lane = lane, callbacks = callbacks)
                }
            }
        }

        // Floating glass dock: view tabs, send-to toggles, composer pill.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassButtonGroup(
                checked = List(4) { mode == it },
                onCheckedChange = { index, _ -> mode = index },
                modifier = Modifier.fillMaxWidth(),
                size = GlassButtonSize.Small,
                role = Role.Tab,
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) { index ->
                Text(
                    text = listOf("All", "GPT", "Claude", "Gemini")[index],
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }

            GlassButtonGroup(
                checked = sendTo,
                onCheckedChange = { index, checked ->
                    sendTo = sendTo.toMutableList().also { it[index] = checked }
                    callbacks.onToggleLaneEnabled(BenchProviders[index], checked)
                },
                modifier = Modifier.fillMaxWidth(),
                size = GlassButtonSize.Small,
                role = Role.Checkbox,
                contentPadding = PaddingValues(horizontal = 10.dp),
            ) { index ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProviderMark(
                        provider = BenchProviders[index],
                        size = 14.dp,
                        color = LocalContentColor.current,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = BenchProviders[index].shortName,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                    if (sendTo[index]) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Included",
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            ComposerPill(
                value = draft,
                onValueChange = { draft = it },
                canSend = draft.isNotBlank() && sendTo.any { it },
                onSend = {
                    val text = draft.trim()
                    if (text.isNotEmpty()) {
                        callbacks.onSend(text)
                        draft = ""
                    }
                },
            )
        }
    }
}

@Composable
private fun SummaryStrip(lanes: List<LaneUi>) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = scheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Model",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.4f),
                )
                Text(
                    text = "Time",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.9f),
                )
                Text(
                    text = "Words",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.8f),
                )
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.0f),
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant.copy(alpha = 0.65f))
            lanes.forEachIndexed { index, lane ->
                if (index > 0) {
                    HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant.copy(alpha = 0.65f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1.4f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProviderMark(provider = lane.provider, size = 14.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = lane.provider.shortName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = if (lane.elapsedMs > 0L) formatSeconds(lane.elapsedMs) else "—",
                        fontFamily = plex,
                        fontSize = 12.sp,
                        color = scheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.9f),
                    )
                    Text(
                        text = lane.wordCount.toString(),
                        fontFamily = plex,
                        fontSize = 12.sp,
                        color = scheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.8f),
                    )
                    Text(
                        text = laneStatusLabel(lane),
                        style = MaterialTheme.typography.labelMedium,
                        color = when (lane.status) {
                            LaneStatus.STREAMING, LaneStatus.CONNECTING -> scheme.primary
                            LaneStatus.ERROR -> scheme.error
                            else -> scheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier.weight(1.0f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LaneSheet(lane: LaneUi, callbacks: VariantCallbacks) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = scheme.surfaceContainerLow,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProviderMark(provider = lane.provider, size = 18.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = lane.provider.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    maxLines = 1,
                )
                if (lane.modelId.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = lane.modelId,
                        fontFamily = plex,
                        fontSize = 11.sp,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (lane.isActive) {
                    CompactIconButton(
                        onClick = { callbacks.onStopLane(lane.provider) },
                        icon = Icons.Outlined.Stop,
                        description = "Stop ${lane.provider.displayName}",
                    )
                } else {
                    CompactIconButton(
                        onClick = { callbacks.onRetryLane(lane.provider) },
                        icon = Icons.Filled.Refresh,
                        description = "Retry ${lane.provider.displayName}",
                    )
                }
                CompactIconButton(
                    onClick = { callbacks.onCopy(lane.text) },
                    icon = Icons.Outlined.ContentCopy,
                    description = "Copy ${lane.provider.displayName} answer",
                    enabled = lane.text.isNotBlank(),
                )
            }

            // One quiet monospace metadata line per sheet.
            Text(
                text = laneMetaLine(lane),
                fontFamily = plex,
                fontSize = 11.sp,
                color = if (lane.isActive) scheme.primary else scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )

            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 2.dp, bottom = 2.dp)
                        .height(16.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }

            Spacer(Modifier.height(6.dp))

            when {
                lane.text.isNotBlank() -> MarkdownText(
                    markdown = lane.text,
                    onCopyCode = { callbacks.onCopy(it) },
                    showCursor = lane.status == LaneStatus.STREAMING,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                )
                lane.status == LaneStatus.ERROR -> Text(
                    text = lane.errorMessage ?: "Request failed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.error,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
                lane.isActive -> Text(
                    text = "Waiting for response",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
                else -> Text(
                    text = if (!lane.connected) "Not connected. Add it in Connections." else "No answer yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
            }
        }
    }
}

private fun laneMetaLine(lane: LaneUi): String = when (lane.status) {
    LaneStatus.STREAMING -> "${formatSeconds(lane.elapsedMs)} · streaming"
    LaneStatus.CONNECTING -> "connecting"
    LaneStatus.DONE -> buildString {
        append(formatSeconds(lane.elapsedMs))
        if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tokens")
    }
    LaneStatus.CANCELLED -> "stopped · ${formatSeconds(lane.elapsedMs)}"
    LaneStatus.ERROR -> "failed · ${formatSeconds(lane.elapsedMs)}"
    LaneStatus.IDLE -> if (!lane.connected) "not connected" else "idle"
}

@Composable
private fun CompactIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    description: String,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(36.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(18.dp),
            tint = if (enabled) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            },
        )
    }
}

@Composable
private fun GlassScope.ComposerPill(
    value: String,
    onValueChange: (String) -> Unit,
    canSend: Boolean,
    onSend: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .glass(
                cornerRadius = 30.dp,
                tint = scheme.primaryContainer.copy(alpha = 0.75f),
                appearance = GlassAppearance().sizedFor(60.dp),
            )
            .padding(start = 8.dp, end = 6.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onPrimaryContainer),
                placeholder = {
                    Text(
                        text = "Ask a follow-up",
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onPrimaryContainer.copy(alpha = 0.65f),
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    cursorColor = scheme.primary,
                    focusedTextColor = scheme.onPrimaryContainer,
                    unfocusedTextColor = scheme.onPrimaryContainer,
                    focusedPlaceholderColor = scheme.onPrimaryContainer.copy(alpha = 0.65f),
                    unfocusedPlaceholderColor = scheme.onPrimaryContainer.copy(alpha = 0.65f),
                ),
            )
            FilledIconButton(
                onClick = onSend,
                enabled = canSend,
                modifier = Modifier.size(44.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                    disabledContainerColor = scheme.onSurface.copy(alpha = 0.12f),
                    disabledContentColor = scheme.onSurface.copy(alpha = 0.38f),
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Send,
                    contentDescription = "Send to selected models",
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Connect
// ---------------------------------------------------------------------------

@Composable
private fun GlassScope.ConnectScreen(data: VariantData, callbacks: VariantCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val expandedKeys = remember { mutableStateMapOf<ProviderId, Boolean>() }
    val keyDrafts = remember { mutableStateMapOf<ProviderId, String>() }
    val scrollState = rememberScrollState()
    val connections = data.connections
    val connectedCount = connections.count { it.isConnected }

    Box(Modifier.fillMaxSize().imePadding()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 6.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = callbacks.onBackFromConnect,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(20.dp),
                        tint = scheme.onSurface,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Provider connections",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = "$connectedCount of ${connections.size} connected",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                color = scheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    connections.forEachIndexed { index, connection ->
                        if (index > 0) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = scheme.outlineVariant.copy(alpha = 0.65f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                        ProviderRow(
                            connection = connection,
                            keyOpen = expandedKeys[connection.provider] == true,
                            keyDraft = keyDrafts[connection.provider].orEmpty(),
                            onKeyDraftChange = { keyDrafts[connection.provider] = it },
                            onToggleKey = {
                                expandedKeys[connection.provider] = !(expandedKeys[connection.provider] == true)
                            },
                            callbacks = callbacks,
                        )
                    }
                }
            }

            Text(
                text = "Account sign-in uses each provider's subscription plan through its official sign-in flow, like the official CLI. API keys are billed per token by the provider.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }

        GlassPill(
            onClick = callbacks.onBackFromConnect,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
            height = 56.dp,
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Back to comparison",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

private fun signInLabel(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Sign in with ChatGPT"
    ProviderId.CLAUDE -> "Sign in with Claude"
    ProviderId.GEMINI -> "Sign in with Google"

    ProviderId.DEEPSEEK -> "Add API key"}

@Composable
private fun ProviderRow(
    connection: ProviderConnection,
    keyOpen: Boolean,
    keyDraft: String,
    onKeyDraftChange: (String) -> Unit,
    onToggleKey: () -> Unit,
    callbacks: VariantCallbacks,
) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    var menuOpen by remember { mutableStateOf(false) }
    var selectedModel by remember(connection.modelId) { mutableStateOf(connection.modelId) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProviderMark(provider = provider, size = 20.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = provider.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = connection.authMethod.label,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
        }

        if (connection.isConnected) {
            val accountLine = connection.accountLabel.ifBlank {
                if (connection.authMethod == AuthMethod.API_KEY) "API key saved" else ""
            }
            if (accountLine.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = accountLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Model",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(scheme.surfaceContainerHigh)
                        .clickable { menuOpen = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedModel,
                        fontFamily = plex,
                        fontSize = 13.sp,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = "Choose model",
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                ) {
                    suggestedModels(provider).forEach { model ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = model,
                                    fontFamily = plex,
                                    fontSize = 13.sp,
                                )
                            },
                            onClick = {
                                menuOpen = false
                                if (model != selectedModel) {
                                    selectedModel = model
                                    callbacks.onModelChange(provider, model)
                                }
                            },
                            trailingIcon = if (model == selectedModel) {
                                {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selected",
                                        tint = scheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else {
                                null
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = { callbacks.onDisconnect(provider) },
                    colors = ButtonDefaults.textButtonColors(contentColor = scheme.error),
                ) {
                    Text("Disconnect", style = MaterialTheme.typography.labelLarge)
                }
            }
        } else {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { callbacks.onSignInOAuth(provider) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                ),
            ) {
                Text(
                    text = signInLabel(provider),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
            }
            Spacer(Modifier.height(2.dp))
            TextButton(
                onClick = onToggleKey,
                modifier = Modifier.align(Alignment.Start),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Key,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (keyOpen) "Hide API key" else "Use API key",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            if (keyOpen) {
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = keyDraft,
                    onValueChange = onKeyDraftChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("API key") },
                    placeholder = { Text("sk-...") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    textStyle = LocalTextStyle.current.copy(fontFamily = plex, fontSize = 13.sp),
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onToggleKey) {
                        Text("Cancel", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.width(4.dp))
                    Button(
                        onClick = {
                            callbacks.onSaveApiKey(provider, keyDraft.trim())
                            onKeyDraftChange("")
                            onToggleKey()
                        },
                        enabled = keyDraft.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Save", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
