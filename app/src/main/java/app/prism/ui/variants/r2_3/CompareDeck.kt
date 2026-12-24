@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_3

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material.icons.outlined.ViewList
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import app.prism.ui.studio.StudioEmptyHero
import app.prism.ui.studio.StudioIconAction
import app.prism.ui.variant.FeatureCallbacks
import app.prism.ui.variant.FeatureUiState
import app.prism.ui.variant.TurnData
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.fontScaleMultiplier
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

internal fun isDemoLane(lane: LaneUi): Boolean = lane.authLabel.contains("Demo", ignoreCase = true)

@Composable
internal fun GlassScope.CompareDeck(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val features = data.features
    val scheme = MaterialTheme.colorScheme
    val fontScale = fontScaleMultiplier(features.fontScaleIndex)
    val isBlind = features.blindMode
    val labels = features.blindLabels
    val haptics = LocalHapticFeedback.current

    var focusedIndex by rememberSaveable { mutableStateOf(-1) }
    var focusRequest by remember { mutableIntStateOf(0) }
    var immersive by rememberSaveable { mutableStateOf(false) }
    var viewingTurnId by rememberSaveable { mutableStateOf("") }
    var promptExpanded by rememberSaveable { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(pageCount = { 3 })
    LaunchedEffect(focusRequest) {
        if (focusedIndex >= 0 && pagerState.currentPage != focusedIndex) {
            pagerState.animateScrollToPage(focusedIndex)
        }
    }
    LaunchedEffect(data.prompt) { viewingTurnId = "" }

    val viewingPrior = data.turns.firstOrNull { it.id == viewingTurnId }
    val activePrompt = viewingPrior?.prompt ?: data.prompt
    val rawLanes = viewingPrior?.lanes ?: data.lanes
    val activeLanes: List<LaneUi> = ProviderId.entries.map { p ->
        val connection = data.connections.firstOrNull { it.provider == p }
        rawLanes.firstOrNull { it.provider == p } ?: LaneUi(
            provider = p,
            status = LaneStatus.IDLE,
            text = "",
            connected = connection?.isConnected == true,
            modelId = connection?.modelId ?: "",
        )
    }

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
    val showHero = !hasAnyAnswer && activePrompt.isBlank()
    val focusMode = focusedIndex >= 0
    val currentPage = pagerState.currentPage.coerceIn(0, 2)
    val subtitle = when {
        isBlind -> "Blind A/B/C · ${usableTargets.size} ready"
        data.demoMode -> "Demo mode · offline samples"
        else -> "${usableTargets.size} of 3 ready"
    }
    val focusManager = LocalFocusManager.current
    val syncState = remember(activeLanes.size) { TriptychScrollState() }

    fun tapHaptic() {
        if (features.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    fun openFocus(index: Int) {
        tapHaptic()
        focusedIndex = index
        focusRequest++
    }
    fun exitFocus() {
        focusedIndex = -1
        immersive = false
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
            if (!immersive) {
                GlassTopBar(
                    title = "Prism",
                    subtitle = subtitle,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    actions = {
                        StudioIconAction(
                            onClick = { tapHaptic(); fx.onToggleBlind() },
                            contentDescription = if (isBlind) "Reveal model names" else "Blind A/B/C mode",
                            active = isBlind,
                            tint = scheme.onPrimaryContainer,
                            activeColor = scheme.primary,
                        ) {
                            Text(
                                text = if (isBlind) "A/B/C" else "ABC",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = if (isBlind) scheme.primary else scheme.onPrimaryContainer,
                            )
                        }
                        StudioIconAction(onClick = fx.onOpenJudge, contentDescription = "Judge and synthesize", tint = scheme.onPrimaryContainer) {
                            Icon(Icons.Filled.Star, contentDescription = "Judge and synthesize", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                        }
                        StudioIconAction(
                            onClick = fx.onToggleSearch,
                            contentDescription = "Find in answers",
                            active = features.searchOpen,
                            tint = scheme.onPrimaryContainer,
                            activeColor = scheme.primary,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Find in answers",
                                tint = if (features.searchOpen) scheme.primary else scheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        StudioIconAction(
                            onClick = { fx.onFontScaleChange((features.fontScaleIndex + 1) % 4) },
                            contentDescription = "Text size",
                            tint = scheme.onPrimaryContainer,
                        ) {
                            Text(
                                text = "Aa",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = scheme.onPrimaryContainer,
                            )
                        }
                        StudioIconAction(onClick = fx.onToggleHistory, contentDescription = "History", tint = scheme.onPrimaryContainer) {
                            Icon(Icons.Outlined.BookmarkBorder, contentDescription = "History", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                        }
                        Box {
                            StudioIconAction(onClick = { menuOpen = true }, contentDescription = "More actions", tint = scheme.onPrimaryContainer) {
                                Icon(Icons.Filled.MoreVert, contentDescription = "More actions", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(
                                    text = { Text("Accounts") },
                                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { menuOpen = false; callbacks.onOpenConnect() },
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { menuOpen = false; callbacks.onOpenSettings() },
                                )
                                DropdownMenuItem(
                                    text = { Text("Share all") },
                                    leadingIcon = { Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { menuOpen = false; fx.onShare(null) },
                                )
                                DropdownMenuItem(
                                    text = { Text("Export .md") },
                                    leadingIcon = { Icon(Icons.Outlined.Terminal, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { menuOpen = false; fx.onExportFile() },
                                )
                                DropdownMenuItem(
                                    text = { Text(if (features.hapticsEnabled) "Haptics: on" else "Haptics: off") },
                                    leadingIcon = { Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { menuOpen = false; fx.onToggleHaptics() },
                                )
                                DropdownMenuItem(
                                    text = { Text("Prompt templates") },
                                    leadingIcon = { Icon(Icons.Outlined.ViewCarousel, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { menuOpen = false; fx.onToggleTemplates() },
                                )
                                DropdownMenuItem(
                                    text = { Text("New chat") },
                                    leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { menuOpen = false; fx.onOpenNewChat() },
                                )
                            }
                        }
                    },
                )

                PromptDeckCard(
                    title = if (viewingPrior != null) "Earlier turn" else data.conversationTitle,
                    prompt = activePrompt,
                    expanded = promptExpanded,
                    blindMode = isBlind,
                    onToggleExpand = { promptExpanded = !promptExpanded },
                    onEdit = fx.onToggleEditPrompt,
                    onRevealBlind = fx.onRevealBlind,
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
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    )
                }

                if (data.turns.isNotEmpty()) {
                    TurnChipsRow(
                        turns = data.turns,
                        viewingTurnId = viewingPrior?.id,
                        onSelect = { viewingTurnId = it },
                    )
                }

                PulseStrip(
                    lanes = activeLanes,
                    selectedIndex = if (focusMode) currentPage else -1,
                    blindMode = isBlind,
                    labels = labels,
                    onSelect = { index -> openFocus(index) },
                    onRevealBlind = fx.onRevealBlind,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                )
            }

            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val triptychHeight = (maxHeight - 8.dp).coerceAtLeast(360.dp)
                when {
                    showHero -> {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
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
                    !focusMode -> {
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (features.statsExpanded) {
                                RoundStatsCard(activeLanes, isBlind, labels, modifier = Modifier.padding(horizontal = 2.dp))
                            }
                            if (features.insightsOpen) {
                                InsightsStrip(activeLanes, isBlind, labels, modifier = Modifier.padding(horizontal = 2.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().height(triptychHeight).padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                activeLanes.forEachIndexed { index, lane ->
                                    TriptychPane(
                                        lane = lane,
                                        index = index,
                                        sync = features.syncScroll,
                                        syncState = syncState,
                                        blindMode = isBlind,
                                        labels = labels,
                                        highlightQuery = features.searchQuery,
                                        fontScale = fontScale,
                                        speaking = features.speakingProvider == lane.provider,
                                        callbacks = callbacks,
                                        onOpen = { openFocus(index) },
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                    )
                                }
                            }
                            DeckUtilityRow(features = features, fx = fx, modifier = Modifier.padding(horizontal = 2.dp))
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                    else -> {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            pageSpacing = 8.dp,
                        ) { page ->
                            val lane = activeLanes.getOrNull(page)
                            if (lane != null) {
                                FocusPage(
                                    lanes = activeLanes,
                                    lane = lane,
                                    page = page,
                                    blindMode = isBlind,
                                    labels = labels,
                                    highlightQuery = features.searchQuery,
                                    fontScale = fontScale,
                                    speaking = features.speakingProvider == lane.provider,
                                    statsExpanded = features.statsExpanded,
                                    insightsOpen = features.insightsOpen,
                                    immersive = immersive,
                                    features = features,
                                    fx = fx,
                                    callbacks = callbacks,
                                    onNext = { openFocus((page + 1) % activeLanes.size) },
                                    onImmersive = { immersive = true },
                                    onRevealBlind = fx.onRevealBlind,
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (!immersive) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                        .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LensSegmentedBar(
                        selectedTab = if (!focusMode) 0 else currentPage + 1,
                        blindMode = isBlind,
                        labels = labels,
                        onSelect = { tab ->
                            if (tab == 0) exitFocus() else openFocus((tab - 1).coerceIn(0, 2))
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

        if (immersive && focusMode) {
            GlassPill(
                onClick = { immersive = false },
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 14.dp),
                height = 48.dp,
                tintAlpha = 0.68f,
                contentPadding = PaddingValues(horizontal = 18.dp),
            ) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Exit immersive", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
private fun PromptDeckCard(
    title: String,
    prompt: String,
    expanded: Boolean,
    blindMode: Boolean,
    onToggleExpand: () -> Unit,
    onEdit: () -> Unit,
    onRevealBlind: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = scheme.surfaceContainer) {
        Row(
            modifier = Modifier.fillMaxWidth().animateContentSize().padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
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
                        onClick = onToggleExpand,
                    )
                    .padding(vertical = 2.dp),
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
            if (blindMode) {
                Surface(
                    color = scheme.secondaryContainer,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Button,
                            onClickLabel = "Reveal model names",
                            onClick = onRevealBlind,
                        ),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text("Reveal", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSecondaryContainer)
                    }
                }
            }
            if (prompt.isNotBlank()) {
                StudioIconAction(onClick = onEdit, contentDescription = "Edit prompt and fork", tint = scheme.onSurfaceVariant) {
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
private fun TurnChipsRow(
    turns: List<TurnData>,
    viewingTurnId: String?,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TurnChip(label = "Latest", selected = viewingTurnId == null) { onSelect("") }
        turns.forEachIndexed { index, turn ->
            TurnChip(label = "Turn ${index + 1}", selected = viewingTurnId == turn.id) {
                onSelect(if (viewingTurnId == turn.id) "" else turn.id)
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
            .height(28.dp)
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
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PulseStrip(
    lanes: List<LaneUi>,
    selectedIndex: Int,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    onSelect: (Int) -> Unit,
    onRevealBlind: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        lanes.forEachIndexed { index, lane ->
            val selected = selectedIndex == index
            val tileColor by animateColorAsState(
                targetValue = if (selected) scheme.primaryContainer else scheme.surfaceContainerLow,
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "pulseTile$index",
            )
            val contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface
            val subColor = if (selected) scheme.onPrimaryContainer.copy(alpha = 0.78f) else scheme.onSurfaceVariant
            Surface(
                color = tileColor,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = "Focus ${BlindLabeler.displayName(lane.provider, blindMode, labels)}",
                    ) { onSelect(index) },
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (blindMode) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(scheme.tertiaryContainer)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = LocalIndication.current,
                                        role = Role.Button,
                                        onClickLabel = "Reveal model names",
                                        onClick = onRevealBlind,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = labels[lane.provider] ?: "?",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = scheme.onTertiaryContainer,
                                )
                            }
                        } else {
                            ProviderMark(provider = lane.provider, size = 16.dp, color = lane.provider.brandColor)
                        }
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (blindMode) BlindLabeler.displayName(lane.provider, true, labels) else lane.provider.shortName,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (lane.isBest) {
                            Icon(Icons.Filled.Star, contentDescription = "Best", tint = scheme.primary, modifier = Modifier.size(12.dp))
                        }
                        if (lane.vote != 0) {
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = if (lane.vote > 0) Icons.Filled.ThumbUp else Icons.Filled.ThumbDown,
                                contentDescription = if (lane.vote > 0) "Upvoted" else "Downvoted",
                                tint = if (lane.vote > 0) scheme.primary else scheme.error,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = lanePulseStatus(lane),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.sp, letterSpacing = 0.sp),
                            color = if (lane.status == LaneStatus.ERROR) scheme.error else subColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (lane.isActive) {
                            LinearWavyProgressIndicator(
                                modifier = Modifier.width(22.dp).height(5.dp),
                                color = scheme.primary,
                                trackColor = scheme.surfaceContainerHighest,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassScope.LensSegmentedBar(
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
        label = "deckLensFraction",
    )
    val pillColor by animateColorAsState(
        targetValue = scheme.primary,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "deckLensPill",
    )
    val tabLabels = listOf("All") + ProviderId.entries.map { provider ->
        if (blindMode) (labels[provider] ?: "?") else provider.displayName
    }
    BoxWithConstraints(
        modifier = modifier.height(48.dp).glass(cornerRadius = 24.dp, tint = scheme.primaryContainer.copy(alpha = 0.66f), appearance = appearance),
        contentAlignment = Alignment.CenterStart,
    ) {
        val slotWidth = maxWidth / 4f
        Box(
            modifier = Modifier
                .offset { IntOffset(with(density) { (slotWidth * fractionAnim + 3.dp).toPx() }.toInt(), 0) }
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
                    label = "deckLensText$index",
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
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Stable
internal class TriptychScrollState {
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
    sync: Boolean,
    syncState: TriptychScrollState,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    callbacks: VariantCallbacks,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val fx = callbacks.fx
    val independent = rememberScrollState()
    val sharedScrollable = rememberScrollableState { delta -> syncState.consume(delta) }
    val letter = labels[lane.provider] ?: "?"

    Surface(modifier = modifier, shape = RoundedCornerShape(20.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = "Open ${BlindLabeler.displayName(lane.provider, blindMode, labels)} full width",
                        onClick = onOpen,
                    )
                    .padding(start = 8.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(
                        modifier = Modifier.size(22.dp).clip(CircleShape).background(scheme.tertiaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            color = scheme.onTertiaryContainer,
                        )
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 16.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(5.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (blindMode) BlindLabeler.displayName(lane.provider, true, labels) else lane.provider.shortName,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (lane.isBest) {
                            Spacer(Modifier.width(3.dp))
                            Icon(Icons.Filled.Star, contentDescription = "Best", tint = scheme.primary, modifier = Modifier.size(11.dp))
                        }
                    }
                    Text(
                        text = lanePulseStatus(lane),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.sp, letterSpacing = 0.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                when {
                    lane.isActive -> Box(
                        modifier = Modifier.size(30.dp).clip(CircleShape).clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Button,
                            onClickLabel = "Stop ${lane.provider.displayName}",
                            onClick = { callbacks.onStopLane(lane.provider) },
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    }
                    lane.text.isNotBlank() -> Box(
                        modifier = Modifier.size(30.dp).clip(CircleShape).clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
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
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 1.dp).height(6.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            } else {
                Spacer(Modifier.height(3.dp))
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Box(Modifier.fillMaxWidth().weight(1f)) {
                if (sync) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds()
                            .scrollable(sharedScrollable, Orientation.Vertical)
                            .onSizeChanged { syncState.viewportHeight = it.height },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onSizeChanged { syncState.setContentHeight(index, it.height) }
                                .graphicsLayer { translationY = -syncState.offset.coerceIn(0f, syncState.columnMax(index)) }
                                .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 24.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LaneAnswerContent(lane, callbacks, compact = true, highlightQuery = highlightQuery, fontScale = fontScale)
                                if (lane.text.isNotBlank() && !lane.isActive) {
                                    LaneActionRow(lane, blindMode, labels, speaking, callbacks, fx, compact = true)
                                }
                                RetryRowIfNeeded(lane, callbacks)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(20.dp)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainer))),
                        )
                    }
                    ScrollThumb(
                        progress = {
                            val max = syncState.columnMax(index)
                            if (max <= 0f) 0f else syncState.offset / max
                        },
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 1.dp, top = 4.dp, bottom = 4.dp),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(independent)
                            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LaneAnswerContent(lane, callbacks, compact = true, highlightQuery = highlightQuery, fontScale = fontScale)
                        if (lane.text.isNotBlank() && !lane.isActive) {
                            LaneActionRow(lane, blindMode, labels, speaking, callbacks, fx, compact = true)
                        }
                        RetryRowIfNeeded(lane, callbacks)
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(20.dp)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainer))),
                    )
                    ScrollThumb(
                        progress = {
                            val max = independent.maxValue
                            if (max <= 0) 0f else independent.value.toFloat() / max
                        },
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 1.dp, top = 4.dp, bottom = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusPage(
    lanes: List<LaneUi>,
    lane: LaneUi,
    page: Int,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    statsExpanded: Boolean,
    insightsOpen: Boolean,
    immersive: Boolean,
    features: FeatureUiState,
    fx: FeatureCallbacks,
    callbacks: VariantCallbacks,
    onNext: () -> Unit,
    onImmersive: () -> Unit,
    onRevealBlind: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val demo = isDemoLane(lane)
    val nextLane = lanes.getOrNull((page + 1) % lanes.size.coerceAtLeast(1))
    val letter = labels[lane.provider] ?: "?"

    Surface(modifier = modifier, shape = RoundedCornerShape(20.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().height(62.dp).padding(start = 14.dp, end = 4.dp),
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
                                onClick = onRevealBlind,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(letter, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = scheme.onTertiaryContainer)
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 22.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = BlindLabeler.displayName(lane.provider, blindMode, labels),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (lane.isBest) {
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.Star, contentDescription = "Best", tint = scheme.primary, modifier = Modifier.size(13.dp))
                        }
                    }
                    Text(
                        text = laneFocusStatus(lane, demo),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 10.5.sp, letterSpacing = 0.sp),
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
                        tint = scheme.onSurfaceVariant,
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    }
                    lane.text.isNotBlank() -> StudioIconAction(
                        onClick = { callbacks.onCopy(lane.text) },
                        contentDescription = "Copy answer",
                        modifier = Modifier.size(36.dp),
                        tint = scheme.onSurfaceVariant,
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
                StudioIconAction(
                    onClick = { callbacks.onRetryLane(lane.provider) },
                    contentDescription = "Regenerate ${lane.provider.displayName}",
                    modifier = Modifier.size(36.dp),
                    tint = scheme.onSurfaceVariant,
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Regenerate", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                }
                StudioIconAction(
                    onClick = onNext,
                    contentDescription = "Next model",
                    modifier = Modifier.size(36.dp),
                    tint = scheme.onSurfaceVariant,
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next model", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                }
                StudioIconAction(
                    onClick = onImmersive,
                    contentDescription = "Immersive reading",
                    modifier = Modifier.size(36.dp),
                    tint = scheme.onSurfaceVariant,
                ) {
                    Icon(Icons.Outlined.ViewList, contentDescription = "Immersive reading", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                }
            }
            Box(Modifier.fillMaxWidth().height(6.dp), contentAlignment = Alignment.Center) {
                if (lane.isActive) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(6.dp),
                        color = scheme.primary,
                        trackColor = scheme.surfaceContainerHighest,
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Box(Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = if (immersive) 84.dp else 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LaneAnswerContent(lane, callbacks, compact = false, highlightQuery = highlightQuery, fontScale = fontScale)
                    if (lane.text.isNotBlank() && !lane.isActive) {
                        LaneActionRow(lane, blindMode, labels, speaking, callbacks, fx, compact = false)
                    }
                    if (statsExpanded) {
                        RoundStatsCard(lanes, blindMode, labels)
                    }
                    if (insightsOpen) {
                        InsightsStrip(lanes, blindMode, labels)
                    }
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
                        if (nextLane != null) {
                            TextButton(onClick = onNext, modifier = Modifier.heightIn(min = 44.dp)) {
                                Text(
                                    text = "Next: ${BlindLabeler.displayName(nextLane.provider, blindMode, labels)}",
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
                    DeckUtilityRow(features = features, fx = fx)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainer))),
                )
                ScrollThumb(
                    progress = {
                        val max = scrollState.maxValue
                        if (max <= 0) 0f else scrollState.value.toFloat() / max
                    },
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 1.dp, top = 4.dp, bottom = 4.dp),
                )
            }
        }
    }
}

@Composable
internal fun DeckUtilityRow(
    features: FeatureUiState,
    fx: FeatureCallbacks,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = scheme.surfaceContainerLow) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UtilityCell(label = "Stats", icon = Icons.Outlined.Tune, active = features.statsExpanded, onClick = fx.onToggleStats, modifier = Modifier.weight(1f))
            UtilityCell(label = "Insights", icon = Icons.Filled.Psychology, active = features.insightsOpen, onClick = fx.onToggleInsights, modifier = Modifier.weight(1f))
            UtilityCell(label = "Sync", icon = Icons.Outlined.SwapHoriz, active = features.syncScroll, onClick = fx.onToggleSyncScroll, modifier = Modifier.weight(1f))
            UtilityCell(label = "Share all", icon = Icons.Outlined.Share, active = false, onClick = { fx.onShare(null) }, modifier = Modifier.weight(1f))
            UtilityCell(label = "Export .md", icon = Icons.Outlined.Terminal, active = false, onClick = fx.onExportFile, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun UtilityCell(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val contentColor = if (active) scheme.primary else scheme.onSurfaceVariant
    Column(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) scheme.primary.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Button,
                onClickLabel = label,
                onClick = onClick,
            )
            .padding(vertical = 5.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, letterSpacing = 0.sp),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun LaneAnswerContent(
    lane: LaneUi,
    callbacks: VariantCallbacks,
    compact: Boolean,
    highlightQuery: String,
    fontScale: Float,
) {
    val scheme = MaterialTheme.colorScheme
    val bodyStyle = if (compact) {
        MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp, lineHeight = 16.sp)
    } else {
        MaterialTheme.typography.bodyLarge
    }
    when {
        lane.excluded && lane.status == LaneStatus.IDLE -> Text(
            text = "Not asked this turn.",
            style = bodyStyle.copy(fontSize = if (compact) 11.5.sp else 15.sp),
            color = scheme.onSurfaceVariant,
        )
        lane.status == LaneStatus.ERROR -> Column {
            Text(
                text = lane.errorMessage?.takeIf { it.isNotBlank() } ?: "No response from ${lane.provider.displayName}.",
                style = bodyStyle.copy(fontSize = if (compact) 11.5.sp else 15.sp),
                color = scheme.error,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
        lane.text.isBlank() -> when {
            lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> Text(
                text = when {
                    isDemoLane(lane) -> "Demo · streaming sample…"
                    lane.status == LaneStatus.CONNECTING -> "Connecting…"
                    else -> "Waiting for first token…"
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
                ) { Text("Connect", style = MaterialTheme.typography.labelLarge) }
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
private fun RetryRowIfNeeded(lane: LaneUi, callbacks: VariantCallbacks) {
    if (lane.status == LaneStatus.CANCELLED) {
        val scheme = MaterialTheme.colorScheme
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
            Text("Stopped", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
            Spacer(Modifier.width(4.dp))
            TextButton(
                onClick = { callbacks.onRetryLane(lane.provider) },
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                modifier = Modifier.heightIn(min = 32.dp),
            ) {
                Text("Retry", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun ScrollThumb(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
) {
    BoxWithConstraints(modifier = modifier.width(4.dp).fillMaxHeight()) {
        val thumbHeight = (maxHeight * 0.26f).coerceAtLeast(24.dp)
        val density = LocalDensity.current
        val rangePx = with(density) { (maxHeight - thumbHeight).toPx() }
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(thumbHeight)
                .offset { IntOffset(0, (rangePx * progress().coerceIn(0f, 1f)).toInt()) }
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
    }
}

private fun lanePulseStatus(lane: LaneUi): String = when {
    lane.isActive -> if (lane.status == LaneStatus.CONNECTING) "Connecting…" else "Streaming…"
    lane.status == LaneStatus.DONE -> "Done · ${formatSeconds(lane.elapsedMs)}"
    lane.status == LaneStatus.ERROR -> "Failed"
    lane.status == LaneStatus.CANCELLED -> "Stopped"
    lane.excluded -> "Skipped"
    !lane.connected -> "Offline"
    else -> "Ready"
}

private fun laneFocusStatus(lane: LaneUi, demo: Boolean): String = buildString {
    append(friendlyModel(lane.modelId.ifBlank { "—" }))
    when (lane.status) {
        LaneStatus.IDLE -> when {
            !lane.connected -> append(" · offline")
            demo -> append(" · demo")
            else -> append(" · ready")
        }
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
