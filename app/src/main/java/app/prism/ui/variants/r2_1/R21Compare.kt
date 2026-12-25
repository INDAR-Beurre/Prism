@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_1

import androidx.activity.compose.BackHandler

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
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
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Terminal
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.features.BlindLabeler
import app.prism.core.features.PromptPresets
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.ui.glass.GlassPill
import app.prism.ui.glass.MarkdownText
import app.prism.ui.glass.ProviderMark
import app.prism.ui.production.CompactMarkdown
import app.prism.ui.studio.GlassComposer
import app.prism.ui.studio.GlassSearchBar
import app.prism.ui.studio.PresetChipRow
import app.prism.ui.studio.GlassTopBar
import app.prism.ui.studio.InsightsStrip
import app.prism.ui.studio.LaneActionRow
import app.prism.ui.studio.RoundStatsCard
import app.prism.ui.studio.StudioEmptyHero
import app.prism.ui.studio.StudioIconAction
import app.prism.ui.variant.TurnData
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.fontScaleMultiplier
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

/**
 * Shared scroll holder for the three-column triptych. One logical offset drives all three
 * columns when sync-scroll is on; each column clamps its own visual translation to its own max.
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
internal fun GlassScope.CompareR21(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val features = data.features
    val scheme = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    var focusedName by rememberSaveable { mutableStateOf("") }
    val focused: ProviderId? = focusedName
        .takeIf { it.isNotBlank() }
        ?.let { runCatching { ProviderId.valueOf(it) }.getOrNull() }
    var viewingTurnId by rememberSaveable { mutableStateOf("") }
    val viewingPrior: TurnData? = data.turns.firstOrNull { it.id == viewingTurnId }
    val activePrompt = viewingPrior?.prompt ?: data.prompt
    val activeLanes = viewingPrior?.lanes ?: data.lanes
    var promptExpanded by remember { mutableStateOf(false) }
    var immersive by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var presetsOpen by remember { mutableStateOf(false) }
    var fontMenuOpen by remember { mutableStateOf(false) }
    val fontScale = fontScaleMultiplier(features.fontScaleIndex)
    val isBlind = features.blindMode
    val labels = remember(viewingPrior?.id, features.blindLabels) {
        if (viewingPrior != null) BlindLabeler.assign(viewingPrior.id.hashCode().toLong()) else features.blindLabels
    }
    val sharedScroll = remember(activeLanes.size) { TriptychScrollState() }

    LaunchedEffect(data.prompt) { viewingTurnId = ""; fx.onSelectTurn("") }
    LaunchedEffect(activePrompt) { sharedScroll.offset = 0f }
    LaunchedEffect(focusedName, viewingTurnId) {
        if (focusedName.isBlank()) immersive = false
    }

    val usableTargets = ProviderId.entries.filter { p ->
        p in data.enabledProviders &&
            (data.demoMode || data.connections.firstOrNull { it.provider == p }?.isConnected == true)
    }
    val readyLabel = when (usableTargets.size) {
        0 -> "No models ready"
        1 -> "1 model ready"
        else -> "${usableTargets.size} models ready"
    }
    val streamingCount = activeLanes.count { it.isActive }
    val doneCount = activeLanes.count { it.status == LaneStatus.DONE }
    val subtitle = when {
        streamingCount > 0 -> "$streamingCount streaming · $doneCount done"
        isBlind -> "Blind A/B/C · $readyLabel"
        data.demoMode -> "Demo · $readyLabel"
        else -> readyLabel
    }
    val composerHint = when (usableTargets.size) {
        3 -> "Ask all three…"
        2 -> "Ask selected two…"
        1 -> "Ask ${usableTargets[0].displayName}…"
        else -> "Select models in Accounts…"
    }
    val hasAnyAnswer = activeLanes.any { it.text.isNotBlank() || it.isActive || it.errorMessage != null }
    val showEmpty = !hasAnyAnswer && activePrompt.isBlank()
    val targetLane = focused?.let { p -> activeLanes.firstOrNull { it.provider == p } }
    val inImmersive = immersive && !showEmpty && focused != null && targetLane != null

    LaunchedEffect(showEmpty, targetLane?.provider) {
        if (showEmpty || targetLane == null) immersive = false
    }
    BackHandler(enabled = inImmersive || focused != null) {
        if (inImmersive) immersive = false else focusedName = ""
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (!inImmersive) {
                GlassTopBar(
                    title = "Prism",
                    subtitle = subtitle,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    actions = {
                        StudioIconAction(
                            onClick = fx.onToggleBlind,
                            contentDescription = if (isBlind) "Reveal model names" else "Blind mode",
                            active = isBlind,
                            activeColor = scheme.primary,
                            tint = scheme.onPrimaryContainer,
                        ) {
                            Text(
                                text = if (isBlind) "A/B/C" else "ABC",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = plex,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (isBlind) scheme.primary else scheme.onPrimaryContainer,
                            )
                        }
                        StudioIconAction(
                            onClick = fx.onOpenJudge,
                            contentDescription = "Judge and synthesize",
                            tint = scheme.onPrimaryContainer,
                        ) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = "Judge and synthesize",
                                tint = scheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        StudioIconAction(
                            onClick = fx.onToggleSearch,
                            contentDescription = "Find in answers",
                            active = features.searchOpen,
                            tint = scheme.onPrimaryContainer,
                            activeColor = scheme.primary,
                        ) {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = "Find in answers",
                                tint = if (features.searchOpen) scheme.primary else scheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Box {
                            StudioIconAction(
                                onClick = { fontMenuOpen = true },
                                contentDescription = "Reading text size: ${listOf("Small", "Default", "Large", "Extra large")[features.fontScaleIndex.coerceIn(0, 3)]}",
                                active = features.fontScaleIndex != 1,
                                tint = scheme.onPrimaryContainer,
                                activeColor = scheme.primary,
                            ) {
                                Text(
                                    text = "Aa",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = plex,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = if (features.fontScaleIndex != 1) scheme.primary else scheme.onPrimaryContainer,
                                )
                            }
                            DropdownMenu(expanded = fontMenuOpen, onDismissRequest = { fontMenuOpen = false }) {
                                listOf("Small", "Default", "Large", "Extra large").forEachIndexed { idx, label ->
                                    DropdownMenuItem(
                                        text = { Text(if (idx == features.fontScaleIndex) "$label ✓" else label) },
                                        onClick = { fontMenuOpen = false; fx.onFontScaleChange(idx) },
                                    )
                                }
                            }
                        }
                        Box {
                            StudioIconAction(
                                onClick = { menuOpen = true },
                                contentDescription = "More actions",
                                tint = scheme.onPrimaryContainer,
                            ) {
                                Icon(
                                    Icons.Filled.MoreVert,
                                    contentDescription = "More actions",
                                    tint = scheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(
                                    text = { Text("History") },
                                    onClick = {
                                        menuOpen = false
                                        fx.onToggleHistory()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Outlined.BookmarkBorder,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Accounts") },
                                    onClick = {
                                        menuOpen = false
                                        callbacks.onOpenConnect()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Outlined.Person,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    onClick = {
                                        menuOpen = false
                                        callbacks.onOpenSettings()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.Settings,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(if (features.hapticsEnabled) "Haptics: on" else "Haptics: off") },
                                    onClick = {
                                        menuOpen = false
                                        fx.onToggleHaptics()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.Tune,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Export .md") },
                                    onClick = {
                                        menuOpen = false
                                        fx.onExportFile()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Outlined.Terminal,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                )
                            }
                        }
                    },
                )

                if (!showEmpty) AuroraPromptCard(
                    title = if (viewingPrior != null) "Earlier turn" else data.conversationTitle,
                    prompt = activePrompt,
                    expanded = promptExpanded,
                    onToggle = { promptExpanded = !promptExpanded },
                    onEdit = { fx.onToggleEditPrompt() },
                    turns = data.turns,
                    viewingTurnId = viewingTurnId,
                    onSelectTurn = { viewingTurnId = it; fx.onSelectTurn(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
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
            }

            when {
                showEmpty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp),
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
                }

                focused != null && targetLane != null -> {
                    FocusLensR21(
                        lanes = activeLanes,
                        lane = targetLane,
                        blindMode = isBlind,
                        labels = labels,
                        highlightQuery = features.searchQuery,
                        fontScale = fontScale,
                        speaking = features.speakingProvider == targetLane.provider,
                        immersive = inImmersive,
                        callbacks = callbacks,
                        onToggleImmersive = { immersive = !immersive },
                        onSwitch = { p -> focusedName = p.name },
                        onCollapse = {
                            focusedName = ""
                            immersive = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .then(
                                if (inImmersive) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                else Modifier,
                            ),
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (features.statsExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 172.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                RoundStatsCard(
                                    lanes = activeLanes,
                                    blindMode = isBlind,
                                    labels = labels,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            activeLanes.forEachIndexed { index, lane ->
                                AuroraPane(
                                    lane = lane,
                                    index = index,
                                    syncScroll = features.syncScroll,
                                    sharedScroll = sharedScroll,
                                    blindMode = isBlind,
                                    labels = labels,
                                    highlightQuery = features.searchQuery,
                                    fontScale = fontScale,
                                    speaking = features.speakingProvider == lane.provider,
                                    callbacks = callbacks,
                                    onOpenLens = { focusedName = lane.provider.name },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AuroraActionChip(label = "Stats", active = features.statsExpanded, onClick = fx.onToggleStats, icon = Icons.Filled.ViewColumn)
                            AuroraActionChip(label = "Insights", active = features.insightsOpen, onClick = fx.onToggleInsights, icon = Icons.Filled.AutoAwesome)
                            AuroraActionChip(label = "Sync scroll", active = features.syncScroll, onClick = fx.onToggleSyncScroll, icon = Icons.Outlined.SwapHoriz)
                            val presetLabel = PromptPresets.all.firstOrNull { it.id == features.promptPreset }?.label ?: "Balanced"
                            AuroraActionChip(label = "Style: $presetLabel", active = presetsOpen, onClick = { presetsOpen = !presetsOpen }, icon = Icons.Filled.Tune)
                            AuroraActionChip(label = "Share all", active = false, onClick = { fx.onShare(null) }, icon = Icons.Outlined.Share)
                            AuroraActionChip(label = "Export .md", active = false, onClick = fx.onExportFile, icon = Icons.Outlined.Terminal)
                        }
                    }
                }
            }

            if (!inImmersive) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                        .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val selectedTab = when (focused) {
                        null -> 0
                        ProviderId.CHATGPT -> 1
                        ProviderId.CLAUDE -> 2
                        ProviderId.GEMINI -> 3
                        ProviderId.DEEPSEEK -> 4
                    }
                    if (!showEmpty) AuroraLensBar(
                        selectedTab = selectedTab,
                        blindMode = isBlind,
                        labels = labels,
                        onSelect = { index ->
                            if (features.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            focusedName = when (index) {
                                0 -> ""
                                1 -> ProviderId.CHATGPT.name
                                2 -> ProviderId.CLAUDE.name
                                else -> ProviderId.GEMINI.name
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (presetsOpen) {
                        PresetChipRow(
                            selected = features.promptPreset,
                            onSelect = { fx.onSelectPreset(it) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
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
                        showPresets = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (inImmersive) {
            GlassPill(
                onClick = { immersive = false },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 14.dp),
                height = 44.dp,
                tintAlpha = 0.66f,
                contentPadding = PaddingValues(horizontal = 18.dp),
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Exit distraction-free",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}

@Composable
private fun AuroraPromptCard(
    title: String,
    prompt: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    turns: List<TurnData>,
    viewingTurnId: String,
    onSelectTurn: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(22.dp),
        color = scheme.surfaceContainer,
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(scheme.primaryContainer.copy(alpha = 0.28f), Color.Transparent),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.Top) {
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
                        if (title.isNotBlank() && (prompt.isBlank() || !prompt.startsWith(title.take(18)))) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(3.dp))
                        }
                        Text(
                            text = prompt.ifBlank { "Ask all three the same question." },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 22.sp,
                            ),
                            color = if (prompt.isBlank()) scheme.onSurfaceVariant else scheme.onSurface,
                            maxLines = if (expanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (prompt.isNotBlank()) {
                        StudioIconAction(
                            onClick = onEdit,
                            contentDescription = "Edit prompt and fork",
                            tint = scheme.onSurfaceVariant,
                        ) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Edit prompt and fork",
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                                onClickLabel = if (expanded) "Collapse question" else "Expand question",
                                onClick = onToggle,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (expanded) "Collapse question" else "Expand question",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                if (turns.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        turns.forEachIndexed { index, turn ->
                            val selected = viewingTurnId == turn.id
                            TurnChipR21(
                                label = "Turn ${index + 1}",
                                selected = selected,
                                onClick = { onSelectTurn(if (selected) "" else turn.id) },
                            )
                        }
                        TurnChipR21(
                            label = "Latest",
                            selected = viewingTurnId.isBlank(),
                            onClick = { onSelectTurn("") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuroraPane(
    lane: LaneUi,
    index: Int,
    syncScroll: Boolean,
    sharedScroll: TriptychScrollState,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    callbacks: VariantCallbacks,
    onOpenLens: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val fx = callbacks.fx
    val demo = isDemoLaneR21(lane)
    val letter = labels[lane.provider] ?: "?"
    val localScroll = rememberScrollState()
    val syncScrollable = rememberScrollableState { delta -> sharedScroll.consume(delta) }

    Surface(modifier = modifier, shape = RoundedCornerShape(22.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = "Open ${BlindLabeler.displayName(lane.provider, blindMode, labels)} full width",
                        onClick = onOpenLens,
                    )
                    .padding(start = 8.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(scheme.tertiaryContainer)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                                onClickLabel = "Reveal model names",
                                onClick = fx.onRevealBlind,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            ),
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
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = paneStatusR21(lane, demo, blindMode),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = plex,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.sp,
                        ),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val meta = paneMetaLine(lane, demo, blindMode)
                    if (meta.isNotBlank()) {
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = plex,
                                fontSize = 10.sp,
                                letterSpacing = 0.sp,
                            ),
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                when {
                    lane.isActive -> Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(scheme.primary)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                                onClickLabel = "Stop ${BlindLabeler.displayName(lane.provider, blindMode, labels)}",
                                onClick = { callbacks.onStopLane(lane.provider) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Stop,
                            contentDescription = "Stop",
                            tint = scheme.onPrimary,
                            modifier = Modifier.size(13.dp),
                        )
                    }

                    lane.text.isNotBlank() -> Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                                onClickLabel = "Copy answer",
                                onClick = { callbacks.onCopy(lane.text) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.ContentCopy,
                            contentDescription = "Copy answer",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(8.dp), contentAlignment = Alignment.Center) {
                if (lane.isActive) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .height(7.dp),
                        color = scheme.primary,
                        trackColor = scheme.surfaceContainerHighest,
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clipToBounds(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (syncScroll) {
                                Modifier
                                    .scrollable(state = syncScrollable, orientation = Orientation.Vertical)
                                    .onSizeChanged { sharedScroll.viewportHeight = it.height }
                            } else {
                                Modifier.verticalScroll(localScroll)
                            },
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (syncScroll) {
                                    Modifier
                                        .onSizeChanged { sharedScroll.setContentHeight(index, it.height) }
                                        .graphicsLayer {
                                            translationY = -sharedScroll.offset.coerceIn(0f, sharedScroll.columnMax(index))
                                        }
                                } else {
                                    Modifier
                                },
                            )
                            .padding(start = 8.dp, end = 6.dp, top = 8.dp, bottom = 22.dp),
                    ) {
                        LaneAnswerBody(
                            lane = lane,
                            providerLabel = BlindLabeler.displayName(lane.provider, blindMode, labels),
                            callbacks = callbacks,
                            compact = true,
                            highlightQuery = highlightQuery,
                            fontScale = fontScale,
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
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        if (lane.status == LaneStatus.CANCELLED) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                Text(
                                    "Stopped",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.width(6.dp))
                                TextButton(
                                    onClick = { callbacks.onRetryLane(lane.provider) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    modifier = Modifier.heightIn(min = 36.dp),
                                ) {
                                    Text("Retry", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                Canvas(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(4.dp)
                        .padding(vertical = 10.dp),
                ) {
                    val max = if (syncScroll) sharedScroll.columnMax(index) else localScroll.maxValue.toFloat()
                    if (max > 0f) {
                        val cur = if (syncScroll) sharedScroll.offset.coerceIn(0f, max) else localScroll.value.toFloat()
                        val frac = (cur / max).coerceIn(0f, 1f)
                        val thumbHeight = size.height * 0.16f
                        val y = (size.height - thumbHeight) * frac
                        drawRoundRect(
                            color = scheme.primary.copy(alpha = 0.20f),
                            topLeft = Offset(0f, y),
                            size = Size(size.width, thumbHeight),
                            cornerRadius = CornerRadius(size.width / 2f),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(18.dp)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainer)),
                        ),
                )
            }
        }
    }
}

@Composable
private fun FocusLensR21(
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
    val scrollState = rememberScrollState()
    val idx = lanes.indexOfFirst { it.provider == lane.provider }.coerceAtLeast(0)
    val nextProvider = lanes.getOrNull((idx + 1) % lanes.size.coerceAtLeast(1))?.provider
    val demo = isDemoLaneR21(lane)

    Surface(modifier = modifier, shape = RoundedCornerShape(22.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(start = 16.dp, end = 6.dp),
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
                                onClick = callbacks.fx.onRevealBlind,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = labels[lane.provider] ?: "?",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onTertiaryContainer,
                        )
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
                        text = if (demo) {
                            if (lane.isActive) "Demo · streaming sample" else "Demo · offline sample"
                        } else {
                            lensStatusR21(lane, blindMode)
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 10.5.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(scheme.primary)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                                onClickLabel = "Stop ${BlindLabeler.displayName(lane.provider, blindMode, labels)}",
                                onClick = { callbacks.onStopLane(lane.provider) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Stop,
                            contentDescription = "Stop",
                            tint = scheme.onPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                } else if (lane.text.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(scheme.surfaceContainerHighest)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                                onClickLabel = "Copy answer",
                                onClick = { callbacks.onCopy(lane.text) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.ContentCopy,
                            contentDescription = "Copy answer",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                StudioIconAction(
                    onClick = onToggleImmersive,
                    contentDescription = if (immersive) "Exit distraction-free reading" else "Distraction-free reading",
                    active = immersive,
                    activeColor = scheme.primary,
                    tint = scheme.onSurfaceVariant,
                ) {
                    Icon(
                        Icons.Filled.ViewAgenda,
                        contentDescription = if (immersive) "Exit distraction-free reading" else "Distraction-free reading",
                        tint = if (immersive) scheme.primary else scheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp),
                    )
                }
                StudioIconAction(
                    onClick = onCollapse,
                    contentDescription = "Back to all three",
                    tint = scheme.onSurfaceVariant,
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Back to all three",
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(8.dp), contentAlignment = Alignment.Center) {
                if (lane.isActive) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(7.dp),
                        color = scheme.primary,
                        trackColor = scheme.surfaceContainerHighest,
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                LaneAnswerBody(
                    lane = lane,
                    providerLabel = BlindLabeler.displayName(lane.provider, blindMode, labels),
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
                        compact = false,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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
                        TextButton(
                            onClick = { onSwitch(nextProvider) },
                            modifier = Modifier.heightIn(min = 44.dp),
                        ) {
                            Text(
                                "Next: ${BlindLabeler.displayName(nextProvider, blindMode, labels)}",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(start = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LaneAnswerBody(
    lane: LaneUi,
    providerLabel: String,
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
    when {
        lane.excluded && lane.status == LaneStatus.IDLE -> Text(
            "Not asked this turn.",
            style = bodyStyle.copy(fontSize = if (compact) 12.sp else 15.sp),
            color = scheme.onSurfaceVariant,
        )

        lane.status == LaneStatus.ERROR -> {
            Column {
                Text(
                    lane.errorMessage?.takeIf { it.isNotBlank() } ?: "No response from $providerLabel.",
                    style = bodyStyle.copy(fontSize = if (compact) 12.sp else 15.sp),
                    color = scheme.error,
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { callbacks.onRetryLane(lane.provider) },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) {
                        Text("Retry", style = MaterialTheme.typography.labelLarge)
                    }
                    TextButton(
                        onClick = callbacks.onOpenConnect,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) {
                        Text("Accounts", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        lane.text.isBlank() -> when {
            lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> Text(
                if (isDemoLaneR21(lane)) {
                    "Demo · streaming sample…"
                } else if (lane.status == LaneStatus.CONNECTING) {
                    "Connecting…"
                } else {
                    "Waiting for first token…"
                },
                style = bodyStyle,
                color = scheme.onSurfaceVariant,
            )

            !lane.connected -> Column {
                Text("Account not connected.", style = bodyStyle, color = scheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = callbacks.onOpenConnect,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 40.dp),
                ) {
                    Text("Connect", style = MaterialTheme.typography.labelLarge)
                }
            }

            lane.status == LaneStatus.CANCELLED -> Text(
                "Stopped.",
                style = bodyStyle,
                color = scheme.onSurfaceVariant,
            )

            else -> Text(
                "Ask below to compare.",
                style = bodyStyle,
                color = scheme.onSurfaceVariant,
            )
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
private fun GlassScope.AuroraLensBar(
    selectedTab: Int,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(48.dp).copy(strength = 110f) }
    val density = LocalDensity.current
    val fractionAnim by animateFloatAsState(
        targetValue = selectedTab.coerceIn(0, 3).toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 440f),
        label = "r21LensTabFraction",
    )
    val pillColor by animateColorAsState(
        targetValue = scheme.primary,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "r21LensPillColor",
    )
    val tabLabels = listOf("All") + ProviderId.entries.map { p ->
        if (blindMode) labels[p] ?: "?" else p.displayName
    }
    val tabDescriptions = listOf("Show all three answers") + ProviderId.entries.map { p ->
        "Focus ${BlindLabeler.displayName(p, blindMode, labels)}"
    }

    BoxWithConstraints(
        modifier = modifier
            .height(48.dp)
            .glass(
                cornerRadius = 24.dp,
                tint = scheme.primaryContainer.copy(alpha = 0.66f),
                appearance = appearance,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        val slotWidth = maxWidth / 4f
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        with(density) { (slotWidth * fractionAnim + 3.dp).toPx() }.toInt(),
                        0,
                    )
                }
                .width(slotWidth - 6.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(pillColor),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            tabLabels.forEachIndexed { index, label ->
                val isSelected = index == selectedTab
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) scheme.onPrimary else scheme.onPrimaryContainer,
                    animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                    label = "r21LensText$index",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Tab,
                            onClickLabel = tabDescriptions.getOrElse(index) { label },
                        ) { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
