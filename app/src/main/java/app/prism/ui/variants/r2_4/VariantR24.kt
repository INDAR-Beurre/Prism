@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_4

import androidx.compose.foundation.layout.ExperimentalLayoutApi

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.features.BlindLabeler
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.ui.glass.GlassPill
import app.prism.ui.glass.MarkdownText
import app.prism.ui.glass.ProviderMark
import app.prism.ui.glass.formatSeconds
import app.prism.ui.production.CompactMarkdown
import app.prism.ui.studio.GlassComposer
import app.prism.ui.studio.GlassSearchBar
import app.prism.ui.studio.GlassTopBar
import app.prism.ui.studio.InsightsStrip
import app.prism.ui.studio.LaneActionRow
import app.prism.ui.studio.RoundStatsCard
import app.prism.ui.studio.StudioBackdrop
import app.prism.ui.studio.StudioEmptyHero
import app.prism.ui.studio.StudioIconAction
import app.prism.ui.studio.StudioSheets
import app.prism.ui.variant.TurnData
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage
import app.prism.ui.variant.fontScaleMultiplier
import dev.supergooey.materialglass.components.GlassButtonGroup
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.ui.theme.plex

/**
 * Round-2 Variation 4 — "Bento Prism 2.0".
 * Asymmetric Material 3 Expressive bento: one large 28dp Hero pane with the active
 * answer, two 18dp satellite panes for the other models, and a local Stack mode
 * (three equal synchronized columns) above a floating glass bento dock.
 */
object VariantR24 : VariantEntry {
    override val id: String = "r2_4"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                StudioBackdrop()
                when (data.page) {
                    VariantPage.Compare -> CompareR24(data, callbacks)
                    VariantPage.Connect -> ConnectR24(data, callbacks)
                }
                StudioSheets(data = data, callbacks = callbacks)
            }
        }
    }
}

internal fun isDemoLane(lane: LaneUi): Boolean = lane.authLabel.contains("Demo", ignoreCase = true)

/** Friendly display label for a model ID — derived from the ID itself, never a hardcoded list. */
internal fun friendlyModel(model: String): String {
    val trimmed = model.trim()
    if (trimmed.isEmpty()) return ""
    val lower = trimmed.lowercase()
    return when {
        lower.startsWith("gpt-") -> "GPT " + prettifyModelSuffix(trimmed.removePrefix("gpt-").removePrefix("GPT-"))
        lower.startsWith("claude-") -> "Claude " + prettifyModelSuffix(trimmed.removePrefix("claude-"))
        lower.startsWith("gemini-") -> "Gemini " + prettifyModelSuffix(trimmed.removePrefix("gemini-"))
        else -> trimmed
    }
}

private fun prettifyModelSuffix(raw: String): String =
    raw.split('-', '_').filter { it.isNotBlank() }.joinToString(" ") { part ->
        if (part.any { it.isLetter() }) part.replaceFirstChar { ch -> ch.uppercase() } else part
    }

