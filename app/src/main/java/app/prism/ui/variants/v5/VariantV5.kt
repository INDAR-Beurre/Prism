package app.prism.ui.variants.v5

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.ui.glass.MarkdownText
import app.prism.ui.glass.PrismBackdrop
import app.prism.ui.glass.ProviderMark
import app.prism.ui.glass.formatSeconds
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.components.GlassSplitButton
import dev.supergooey.materialglass.components.GlassSplitButtonDefaults
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

/** Providers in the fixed comparison order used across both pages. */
internal val V5Providers: List<ProviderId> = listOf(
    ProviderId.CHATGPT,
    ProviderId.CLAUDE,
    ProviderId.GEMINI,
)

/** Expressive ribbon silhouette: rounded top and bottom-start, tucked bottom-end. */
internal val V5RibbonShape = RoundedCornerShape(
    topStart = 28.dp,
    topEnd = 28.dp,
    bottomStart = 28.dp,
    bottomEnd = 12.dp,
)

/**
 * Variation 5 — "Living Ribbons & Command Fab".
 *
 * Compare: a vertical stack of tonal answer ribbons whose bodies expand and
 * collapse on a bouncy spring, with a floating glass command bar (glass
 * composer pill + [GlassSplitButton] send/stop control + two small icon
 * buttons for expand/collapse all and connections).
 *
 * Connect: the same ribbon grammar applied to provider accounts, with a glass
 * primary CTA for the disconnected provider and a floating glass back button.
 */
