@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_6

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import app.prism.ui.variant.FeatureCallbacks
import app.prism.ui.variant.TurnData
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage
import app.prism.ui.variant.fontScaleMultiplier
import dev.supergooey.materialglass.components.GlassButtonGroup
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

/**
 * Round-2 Variation 6 — "Atelier Minimal".
 *
 * Light-first, typographic, quiet-luxury reading studio: an airy Prism wordmark
 * header with one floating glass action pill, the question set directly on the
 * tonal backdrop, three borderless flat answer columns, a serene full-width
 * focus page with an immersive mode, and a single glass composer dock.
 */
object VariantR26 : VariantEntry {
    override val id: String = "r2_6"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                StudioBackdrop()
                when (data.page) {
                    VariantPage.Compare -> CompareR26(data, callbacks)
                    VariantPage.Connect -> ConnectR26(data, callbacks)
                }
                StudioSheets(data = data, callbacks = callbacks)
            }
        }
    }
}

private fun isDemoLane(lane: LaneUi): Boolean = lane.authLabel.contains("Demo", ignoreCase = true)

/* ------------------------- COMPARE ------------------------- */

@Composable
private fun GlassScope.CompareR26(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val features = data.features
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current

    var focusedName by rememberSaveable { mutableStateOf("") }
    val focused: ProviderId? = focusedName.takeIf { it.isNotBlank() }?.let { runCatching { ProviderId.valueOf(it) }.getOrNull() }
    var viewingTurnId by rememberSaveable { mutableStateOf("") }
    val viewingPrior: TurnData? = data.turns.firstOrNull { it.id == viewingTurnId }
    val activePrompt = viewingPrior?.prompt ?: data.prompt
    val activeLanes = viewingPrior?.lanes ?: data.lanes
    val focusedLane = activeLanes.firstOrNull { it.provider == focused }

    var promptExpanded by remember { mutableStateOf(false) }
    var immersive by rememberSaveable { mutableStateOf(false) }
    val sharedScroll = remember(activeLanes.size, viewingTurnId) { TriptychScrollState() }

    val fontScale = fontScaleMultiplier(features.fontScaleIndex)
    val isBlind = features.blindMode
    val labels = features.blindLabels

    LaunchedEffect(data.prompt) { viewingTurnId = "" }
    LaunchedEffect(focused, activeLanes.size, viewingTurnId) { if (focusedLane == null) immersive = false }

    val usableTargets = ProviderId.entries.filter { p ->
        p in data.enabledProviders && (data.demoMode || data.connections.firstOrNull { it.provider == p }?.isConnected == true)
    }
    val composerHint = when (usableTargets.size) {
        3 -> "Ask all three…"
        2 -> "Ask selected two…"
        1 -> "Ask ${usableTargets[0].displayName}…"
        else -> "Select models in Accounts…"
    }

    val hapticFx = remember(fx, features.hapticsEnabled, haptic) {
        if (!features.hapticsEnabled) fx else fx.copy(
            onVote = { provider, vote ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                fx.onVote(provider, vote)
            },
            onVoteBest = { provider ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                fx.onVoteBest(provider)
            },
        )
    }

    val hasAnyAnswer = activeLanes.any { it.text.isNotBlank() || it.isActive || it.errorMessage != null }
    val showEmptyHero = activeLanes.isEmpty() || (!hasAnyAnswer && activePrompt.isBlank())

    val selectedTab = when (focusedLane?.provider) {
        null -> 0
        ProviderId.CHATGPT -> 1
        ProviderId.CLAUDE -> 2
        ProviderId.GEMINI -> 3
        ProviderId.DEEPSEEK -> 4
    }

    if (immersive && focusedLane != null) {
        Box(Modifier.fillMaxSize()) {
            FocusPage(
                lanes = activeLanes,
                lane = focusedLane,
                blindMode = isBlind,
                labels = labels,
                highlightQuery = features.searchQuery,
                fontScale = fontScale,
                speaking = features.speakingProvider == focusedLane.provider,
                immersive = true,
                onToggleImmersive = { immersive = false },
                callbacks = callbacks,
                fx = hapticFx,
                onSwitch = { p -> focusedName = p.name },
                onCollapse = { focusedName = ""; immersive = false },
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.navigationBars).union(WindowInsets.ime))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
            GlassPill(
                onClick = { immersive = false },
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp),
                height = 46.dp,
                tintAlpha = 0.72f,
                contentPadding = PaddingValues(horizontal = 18.dp),
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Exit focus", style = MaterialTheme.typography.labelLarge)
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
        ) {
            AtelierHeader(
                blindMode = isBlind,
                fontScaleIndex = features.fontScaleIndex,
                searchOpen = features.searchOpen,
                syncScroll = features.syncScroll,
                hapticsEnabled = features.hapticsEnabled,
                callbacks = callbacks,
            )

            AtelierQuestion(
                title = if (viewingPrior != null) "Earlier turn" else data.conversationTitle,
                prompt = activePrompt,
                expanded = promptExpanded,
                onToggle = { promptExpanded = !promptExpanded },
                onEdit = { fx.onToggleEditPrompt() },
            )

            if (features.searchOpen) {
                GlassSearchBar(
                    query = features.searchQuery,
                    onQueryChange = fx.onSearchChange,
                    counts = features.searchCounts,
                    blindMode = isBlind,
                    labels = labels,
                    onClose = fx.onToggleSearch,
                    modifier = Modifier.padding(horizontal = 18.dp).padding(top = 8.dp),
                )
            }

            if (data.turns.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                TurnChips(
                    turns = data.turns,
                    viewingId = viewingTurnId,
                    onSelect = { viewingTurnId = it },
                )
            }

            if (showEmptyHero) {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp).padding(top = 8.dp),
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
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp).padding(top = 8.dp),
                ) {
                    if (features.statsExpanded || features.insightsOpen) {
                        Column(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 210.dp).verticalScroll(rememberScrollState()).padding(bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (features.statsExpanded) {
                                RoundStatsCard(activeLanes, isBlind, labels, modifier = Modifier.fillMaxWidth())
                            }
                            if (features.insightsOpen) {
                                InsightsStrip(activeLanes, isBlind, labels, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }

                    if (focusedLane == null) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            activeLanes.forEachIndexed { index, lane ->
                                TriptychPane(
                                    lane = lane,
                                    index = index,
                                    shared = sharedScroll,
                                    syncScroll = features.syncScroll,
                                    blindMode = isBlind,
                                    labels = labels,
                                    highlightQuery = features.searchQuery,
                                    fontScale = fontScale,
                                    speaking = features.speakingProvider == lane.provider,
                                    callbacks = callbacks,
                                    fx = hapticFx,
                                    onOpenLens = { focusedName = lane.provider.name; immersive = false },
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                )
                            }
                        }
                        UtilityRow(
                            statsExpanded = features.statsExpanded,
                            insightsOpen = features.insightsOpen,
                            syncScroll = features.syncScroll,
                            blindMode = isBlind,
                            onStats = fx.onToggleStats,
                            onInsights = fx.onToggleInsights,
                            onSync = fx.onToggleSyncScroll,
                            onShareAll = { fx.onShare(null) },
                            onExport = fx.onExportFile,
                            onReveal = fx.onRevealBlind,
                        )
                    } else {
                        FocusPage(
                            lanes = activeLanes,
                            lane = focusedLane,
                            blindMode = isBlind,
                            labels = labels,
                            highlightQuery = features.searchQuery,
                            fontScale = fontScale,
                            speaking = features.speakingProvider == focusedLane.provider,
                            immersive = false,
                            onToggleImmersive = { immersive = true },
                            callbacks = callbacks,
                            fx = hapticFx,
                            onSwitch = { p -> focusedName = p.name },
                            onCollapse = { focusedName = "" },
                            modifier = Modifier.fillMaxWidth().weight(1f),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LensSwitch(
                    selectedTab = selectedTab,
                    blindMode = isBlind,
                    labels = labels,
                    onSelect = { index ->
                        focusedName = if (index == 0) "" else ProviderId.entries[index - 1].name
                        if (index == 0) immersive = false
                    },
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
                    showPresets = true,
                    preset = features.promptPreset,
                    onSelectPreset = fx.onSelectPreset,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun GlassScope.AtelierHeader(
    blindMode: Boolean,
    fontScaleIndex: Int,
    searchOpen: Boolean,
    syncScroll: Boolean,
    hapticsEnabled: Boolean,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val fx = callbacks.fx
    val scheme = MaterialTheme.colorScheme
    var overflowOpen by remember { mutableStateOf(false) }
    val pillAppearance = remember { GlassAppearance().sizedFor(48.dp) }

    Row(
        modifier = modifier.fillMaxWidth().padding(start = 18.dp, end = 14.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PrismLogo(
            size = 24.dp,
            beamColor = scheme.onSurface,
            colorPrimary = scheme.primary,
            colorSecondary = scheme.secondary,
            colorTertiary = scheme.tertiary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Prism",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = scheme.onSurface,
        )
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier
                .height(48.dp)
                .glass(
                    cornerRadius = 24.dp,
                    tint = scheme.primaryContainer.copy(alpha = 0.66f),
                    appearance = pillAppearance,
                )
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StudioIconAction(
                onClick = fx.onToggleBlind,
                contentDescription = if (blindMode) "Reveal model names" else "Blind A/B/C mode",
                active = blindMode,
                tint = if (blindMode) scheme.primary else scheme.onPrimaryContainer,
                activeColor = scheme.primary,
                modifier = Modifier.size(34.dp),
            ) {
                Text(
                    text = "ABC",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = plex,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp,
                    ),
                    color = if (blindMode) scheme.primary else scheme.onPrimaryContainer,
                )
            }
            StudioIconAction(
                onClick = fx.onOpenJudge,
                contentDescription = "Judge and synthesize",
                tint = scheme.onPrimaryContainer,
                modifier = Modifier.size(34.dp),
            ) {
                Icon(Icons.Filled.Star, contentDescription = "Judge and synthesize", tint = scheme.onPrimaryContainer, modifier = Modifier.size(17.dp))
            }
            StudioIconAction(
                onClick = fx.onToggleSearch,
                contentDescription = "Find in answers",
                active = searchOpen,
                tint = if (searchOpen) scheme.primary else scheme.onPrimaryContainer,
                activeColor = scheme.primary,
                modifier = Modifier.size(34.dp),
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Find in answers", tint = if (searchOpen) scheme.primary else scheme.onPrimaryContainer, modifier = Modifier.size(17.dp))
            }
            StudioIconAction(
                onClick = { fx.onFontScaleChange((fontScaleIndex + 1) % 4) },
                contentDescription = "Reading text size",
                tint = scheme.onPrimaryContainer,
                modifier = Modifier.size(34.dp),
            ) {
                Text(
                    text = "Aa",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                    color = scheme.onPrimaryContainer,
                )
            }
            Box {
                StudioIconAction(
                    onClick = { overflowOpen = true },
                    contentDescription = "More actions",
                    tint = scheme.onPrimaryContainer,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More actions", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = overflowOpen, onDismissRequest = { overflowOpen = false }) {
                    OverflowItem("History") { overflowOpen = false; fx.onToggleHistory() }
                    OverflowItem("Accounts") { overflowOpen = false; callbacks.onOpenConnect() }
                    OverflowItem("Settings") { overflowOpen = false; callbacks.onOpenSettings() }
                    HorizontalDivider(color = scheme.outlineVariant, modifier = Modifier.padding(vertical = 4.dp))
                    OverflowItem("Share all") { overflowOpen = false; fx.onShare(null) }
                    OverflowItem("Export .md") { overflowOpen = false; fx.onExportFile() }
                    HorizontalDivider(color = scheme.outlineVariant, modifier = Modifier.padding(vertical = 4.dp))
                    OverflowItem(if (syncScroll) "Sync scroll · on" else "Sync scroll · off") { overflowOpen = false; fx.onToggleSyncScroll() }
                    OverflowItem(if (hapticsEnabled) "Haptics · on" else "Haptics · off") { overflowOpen = false; fx.onToggleHaptics() }
                }
            }
        }
    }
}

@Composable
private fun OverflowItem(label: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) },
        onClick = onClick,
    )
}

@Composable
private fun AtelierQuestion(
    title: String,
    prompt: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = if (expanded) "Collapse question" else "Expand question",
                        onClick = onToggle,
                    )
                    .padding(vertical = 2.dp),
            ) {
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    text = prompt.ifBlank { "Ask all three the same question." },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, lineHeight = 28.sp),
                    color = if (prompt.isBlank()) scheme.onSurfaceVariant else scheme.onSurface,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (prompt.isNotBlank()) {
                StudioIconAction(onClick = onEdit, contentDescription = "Edit prompt and fork", tint = scheme.onSurfaceVariant) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit prompt and fork", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
                StudioIconAction(
                    onClick = onToggle,
                    contentDescription = if (expanded) "Collapse question" else "Expand question",
                    tint = scheme.onSurfaceVariant,
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp), thickness = 0.5.dp, color = scheme.outlineVariant)
    }
}