@Composable
private fun GlassScope.CompareR24(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val features = data.features
    val scheme = MaterialTheme.colorScheme
    val isBlind = features.blindMode
    val labels = features.blindLabels
    val fontScale = fontScaleMultiplier(features.fontScaleIndex)

    var heroProviderName by rememberSaveable { mutableStateOf(ProviderId.CHATGPT.name) }
    val heroProviderState: ProviderId = runCatching { ProviderId.valueOf(heroProviderName) }.getOrDefault(ProviderId.CHATGPT)
    var stackMode by rememberSaveable { mutableStateOf(false) }
    var focusedName by rememberSaveable { mutableStateOf("") }
    val focused: ProviderId? = focusedName.takeIf { it.isNotBlank() }?.let { runCatching { ProviderId.valueOf(it) }.getOrNull() }
    var immersive by rememberSaveable { mutableStateOf(false) }
    var viewingTurnId by rememberSaveable { mutableStateOf("") }
    val viewingPrior: TurnData? = data.turns.firstOrNull { it.id == viewingTurnId }
    val activePrompt = viewingPrior?.prompt ?: data.prompt
    val activeLanes = viewingPrior?.lanes ?: data.lanes
    val activeFocused: ProviderId? = focused?.takeIf { p -> activeLanes.any { it.provider == p } }
    var promptExpanded by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(data.prompt) { viewingTurnId = "" }
    LaunchedEffect(activeFocused) { if (activeFocused == null) immersive = false }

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
    val isImmersive = immersive && activeFocused != null
    val effectiveHeroProvider = if (activeLanes.any { it.provider == heroProviderState }) heroProviderState else (activeLanes.firstOrNull()?.provider ?: heroProviderState)

    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!isImmersive) {
            GlassTopBar(
                title = "Prism",
                subtitle = if (data.demoMode) "Demo mode · offline samples" else "${usableTargets.size} model${if (usableTargets.size == 1) "" else "s"} ready",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                actions = {
                    StudioIconAction(
                        onClick = fx.onToggleBlind,
                        contentDescription = if (isBlind) "Reveal model names" else "Blind mode",
                        modifier = Modifier.size(32.dp),
                        active = isBlind,
                        activeColor = scheme.primary,
                    ) {
                        Text(
                            text = if (isBlind) "A/B/C" else "ABC",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = if (isBlind) scheme.primary else scheme.onPrimaryContainer,
                        )
                    }
                    StudioIconAction(onClick = fx.onOpenJudge, contentDescription = "Judge and synthesize", modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Star, contentDescription = "Judge and synthesize", tint = scheme.onPrimaryContainer, modifier = Modifier.size(17.dp))
                    }
                    StudioIconAction(onClick = fx.onToggleSearch, contentDescription = "Find in answers", modifier = Modifier.size(32.dp), active = features.searchOpen, activeColor = scheme.primary) {
                        Icon(Icons.Filled.Search, contentDescription = "Find in answers", tint = if (features.searchOpen) scheme.primary else scheme.onPrimaryContainer, modifier = Modifier.size(17.dp))
                    }
                    StudioIconAction(onClick = { fx.onFontScaleChange((features.fontScaleIndex + 1) % 4) }, contentDescription = "Reading text size", modifier = Modifier.size(32.dp)) {
                        Text(
                            text = "Aa",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            color = scheme.onPrimaryContainer,
                        )
                    }
                    StudioIconAction(onClick = fx.onToggleHistory, contentDescription = "History", modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = "History", tint = scheme.onPrimaryContainer, modifier = Modifier.size(17.dp))
                    }
                    StudioIconAction(onClick = callbacks.onOpenConnect, contentDescription = "Accounts", modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.Person, contentDescription = "Accounts", tint = scheme.onPrimaryContainer, modifier = Modifier.size(17.dp))
                    }
                    Box {
                        StudioIconAction(onClick = { menuOpen = true }, contentDescription = "More actions", modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "More actions", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Settings") },
                                leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = { menuOpen = false; callbacks.onOpenSettings() },
                            )
                            DropdownMenuItem(
                                text = { Text(if (features.statsExpanded) "Hide round stats" else "Round stats") },
                                leadingIcon = { Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = { menuOpen = false; fx.onToggleStats() },
                            )
                            DropdownMenuItem(
                                text = { Text(if (features.insightsOpen) "Hide insights" else "Insights") },
                                leadingIcon = { Icon(Icons.Filled.Psychology, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = { menuOpen = false; fx.onToggleInsights() },
                            )
                            DropdownMenuItem(
                                text = { Text(if (features.syncScroll) "Sync scroll: on" else "Sync scroll: off") },
                                leadingIcon = { Icon(Icons.Outlined.ViewColumn, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = { menuOpen = false; fx.onToggleSyncScroll() },
                            )
                            DropdownMenuItem(
                                text = { Text(if (features.hapticsEnabled) "Haptics: on" else "Haptics: off") },
                                leadingIcon = { Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = { menuOpen = false; fx.onToggleHaptics() },
                            )
                        }
                    }
                },
            )

            PromptHeaderR24(
                title = if (viewingPrior != null) "Earlier turn" else data.conversationTitle,
                prompt = activePrompt,
                expanded = promptExpanded,
                onToggle = { promptExpanded = !promptExpanded },
                onEdit = { fx.onToggleEditPrompt() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            )

            if (features.searchOpen) {
                GlassSearchBar(
                    query = features.searchQuery,
                    onQueryChange = fx.onSearchChange,
                    counts = features.searchCounts,
                    blindMode = isBlind,
                    labels = labels,
                    onClose = fx.onToggleSearch,
                    modifier = Modifier.padding(horizontal = 10.dp),
                )
            }

            if (data.turns.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    data.turns.forEachIndexed { index, turn ->
                        val selected = viewingPrior?.id == turn.id
                        TurnChipR24(label = "Turn ${index + 1}", selected = selected, onClick = { viewingTurnId = if (selected) "" else turn.id })
                    }
                    TurnChipR24(label = "Latest", selected = viewingPrior == null, onClick = { viewingTurnId = "" })
                }
            }
        }

        if (!hasAnyAnswer && data.prompt.isBlank()) {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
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
        } else if (activeFocused != null) {
            val targetLane = activeLanes.firstOrNull { it.provider == activeFocused }
            if (targetLane != null) {
                if (isImmersive) {
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        FocusLensR24(
                            lanes = activeLanes,
                            lane = targetLane,
                            blindMode = isBlind,
                            labels = labels,
                            highlightQuery = features.searchQuery,
                            fontScale = fontScale,
                            speaking = features.speakingProvider == targetLane.provider,
                            immersive = true,
                            callbacks = callbacks,
                            onToggleImmersive = { immersive = false },
                            onSwitch = { p -> focusedName = p.name },
                            onCollapse = { focusedName = ""; immersive = false },
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                        GlassIconButton(
                            onClick = { immersive = false },
                            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp),
                            size = GlassButtonSize.Medium,
                            tintAlpha = 0.72f,
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Exit immersive reading", modifier = Modifier.size(20.dp))
                        }
                    }
                } else {
                    FocusLensR24(
                        lanes = activeLanes,
                        lane = targetLane,
                        blindMode = isBlind,
                        labels = labels,
                        highlightQuery = features.searchQuery,
                        fontScale = fontScale,
                        speaking = features.speakingProvider == targetLane.provider,
                        immersive = false,
                        callbacks = callbacks,
                        onToggleImmersive = { immersive = true },
                        onSwitch = { p -> focusedName = p.name },
                        onCollapse = { focusedName = "" },
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 10.dp),
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (features.statsExpanded || features.insightsOpen) {
                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 190.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (features.statsExpanded) {
                            RoundStatsCard(activeLanes, isBlind, labels, modifier = Modifier.fillMaxWidth())
                        }
                        if (features.insightsOpen) {
                            InsightsStrip(activeLanes, isBlind, labels, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassButtonGroup(
                        checked = List(2) { (if (it == 1) stackMode else !stackMode) },
                        onCheckedChange = { index, _ -> stackMode = index == 1 },
                        size = GlassButtonSize.Small,
                        role = Role.Tab,
                        contentPadding = PaddingValues(horizontal = 9.dp),
                    ) { index ->
                        Text(
                            text = if (index == 0) "Bento" else "Stack",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                            maxLines = 1,
                        )
                    }
                    if (stackMode) {
                        UtilityChipR24(
                            label = if (features.syncScroll) "Sync on" else "Sync off",
                            active = features.syncScroll,
                            onClick = fx.onToggleSyncScroll,
                        )
                    }
                    UtilityChipR24(label = "Stats", active = features.statsExpanded, onClick = fx.onToggleStats)
                    UtilityChipR24(label = "Insights", active = features.insightsOpen, onClick = fx.onToggleInsights)
                    UtilityChipR24(label = "Share all", active = false, onClick = { fx.onShare(null) })
                    UtilityChipR24(label = "Export .md", active = false, onClick = fx.onExportFile)
                }

                if (stackMode) {
                    StackTriptychR24(
                        lanes = activeLanes,
                        blindMode = isBlind,
                        labels = labels,
                        highlightQuery = features.searchQuery,
                        fontScale = fontScale,
                        syncScroll = features.syncScroll,
                        callbacks = callbacks,
                        onOpenLens = { p -> focusedName = p.name },
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                } else {
                    BentoBodyR24(
                        lanes = activeLanes,
                        heroProvider = effectiveHeroProvider,
                        blindMode = isBlind,
                        labels = labels,
                        highlightQuery = features.searchQuery,
                        fontScale = fontScale,
                        speakingProvider = features.speakingProvider,
                        callbacks = callbacks,
                        onPromote = { p -> heroProviderName = p.name },
                        onOpenLens = { p -> focusedName = p.name },
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                }
            }
        }

        if (!isImmersive) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val selectedTab = when (activeFocused) {
                    null -> 0
                    ProviderId.CHATGPT -> 1
                    ProviderId.CLAUDE -> 2
                    ProviderId.GEMINI -> 3
                    ProviderId.DEEPSEEK -> 4
                }
                val tabLabels = listOf("All") + ProviderId.entries.map { p ->
                    if (isBlind) (labels[p] ?: "?") else p.displayName
                }
                GlassButtonGroup(
                    checked = List(4) { it == selectedTab },
                    onCheckedChange = { index, _ ->
                        focusedName = when (index) {
                            0 -> ""
                            1 -> ProviderId.CHATGPT.name
                            2 -> ProviderId.CLAUDE.name
                            else -> ProviderId.GEMINI.name
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    size = GlassButtonSize.Small,
                    role = Role.Tab,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) { index ->
                    Text(
                        text = tabLabels[index],
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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
}

@Composable
private fun PromptHeaderR24(
    title: String,
    prompt: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(22.dp),
        color = scheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClickLabel = if (expanded) "Collapse question" else "Expand question",
                    onClick = onToggle,
                ).padding(vertical = 2.dp),
            ) {
                if (title.isNotBlank() && (prompt.isBlank() || !prompt.startsWith(title.take(18)))) {
                    Text(title, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            if (prompt.isNotBlank()) {
                StudioIconAction(onClick = onEdit, contentDescription = "Edit prompt and fork", modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit prompt and fork", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse question" else "Expand question",
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp).size(20.dp),
            )
        }
    }
}

@Composable
private fun TurnChipR24(label: String, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = if (selected) scheme.primary else scheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.height(30.dp).clip(RoundedCornerShape(16.dp)).clickable(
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
private fun UtilityChipR24(label: String, active: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = if (active) scheme.primary else scheme.surfaceContainerHigh,
        shape = RoundedCornerShape(50),
        modifier = Modifier.height(34.dp).clip(RoundedCornerShape(50)).clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = LocalIndication.current,
            role = Role.Button,
            onClickLabel = label,
            onClick = onClick,
        ),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 11.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = if (active) scheme.onPrimary else scheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

/* ------------------------- BENTO BODY ------------------------- */

@Composable
private fun BentoBodyR24(
    lanes: List<LaneUi>,
    heroProvider: ProviderId,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speakingProvider: ProviderId?,
    callbacks: VariantCallbacks,
    onPromote: (ProviderId) -> Unit,
    onOpenLens: (ProviderId) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (lanes.isEmpty()) return
    val heroLane = lanes.firstOrNull { it.provider == heroProvider } ?: lanes.first()
    val satellites = lanes.filter { it.provider != heroLane.provider }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.fillMaxWidth().weight(0.62f)) {
            AnimatedContent(
                targetState = heroLane.provider,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
                modifier = Modifier.fillMaxSize(),
                label = "bentoHeroCrossfade",
            ) { targetProvider ->
                val lane = lanes.firstOrNull { it.provider == targetProvider } ?: heroLane
                HeroPaneR24(
                    lane = lane,
                    blindMode = blindMode,
                    labels = labels,
                    highlightQuery = highlightQuery,
                    fontScale = fontScale,
                    speaking = speakingProvider == lane.provider,
                    callbacks = callbacks,
                    onOpenFocus = { onOpenLens(lane.provider) },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().weight(0.38f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            satellites.forEach { lane ->
                SatellitePaneR24(
                    lane = lane,
                    blindMode = blindMode,
                    labels = labels,
                    onPromote = { onPromote(lane.provider) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            if (satellites.isEmpty()) {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroPaneR24(
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    callbacks: VariantCallbacks,
    onOpenFocus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val fx = callbacks.fx
    val scrollState = rememberScrollState()
    val demo = isDemoLane(lane)
    val letter = labels[lane.provider] ?: "?"

    Surface(modifier = modifier, shape = RoundedCornerShape(28.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = "Open ${BlindLabeler.displayName(lane.provider, blindMode, labels)} full width",
                        onClick = onOpenFocus,
                    )
                    .padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(scheme.tertiaryContainer)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                                onClickLabel = "Reveal model names",
                                onClick = { fx.onRevealBlind() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(letter, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = scheme.onTertiaryContainer)
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 20.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = BlindLabeler.displayName(lane.provider, blindMode, labels),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (blindMode) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Reveal",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = scheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = LocalIndication.current,
                                        role = Role.Button,
                                        onClickLabel = "Reveal model names",
                                        onClick = { fx.onRevealBlind() },
                                    )
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = heroStatusR24(lane, demo, blindMode),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp, letterSpacing = 0.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                when {
                    lane.isActive -> StudioIconAction(
                        onClick = { callbacks.onStopLane(lane.provider) },
                        contentDescription = "Stop ${lane.provider.displayName}",
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    }
                    lane.text.isNotBlank() -> StudioIconAction(
                        onClick = { callbacks.onCopy(lane.text) },
                        contentDescription = "Copy answer",
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
            }
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp).height(7.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
                ) {
                    LaneAnswerR24(lane = lane, callbacks = callbacks, compact = false, highlightQuery = highlightQuery, fontScale = fontScale)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainer))),
                )
            }
            if (lane.text.isNotBlank() && !lane.isActive) {
                HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                LaneActionRow(
                    lane = lane,
                    blindMode = blindMode,
                    labels = labels,
                    speaking = speaking,
                    callbacks = callbacks,
                    fx = fx,
                    compact = false,
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun SatellitePaneR24(
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    onPromote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val letter = labels[lane.provider] ?: "?"
    val preview = remember(lane.text) { stripMarkdownPreview(lane.text) }

    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = scheme.surfaceContainerHigh) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClickLabel = "Promote ${BlindLabeler.displayName(lane.provider, blindMode, labels)} to hero",
                    onClick = onPromote,
                ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 11.dp, end = 9.dp, top = 9.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(scheme.tertiaryContainer), contentAlignment = Alignment.Center) {
                        Text(letter, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp), color = scheme.onTertiaryContainer)
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 15.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(6.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = BlindLabeler.displayName(lane.provider, blindMode, labels),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = satelliteStatusR24(lane),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.sp, letterSpacing = 0.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.width(28.dp).height(10.dp),
                        color = scheme.primary,
                        trackColor = scheme.surfaceContainerHighest,
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Text(
                    text = preview.ifBlank { satellitePlaceholderR24(lane) },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                    color = if (preview.isBlank()) scheme.onSurfaceVariant else scheme.onSurface,
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 11.dp, end = 11.dp, top = 8.dp, bottom = 10.dp),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(18.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainerHigh))),
                )
            }
        }
    }
}

/* ------------------------- STACK TRIPTYCH ------------------------- */

@Stable
private class R24SyncScroll {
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
private fun StackTriptychR24(
    lanes: List<LaneUi>,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    syncScroll: Boolean,
    callbacks: VariantCallbacks,
    onOpenLens: (ProviderId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shared = remember { R24SyncScroll() }
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        lanes.forEachIndexed { index, lane ->
            StackPaneR24(
                lane = lane,
                index = index,
                blindMode = blindMode,
                labels = labels,
                highlightQuery = highlightQuery,
                fontScale = fontScale,
                syncScroll = syncScroll,
                shared = shared,
                callbacks = callbacks,
                onOpenLens = { onOpenLens(lane.provider) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun StackPaneR24(
    lane: LaneUi,
    index: Int,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    syncScroll: Boolean,
    shared: R24SyncScroll,
    callbacks: VariantCallbacks,
    onOpenLens: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val letter = labels[lane.provider] ?: "?"

    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = "Open ${BlindLabeler.displayName(lane.provider, blindMode, labels)} full width",
                        onClick = onOpenLens,
                    )
                    .padding(start = 8.dp, end = 6.dp, top = 9.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(scheme.tertiaryContainer), contentAlignment = Alignment.Center) {
                        Text(letter, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp), color = scheme.onTertiaryContainer)
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 14.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(5.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = BlindLabeler.displayName(lane.provider, blindMode, labels),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = satelliteStatusR24(lane),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 8.5.sp, letterSpacing = 0.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp).height(6.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            if (syncScroll) {
                val scrollable = rememberScrollableState { delta -> shared.consume(delta) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clipToBounds()
                        .scrollable(state = scrollable, orientation = Orientation.Vertical)
                        .onSizeChanged { shared.viewportHeight = it.height },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { shared.setContentHeight(index, it.height) }
                            .graphicsLayer { translationY = -shared.offset.coerceIn(0f, shared.columnMax(index)) }
                            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 20.dp),
                    ) {
                        LaneAnswerR24(lane = lane, callbacks = callbacks, compact = true, highlightQuery = highlightQuery, fontScale = fontScale)
                    }
                }
            } else {
                val ownScroll = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(ownScroll)
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 20.dp),
                ) {
                    LaneAnswerR24(lane = lane, callbacks = callbacks, compact = true, highlightQuery = highlightQuery, fontScale = fontScale)
                }
            }
        }
    }
}

/* ------------------------- FOCUS LENS ------------------------- */

@Composable
private fun FocusLensR24(
    lanes: List<LaneUi>,
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    immersive: Boolean,
    callbacks: VariantCallbacks,
    onToggleImmersive: () -> Unit,
    onSwitch: (ProviderId) -> Unit,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val fx = callbacks.fx
    val scrollState = rememberScrollState()
    val idx = lanes.indexOfFirst { it.provider == lane.provider }.coerceAtLeast(0)
    val nextProvider = lanes.getOrNull((idx + 1) % lanes.size.coerceAtLeast(1))?.provider
    val demo = isDemoLane(lane)
    val letter = labels[lane.provider] ?: "?"

    Surface(modifier = modifier, shape = RoundedCornerShape(28.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().height(62.dp).padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(scheme.tertiaryContainer), contentAlignment = Alignment.Center) {
                        Text(letter, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = scheme.onTertiaryContainer)
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 22.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = BlindLabeler.displayName(lane.provider, blindMode, labels),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (demo) (if (lane.isActive) "Demo · streaming sample" else "Demo · offline sample") else heroStatusR24(lane, false, blindMode),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 10.5.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    StudioIconAction(onClick = { callbacks.onStopLane(lane.provider) }, contentDescription = "Stop ${lane.provider.displayName}", modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    }
                } else if (lane.text.isNotBlank()) {
                    StudioIconAction(onClick = { callbacks.onCopy(lane.text) }, contentDescription = "Copy answer", modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
                StudioIconAction(
                    onClick = onToggleImmersive,
                    contentDescription = if (immersive) "Exit immersive reading" else "Immersive reading",
                    modifier = Modifier.size(36.dp),
                    active = immersive,
                    activeColor = scheme.primary,
                ) {
                    Icon(
                        Icons.Outlined.ExpandMore,
                        contentDescription = if (immersive) "Exit immersive reading" else "Immersive reading",
                        tint = if (immersive) scheme.primary else scheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
                StudioIconAction(onClick = onCollapse, contentDescription = "Back to all three", modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Back to all three", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp).height(7.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(scrollState).padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                LaneAnswerR24(lane = lane, callbacks = callbacks, compact = false, highlightQuery = highlightQuery, fontScale = fontScale)
                if (lane.text.isNotBlank() && !lane.isActive) {
                    Spacer(Modifier.height(10.dp))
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
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!lane.isActive) {
                        Button(
                            onClick = { callbacks.onRetryLane(lane.provider) },
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.heightIn(min = 44.dp),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Regenerate", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (nextProvider != null) {
                        TextButton(onClick = { onSwitch(nextProvider) }, modifier = Modifier.heightIn(min = 44.dp)) {
                            Text("Next: ${BlindLabeler.displayName(nextProvider, blindMode, labels)}", style = MaterialTheme.typography.labelLarge)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp).padding(start = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------- ANSWER BODY ------------------------- */

@Composable
private fun LaneAnswerR24(
    lane: LaneUi,
    callbacks: VariantCallbacks,
    compact: Boolean,
    highlightQuery: String,
    fontScale: Float,
) {
    val scheme = MaterialTheme.colorScheme
    val bodySize = if (compact) 12.sp else 15.sp
    val bodyLine = if (compact) 17.sp else 22.sp
    val bodyStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = bodySize, lineHeight = bodyLine)
    when {
        lane.excluded && lane.status == LaneStatus.IDLE -> Text(
            text = "Not asked this turn.",
            style = bodyStyle,
            color = scheme.onSurfaceVariant,
        )
        lane.status == LaneStatus.ERROR -> {
            Column {
                Text(
                    text = lane.errorMessage?.takeIf { it.isNotBlank() } ?: "No response from ${lane.provider.displayName}.",
                    style = bodyStyle,
                    color = scheme.error,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { callbacks.onRetryLane(lane.provider) },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) { Text("Retry", style = MaterialTheme.typography.labelLarge) }
                    TextButton(
                        onClick = callbacks.onOpenConnect,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) { Text("Accounts", style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
        lane.text.isBlank() -> when {
            lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> Text(
                text = if (isDemoLane(lane)) "Demo · streaming sample…" else if (lane.status == LaneStatus.CONNECTING) "Connecting…" else "Waiting for first token…",
                style = bodyStyle,
                color = scheme.onSurfaceVariant,
            )
            !lane.connected -> {
                Column {
                    Text("Account not connected.", style = bodyStyle, color = scheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = callbacks.onOpenConnect,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) { Text("Connect", style = MaterialTheme.typography.labelLarge) }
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

/* ------------------------- HELPERS ------------------------- */

private fun heroStatusR24(lane: LaneUi, demo: Boolean, blindMode: Boolean): String = buildString {
    if (!blindMode) {
        val model = friendlyModel(lane.modelId)
        if (model.isNotBlank()) {
            append(model)
            append(" · ")
        }
    }
    when {
        demo && lane.status == LaneStatus.DONE -> append("Demo sample")
        demo && lane.isActive -> append("Demo live · ").append(formatSeconds(lane.elapsedMs))
        lane.status == LaneStatus.IDLE -> append(if (lane.excluded) "Skipped" else if (lane.connected) "Ready" else "Offline")
        lane.status == LaneStatus.CONNECTING -> append("Connecting")
        lane.status == LaneStatus.STREAMING -> {
            append("Streaming · ").append(formatSeconds(lane.elapsedMs))
            if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tok")
        }
        lane.status == LaneStatus.DONE -> {
            append(formatSeconds(lane.elapsedMs))
            if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tok")
        }
        lane.status == LaneStatus.ERROR -> append("Failed")
        else -> append("Stopped")
    }
}

private fun satelliteStatusR24(lane: LaneUi): String = when {
    lane.status == LaneStatus.ERROR -> "Failed"
    lane.isActive -> if (lane.wordCount > 0) "${lane.wordCount} words · live" else "Streaming"
    lane.excluded && lane.status == LaneStatus.IDLE -> "Skipped"
    lane.text.isBlank() -> if (!lane.connected) "Offline" else "Ready"
    lane.status == LaneStatus.CANCELLED -> "Stopped"
    else -> "${lane.wordCount} words · ${formatSeconds(lane.elapsedMs)}"
}

private fun satellitePlaceholderR24(lane: LaneUi): String = when {
    lane.excluded && lane.status == LaneStatus.IDLE -> "Skipped this turn."
    lane.status == LaneStatus.ERROR -> "Failed — open to retry."
    lane.isActive -> if (isDemoLane(lane)) "Demo · streaming sample…" else "Streaming…"
    !lane.connected -> "Not connected."
    lane.status == LaneStatus.CANCELLED -> "Stopped."
    else -> "No answer yet."
}

/** Plain-text preview for satellite panes: strips headings, bold, backticks, and link markup. */
private fun stripMarkdownPreview(markdown: String): String {
    var s = markdown.replace("\r\n", "\n")
    s = s.replace(Regex("```[\\s\\S]*?```"), " ")
    s = s.replace(Regex("!?\\[([^\\]]*)\\]\\([^)]*\\)"), "$1")
    s = s.replace(Regex("`([^`]*)`"), "$1")
    s = s.replace("**", "").replace("__", "").replace("*", "").replace("`", "")
    s = s.replace(Regex("(?m)^\\s{0,3}#{1,6}\\s*"), "")
    s = s.replace(Regex("(?m)^\\s*>\\s?"), "")
    s = s.replace(Regex("(?m)^\\s*[-*•]\\s+"), "")
    s = s.replace(Regex("(?m)^\\s*\\d+\\.\\s+"), "")
    s = s.replace("|", " ")
    s = s.replace(Regex("\\s+"), " ").trim()
    return s
}
