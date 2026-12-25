@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_2

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.features.BlindLabeler
import app.prism.core.features.ProviderUsage
import app.prism.core.model.AuthMethod
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId
import app.prism.core.model.suggestedModels
import app.prism.ui.glass.GlassPill
import app.prism.ui.glass.MarkdownText
import app.prism.ui.glass.ProviderMark
import app.prism.ui.glass.formatSeconds
import app.prism.ui.production.CompactMarkdown
import app.prism.ui.studio.GlassComposer
import app.prism.ui.studio.GlassSearchBar
import app.prism.ui.studio.InsightsStrip
import app.prism.ui.studio.LaneActionRow
import app.prism.ui.studio.PrismLogo
import app.prism.ui.studio.RoundStatsCard
import app.prism.ui.studio.StudioBackdrop
import app.prism.ui.studio.StudioEmptyHero
import app.prism.ui.studio.StudioIconAction
import app.prism.ui.studio.StudioSheets
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage
import app.prism.ui.variant.fontScaleMultiplier
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

/**
 * Round-2 Variation 2 — "Broadsheet 2.0".
 * Editorial typographic magazine: glass controls floating above flat tonal broadsheet pages,
 * a cover-block question, three ruled columns, and a full-width focus folio.
 */
object VariantR22 : VariantEntry {
    override val id: String = "r2_2"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                StudioBackdrop()
                when (data.page) {
                    VariantPage.Compare -> BroadsheetCompare(data, callbacks)
                    VariantPage.Connect -> BroadsheetConnect(data, callbacks)
                }
                StudioSheets(data = data, callbacks = callbacks)
            }
        }
    }
}

/* ------------------------- SHARED HELPERS ------------------------- */

private fun isDemoLane(lane: LaneUi): Boolean = lane.authLabel.contains("Demo", ignoreCase = true)

private fun friendlyModel(model: String): String {
    if (model.isBlank()) return model
    val head = model.substringBefore('-').lowercase()
    if (head != "gpt" && head != "claude" && head != "gemini") return model
    val parts = model.split('-').filter { it.isNotBlank() }
    val out = StringBuilder()
    parts.forEachIndexed { index, raw ->
        val token = when {
            index == 0 && raw.equals("gpt", ignoreCase = true) -> "GPT"
            raw.equals("latest", ignoreCase = true) -> "latest"
            raw.equals("preview", ignoreCase = true) -> "preview"
            raw.all { it.isDigit() || it == '.' } -> raw
            else -> raw.replaceFirstChar { it.uppercaseChar() }
        }
        if (out.isNotEmpty()) {
            val prev = out.last()
            if (token.firstOrNull()?.isDigit() == true && prev.isDigit()) out.append('.') else out.append(' ')
        }
        out.append(token)
    }
    return out.toString()
}

private fun paneDateline(lane: LaneUi, demo: Boolean): String = when {
    lane.status == LaneStatus.ERROR -> "Failed"
    lane.status == LaneStatus.CANCELLED -> "Stopped"
    lane.isActive -> if (demo) "Demo · live" else formatSeconds(lane.elapsedMs) + " live"
    lane.status == LaneStatus.DONE -> buildString {
        if (demo) append("Demo · ")
        append(formatSeconds(lane.elapsedMs))
        if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tok")
    }
    lane.excluded && lane.status == LaneStatus.IDLE -> "Skipped"
    lane.status == LaneStatus.IDLE -> if (lane.connected) "Ready" else "Not connected"
    else -> "Idle"
}

private fun focusDateline(lane: LaneUi, demo: Boolean, blindMode: Boolean): String {
    val parts = mutableListOf<String>()
    if (demo) parts += "Demo sample" else if (!blindMode) parts += lane.modelId
    when (lane.status) {
        LaneStatus.IDLE -> parts += when {
            !lane.connected -> "not connected"
            lane.excluded -> "skipped"
            else -> "ready"
        }
        LaneStatus.CONNECTING -> parts += "connecting"
        LaneStatus.STREAMING -> {
            parts += "streaming"
            parts += formatSeconds(lane.elapsedMs)
        }
        LaneStatus.DONE -> {
            parts += formatSeconds(lane.elapsedMs)
            if (lane.tokensOut > 0) parts += "${lane.tokensOut} tokens"
        }
        LaneStatus.ERROR -> parts += "failed"
        LaneStatus.CANCELLED -> parts += "stopped"
    }
    return parts.joinToString(" · ")
}

private fun DrawScope.drawPaneThumb(offsetFraction: Float, visibleFraction: Float, color: Color) {
    if (visibleFraction >= 0.999f) return
    val trackPad = 2.dp.toPx()
    val thumbWidth = 2.5.dp.toPx()
    val available = size.height - trackPad * 2f
    if (available <= 0f) return
    val thumbHeight = (size.height * visibleFraction.coerceIn(0.08f, 1f)).coerceIn(22.dp.toPx(), available)
    val y = trackPad + offsetFraction.coerceIn(0f, 1f) * (available - thumbHeight)
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width - thumbWidth - 1.5.dp.toPx(), y),
        size = Size(thumbWidth, thumbHeight),
        cornerRadius = CornerRadius(thumbWidth / 2f),
    )
}