@Composable
private fun TurnChips(
    turns: List<TurnData>,
    viewingId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        turns.forEachIndexed { index, turn ->
            val selected = viewingId == turn.id
            TurnChip(
                label = "Turn ${index + 1}",
                selected = selected,
                onClick = { onSelect(if (selected) "" else turn.id) },
            )
        }
        TurnChip(
            label = "Latest",
            selected = viewingId.isBlank(),
            onClick = { onSelect("") },
        )
    }
}

@Composable
private fun TurnChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = if (selected) scheme.primary else scheme.surfaceContainerHigh,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 13.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Shared vertical scroll holder for the triptych. In sync mode every pane drives
 * the same offset; each pane renders it clamped to its own scrollable range.
 * Independent mode gives each pane its own holder instance.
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
private fun TriptychPane(
    lane: LaneUi,
    index: Int,
    shared: TriptychScrollState,
    syncScroll: Boolean,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    callbacks: VariantCallbacks,
    fx: FeatureCallbacks,
    onOpenLens: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val local = remember { TriptychScrollState() }
    val syncState = rememberUpdatedState(syncScroll)
    val scrollable = rememberScrollableState { delta ->
        if (syncState.value) shared.consume(delta) else local.consume(delta)
    }
    val displayName = BlindLabeler.displayName(lane.provider, blindMode, labels)

    Surface(modifier = modifier, shape = RoundedCornerShape(24.dp), color = scheme.surfaceContainerLow) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 2.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    BlindBadge(letter = labels[lane.provider] ?: "?", size = 22.dp, onClick = fx.onRevealBlind)
                } else {
                    ProviderMark(provider = lane.provider, size = 18.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(7.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Button,
                            onClickLabel = "Open $displayName full width",
                            onClick = onOpenLens,
                        ),
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = paneStatus(lane),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp, letterSpacing = 0.sp),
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
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                                onClickLabel = "Stop ${lane.provider.displayName}",
                                onClick = { callbacks.onStopLane(lane.provider) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop ${lane.provider.displayName}", tint = scheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                    }
                }
            }
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(bottom = 4.dp).height(6.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clipToBounds()
                    .scrollable(state = scrollable, orientation = Orientation.Vertical)
                    .onSizeChanged {
                        shared.viewportHeight = it.height
                        local.viewportHeight = it.height
                    },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged {
                            shared.setContentHeight(index, it.height)
                            local.setContentHeight(0, it.height)
                        }
                        .graphicsLayer {
                            val off = if (syncState.value) {
                                shared.offset.coerceIn(0f, shared.columnMax(index))
                            } else {
                                local.offset.coerceIn(0f, local.columnMax(0))
                            }
                            translationY = -off
                        }
                        .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 28.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LaneAnswerBody(
                            lane = lane,
                            blindMode = blindMode,
                            labels = labels,
                            callbacks = callbacks,
                            highlightQuery = highlightQuery,
                            fontScale = fontScale,
                            compact = true,
                        )
                        if (lane.text.isNotBlank() && !lane.isActive) {
                            LaneActionRow(
                                lane = lane,
                                blindMode = blindMode,
                                labels = labels,
                                speaking = speaking,
                                callbacks = callbacks,
                                fx = fx,
                                compact = true,
                            )
                        }
                        if (lane.status == LaneStatus.CANCELLED) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Stopped", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                                Spacer(Modifier.width(6.dp))
                                TextButton(
                                    onClick = { callbacks.onRetryLane(lane.provider) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                ) {
                                    Text("Retry", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainerLow))),
                )
            }
        }
    }
}