object VariantV5 : VariantEntry {
    override val id: String = "v5"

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
                    VariantPage.Compare -> V5Compare(data = data, callbacks = callbacks)
                    VariantPage.Connect -> V5Connect(data = data, callbacks = callbacks)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun GlassScope.V5Compare(
    data: VariantData,
    callbacks: VariantCallbacks,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val lanes = data.lanes
    val streaming = data.streaming

    // Each sheet opens on its own. By default all three are open in a compact
    // digest so every provider's header and opening are visible at a glance.
    var openIds by remember { mutableStateOf(V5Providers.toSet()) }
    var fullIds by remember { mutableStateOf(emptySet<ProviderId>()) }
    var input by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var enabledLanes by remember { mutableStateOf(V5Providers.associateWith { true }) }

    val enabledCount = V5Providers.count { enabledLanes[it] != false }
    val allFull = lanes.isNotEmpty() && lanes.all { it.provider in openIds && it.provider in fullIds }

    val toggleAll: () -> Unit = {
        menuOpen = false
        if (allFull) {
            openIds = emptySet()
            fullIds = emptySet()
        } else {
            openIds = V5Providers.toSet()
            fullIds = V5Providers.toSet()
        }
    }

    val sendInput: () -> Unit = {
        val question = input.trim()
        when {
            question.isNotEmpty() -> {
                callbacks.onSend(question)
                input = ""
            }
            data.prompt.isNotBlank() -> callbacks.onSend(data.prompt)
        }
    }

    Box(Modifier.fillMaxSize()) {
        // Scrolling tonal content. Top inset clears the status bar; bottom inset
        // clears the floating command bar so answer endings are never covered.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = navBottom + 148.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PromptHeader(data = data)
            lanes.forEach { lane ->
                val open = lane.provider in openIds
                val full = lane.provider in fullIds
                AnswerSheet(
                    lane = lane,
                    open = open,
                    full = full,
                    onToggleOpen = {
                        menuOpen = false
                        if (open) {
                            openIds = openIds - lane.provider
                            fullIds = fullIds - lane.provider
                        } else {
                            openIds = openIds + lane.provider
                        }
                    },
                    onToggleFull = {
                        fullIds = if (full) fullIds - lane.provider else fullIds + lane.provider
                    },
                    onCopyCode = callbacks.onCopy,
                    onOpenConnect = callbacks.onOpenConnect,
                    onRetry = { callbacks.onRetryLane(lane.provider) },
                )
            }
        }

        // Floating glass command bar, anchored to the bottom.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.End,
        ) {
            if (menuOpen) {
                SendMenu(
                    streaming = streaming,
                    lanes = lanes,
                    enabledLanes = enabledLanes,
                    onToggleLane = { provider, enabled ->
                        enabledLanes = enabledLanes + (provider to enabled)
                        callbacks.onToggleLaneEnabled(provider, enabled)
                    },
                    onStopAll = {
                        menuOpen = false
                        callbacks.onStopAll()
                    },
                    onStopLane = { provider ->
                        menuOpen = false
                        callbacks.onStopLane(provider)
                    },
                )
                Spacer(Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassIconButton(
                    onClick = toggleAll,
                    size = GlassButtonSize.Small,
                ) {
                    Icon(
                        imageVector = if (allFull) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (allFull) "Collapse all answers" else "Expand all answers",
                        modifier = Modifier.size(22.dp),
                    )
                }
                GlassIconButton(
                    onClick = callbacks.onOpenConnect,
                    size = GlassButtonSize.Small,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Open connections",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ComposerField(
                    value = input,
                    onValueChange = { input = it },
                    onSubmit = sendInput,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                SendSplitButton(
                    streaming = streaming,
                    input = input,
                    enabledCount = enabledCount,
                    checked = menuOpen,
                    onCheckedChange = { menuOpen = it },
                    onLeadingClick = {
                        menuOpen = false
                        if (streaming) callbacks.onStopAll() else sendInput()
                    },
                )
            }
        }
    }
}

@Composable
private fun PromptHeader(data: VariantData) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth()) {
        if (data.conversationTitle.isNotBlank()) {
            Text(
                text = data.conversationTitle,
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
            )
        }
        if (data.prompt.isNotBlank()) {
            Surface(
                color = scheme.surfaceContainer,
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = 6.dp,
                    bottomEnd = 20.dp,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = data.prompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AnswerSheet(
    lane: LaneUi,
    open: Boolean,
    full: Boolean,
    onToggleOpen: () -> Unit,
    onToggleFull: () -> Unit,
    onCopyCode: (String) -> Unit,
    onOpenConnect: () -> Unit,
    onRetry: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val streaming = lane.status == LaneStatus.STREAMING || lane.status == LaneStatus.CONNECTING

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
            .clip(V5RibbonShape)
            .background(scheme.surfaceContainerLow),
    ) {
        // Header ribbon: tonal band with mark, name, model, live status.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(scheme.surfaceContainerHigh)
                .clickable(role = Role.Button, onClick = onToggleOpen)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProviderMark(provider = lane.provider, size = 20.dp, color = scheme.onSurface)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = lane.provider.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface,
                )
                Text(
                    text = lane.modelId,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex),
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            LaneStatusLabel(lane = lane)
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (open) "Collapse ${lane.provider.displayName}" else "Expand ${lane.provider.displayName}",
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }

        if (open) {
            val text = lane.text
            if (text.isBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (lane.isActive) {
                            LinearWavyProgressIndicator(
                                modifier = Modifier.width(44.dp),
                                color = scheme.primary,
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(
                            text = emptyMessage(lane),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    if (!lane.connected) {
                        TextButton(
                            onClick = onOpenConnect,
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                        ) {
                            Text("Open connections")
                        }
                    } else if (lane.status == LaneStatus.ERROR) {
                        TextButton(
                            onClick = onRetry,
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                        ) {
                            Text("Retry")
                        }
                    }
                }
            } else {
                val digest = digestOf(text)
                val body = if (full || streaming) text else digest
                val showFooter = !streaming && (full || digest != text)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                ) {
                    MarkdownText(
                        markdown = body,
                        onCopyCode = onCopyCode,
                        showCursor = lane.status == LaneStatus.STREAMING,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (showFooter) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .clickable(role = Role.Button, onClick = onToggleFull)
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (full) "Show less" else "Read full answer",
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.primary,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = if (full) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LaneStatusLabel(lane: LaneUi) {
    val scheme = MaterialTheme.colorScheme
    when (lane.status) {
        LaneStatus.STREAMING, LaneStatus.CONNECTING -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.width(36.dp),
                    color = scheme.primary,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (lane.status == LaneStatus.STREAMING) "Streaming" else "Connecting",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex),
                    color = scheme.primary,
                )
            }
        }
        LaneStatus.DONE -> Text(
            text = "Done \u00B7 ${formatSeconds(lane.elapsedMs)}",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex),
            color = scheme.onSurfaceVariant,
        )
        LaneStatus.ERROR -> Text(
            text = "Failed",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex),
            color = scheme.error,
        )
        LaneStatus.CANCELLED -> Text(
            text = "Stopped",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex),
            color = scheme.onSurfaceVariant,
        )
        else -> Text(
            text = if (lane.connected) "Idle" else "Not connected",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex),
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GlassScope.ComposerField(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val fieldHeight = 56.dp
    val appearance = remember { GlassAppearance().sizedFor(fieldHeight) }

    Box(
        modifier = modifier
            .height(fieldHeight)
            .glass(
                cornerRadius = fieldHeight / 2,
                tint = scheme.primaryContainer.copy(alpha = 0.75f),
                appearance = appearance,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onPrimaryContainer),
            cursorBrush = SolidColor(scheme.primary),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSubmit() }),
            decorationBox = { inner ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = "Follow up",
                            style = MaterialTheme.typography.bodyLarge,
                            color = scheme.onPrimaryContainer.copy(alpha = 0.6f),
                        )
                    }
                    inner()
                }
            },
        )
    }
}