@Stable
private class BroadsheetScrollState {
    var offset by mutableFloatStateOf(0f)
    var viewportHeight by mutableIntStateOf(0)
    var contentHeights by mutableStateOf(listOf<Int>())

    fun reset() {
        offset = 0f
        contentHeights = emptyList()
    }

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

/* ------------------------- COMPARE ------------------------- */

@Composable
private fun GlassScope.BroadsheetCompare(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val features = data.features
    val scheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val fontScale = fontScaleMultiplier(features.fontScaleIndex)

    var focusedName by rememberSaveable { mutableStateOf("") }
    val focused: ProviderId? = focusedName.takeIf { it.isNotBlank() }?.let { runCatching { ProviderId.valueOf(it) }.getOrNull() }
    var immersive by rememberSaveable { mutableStateOf(false) }
    var viewingTurnId by rememberSaveable { mutableStateOf("") }
    var promptExpanded by rememberSaveable { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    val viewingPrior = data.turns.firstOrNull { it.id == viewingTurnId }
    val activePrompt = viewingPrior?.prompt ?: data.prompt
    val activeLanes = viewingPrior?.lanes ?: data.lanes
    val isBlind = features.blindMode
    val labels = features.blindLabels
    val triptychScroll = remember { BroadsheetScrollState() }

    LaunchedEffect(data.prompt) { viewingTurnId = "" }
    LaunchedEffect(activePrompt) { triptychScroll.reset() }

    val usableTargets = ProviderId.entries.filter { p ->
        p in data.enabledProviders && (data.demoMode || data.connections.firstOrNull { it.provider == p }?.isConnected == true)
    }
    val composerHint = when (usableTargets.size) {
        3 -> "Ask all three…"
        2 -> "Ask selected two…"
        1 -> "Ask ${usableTargets[0].displayName}…"
        else -> "Select models in Accounts…"
    }
    val hasAnyAnswer = activeLanes.any { it.text.isNotBlank() || it.isActive || it.errorMessage != null }
    val isEmpty = !hasAnyAnswer && activePrompt.isBlank()

    val focusLane = focused?.let { p -> activeLanes.firstOrNull { it.provider == p } }

    // Local distraction-free reading: hides header, cover, lens dock and composer.
    if (immersive && focusLane != null) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
            BroadsheetFocusPage(
                lanes = activeLanes,
                lane = focusLane,
                blindMode = isBlind,
                labels = labels,
                highlightQuery = features.searchQuery,
                fontScale = fontScale,
                speaking = features.speakingProvider == focusLane.provider,
                demo = isDemoLane(focusLane),
                immersive = true,
                callbacks = callbacks,
                onSwitch = { p -> focusedName = p.name },
                onToggleImmersive = { immersive = false },
                onRevealBlind = fx.onRevealBlind,
                modifier = Modifier.fillMaxSize().padding(top = 54.dp, bottom = 14.dp, start = 8.dp, end = 8.dp),
            )
            GlassIconButton(
                onClick = { immersive = false },
                size = GlassButtonSize.Small,
                containerColor = scheme.primary,
                contentColor = scheme.onPrimary,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Exit distraction-free reading", tint = scheme.onPrimary, modifier = Modifier.size(18.dp))
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        BroadsheetHeader(
            blindMode = isBlind,
            searchOpen = features.searchOpen,
            menuOpen = menuOpen,
            onMenuOpenChange = { menuOpen = it },
            onToggleBlind = fx.onToggleBlind,
            onOpenJudge = fx.onOpenJudge,
            onToggleSearch = fx.onToggleSearch,
            onCycleFontScale = { fx.onFontScaleChange((features.fontScaleIndex + 1) % 4) },
            onToggleHistory = fx.onToggleHistory,
            onOpenConnect = callbacks.onOpenConnect,
            onOpenSettings = callbacks.onOpenSettings,
            onExportFile = fx.onExportFile,
            onToggleHaptics = fx.onToggleHaptics,
            hapticsEnabled = features.hapticsEnabled,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
        )

        if (features.searchOpen) {
            GlassSearchBar(
                query = features.searchQuery,
                onQueryChange = fx.onSearchChange,
                counts = features.searchCounts,
                blindMode = isBlind,
                labels = labels,
                onClose = fx.onToggleSearch,
                modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 4.dp),
            )
        }

        AnimatedContent(
            targetState = focused,
            modifier = Modifier.fillMaxWidth().weight(1f),
            transitionSpec = {
                (
                    fadeIn(animationSpec = tween(180)) +
                        scaleIn(initialScale = 0.97f, animationSpec = spring(dampingRatio = 0.82f, stiffness = 380f))
                    ).togetherWith(
                    fadeOut(animationSpec = tween(120)) +
                        scaleOut(targetScale = 0.98f, animationSpec = tween(120)),
                )
            },
            label = "broadsheetLens",
        ) { target ->
            val targetLane = target?.let { p -> activeLanes.firstOrNull { it.provider == p } }
            if (target == null || targetLane == null) {
                Column(Modifier.fillMaxSize()) {
                    CoverBlock(
                        title = if (viewingPrior != null) "Earlier turn" else data.conversationTitle,
                        prompt = activePrompt,
                        expanded = promptExpanded,
                        onToggleExpand = { promptExpanded = !promptExpanded },
                        onEdit = { fx.onToggleEditPrompt() },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 2.dp),
                    )
                    if (data.turns.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            data.turns.forEachIndexed { index, turn ->
                                val selected = viewingPrior?.id == turn.id
                                TurnChip(
                                    label = "Turn ${index + 1}",
                                    selected = selected,
                                    onClick = { viewingTurnId = if (selected) "" else turn.id },
                                )
                            }
                            TurnChip(label = "Latest", selected = viewingPrior == null, onClick = { viewingTurnId = "" })
                        }
                    }
                    if (isEmpty) {
                        Column(
                            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            StudioEmptyHero(
                                demoMode = data.demoMode,
                                onStarterClick = { fx.onDraftChange(it) },
                                onOpenTemplates = fx.onToggleTemplates,
                                onToggleBlind = fx.onToggleBlind,
                                blindMode = isBlind,
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    } else {
                        QuietActionRow(
                            statsExpanded = features.statsExpanded,
                            insightsOpen = features.insightsOpen,
                            syncScroll = features.syncScroll,
                            blindMode = isBlind,
                            onToggleStats = fx.onToggleStats,
                            onToggleInsights = fx.onToggleInsights,
                            onToggleSync = fx.onToggleSyncScroll,
                            onShareAll = { fx.onShare(null) },
                            onExportFile = fx.onExportFile,
                            onRevealBlind = fx.onRevealBlind,
                        )
                        if (features.statsExpanded || features.insightsOpen) {
                            Column(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 230.dp).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (features.statsExpanded) {
                                    RoundStatsCard(lanes = activeLanes, blindMode = isBlind, labels = labels, modifier = Modifier.fillMaxWidth())
                                }
                                if (features.insightsOpen) {
                                    InsightsStrip(lanes = activeLanes, blindMode = isBlind, labels = labels, modifier = Modifier.fillMaxWidth())
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 6.dp).padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            activeLanes.forEachIndexed { index, lane ->
                                TriptychPane(
                                    lane = lane,
                                    index = index,
                                    sync = features.syncScroll,
                                    shared = triptychScroll,
                                    blindMode = isBlind,
                                    labels = labels,
                                    highlightQuery = features.searchQuery,
                                    fontScale = fontScale,
                                    speaking = features.speakingProvider == lane.provider,
                                    callbacks = callbacks,
                                    onOpenLens = {
                                        if (features.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        focusedName = lane.provider.name
                                    },
                                    onRevealBlind = fx.onRevealBlind,
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                )
                            }
                        }
                    }
                }
            } else {
                BroadsheetFocusPage(
                    lanes = activeLanes,
                    lane = targetLane,
                    blindMode = isBlind,
                    labels = labels,
                    highlightQuery = features.searchQuery,
                    fontScale = fontScale,
                    speaking = features.speakingProvider == targetLane.provider,
                    demo = isDemoLane(targetLane),
                    immersive = false,
                    callbacks = callbacks,
                    onSwitch = { p -> focusedName = p.name },
                    onToggleImmersive = { immersive = true },
                    onRevealBlind = fx.onRevealBlind,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp).padding(bottom = 4.dp),
                )
            }
        }

        // Floating glass dock: segmented lens bar above the composer.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val selectedTab = when (focused) {
                null -> 0
                ProviderId.CHATGPT -> 1
                ProviderId.CLAUDE -> 2
                ProviderId.GEMINI -> 3
                ProviderId.DEEPSEEK -> 4
            }
            BroadsheetLensBar(
                selectedTab = selectedTab,
                blindMode = isBlind,
                labels = labels,
                onSelect = { index ->
                    if (features.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    focusedName = when (index) {
                        0 -> ""
                        1 -> ProviderId.CHATGPT.name
                        2 -> ProviderId.CLAUDE.name
                        3 -> ProviderId.GEMINI.name
                        else -> ProviderId.DEEPSEEK.name
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            GlassComposer(
                draft = features.draft,
                onDraftChange = fx.onDraftChange,
                streaming = data.streaming,
                placeholder = composerHint,
                images = features.attachedImages,
                onRemoveImage = fx.onRemoveImage,
                onSend = {
                    val q = features.draft.trim()
                    if (q.isNotEmpty() || features.attachedImages.isNotEmpty()) {
                        callbacks.onSend(q.ifEmpty { "Analyze the attached image(s)." })
                        focusManager.clearFocus()
                    }
                },
                onStop = callbacks.onStopAll,
                onPickImages = fx.onPickImages,
                onVoice = fx.onVoiceInput,
                onTemplates = fx.onToggleTemplates,
                preset = features.promptPreset,
                onSelectPreset = fx.onSelectPreset,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun GlassScope.BroadsheetHeader(
    blindMode: Boolean,
    searchOpen: Boolean,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
    onToggleBlind: () -> Unit,
    onOpenJudge: () -> Unit,
    onToggleSearch: () -> Unit,
    onCycleFontScale: () -> Unit,
    onToggleHistory: () -> Unit,
    onOpenConnect: () -> Unit,
    onOpenSettings: () -> Unit,
    onExportFile: () -> Unit,
    onToggleHaptics: () -> Unit,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        PrismLogo(size = 26.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Prism",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
            color = scheme.onSurface,
            maxLines = 1,
        )
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassIconButton(
                onClick = onToggleBlind,
                size = GlassButtonSize.Small,
                containerColor = if (blindMode) scheme.primary else scheme.primaryContainer,
                contentColor = if (blindMode) scheme.onPrimary else scheme.onPrimaryContainer,
                tintAlpha = 0.68f,
            ) {
                Text(
                    text = "ABC",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = if (blindMode) scheme.onPrimary else scheme.onPrimaryContainer,
                )
            }
            GlassIconButton(
                onClick = onOpenJudge,
                size = GlassButtonSize.Small,
                tintAlpha = 0.68f,
            ) {
                Icon(Icons.Filled.Star, contentDescription = "Judge and synthesize", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
            }
            GlassIconButton(
                onClick = onToggleSearch,
                size = GlassButtonSize.Small,
                containerColor = if (searchOpen) scheme.primary else scheme.primaryContainer,
                contentColor = if (searchOpen) scheme.onPrimary else scheme.onPrimaryContainer,
                tintAlpha = 0.68f,
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Find in answers", tint = if (searchOpen) scheme.onPrimary else scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
            }
            GlassIconButton(
                onClick = onCycleFontScale,
                size = GlassButtonSize.Small,
                tintAlpha = 0.68f,
            ) {
                Text(
                    text = "Aa",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onPrimaryContainer,
                )
            }
            Box {
                GlassIconButton(
                    onClick = { onMenuOpenChange(true) },
                    size = GlassButtonSize.Small,
                    tintAlpha = 0.68f,
                ) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More actions", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { onMenuOpenChange(false) }) {
                    DropdownMenuItem(
                        text = { Text("History", style = MaterialTheme.typography.labelLarge) },
                        leadingIcon = { Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        onClick = { onMenuOpenChange(false); onToggleHistory() },
                    )
                    DropdownMenuItem(
                        text = { Text("Accounts", style = MaterialTheme.typography.labelLarge) },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        onClick = { onMenuOpenChange(false); onOpenConnect() },
                    )
                    DropdownMenuItem(
                        text = { Text("Settings", style = MaterialTheme.typography.labelLarge) },
                        leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        onClick = { onMenuOpenChange(false); onOpenSettings() },
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    DropdownMenuItem(
                        text = { Text("Export .md", style = MaterialTheme.typography.labelLarge) },
                        onClick = { onMenuOpenChange(false); onExportFile() },
                    )
                    DropdownMenuItem(
                        text = { Text(if (hapticsEnabled) "Haptics: On" else "Haptics: Off", style = MaterialTheme.typography.labelLarge) },
                        onClick = { onMenuOpenChange(false); onToggleHaptics() },
                    )
                }
            }
        }
    }
}

@Composable
private fun CoverBlock(
    title: String,
    prompt: String,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val canExpand = prompt.length > 90
    Surface(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title.ifBlank { "Question" },
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (prompt.isNotBlank()) {
                    StudioIconAction(onClick = onEdit, contentDescription = "Edit prompt and fork", tint = scheme.onSurfaceVariant) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit prompt and fork", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = prompt.ifBlank { "Ask all three the same question." },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, lineHeight = 28.sp),
                color = if (prompt.isBlank()) scheme.onSurfaceVariant else scheme.onSurface,
                maxLines = if (expanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis,
            )
            if (canExpand) {
                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Button,
                            onClickLabel = if (expanded) "Collapse question" else "Expand question",
                            onClick = onToggleExpand,
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (expanded) "Less" else "More",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.primary,
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TurnChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = if (selected) scheme.primary else scheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuietActionRow(
    statsExpanded: Boolean,
    insightsOpen: Boolean,
    syncScroll: Boolean,
    blindMode: Boolean,
    onToggleStats: () -> Unit,
    onToggleInsights: () -> Unit,
    onToggleSync: () -> Unit,
    onShareAll: () -> Unit,
    onExportFile: () -> Unit,
    onRevealBlind: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        QuietAction("Stats", active = statsExpanded, onClick = onToggleStats)
        QuietAction("Insights", active = insightsOpen, onClick = onToggleInsights)
        QuietAction("Sync", active = syncScroll, onClick = onToggleSync)
        QuietAction("Share", active = false, onClick = onShareAll)
        QuietAction("Export .md", active = false, onClick = onExportFile)
        if (blindMode) {
            TextButton(
                onClick = onRevealBlind,
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.heightIn(min = 36.dp),
            ) {
                Text("Reveal", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = scheme.primary)
            }
        }
    }
}

@Composable
private fun QuietAction(label: String, active: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = Modifier.heightIn(min = 36.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal),
            color = if (active) scheme.primary else scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TriptychPane(
    lane: LaneUi,
    index: Int,
    sync: Boolean,
    shared: BroadsheetScrollState,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    callbacks: VariantCallbacks,
    onOpenLens: () -> Unit,
    onRevealBlind: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val demo = isDemoLane(lane)
    val content: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 18.dp)) {
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp)) {
                LaneBody(
                    lane = lane,
                    blindMode = blindMode,
                    labels = labels,
                    callbacks = callbacks,
                    compact = true,
                    highlightQuery = highlightQuery,
                    fontScale = fontScale,
                )
            }
            if (lane.text.isNotBlank() && !lane.isActive) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, start = 1.dp, end = 1.dp)) {
                    LaneActionRow(
                        lane = lane,
                        blindMode = blindMode,
                        labels = labels,
                        speaking = speaking,
                        callbacks = callbacks,
                        fx = callbacks.fx,
                        modifier = Modifier.fillMaxWidth(),
                        compact = true,
                    )
                }
            }
            if (lane.status == LaneStatus.CANCELLED) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 9.dp, top = 4.dp),
                ) {
                    Text("Stopped", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    TextButton(
                        onClick = { callbacks.onRetryLane(lane.provider) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 34.dp),
                    ) {
                        Text("Retry", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    Surface(modifier = modifier, shape = RoundedCornerShape(20.dp), color = scheme.surfaceContainerLow) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = "Open ${BlindLabeler.displayName(lane.provider, blindMode, labels)} full width",
                        onClick = onOpenLens,
                    )
                    .padding(start = 9.dp, end = 2.dp, top = 9.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(scheme.tertiaryContainer)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClickLabel = "Reveal model names",
                                onClick = onRevealBlind,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = labels[lane.provider] ?: "?",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
                            color = scheme.onTertiaryContainer,
                        )
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 16.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(5.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = BlindLabeler.displayName(lane.provider, blindMode, labels),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Bold),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (blindMode) "Anonymous" else lane.modelId,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 8.5.sp, fontStyle = FontStyle.Italic, letterSpacing = 0.sp),
                        color = scheme.onSurfaceVariant,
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
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClickLabel = "Stop ${lane.provider.displayName}",
                                onClick = { callbacks.onStopLane(lane.provider) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                    }
                } else if (lane.text.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClickLabel = "Copy answer",
                                onClick = { callbacks.onCopy(lane.text) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                    }
                }
            }
            // Bold editorial rule under the masthead.
            HorizontalDivider(thickness = 1.5.dp, color = scheme.onSurface.copy(alpha = 0.85f))
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp).height(5.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            Text(
                text = paneDateline(lane, demo),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 8.5.sp, letterSpacing = 0.sp),
                color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 9.dp, end = 9.dp, top = 4.dp, bottom = 2.dp),
            )

            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                if (sync) {
                    val scrollable = rememberScrollableState { delta -> shared.consume(delta) }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds()
                            .scrollable(state = scrollable, orientation = Orientation.Vertical)
                            .onSizeChanged { shared.viewportHeight = it.height }
                            .drawWithContent {
                                drawContent()
                                val contentHeight = shared.contentHeights.getOrNull(index) ?: 0
                                if (contentHeight > 0) {
                                    val max = shared.columnMax(index)
                                    drawPaneThumb(
                                        offsetFraction = if (max > 0f) shared.offset / max else 0f,
                                        visibleFraction = size.height / contentHeight.toFloat(),
                                        color = scheme.onSurfaceVariant.copy(alpha = 0.30f),
                                    )
                                }
                            },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onSizeChanged { shared.setContentHeight(index, it.height) }
                                .graphicsLayer {
                                    translationY = -shared.offset.coerceIn(0f, shared.columnMax(index))
                                },
                        ) {
                            content()
                        }
                    }
                } else {
                    val own = rememberScrollState()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds()
                            .drawWithContent {
                                drawContent()
                                val max = own.maxValue.toFloat()
                                if (max > 0f) {
                                    drawPaneThumb(
                                        offsetFraction = own.value / max,
                                        visibleFraction = size.height / (size.height + max),
                                        color = scheme.onSurfaceVariant.copy(alpha = 0.30f),
                                    )
                                }
                            },
                    ) {
                        Box(modifier = Modifier.fillMaxSize().verticalScroll(own)) {
                            Box(modifier = Modifier.fillMaxWidth()) { content() }
                        }
                    }
                }
                // Soft bottom fade over the scrolling column.
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainerLow))),
                )
            }
        }
    }
}