@Composable
private fun UtilityRow(
    statsExpanded: Boolean,
    insightsOpen: Boolean,
    syncScroll: Boolean,
    blindMode: Boolean,
    onStats: () -> Unit,
    onInsights: () -> Unit,
    onSync: () -> Unit,
    onShareAll: () -> Unit,
    onExport: () -> Unit,
    onReveal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        QuietAction(if (statsExpanded) "Hide stats" else "Stats", active = statsExpanded, onClick = onStats)
        QuietAction(if (insightsOpen) "Hide insights" else "Insights", active = insightsOpen, onClick = onInsights)
        QuietAction(if (syncScroll) "Sync on" else "Sync off", active = syncScroll, onClick = onSync)
        QuietAction("Share all", active = false, onClick = onShareAll)
        QuietAction("Export .md", active = false, onClick = onExport)
        if (blindMode) {
            QuietAction("Reveal names", active = true, onClick = onReveal)
        }
    }
}

@Composable
private fun QuietAction(label: String, active: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        modifier = Modifier.heightIn(min = 34.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = if (active) scheme.primary else scheme.onSurfaceVariant,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
private fun GlassScope.LensSwitch(
    selectedTab: Int,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabLabels = listOf("All") + ProviderId.entries.map { p -> if (blindMode) (labels[p] ?: "?") else p.displayName }
    GlassButtonGroup(
        checked = List(4) { selectedTab == it },
        onCheckedChange = { index, checked -> if (checked) onSelect(index) },
        modifier = modifier.fillMaxWidth(),
        size = GlassButtonSize.Small,
        role = Role.Tab,
        contentPadding = PaddingValues(horizontal = 6.dp),
    ) { index ->
        Text(
            text = tabLabels[index],
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FocusPage(
    lanes: List<LaneUi>,
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    immersive: Boolean,
    onToggleImmersive: () -> Unit,
    callbacks: VariantCallbacks,
    fx: FeatureCallbacks,
    onSwitch: (ProviderId) -> Unit,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val idx = lanes.indexOfFirst { it.provider == lane.provider }.coerceAtLeast(0)
    val nextProvider = if (lanes.size > 1) lanes[(idx + 1) % lanes.size].provider else null
    val demo = isDemoLane(lane)

    Surface(modifier = modifier, shape = RoundedCornerShape(24.dp), color = scheme.surfaceContainerLow) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 4.dp, top = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    BlindBadge(letter = labels[lane.provider] ?: "?", size = 32.dp, onClick = fx.onRevealBlind)
                } else {
                    ProviderMark(provider = lane.provider, size = 26.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = BlindLabeler.displayName(lane.provider, blindMode, labels),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 21.sp),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = focusMeta(lane, demo, blindMode),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 11.sp, letterSpacing = 0.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    IconButton(onClick = { callbacks.onStopLane(lane.provider) }) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop ${lane.provider.displayName}", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
                StudioIconAction(
                    onClick = onToggleImmersive,
                    contentDescription = if (immersive) "Show controls" else "Distraction-free reading",
                    tint = scheme.onSurfaceVariant,
                ) {
                    Icon(
                        imageVector = if (immersive) Icons.Filled.Close else Icons.Filled.ViewAgenda,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (!immersive) {
                    StudioIconAction(onClick = onCollapse, contentDescription = "Back to all three", tint = scheme.onSurfaceVariant) {
                        Icon(Icons.Filled.Close, contentDescription = "Back to all three", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 6.dp).height(7.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(scrollState).padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                LaneAnswerBody(
                    lane = lane,
                    blindMode = blindMode,
                    labels = labels,
                    callbacks = callbacks,
                    highlightQuery = highlightQuery,
                    fontScale = fontScale,
                    compact = false,
                )
                if (lane.text.isNotBlank() && !lane.isActive) {
                    Spacer(Modifier.height(12.dp))
                    LaneActionRow(
                        lane = lane,
                        blindMode = blindMode,
                        labels = labels,
                        speaking = speaking,
                        callbacks = callbacks,
                        fx = fx,
                        compact = false,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!lane.isActive) {
                        Button(
                            onClick = { callbacks.onRetryLane(lane.provider) },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.heightIn(min = 44.dp),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Regenerate", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (nextProvider != null) {
                        TextButton(onClick = { onSwitch(nextProvider) }, modifier = Modifier.heightIn(min = 44.dp)) {
                            Text(
                                text = "Next: ${BlindLabeler.displayName(nextProvider, blindMode, labels)}",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp).padding(start = 4.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(if (immersive) 56.dp else 8.dp))
            }
        }
    }
}

@Composable
private fun LaneAnswerBody(
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    callbacks: VariantCallbacks,
    highlightQuery: String,
    fontScale: Float,
    compact: Boolean,
) {
    val scheme = MaterialTheme.colorScheme
    val bodyStyle = if (compact) {
        MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 17.sp)
    } else {
        MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp)
    }
    when {
        lane.excluded && lane.status == LaneStatus.IDLE -> Text("Not asked this turn.", style = bodyStyle, color = scheme.onSurfaceVariant)
        lane.status == LaneStatus.ERROR -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = lane.errorMessage?.takeIf { it.isNotBlank() }
                    ?: "No response from ${BlindLabeler.displayName(lane.provider, blindMode, labels)}.",
                style = bodyStyle,
                color = scheme.error,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { callbacks.onRetryLane(lane.provider) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text("Retry", style = MaterialTheme.typography.labelLarge)
                }
                TextButton(
                    onClick = callbacks.onOpenConnect,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text("Accounts", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        lane.text.isBlank() -> when {
            lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> Text(
                text = if (lane.status == LaneStatus.CONNECTING) "Connecting…" else "Waiting for first token…",
                style = bodyStyle,
                color = scheme.onSurfaceVariant,
            )
            !lane.connected -> Column {
                Text("Account not connected.", style = bodyStyle, color = scheme.onSurfaceVariant)
                TextButton(
                    onClick = callbacks.onOpenConnect,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                ) {
                    Text("Connect", style = MaterialTheme.typography.labelLarge)
                }
            }
            lane.status == LaneStatus.CANCELLED -> Text("Stopped.", style = bodyStyle, color = scheme.onSurfaceVariant)
            else -> Text("Ask below to compare.", style = bodyStyle, color = scheme.onSurfaceVariant)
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
private fun BlindBadge(
    letter: String,
    size: Dp,
    onClick: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val base = Modifier.size(size).clip(CircleShape).background(scheme.tertiaryContainer)
    val modifier = if (onClick != null) {
        base.clickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            role = Role.Button,
            onClickLabel = "Reveal model names",
            onClick = onClick,
        )
    } else {
        base
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = letter,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 28.dp) 13.sp else 10.sp,
            ),
            color = scheme.onTertiaryContainer,
        )
    }
}

private fun paneStatus(lane: LaneUi): String {
    val demo = isDemoLane(lane)
    return when (lane.status) {
        LaneStatus.IDLE -> if (lane.excluded) "Skipped" else if (lane.connected) "Ready" else "Offline"
        LaneStatus.CONNECTING -> if (demo) "Demo · live" else "Connecting"
        LaneStatus.STREAMING -> if (demo) "Demo · live" else formatSeconds(lane.elapsedMs) + " live"
        LaneStatus.DONE -> buildString {
            if (demo) append("Demo · ")
            append(formatSeconds(lane.elapsedMs))
            if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tok")
        }
        LaneStatus.ERROR -> "Failed"
        LaneStatus.CANCELLED -> "Stopped"
    }
}

private fun focusMeta(lane: LaneUi, demo: Boolean, blindMode: Boolean): String = buildString {
    if (demo) append("Demo · ")
    if (!blindMode) {
        append(friendlyModel(lane.modelId))
        append(" · ")
    }
    when (lane.status) {
        LaneStatus.IDLE -> append(if (!lane.connected) "not connected" else "ready")
        LaneStatus.CONNECTING -> append("connecting")
        LaneStatus.STREAMING -> {
            append("streaming · ")
            append(formatSeconds(lane.elapsedMs))
        }
        LaneStatus.DONE -> {
            append(formatSeconds(lane.elapsedMs))
            if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tokens")
        }
        LaneStatus.ERROR -> append("failed")
        LaneStatus.CANCELLED -> append("stopped")
    }
}

/* ------------------------- CONNECT ------------------------- */

@Composable
private fun GlassScope.ConnectR26(data: VariantData, callbacks: VariantCallbacks) {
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
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StudioIconAction(onClick = callbacks.onBackFromConnect, contentDescription = "Back to compare", tint = scheme.onSurface) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to compare", tint = scheme.onSurface, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(4.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Connections",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                )
                Text(
                    text = "$connectedCount of ${connections.size} connected",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp),
                    color = scheme.onSurfaceVariant,
                )
            }
            StudioIconAction(onClick = callbacks.onOpenSettings, contentDescription = "Settings", tint = scheme.onSurfaceVariant) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .padding(top = 6.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(color = scheme.surfaceContainerLow, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 2.dp)) {
                    connections.forEachIndexed { index, connection ->
                        if (index > 0) HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                        ProviderSection(
                            connection = connection,
                            included = connection.provider in data.enabledProviders,
                            usage = data.features.usageStats[connection.provider],
                            callbacks = callbacks,
                        )
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                    PreferenceRow(
                        title = "Demo mode",
                        subtitle = "Offline sample answers when accounts are disconnected.",
                        checked = data.demoMode,
                        onCheckedChange = callbacks.onDemoModeChange,
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                    PreferenceRow(
                        title = "Haptic feedback",
                        subtitle = "Subtle tick on votes and key actions.",
                        checked = data.features.hapticsEnabled,
                        onCheckedChange = { fx.onToggleHaptics() },
                    )
                }
            }
            Text(
                text = "Account sign-in uses your subscription plan through the provider's official OAuth flow, like its official CLI; plan limits and terms apply. API keys are billed per token by the provider. Credentials stay encrypted on this device.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }

        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(top = 4.dp, bottom = 8.dp)) {
            GlassPill(
                onClick = callbacks.onBackFromConnect,
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp,
                tintAlpha = 0.62f,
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
private fun PreferenceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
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

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProviderMark(provider = provider, size = 24.dp, color = provider.brandColor)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = provider.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                )
                Text(
                    text = connectionStatus(connection),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.5.sp, letterSpacing = 0.sp),
                    color = if (connected) scheme.primary else scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (usage != null && usage.requests > 0) {
                    Text(
                        text = "${usage.requests} request${if (usage.requests == 1) "" else "s"} · ${"%.1f".format(usage.avgTokensPerSec)} tok/s",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp, letterSpacing = 0.sp),
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            if (connected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Connected", tint = scheme.primary, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(10.dp))

        if (connected) {
            if (connection.accountLabel.isNotBlank()) {
                Text(connection.accountLabel, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Include in next question",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = included, onCheckedChange = { callbacks.onToggleLaneEnabled(provider, it) })
            }
            Spacer(Modifier.height(6.dp))
            Text("Model", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            ModelChips(provider = provider, selected = connection.modelId, onSelect = { callbacks.onModelChange(provider, it) })
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { callbacks.onTestConnection(provider) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text("Test connection", style = MaterialTheme.typography.labelLarge)
                }
                TextButton(
                    onClick = { customExpanded = !customExpanded },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text(if (customExpanded) "Hide custom ID" else "Custom ID", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { confirmDisconnect = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text("Disconnect", style = MaterialTheme.typography.labelLarge, color = scheme.error)
                }
            }
            AnimatedVisibility(
                visible = customExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                CustomModelRow(
                    value = customModel,
                    onValueChange = { customModel = it },
                    onSet = {
                        val id = customModel.trim()
                        if (id.isNotEmpty()) {
                            callbacks.onModelChange(provider, id)
                            customModel = ""
                            customExpanded = false
                        }
                    },
                )
            }
        } else {
            Text(providerBlurb(provider), style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { callbacks.onSignInOAuth(provider) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                shape = RoundedCornerShape(25.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text(
                    text = signInLabel(provider),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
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
                        onClickLabel = if (keyExpanded) "Hide API key field" else "Use API key instead",
                        onClick = { keyExpanded = !keyExpanded },
                    )
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Key, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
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
                Column(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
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
                        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = { apiKey = ""; keyExpanded = false }) { Text("Cancel") }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = {
                                callbacks.onSaveApiKey(provider, apiKey.trim())
                                apiKey = ""
                                keyExpanded = false
                            },
                            enabled = apiKey.isNotBlank(),
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Text("Save key")
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("Preferred model", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            ModelChips(provider = provider, selected = connection.modelId, onSelect = { callbacks.onModelChange(provider, it) })
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { callbacks.onTestConnection(provider) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text("Test connection", style = MaterialTheme.typography.labelLarge)
                }
                TextButton(
                    onClick = { customExpanded = !customExpanded },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text(if (customExpanded) "Hide custom ID" else "Custom ID", style = MaterialTheme.typography.labelLarge)
                }
            }
            AnimatedVisibility(
                visible = customExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                CustomModelRow(
                    value = customModel,
                    onValueChange = { customModel = it },
                    onSet = {
                        val id = customModel.trim()
                        if (id.isNotEmpty()) {
                            callbacks.onModelChange(provider, id)
                            customModel = ""
                            customExpanded = false
                        }
                    },
                )
            }
        }
    }

    if (confirmDisconnect) {
        AlertDialog(
            onDismissRequest = { confirmDisconnect = false },
            title = { Text("Disconnect ${provider.displayName}?") },
            text = { Text("Removes this account's saved credentials from this device. You can sign in again anytime.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDisconnect = false
                        callbacks.onDisconnect(provider)
                    },
                ) {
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
private fun CustomModelRow(
    value: String,
    onValueChange: (String) -> Unit,
    onSet: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            label = { Text("Custom model ID") },
        )
        Spacer(Modifier.width(8.dp))
        Button(onClick = onSet, enabled = value.isNotBlank(), shape = RoundedCornerShape(20.dp)) {
            Text("Set")
        }
    }
}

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
                    .heightIn(min = 36.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.RadioButton,
                        onClickLabel = "Use model ${friendlyModel(model)}",
                    ) { if (!isSelected) onSelect(model) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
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

private fun friendlyModel(model: String): String {
    val raw = model.trim()
    if (raw.isEmpty()) return model
    val lower = raw.lowercase()
    fun titlePart(part: String): String = part.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase() else c.toString() }
    return when {
        lower.startsWith("gpt-") -> "GPT-" + raw.substring(4).split('-').joinToString("-") { titlePart(it) }
        lower.startsWith("claude-") -> "Claude " + raw.substring(7).split('-').joinToString(" ") { titlePart(it) }
        lower.startsWith("gemini-") -> "Gemini " + raw.substring(7).split('-').joinToString(" ") { titlePart(it) }
        else -> raw
    }
}

private fun connectionStatus(connection: ProviderConnection): String = when {
    !connection.isConnected -> "Not connected"
    connection.authMethod == AuthMethod.API_KEY -> "Connected · API key"
    else -> "Connected · Account sign-in"
}

private fun providerBlurb(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Sign in with your ChatGPT Plus or Pro plan, or paste a platform API key."
    ProviderId.CLAUDE -> "Sign in with your Claude Pro or Max plan, or paste an Anthropic API key."
    ProviderId.GEMINI -> "Sign in with your Google account, or paste an AI Studio API key."

    ProviderId.DEEPSEEK -> "Add API key"}

private fun signInLabel(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Sign in with ChatGPT"
    ProviderId.CLAUDE -> "Sign in with Claude"
    ProviderId.GEMINI -> "Sign in with Google"

    ProviderId.DEEPSEEK -> "Add API key"}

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