@Composable
private fun GlassScope.SendSplitButton(
    streaming: Boolean,
    input: String,
    enabledCount: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onLeadingClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val baseColors = GlassSplitButtonDefaults.primaryColors()
    val colors = if (streaming) {
        // The active piece deepens to the accent role while responses stream.
        baseColors.copy(
            leadingContainerColor = scheme.primary,
            leadingContentColor = scheme.onPrimary,
        )
    } else {
        baseColors
    }
    val label = when {
        streaming -> "Stop"
        input.isNotBlank() -> "Send to $enabledCount"
        else -> "Resend"
    }

    GlassSplitButton(
        onLeadingClick = onLeadingClick,
        checked = checked,
        onCheckedChange = onCheckedChange,
        size = GlassButtonSize.Medium,
        colors = colors,
        leadingContentPadding = PaddingValues(start = 16.dp, end = 12.dp),
        trailingContentPadding = PaddingValues(horizontal = 10.dp),
        trailingContentDescription = if (streaming) "Response options" else "Choose who receives the question",
        trailingStateDescription = { if (it) "Menu open" else "Menu closed" },
        leadingContent = {
            Icon(
                imageVector = if (streaming) Icons.Outlined.Stop else Icons.Filled.Send,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
            )
        },
    )
}

@Composable
private fun SendMenu(
    streaming: Boolean,
    lanes: List<LaneUi>,
    enabledLanes: Map<ProviderId, Boolean>,
    onToggleLane: (ProviderId, Boolean) -> Unit,
    onStopAll: () -> Unit,
    onStopLane: (ProviderId) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.width(244.dp),
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainerHigh,
        shadowElevation = 3.dp,
    ) {
        Column(Modifier.padding(vertical = 6.dp)) {
            Text(
                text = if (streaming) "Responses" else "Send to",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 4.dp),
            )
            if (streaming) {
                MenuActionRow(
                    label = "Stop all",
                    icon = Icons.Outlined.Stop,
                    onClick = onStopAll,
                )
                lanes.filter { it.isActive }.forEach { lane ->
                    MenuActionRow(
                        label = "Stop ${lane.provider.displayName}",
                        icon = Icons.Filled.Close,
                        onClick = { onStopLane(lane.provider) },
                    )
                }
            } else {
                V5Providers.forEach { provider ->
                    val enabled = enabledLanes[provider] != false
                    MenuToggleRow(
                        provider = provider,
                        enabled = enabled,
                        onToggle = { onToggleLane(provider, !enabled) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuActionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = scheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurface,
        )
    }
}

@Composable
private fun MenuToggleRow(
    provider: ProviderId,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
            if (enabled) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        ProviderMark(provider = provider, size = 18.dp, color = scheme.onSurface)
        Spacer(Modifier.width(10.dp))
        Text(
            text = provider.displayName,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) scheme.onSurface else scheme.onSurfaceVariant,
        )
    }
}

private fun emptyMessage(lane: LaneUi): String = when {
    !lane.connected -> "${lane.provider.displayName} is not connected."
    lane.status == LaneStatus.STREAMING || lane.status == LaneStatus.CONNECTING -> "Waiting for the first token"
    lane.status == LaneStatus.ERROR -> lane.errorMessage ?: "Request failed"
    lane.status == LaneStatus.CANCELLED -> "Stopped before an answer arrived"
    else -> "No answer yet"
}

/**
 * Compact opening excerpt shown while a sheet is open but not yet expanded to
 * its full answer. Keeps the first paragraph intact when it is short enough,
 * otherwise cuts at a word boundary.
 */
private fun digestOf(text: String): String {
    val trimmed = text.trim()
    val first = trimmed.substringBefore("\n\n").trim()
    if (first.isEmpty() || first.startsWith("```")) {
        return trimmed.take(140).trimEnd()
    }
    return if (first.length <= 130) {
        first
    } else {
        first.take(130).substringBeforeLast(' ').trimEnd() + "\u2026"
    }
}