@Composable
private fun BroadsheetFocusPage(
    lanes: List<LaneUi>,
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    demo: Boolean,
    immersive: Boolean,
    callbacks: VariantCallbacks,
    onSwitch: (ProviderId) -> Unit,
    onToggleImmersive: () -> Unit,
    onRevealBlind: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val idx = lanes.indexOfFirst { it.provider == lane.provider }.coerceAtLeast(0)
    val nextProvider = if (lanes.isEmpty()) null else lanes.getOrNull((idx + 1) % lanes.size)?.provider

    Surface(modifier = modifier, shape = RoundedCornerShape(24.dp), color = scheme.surfaceContainerLow) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp, top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(scheme.tertiaryContainer)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClickLabel = "Reveal model names",
                                onClick = onRevealBlind,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = labels[lane.provider] ?: "?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onTertiaryContainer,
                        )
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 26.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = BlindLabeler.displayName(lane.provider, blindMode, labels),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (blindMode) "Anonymous response" else lane.modelId,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontStyle = FontStyle.Italic, fontSize = 11.sp),
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    StudioIconAction(
                        onClick = { callbacks.onStopLane(lane.provider) },
                        contentDescription = "Stop ${lane.provider.displayName}",
                        tint = scheme.onSurfaceVariant,
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    }
                }
                if (!immersive) {
                    StudioIconAction(
                        onClick = onToggleImmersive,
                        contentDescription = "Distraction-free reading",
                        tint = scheme.onSurfaceVariant,
                    ) {
                        Icon(Icons.Outlined.ViewCarousel, contentDescription = "Distraction-free reading", tint = scheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                    }
                }
            }
            // Large drop rule under the focus masthead.
            HorizontalDivider(thickness = 1.5.dp, color = scheme.onSurface.copy(alpha = 0.85f))
            Text(
                text = focusDateline(lane, demo, blindMode),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp, letterSpacing = 0.sp),
                color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp),
            )
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 2.dp).height(6.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(top = 10.dp, bottom = 20.dp),
            ) {
                LaneBody(
                    lane = lane,
                    blindMode = blindMode,
                    labels = labels,
                    callbacks = callbacks,
                    compact = false,
                    highlightQuery = highlightQuery,
                    fontScale = fontScale,
                )
                if (lane.text.isNotBlank() && !lane.isActive) {
                    Spacer(Modifier.height(10.dp))
                    LaneActionRow(
                        lane = lane,
                        blindMode = blindMode,
                        labels = labels,
                        speaking = speaking,
                        callbacks = callbacks,
                        fx = callbacks.fx,
                        modifier = Modifier.fillMaxWidth(),
                        compact = false,
                    )
                }
                if (lane.status == LaneStatus.CANCELLED) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                        Text("Stopped", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        TextButton(
                            onClick = { callbacks.onRetryLane(lane.provider) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 36.dp),
                        ) {
                            Text("Retry", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!lane.isActive && lane.status != LaneStatus.ERROR) {
                        Button(
                            onClick = { callbacks.onRetryLane(lane.provider) },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.heightIn(min = 46.dp),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Regenerate", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (nextProvider != null) {
                        TextButton(
                            onClick = { onSwitch(nextProvider) },
                            modifier = Modifier.heightIn(min = 46.dp),
                        ) {
                            Text("Next: ${BlindLabeler.displayName(nextProvider, blindMode, labels)}", style = MaterialTheme.typography.labelLarge)
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.padding(start = 4.dp).size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LaneBody(
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    callbacks: VariantCallbacks,
    compact: Boolean,
    highlightQuery: String,
    fontScale: Float,
) {
    val scheme = MaterialTheme.colorScheme
    val bodyStyle = if (compact) {
        MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 17.sp)
    } else {
        MaterialTheme.typography.bodyLarge
    }
    val demo = isDemoLane(lane)
    when {
        lane.excluded && lane.status == LaneStatus.IDLE -> {
            Text("Not asked this turn.", style = bodyStyle, color = scheme.onSurfaceVariant)
        }
        lane.status == LaneStatus.ERROR -> {
            Column {
                Text(
                    text = lane.errorMessage?.takeIf { it.isNotBlank() } ?: "No response from this model.",
                    style = bodyStyle,
                    color = scheme.error,
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { callbacks.onRetryLane(lane.provider) },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 38.dp),
                    ) {
                        Text("Retry", style = MaterialTheme.typography.labelLarge)
                    }
                    TextButton(
                        onClick = callbacks.onOpenConnect,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 38.dp),
                    ) {
                        Text("Accounts", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        lane.text.isBlank() -> {
            when {
                lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> Text(
                    text = when {
                        demo -> "Demo · streaming sample…"
                        lane.status == LaneStatus.CONNECTING -> "Connecting…"
                        else -> "Waiting for first token…"
                    },
                    style = bodyStyle,
                    color = scheme.onSurfaceVariant,
                )
                !lane.connected -> {
                    Column {
                        Text("Account not connected.", style = bodyStyle, color = scheme.onSurfaceVariant)
                        Spacer(Modifier.height(2.dp))
                        TextButton(
                            onClick = callbacks.onOpenConnect,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 36.dp),
                        ) {
                            Text("Connect", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                lane.status == LaneStatus.CANCELLED -> Text("Stopped.", style = bodyStyle, color = scheme.onSurfaceVariant)
                else -> Text("Ask below to compare.", style = bodyStyle, color = scheme.onSurfaceVariant)
            }
        }
        compact -> CompactMarkdown(
            markdown = lane.text,
            onCopyCode = { callbacks.onCopy(it) },
            showCursor = lane.status == LaneStatus.STREAMING,
            highlightQuery = highlightQuery,
            fontScale = fontScale,
        )
        else -> MarkdownText(
            markdown = lane.text,
            onCopyCode = { callbacks.onCopy(it) },
            showCursor = lane.status == LaneStatus.STREAMING,
            highlightQuery = highlightQuery,
            fontScale = fontScale,
        )
    }
}

@Composable
private fun GlassScope.BroadsheetLensBar(
    selectedTab: Int,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(46.dp).copy(strength = 105f) }
    val density = LocalDensity.current
    val fractionAnim by animateFloatAsState(
        targetValue = selectedTab.coerceIn(0, 3).toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 440f),
        label = "broadsheetLensFraction",
    )
    val pillColor by animateColorAsState(
        targetValue = scheme.primary,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "broadsheetLensPill",
    )
    val tabLabels = listOf("All") + ProviderId.entries.map { BlindLabeler.displayName(it, blindMode, labels) }

    BoxWithConstraints(
        modifier = modifier
            .height(46.dp)
            .glass(cornerRadius = 23.dp, tint = scheme.primaryContainer.copy(alpha = 0.68f), appearance = appearance),
        contentAlignment = Alignment.CenterStart,
    ) {
        val slotWidth = maxWidth / 4f
        Box(
            modifier = Modifier
                .offset { IntOffset(with(density) { (slotWidth * fractionAnim + 3.dp).toPx() }.toInt(), 0) }
                .width(slotWidth - 6.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(pillColor),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            tabLabels.forEachIndexed { index, label ->
                val isSelected = index == selectedTab
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) scheme.onPrimary else scheme.onPrimaryContainer,
                    animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                    label = "broadsheetLensText$index",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Tab,
                            onClickLabel = if (index == 0) "Show all three answers" else "Focus $label",
                        ) { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/* ------------------------- CONNECT ------------------------- */

@Composable
private fun GlassScope.BroadsheetConnect(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val scheme = MaterialTheme.colorScheme
    val connections = data.connections
    val connectedCount = connections.count { it.isConnected }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(
                onClick = callbacks.onBackFromConnect,
                size = GlassButtonSize.Small,
                tintAlpha = 0.64f,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to compare", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.weight(1f))
            GlassIconButton(
                onClick = callbacks.onOpenSettings,
                size = GlassButtonSize.Small,
                tintAlpha = 0.64f,
            ) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp).padding(bottom = 8.dp),
        ) {
            // Editorial masthead.
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Connections",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
                    color = scheme.onSurface,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "$connectedCount of ${connections.size} connected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(thickness = 1.5.dp, color = scheme.onSurface.copy(alpha = 0.85f))
                Spacer(Modifier.height(14.dp))
            }

            // One flat tonal surface holding the three provider sections, separated by hairlines.
            Surface(
                color = scheme.surfaceContainerLow,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    connections.forEachIndexed { index, connection ->
                        ProviderSection(
                            connection = connection,
                            included = connection.provider in data.enabledProviders,
                            usage = data.features.usageStats[connection.provider],
                            callbacks = callbacks,
                        )
                        if (index < connections.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = scheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Demo mode + haptics toggles.
            Surface(
                color = scheme.surfaceContainerLow,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Demo mode", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Streams labeled offline sample answers without accounts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = data.demoMode, onCheckedChange = callbacks.onDemoModeChange)
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Haptic feedback", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Light tick when switching lens or entering focus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = data.features.hapticsEnabled, onCheckedChange = { fx.onToggleHaptics() })
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Account sign-in uses your subscription plan through the provider's official OAuth flow (the same mechanism its official CLI uses); plan limits and terms apply. API keys are billed per token by the provider. Keys and tokens are encrypted with Android Keystore on this device.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
            Spacer(Modifier.height(4.dp))
        }

        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            GlassPill(
                onClick = callbacks.onBackFromConnect,
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp,
                tintAlpha = 0.66f,
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Done", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
private fun ProviderSection(
    connection: ProviderConnection,
    included: Boolean,
    usage: ProviderUsage?,
    callbacks: VariantCallbacks,
) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    val connected = connection.isConnected
    var keyExpanded by remember(provider) { mutableStateOf(false) }
    var customExpanded by remember(provider) { mutableStateOf(false) }
    var confirmDisconnect by remember(provider) { mutableStateOf(false) }
    var apiKey by remember(provider) { mutableStateOf("") }
    var customModel by remember(provider) { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProviderMark(provider = provider, size = 24.dp, color = provider.brandColor)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = provider.displayName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                )
                Text(
                    text = connectionStatusLine(connection),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp),
                    color = if (connected) scheme.primary else scheme.onSurfaceVariant,
                )
            }
            if (connected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Connected", tint = scheme.primary, modifier = Modifier.size(20.dp))
            }
        }

        if (connected) {
            if (connection.accountLabel.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(connection.accountLabel, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            }
            if (usage != null && usage.requests > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${usage.requests} requests · ${"%.1f".format(usage.avgTokensPerSec)} tok/s avg · ${"%.1f".format(usage.avgSeconds)}s avg",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp),
                    color = scheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Include in next question", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface, modifier = Modifier.weight(1f))
                Switch(checked = included, onCheckedChange = { callbacks.onToggleLaneEnabled(provider, it) })
            }
            Spacer(Modifier.height(6.dp))
            Text("Model", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            FriendlyModelChips(provider = provider, selected = connection.modelId, onSelect = { callbacks.onModelChange(provider, it) })
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { callbacks.onTestConnection(provider) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 42.dp),
                ) {
                    Text("Test connection", style = MaterialTheme.typography.labelLarge)
                }
                TextButton(
                    onClick = { customExpanded = !customExpanded },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 42.dp),
                ) {
                    Text(if (customExpanded) "Hide custom ID" else "Custom ID", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { confirmDisconnect = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 42.dp),
                ) {
                    Text("Disconnect", style = MaterialTheme.typography.labelLarge, color = scheme.error)
                }
            }
            AnimatedVisibility(
                visible = customExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = customModel,
                        onValueChange = { customModel = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = { Text("Custom model ID", style = MaterialTheme.typography.bodySmall) },
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (customModel.isNotBlank()) {
                                callbacks.onModelChange(provider, customModel.trim())
                                customModel = ""
                                customExpanded = false
                            }
                        },
                        enabled = customModel.isNotBlank(),
                        shape = RoundedCornerShape(22.dp),
                    ) {
                        Text("Set")
                    }
                }
            }
            connection.error?.takeIf { it.isNotBlank() }?.let { err ->
                Spacer(Modifier.height(4.dp))
                Text(err, style = MaterialTheme.typography.bodySmall, color = scheme.error)
            }
        } else {
            Spacer(Modifier.height(8.dp))
            Text(
                text = providerBlurb(provider),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { callbacks.onSignInOAuth(provider) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text(
                    text = signInLabel(provider),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClick = { keyExpanded = !keyExpanded },
                    )
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Key, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Use API key instead", style = MaterialTheme.typography.labelLarge, color = scheme.onSurface, modifier = Modifier.weight(1f))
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
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("API key") },
                        placeholder = { Text(apiKeyHint(provider)) },
                    )
                    Text(
                        text = "Get a key at ${apiKeyDomain(provider)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { apiKey = ""; keyExpanded = false }) {
                            Text("Cancel")
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = {
                                callbacks.onSaveApiKey(provider, apiKey.trim())
                                apiKey = ""
                                keyExpanded = false
                            },
                            enabled = apiKey.isNotBlank(),
                            shape = RoundedCornerShape(22.dp),
                        ) {
                            Text("Save key")
                        }
                    }
                }
            }
            connection.error?.takeIf { it.isNotBlank() }?.let { err ->
                Spacer(Modifier.height(4.dp))
                Text(err, style = MaterialTheme.typography.bodySmall, color = scheme.error)
            }
        }
    }

    if (confirmDisconnect) {
        AlertDialog(
            onDismissRequest = { confirmDisconnect = false },
            title = { Text("Disconnect ${provider.displayName}?") },
            text = { Text("Removes this account's saved credentials from this device. You can sign in again anytime.") },
            confirmButton = {
                TextButton(onClick = { confirmDisconnect = false; callbacks.onDisconnect(provider) }) {
                    Text("Disconnect", color = scheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDisconnect = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun FriendlyModelChips(provider: ProviderId, selected: String, onSelect: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val models = remember(provider, selected) {
        val base = suggestedModels(provider)
        if (selected.isNotBlank() && selected !in base) base + selected else base
    }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        models.forEach { model ->
            val isSelected = model == selected
            val chipColor = if (isSelected) scheme.primary else scheme.surfaceContainerHighest
            val chipContent = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(chipColor)
                    .heightIn(min = 38.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.RadioButton,
                        onClickLabel = "Use model ${friendlyModel(model)}",
                    ) { if (!isSelected) onSelect(model) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isSelected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = chipContent, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = friendlyModel(model),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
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

private fun providerBlurb(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Use your ChatGPT Plus or Pro subscription via OpenAI sign-in, or a platform API key."
    ProviderId.CLAUDE -> "Use your Claude Pro or Max subscription via Anthropic sign-in, or an Anthropic API key."
    ProviderId.GEMINI -> "Use your Google account (Gemini plan or Code Assist tier) via secure OAuth, or paste an AI Studio API key."

    ProviderId.DEEPSEEK -> "Paste a DeepSeek API key, or use the embedded DeepSeek web app."}

private fun apiKeyHint(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "sk-…"
    ProviderId.CLAUDE -> "sk-ant-…"
    ProviderId.GEMINI -> "AIza…"

    ProviderId.DEEPSEEK -> "sk-…"}

private fun apiKeyDomain(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "platform.openai.com/api-keys"
    ProviderId.CLAUDE -> "console.anthropic.com/settings/keys"
    ProviderId.GEMINI -> "aistudio.google.com/apikey"

    ProviderId.DEEPSEEK -> "platform.deepseek.com/api_keys"}
