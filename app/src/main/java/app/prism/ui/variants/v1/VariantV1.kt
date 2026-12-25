@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.prism.ui.variants.v1

import androidx.compose.foundation.layout.imePadding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

/**
 * Variation 1 — "Triptych Lens".
 *
 * A multi-pane comparison studio: three equal, pinned-masthead answer panes sit
 * side by side over the glass backdrop and share one vertical scroll position
 * (dragging any pane moves all three together, each clamped to its own length).
 * A floating glass tab group switches between the triptych ("All") and a
 * full-width focused lens on a single model, and a floating glass composer pill
 * fans the next question out to all three.
 */
object VariantV1 : VariantEntry {
    override val id: String = "v1"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                PrismBackdrop()
                when (data.page) {
                    VariantPage.Compare -> CompareStudio(data = data, callbacks = callbacks)
                    VariantPage.Connect -> ConnectStudio(data = data, callbacks = callbacks)
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Compare studio — triptych + lens                                          */
/* ------------------------------------------------------------------------- */

@Composable
private fun GlassScope.CompareStudio(data: VariantData, callbacks: VariantCallbacks) {
    var focused by remember { mutableStateOf<ProviderId?>(null) }
    var promptExpanded by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    val triptychScroll = remember(data.lanes.size) { TriptychScrollState() }
    val focusManager = LocalFocusManager.current

    // A new question starts each pane from the top again.
    LaunchedEffect(data.prompt) { triptychScroll.offset = 0f }

    val sendDraft = {
        val question = draft.trim()
        if (question.isNotEmpty()) {
            callbacks.onSend(question)
            draft = ""
            focusManager.clearFocus()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            PromptHeader(
                title = data.conversationTitle,
                prompt = data.prompt,
                expanded = promptExpanded,
                onToggle = { promptExpanded = !promptExpanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 6.dp),
            )
            Spacer(Modifier.height(6.dp))
            AnimatedContent(
                targetState = focused,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                transitionSpec = {
                    (
                        fadeIn(animationSpec = tween(180)) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = spring(dampingRatio = 0.82f, stiffness = 380f),
                            )
                        ).togetherWith(
                        fadeOut(animationSpec = tween(120)) +
                            scaleOut(targetScale = 0.97f, animationSpec = tween(120)),
                    )
                },
                label = "triptychLensMorph",
            ) { target ->
                val targetLane = data.lanes.firstOrNull { it.provider == target }
                if (target == null || targetLane == null) {
                    Triptych(
                        lanes = data.lanes,
                        callbacks = callbacks,
                        scroll = triptychScroll,
                        onOpenLens = { provider -> focused = provider },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    FocusedLens(
                        lane = targetLane,
                        callbacks = callbacks,
                        onCollapse = { focused = null },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        // Floating connections entry point.
        GlassIconButton(
            onClick = callbacks.onOpenConnect,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 6.dp, end = 10.dp),
            size = GlassButtonSize.Medium,
        ) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = "Connections",
                modifier = Modifier.size(22.dp),
            )
        }

        // Floating bottom chrome: view-mode tabs above the composer pill.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val selectedTab = when (focused) {
                null -> 0
                ProviderId.CHATGPT -> 1
                ProviderId.CLAUDE -> 2
                ProviderId.GEMINI -> 3
                ProviderId.DEEPSEEK -> 4
            }
            GlassButtonGroup(
                checked = List(4) { it == selectedTab },
                onCheckedChange = { index, _ ->
                    focused = when (index) {
                        0 -> null
                        1 -> ProviderId.CHATGPT
                        2 -> ProviderId.CLAUDE
                        3 -> ProviderId.GEMINI
                        else -> ProviderId.DEEPSEEK
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                size = GlassButtonSize.Small,
                role = Role.Tab,
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) { index ->
                Text(
                    text = TAB_LABELS[index],
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            ComposerPill(
                value = draft,
                onValueChange = { draft = it },
                streaming = data.streaming,
                onSend = { sendDraft() },
                onStop = callbacks.onStopAll,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private val TAB_LABELS = listOf("All", "ChatGPT", "Claude", "Gemini")

@Composable
private fun PromptHeader(
    title: String,
    prompt: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(start = 14.dp, end = 64.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .animateContentSize(),
            ) {
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                }
                Text(
                    text = prompt.ifBlank { "Ask all three the same question." },
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 18.sp),
                    color = if (prompt.isBlank()) scheme.onSurfaceVariant else scheme.onSurface,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse question" else "Expand question",
                tint = scheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(start = 6.dp)
                    .size(20.dp),
            )
        }
    }
}

/**
 * One shared scroll position for all triptych panes. Each pane applies the same
 * offset to its own content, clamped to its own scrollable range, so a drag on
 * any pane moves the other two and shorter answers simply rest at their end.
 * No mirrored ScrollStates, so there is nothing to loop.
 */
@Stable
private class TriptychScrollState {
    var offset by mutableFloatStateOf(0f)
    var viewportHeight by mutableIntStateOf(0)
    var contentHeights by mutableStateOf(listOf<Int>())

    fun setContentHeight(index: Int, height: Int) {
        val current = contentHeights
        if (index < current.size && current[index] == height) return
        val next = current.toMutableList()
        while (next.size <= index) next.add(0)
        next[index] = height
        contentHeights = next
    }

    fun columnMax(index: Int): Float =
        ((contentHeights.getOrNull(index) ?: 0) - viewportHeight).coerceAtLeast(0).toFloat()

    val maxOffset: Float
        get() = ((contentHeights.maxOrNull() ?: 0) - viewportHeight).coerceAtLeast(0).toFloat()

    fun consume(delta: Float): Float {
        val target = (offset + delta).coerceIn(0f, maxOffset)
        val consumed = target - offset
        offset = target
        return consumed
    }
}

@Composable
private fun Triptych(
    lanes: List<LaneUi>,
    callbacks: VariantCallbacks,
    scroll: TriptychScrollState,
    onOpenLens: (ProviderId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(start = 8.dp, end = 8.dp, top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        lanes.forEachIndexed { index, lane ->
            TriptychPane(
                lane = lane,
                index = index,
                scroll = scroll,
                callbacks = callbacks,
                onOpenLens = { onOpenLens(lane.provider) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun TriptychPane(
    lane: LaneUi,
    index: Int,
    scroll: TriptychScrollState,
    callbacks: VariantCallbacks,
    onOpenLens: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    // The lambda only captures the stable shared scroll holder; live offsets are read on demand.
    val scrollable = rememberScrollableState { delta -> scroll.consume(delta) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainerLow,
    ) {
        Column(Modifier.fillMaxSize()) {
            PaneMasthead(
                lane = lane,
                onClick = onOpenLens,
                onStop = { callbacks.onStopLane(lane.provider) },
            )
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .padding(top = 2.dp, bottom = 4.dp)
                        .height(12.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clipToBounds()
                    .scrollable(state = scrollable, orientation = Orientation.Vertical)
                    .onSizeChanged { scroll.viewportHeight = it.height },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { scroll.setContentHeight(index, it.height) }
                        .graphicsLayer {
                            translationY = -scroll.offset.coerceIn(0f, scroll.columnMax(index))
                        }
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 152.dp),
                ) {
                    LaneAnswer(lane = lane, callbacks = callbacks, compact = true)
                }
            }
        }
    }
}

@Composable
private fun PaneMasthead(
    lane: LaneUi,
    onClick: () -> Unit,
    onStop: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClickLabel = "Open ${lane.provider.displayName} full width",
                onClick = onClick,
            )
            .padding(start = 8.dp, end = 2.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProviderMark(
            provider = lane.provider,
            size = 16.dp,
            color = scheme.onSurface,
        )
        Spacer(Modifier.width(5.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = lane.provider.displayName,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = paneStatusLine(lane),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = plex,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.sp,
                ),
                color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (lane.isActive) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Stop ${lane.provider.displayName}",
                        onClick = onStop,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Stop,
                    contentDescription = "Stop ${lane.provider.displayName}",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun FocusedLens(
    lane: LaneUi,
    callbacks: VariantCallbacks,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    Surface(
        modifier = modifier.padding(start = 8.dp, end = 8.dp, top = 2.dp),
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainerLow,
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProviderMark(
                    provider = lane.provider,
                    size = 20.dp,
                    color = scheme.onSurface,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = lane.provider.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = lensStatusLine(lane),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = plex,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp,
                        ),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    IconButton(
                        onClick = { callbacks.onStopLane(lane.provider) },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Stop,
                            contentDescription = "Stop ${lane.provider.displayName}",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Back to triptych",
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 2.dp, bottom = 4.dp)
                        .height(12.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                LaneAnswer(lane = lane, callbacks = callbacks, compact = false)
                Spacer(Modifier.height(148.dp))
            }
        }
    }
}

@Composable
private fun LaneAnswer(
    lane: LaneUi,
    callbacks: VariantCallbacks,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val bodyStyle = if (compact) {
        MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp, lineHeight = 17.5.sp)
    } else {
        MaterialTheme.typography.bodyMedium
    }

    Column(modifier = modifier.fillMaxWidth()) {
        when {
            lane.status == LaneStatus.ERROR -> {
                Text(
                    text = lane.errorMessage?.takeIf { it.isNotBlank() }
                        ?: "No response from ${lane.provider.displayName}.",
                    style = bodyStyle,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = { callbacks.onRetryLane(lane.provider) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text("Retry", style = MaterialTheme.typography.labelLarge)
                }
            }

            lane.text.isBlank() -> {
                when {
                    lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> Text(
                        text = if (lane.status == LaneStatus.CONNECTING) {
                            "Connecting to ${lane.provider.displayName}…"
                        } else {
                            "Waiting for the first token…"
                        },
                        style = bodyStyle,
                        color = scheme.onSurfaceVariant,
                    )

                    !lane.connected -> {
                        Text(
                            text = "Not connected.",
                            style = bodyStyle,
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        TextButton(
                            onClick = callbacks.onOpenConnect,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text("Connect", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    lane.status == LaneStatus.CANCELLED -> Text(
                        text = "Stopped before any text arrived.",
                        style = bodyStyle,
                        color = scheme.onSurfaceVariant,
                    )

                    lane.status == LaneStatus.IDLE -> Text(
                        text = "No answer yet.",
                        style = bodyStyle,
                        color = scheme.onSurfaceVariant,
                    )

                    else -> Text(
                        text = "No response.",
                        style = bodyStyle,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            compact -> CompactMarkdown(
                markdown = lane.text,
                onCopyCode = { callbacks.onCopy(it) },
                showCursor = lane.status == LaneStatus.STREAMING,
            )

            else -> MarkdownText(
                markdown = lane.text,
                onCopyCode = { callbacks.onCopy(it) },
                showCursor = lane.status == LaneStatus.STREAMING,
            )
        }
    }
}

private fun paneStatusLine(lane: LaneUi): String = when (lane.status) {
    LaneStatus.IDLE -> if (lane.connected) "Waiting" else "Not connected"
    LaneStatus.CONNECTING -> "Connecting"
    LaneStatus.STREAMING -> formatSeconds(lane.elapsedMs)
    LaneStatus.DONE -> buildString {
        append(formatSeconds(lane.elapsedMs))
        if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tok")
    }
    LaneStatus.ERROR -> "Failed"
    LaneStatus.CANCELLED -> "Stopped"
}

private fun lensStatusLine(lane: LaneUi): String = buildString {
    append(lane.modelId)
    when (lane.status) {
        LaneStatus.IDLE -> if (!lane.connected) append(" · not connected")
        LaneStatus.CONNECTING -> append(" · connecting")
        LaneStatus.STREAMING -> {
            append(" · streaming · ")
            append(formatSeconds(lane.elapsedMs))
        }
        LaneStatus.DONE -> {
            append(" · ")
            append(formatSeconds(lane.elapsedMs))
            if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tokens")
        }
        LaneStatus.ERROR -> append(" · failed")
        LaneStatus.CANCELLED -> append(" · stopped")
    }
}

/**
 * Floating glass composer: a 56dp pill (primaryContainer at 75%) holding a
 * chrome-less text field and a tonal circular Send / Stop button.
 */
@Composable
private fun GlassScope.ComposerPill(
    value: String,
    onValueChange: (String) -> Unit,
    streaming: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(56.dp) }
    val canSend = value.isNotBlank()
    val actionEnabled = streaming || canSend

    Row(
        modifier = modifier
            .heightIn(min = 56.dp)
            .glass(
                cornerRadius = 28.dp,
                tint = scheme.primaryContainer.copy(alpha = 0.75f),
                appearance = appearance,
            )
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onPrimaryContainer),
            placeholder = {
                Text(
                    text = "Ask all three",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onPrimaryContainer.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
                focusedPlaceholderColor = scheme.onPrimaryContainer.copy(alpha = 0.6f),
                unfocusedPlaceholderColor = scheme.onPrimaryContainer.copy(alpha = 0.6f),
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (canSend && !streaming) onSend() }),
        )
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (actionEnabled) scheme.primary else scheme.onPrimaryContainer.copy(alpha = 0.12f),
                )
                .clickable(
                    enabled = actionEnabled,
                    role = Role.Button,
                    onClickLabel = if (streaming) "Stop all responses" else "Send to all three",
                    onClick = { if (streaming) onStop() else onSend() },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (streaming) Icons.Outlined.Stop else Icons.Filled.Send,
                contentDescription = if (streaming) "Stop all responses" else "Send",
                tint = if (actionEnabled) scheme.onPrimary else scheme.onPrimaryContainer.copy(alpha = 0.38f),
                modifier = Modifier.size(if (streaming) 20.dp else 18.dp),
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Connect studio — three provider blocks + floating glass CTA               */
/* ------------------------------------------------------------------------- */

@Composable
private fun GlassScope.ConnectStudio(data: VariantData, callbacks: VariantCallbacks) {
    val connections = data.connections
    val connectedCount = connections.count { it.isConnected }
    val signInTarget = connections.firstOrNull { !it.isConnected }
    val scrollState = rememberScrollState()

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            ConnectHeader(
                connected = connectedCount,
                total = connections.size,
                onBack = callbacks.onBackFromConnect,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .imePadding()
                    .verticalScroll(scrollState)
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 132.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                connections.forEach { connection ->
                    ProviderBlock(
                        connection = connection,
                        onSaveApiKey = { key -> callbacks.onSaveApiKey(connection.provider, key) },
                        onDisconnect = { callbacks.onDisconnect(connection.provider) },
                        onModelChange = { model -> callbacks.onModelChange(connection.provider, model) },
                    )
                }
                Text(
                    text = "Account sign-in uses your provider's subscription plan, the same way its " +
                        "official CLI does. API keys are billed by the provider directly.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
        }

        // Floating primary CTA: sign in the disconnected provider, or finish.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        ) {
            if (signInTarget != null) {
                GlassPill(
                    onClick = { callbacks.onSignInOAuth(signInTarget.provider) },
                    modifier = Modifier.fillMaxWidth(),
                    height = 56.dp,
                    contentPadding = PaddingValues(horizontal = 24.dp),
                ) {
                    ProviderMark(
                        provider = signInTarget.provider,
                        size = 18.dp,
                        color = LocalContentColor.current,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = signInLabel(signInTarget.provider),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            } else {
                GlassPill(
                    onClick = callbacks.onBackFromConnect,
                    modifier = Modifier.fillMaxWidth(),
                    height = 56.dp,
                    contentPadding = PaddingValues(horizontal = 24.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectHeader(connected: Int, total: Int, onBack: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 16.dp, top = 6.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to compare",
                tint = scheme.onSurface,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 2.dp),
        ) {
            Text(
                text = "Connections",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface,
            )
            Text(
                text = "$connected of $total connected",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProviderBlock(
    connection: ProviderConnection,
    onSaveApiKey: (String) -> Unit,
    onDisconnect: () -> Unit,
    onModelChange: (String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    val connected = connection.isConnected
    var keyExpanded by remember(provider) { mutableStateOf(false) }
    var apiKey by remember(provider) { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (connected) scheme.surfaceContainerLow else scheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
        ) {
            // Strong provider masthead: mark, name, one status line.
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(
                    provider = provider,
                    size = 24.dp,
                    color = provider.brandColor,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = provider.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = connectionStatusLine(connection),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = plex,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp,
                        ),
                        color = if (connected) scheme.primary else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (connected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Connected",
                        tint = scheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (connected) {
                if (connection.accountLabel.isNotBlank()) {
                    Text(
                        text = connection.accountLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(10.dp))
                }
                connection.error?.takeIf { it.isNotBlank() }?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.error,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    text = "Model",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                ModelChips(
                    provider = provider,
                    selected = connection.modelId,
                    onSelect = onModelChange,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = onDisconnect,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "Disconnect",
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.error,
                        )
                    }
                }
            } else {
                Text(
                    text = if (provider == ProviderId.GEMINI) {
                        "Not connected. Sign in with your Google account, or paste an API key from Google AI Studio."
                    } else {
                        "Not connected. Sign in with your ${provider.displayName} account, or paste an API key."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = if (keyExpanded) "Hide API key field" else "Use an API key",
                            onClick = { keyExpanded = !keyExpanded },
                        )
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Key,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Use API key",
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (keyExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                AnimatedVisibility(
                    visible = keyExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 6.dp),
                    ) {
                        TextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = plex,
                                fontSize = 13.sp,
                            ),
                            placeholder = {
                                Text(
                                    text = "${provider.displayName} API key",
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = scheme.surfaceContainerHighest,
                                unfocusedContainerColor = scheme.surfaceContainerHighest,
                                disabledContainerColor = scheme.surfaceContainerHighest,
                                errorContainerColor = scheme.surfaceContainerHighest,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                errorIndicatorColor = Color.Transparent,
                                cursorColor = scheme.primary,
                            ),
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = {
                                    apiKey = ""
                                    keyExpanded = false
                                },
                            ) {
                                Text("Cancel")
                            }
                            Spacer(Modifier.width(4.dp))
                            Button(
                                onClick = {
                                    onSaveApiKey(apiKey.trim())
                                    apiKey = ""
                                    keyExpanded = false
                                },
                                enabled = apiKey.isNotBlank(),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text("Save key")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelChips(
    provider: ProviderId,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val models = remember(provider, selected) {
        val base = suggestedModels(provider)
        if (selected.isNotBlank() && selected !in base) base + selected else base
    }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        models.forEach { model ->
            val isSelected = model == selected
            val chipColor = if (isSelected) scheme.primary else scheme.surfaceContainerHighest
            val chipContent = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(chipColor)
                    .clickable(
                        role = Role.RadioButton,
                        onClickLabel = if (isSelected) null else "Use $model",
                        onClick = { if (!isSelected) onSelect(model) },
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = chipContent,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = model,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = plex,
                        fontSize = 11.sp,
                        letterSpacing = 0.sp,
                    ),
                    color = chipContent,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun connectionStatusLine(connection: ProviderConnection): String = when {
    !connection.isConnected -> "Not connected"
    connection.authMethod == AuthMethod.API_KEY -> "Connected · API key"
    else -> "Connected · Account sign-in"
}

private fun signInLabel(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Sign in with ChatGPT"
    ProviderId.CLAUDE -> "Sign in with Claude"
    ProviderId.GEMINI -> "Sign in with Google"

    ProviderId.DEEPSEEK -> "Add API key"}
