@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_5

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ViewColumn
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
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
import dev.supergooey.materialglass.components.GlassButtonGroup
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassSplitButton
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

@Composable
internal fun GlassScope.CompareR25(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val features = data.features
    val scheme = MaterialTheme.colorScheme
    val fontScale = fontScaleMultiplier(features.fontScaleIndex)
    val isBlind = features.blindMode
    val labels = features.blindLabels
    val focusManager = LocalFocusManager.current

    var focusedName by rememberSaveable { mutableStateOf("") }
    var immersive by rememberSaveable { mutableStateOf(false) }
    var columnsMode by rememberSaveable { mutableStateOf(false) }
    var promptExpanded by remember { mutableStateOf(false) }
    var overflowOpen by remember { mutableStateOf(false) }
    var viewingTurnId by rememberSaveable { mutableStateOf("") }
    val openStates = remember { mutableStateMapOf<ProviderId, Boolean>() }

    LaunchedEffect(data.prompt) { viewingTurnId = "" }

    val viewingPrior: TurnData? = data.turns.firstOrNull { it.id == viewingTurnId }
    val activePrompt = viewingPrior?.prompt ?: data.prompt
    val activeLanes = viewingPrior?.lanes ?: data.lanes
    val focusedProvider: ProviderId? = focusedName.takeIf { it.isNotBlank() }?.let {
        runCatching { ProviderId.valueOf(it) }.getOrNull()
    }
    val focusedLane: LaneUi? = focusedProvider?.let { p -> activeLanes.firstOrNull { it.provider == p } }
    val laneProviders = activeLanes.map { it.provider }

    LaunchedEffect(focusedProvider, laneProviders) {
        if (focusedProvider == null) {
            immersive = false
        } else if (laneProviders.none { it == focusedProvider }) {
            focusedName = ""
            immersive = false
        }
    }

    val lensIndex = when (focusedProvider) {
        null -> 0
        ProviderId.CHATGPT -> 1
        ProviderId.CLAUDE -> 2
        ProviderId.GEMINI -> 3
        ProviderId.DEEPSEEK -> 4
    }

    val usableTargets = ProviderId.entries.filter { p ->
        p in data.enabledProviders &&
            (data.demoMode || data.connections.firstOrNull { it.provider == p }?.isConnected == true)
    }
    val composerHint = when (usableTargets.size) {
        3 -> "Ask all three…"
        2 -> "Ask selected two…"
        1 -> "Ask ${if (isBlind) BlindLabeler.displayName(usableTargets[0], true, labels) else usableTargets[0].displayName}…"
        else -> "Select models in Accounts…"
    }
    val hasAnyAnswer = activeLanes.any { it.text.isNotBlank() || it.isActive || it.errorMessage != null }
    val showHero = activeLanes.isEmpty() || (!hasAnyAnswer && activePrompt.isBlank())

    val sendDraft: () -> Unit = {
        val q = features.draft.trim()
        if (q.isNotEmpty() || features.attachedImages.isNotEmpty()) {
            callbacks.onSend(q.ifEmpty { "Analyze the attached image(s)." })
            focusManager.clearFocus()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!immersive) {
            GlassTopBar(
                title = "Prism",
                subtitle = if (data.demoMode) "Demo · offline" else "${usableTargets.size} ready",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                actions = {
                    StudioIconAction(
                        onClick = fx.onToggleBlind,
                        contentDescription = if (isBlind) "Reveal model names" else "Blind mode",
                        modifier = Modifier.size(30.dp),
                        active = isBlind,
                        activeColor = scheme.primary,
                    ) {
                        Text(
                            text = "A/B/C",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 8.sp, fontWeight = FontWeight.Bold),
                            color = if (isBlind) scheme.primary else scheme.onPrimaryContainer,
                            maxLines = 1,
                        )
                    }
                    StudioIconAction(
                        onClick = fx.onOpenJudge,
                        contentDescription = "Judge and synthesize",
                        modifier = Modifier.size(30.dp),
                        tint = scheme.onPrimaryContainer,
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = "Judge and synthesize", tint = scheme.onPrimaryContainer, modifier = Modifier.size(15.dp))
                    }
                    StudioIconAction(
                        onClick = fx.onToggleSearch,
                        contentDescription = "Find in answers",
                        modifier = Modifier.size(30.dp),
                        active = features.searchOpen,
                        activeColor = scheme.primary,
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = "Find in answers", tint = if (features.searchOpen) scheme.primary else scheme.onPrimaryContainer, modifier = Modifier.size(15.dp))
                    }
                    StudioIconAction(
                        onClick = { fx.onFontScaleChange((features.fontScaleIndex + 1) % 4) },
                        contentDescription = "Change text size",
                        modifier = Modifier.size(30.dp),
                        tint = scheme.onPrimaryContainer,
                    ) {
                        Text(
                            text = "Aa",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                            color = scheme.onPrimaryContainer,
                        )
                    }
                    StudioIconAction(
                        onClick = fx.onToggleHistory,
                        contentDescription = "History",
                        modifier = Modifier.size(30.dp),
                        tint = scheme.onPrimaryContainer,
                    ) {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = "History", tint = scheme.onPrimaryContainer, modifier = Modifier.size(15.dp))
                    }
                    StudioIconAction(
                        onClick = callbacks.onOpenConnect,
                        contentDescription = "Accounts",
                        modifier = Modifier.size(30.dp),
                        tint = scheme.onPrimaryContainer,
                    ) {
                        Icon(Icons.Outlined.Person, contentDescription = "Accounts", tint = scheme.onPrimaryContainer, modifier = Modifier.size(15.dp))
                    }
                    StudioIconAction(
                        onClick = callbacks.onOpenSettings,
                        contentDescription = "Settings",
                        modifier = Modifier.size(30.dp),
                        tint = scheme.onPrimaryContainer,
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = scheme.onPrimaryContainer, modifier = Modifier.size(15.dp))
                    }
                    Box {
                        StudioIconAction(
                            onClick = { overflowOpen = true },
                            contentDescription = "More actions",
                            modifier = Modifier.size(30.dp),
                            tint = scheme.onPrimaryContainer,
                        ) {
                            Icon(Icons.Filled.MoreHoriz, contentDescription = "More actions", tint = scheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = overflowOpen, onDismissRequest = { overflowOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(if (isBlind) "Reveal names" else "Blind mode") },
                                onClick = {
                                    overflowOpen = false
                                    if (isBlind) fx.onRevealBlind() else fx.onToggleBlind()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(if (features.syncScroll) "Sync scroll: on" else "Sync scroll: off") },
                                onClick = { overflowOpen = false; fx.onToggleSyncScroll() },
                            )
                            DropdownMenuItem(
                                text = { Text(if (features.hapticsEnabled) "Haptics: on" else "Haptics: off") },
                                onClick = { overflowOpen = false; fx.onToggleHaptics() },
                            )
                            DropdownMenuItem(
                                text = { Text(if (features.statsExpanded) "Hide round stats" else "Round stats") },
                                onClick = { overflowOpen = false; fx.onToggleStats() },
                            )
                            DropdownMenuItem(
                                text = { Text(if (features.insightsOpen) "Hide insights" else "Insights") },
                                onClick = { overflowOpen = false; fx.onToggleInsights() },
                            )
                            DropdownMenuItem(
                                text = { Text("Share all") },
                                onClick = { overflowOpen = false; fx.onShare(null) },
                            )
                            DropdownMenuItem(
                                text = { Text("Export .md") },
                                onClick = { overflowOpen = false; fx.onExportFile() },
                            )
                            DropdownMenuItem(
                                text = { Text("New chat") },
                                onClick = { overflowOpen = false; fx.onOpenNewChat() },
                            )
                        }
                    }
                },
            )

            PromptRibbon(
                title = if (viewingPrior != null) "Earlier turn" else data.conversationTitle,
                prompt = activePrompt,
                expanded = promptExpanded,
                onToggleExpanded = { promptExpanded = !promptExpanded },
                onEdit = { fx.onToggleEditPrompt() },
                turns = data.turns,
                selectedTurnId = viewingTurnId,
                onSelectTurn = { viewingTurnId = it },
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

            if (focusedLane == null) {
                ViewModeRow(
                    columnsMode = columnsMode,
                    syncScroll = features.syncScroll,
                    blindMode = isBlind,
                    onColumnsChange = { columnsMode = it },
                    onToggleSync = fx.onToggleSyncScroll,
                    onRevealBlind = fx.onRevealBlind,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when {
                showHero -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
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

                focusedLane != null && immersive -> {
                    FocusedRibbon(
                        lanes = activeLanes,
                        lane = focusedLane,
                        blindMode = isBlind,
                        labels = labels,
                        highlightQuery = features.searchQuery,
                        fontScale = fontScale,
                        speaking = features.speakingProvider == focusedLane.provider,
                        immersive = true,
                        callbacks = callbacks,
                        onSwitch = { p -> focusedName = p.name },
                        onCollapse = { focusedName = ""; immersive = false },
                        onToggleImmersive = { immersive = false },
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                    Box(
                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 14.dp),
                    ) {
                        GlassPill(
                            onClick = { immersive = false },
                            height = 44.dp,
                            tintAlpha = 0.72f,
                            contentPadding = PaddingValues(horizontal = 18.dp),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Exit immersive", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                focusedLane != null -> Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (features.statsExpanded) RoundStatsCard(activeLanes, isBlind, labels)
                    if (features.insightsOpen) InsightsStrip(activeLanes, isBlind, labels)
                    FocusedRibbon(
                        lanes = activeLanes,
                        lane = focusedLane,
                        blindMode = isBlind,
                        labels = labels,
                        highlightQuery = features.searchQuery,
                        fontScale = fontScale,
                        speaking = features.speakingProvider == focusedLane.provider,
                        immersive = false,
                        callbacks = callbacks,
                        onSwitch = { p -> focusedName = p.name },
                        onCollapse = { focusedName = ""; immersive = false },
                        onToggleImmersive = { immersive = true },
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                    UtilityRow(features = features, blindMode = isBlind, fx = fx, modifier = Modifier.fillMaxWidth())
                }

                columnsMode -> Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (features.statsExpanded) RoundStatsCard(activeLanes, isBlind, labels)
                    if (features.insightsOpen) InsightsStrip(activeLanes, isBlind, labels)
                    ColumnsTriptych(
                        lanes = activeLanes,
                        syncScroll = features.syncScroll,
                        blindMode = isBlind,
                        labels = labels,
                        highlightQuery = features.searchQuery,
                        fontScale = fontScale,
                        speakingProvider = features.speakingProvider,
                        callbacks = callbacks,
                        onOpenLens = { p -> focusedName = p.name },
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                    UtilityRow(features = features, blindMode = isBlind, fx = fx, modifier = Modifier.fillMaxWidth())
                }

                else -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (features.statsExpanded) RoundStatsCard(activeLanes, isBlind, labels)
                    if (features.insightsOpen) InsightsStrip(activeLanes, isBlind, labels)
                    activeLanes.forEachIndexed { index, lane ->
                        val open = openStates[lane.provider] ?: true
                        RibbonCard(
                            index = index,
                            lane = lane,
                            open = open,
                            onToggle = { openStates[lane.provider] = !open },
                            blindMode = isBlind,
                            labels = labels,
                            highlightQuery = features.searchQuery,
                            fontScale = fontScale,
                            speaking = features.speakingProvider == lane.provider,
                            callbacks = callbacks,
                            onOpenFocus = { focusedName = lane.provider.name },
                        )
                    }
                    UtilityRow(features = features, blindMode = isBlind, fx = fx, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        if (!immersive) {
            CommandCluster(
                data = data,
                callbacks = callbacks,
                selectedLens = lensIndex,
                onSelectLens = { index ->
                    focusedName = when (index) {
                        0 -> ""
                        1 -> ProviderId.CHATGPT.name
                        2 -> ProviderId.CLAUDE.name
                        else -> ProviderId.GEMINI.name
                    }
                    if (index == 0) immersive = false
                },
                sendDraft = sendDraft,
                composerHint = composerHint,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 8.dp),
            )
        }
    }
}

/* ------------------------- PROMPT RIBBON ------------------------- */

@Composable
private fun PromptRibbon(
    title: String,
    prompt: String,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onEdit: () -> Unit,
    turns: List<TurnData>,
    selectedTurnId: String,
    onSelectTurn: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.animateContentSize(
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        ),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 10.dp, bottomEnd = 24.dp, bottomStart = 10.dp),
        color = scheme.surfaceContainer,
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Button,
                            onClickLabel = if (expanded) "Collapse question" else "Expand question",
                            onClick = onToggleExpanded,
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
                    StudioIconAction(onClick = onEdit, contentDescription = "Edit prompt and fork", tint = scheme.onSurfaceVariant) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit prompt and fork", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
                StudioIconAction(
                    onClick = onToggleExpanded,
                    contentDescription = if (expanded) "Collapse question" else "Expand question",
                    tint = scheme.onSurfaceVariant,
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            if (turns.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    turns.forEachIndexed { index, turn ->
                        val selected = selectedTurnId == turn.id
                        TurnChipR25(
                            label = "Turn ${index + 1}",
                            selected = selected,
                            onClick = { onSelectTurn(if (selected) "" else turn.id) },
                        )
                    }
                    TurnChipR25(
                        label = "Latest",
                        selected = selectedTurnId.isBlank(),
                        onClick = { onSelectTurn("") },
                    )
                }
            }
        }
    }
}

@Composable
private fun TurnChipR25(label: String, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = if (selected) scheme.primary else scheme.surfaceContainerHigh,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 11.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

/* ------------------------- VIEW MODE + CHIPS ------------------------- */

@Composable
private fun GlassScope.ViewModeRow(
    columnsMode: Boolean,
    syncScroll: Boolean,
    blindMode: Boolean,
    onColumnsChange: (Boolean) -> Unit,
    onToggleSync: () -> Unit,
    onRevealBlind: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GlassButtonGroup(
            checked = listOf(!columnsMode, columnsMode),
            onCheckedChange = { index, _ -> onColumnsChange(index == 1) },
            size = GlassButtonSize.Small,
            role = Role.RadioButton,
            contentPadding = PaddingValues(horizontal = 10.dp),
        ) { index ->
            Icon(
                imageVector = if (index == 0) Icons.Outlined.ViewList else Icons.Outlined.ViewColumn,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = if (index == 0) "Ribbons" else "Columns",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                maxLines = 1,
            )
        }
        Spacer(Modifier.weight(1f))
        if (columnsMode) {
            TonalChip(
                label = if (syncScroll) "Sync on" else "Sync scroll",
                active = syncScroll,
                role = Role.Switch,
                showCheck = syncScroll,
                onClick = onToggleSync,
            )
        } else if (blindMode) {
            TonalChip(
                label = "Reveal names",
                onClick = onRevealBlind,
            )
        }
    }
}

@Composable
private fun TonalChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    role: Role = Role.Button,
    showCheck: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val bg = if (active) scheme.primary else scheme.surfaceContainerHigh
    val fg = if (active) scheme.onPrimary else scheme.onSurfaceVariant
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = role,
                onClickLabel = label,
                onClick = onClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (showCheck) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = fg,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun UtilityRow(
    features: FeatureUiState,
    blindMode: Boolean,
    fx: FeatureCallbacks,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TonalChip(
            label = "Stats",
            active = features.statsExpanded,
            role = Role.Switch,
            showCheck = features.statsExpanded,
            onClick = fx.onToggleStats,
        )
        TonalChip(
            label = "Insights",
            active = features.insightsOpen,
            role = Role.Switch,
            showCheck = features.insightsOpen,
            onClick = fx.onToggleInsights,
        )
        TonalChip(label = "Share all", onClick = { fx.onShare(null) })
        TonalChip(label = "Export .md", onClick = fx.onExportFile)
        if (blindMode) {
            TonalChip(label = "Reveal names", onClick = fx.onRevealBlind)
        }
    }
}

/* ------------------------- ACCORDION RIBBONS ------------------------- */

@Composable
private fun RibbonCard(
    index: Int,
    lane: LaneUi,
    open: Boolean,
    onToggle: () -> Unit,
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
    val letter = labels[lane.provider] ?: "?"
    val displayName = BlindLabeler.displayName(lane.provider, blindMode, labels)
    val chevronRotation by animateFloatAsState(
        targetValue = if (open) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "r25RibbonChevron${lane.provider.name}",
    )

    Surface(
        modifier = modifier.fillMaxWidth().animateContentSize(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        ),
        shape = ribbonShape(index),
        color = scheme.surfaceContainerLow,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().background(scheme.surfaceContainer)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Button,
                            onClickLabel = if (open) "Collapse $displayName" else "Expand $displayName",
                            onClick = onToggle,
                        )
                        .padding(start = 12.dp, end = 4.dp, top = 9.dp, bottom = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (blindMode) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(scheme.tertiaryContainer)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = LocalIndication.current,
                                    role = Role.Button,
                                    onClickLabel = "Reveal model names",
                                    onClick = { callbacks.fx.onRevealBlind() },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = scheme.onTertiaryContainer,
                            )
                        }
                    } else {
                        ProviderMark(provider = lane.provider, size = 18.dp, color = lane.provider.brandColor)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = ribbonStatus(lane, blindMode),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.5.sp, letterSpacing = 0.sp),
                            color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    StudioIconAction(
                        onClick = onOpenFocus,
                        contentDescription = "Open $displayName full width",
                        modifier = Modifier.size(30.dp),
                        tint = scheme.onSurfaceVariant,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                    }
                    if (lane.isActive) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = LocalIndication.current,
                                    role = Role.Button,
                                    onClickLabel = "Stop $displayName",
                                    onClick = { callbacks.onStopLane(lane.provider) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                        }
                    } else if (lane.text.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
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
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        }
                    }
                    Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (open) "Collapse" else "Expand",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp).rotate(chevronRotation),
                        )
                    }
                }
                if (lane.isActive) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 6.dp).height(6.dp),
                        color = scheme.primary,
                        trackColor = scheme.surfaceContainerHighest,
                    )
                }
            }
            if (open) {
                HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                Column(modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 12.dp)) {
                    RibbonAnswer(
                        lane = lane,
                        callbacks = callbacks,
                        compact = true,
                        highlightQuery = highlightQuery,
                        fontScale = fontScale,
                        blindMode = blindMode,
                        labels = labels,
                    )
                    if (lane.text.isNotBlank() && !lane.isActive) {
                        Spacer(Modifier.height(8.dp))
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
                    if (lane.status == LaneStatus.CANCELLED) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Text("Stopped", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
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
        }
    }
}

@Composable
private fun RibbonAnswer(
    lane: LaneUi,
    callbacks: VariantCallbacks,
    compact: Boolean,
    highlightQuery: String,
    fontScale: Float,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
) {
    val scheme = MaterialTheme.colorScheme
    val bodyStyle = if (compact) {
        MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp, lineHeight = 18.sp)
    } else {
        MaterialTheme.typography.bodyLarge
    }
    when {
        lane.excluded && lane.status == LaneStatus.IDLE -> Text(
            text = "Not asked this turn.",
            style = bodyStyle,
            color = scheme.onSurfaceVariant,
        )

        lane.status == LaneStatus.ERROR -> Column {
            Text(
                text = lane.errorMessage?.takeIf { it.isNotBlank() } ?: "No response from ${BlindLabeler.displayName(lane.provider, blindMode, labels)}.",
                style = bodyStyle,
                color = scheme.error,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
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

private fun isDemoLane(lane: LaneUi): Boolean = lane.authLabel.contains("Demo", ignoreCase = true)

private fun ribbonStatus(lane: LaneUi, blindMode: Boolean): String {
    val demo = isDemoLane(lane)
    val base = when {
        demo && lane.status == LaneStatus.DONE -> "Demo · sample"
        demo && lane.isActive -> "Demo · live"
        lane.status == LaneStatus.IDLE -> if (lane.excluded) "Skipped" else if (lane.connected) "Ready" else "Offline"
        lane.status == LaneStatus.CONNECTING -> "Connecting"
        lane.status == LaneStatus.STREAMING -> formatSeconds(lane.elapsedMs) + " live"
        lane.status == LaneStatus.DONE -> buildString {
            append(formatSeconds(lane.elapsedMs))
            if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tok")
        }
        lane.status == LaneStatus.ERROR -> "Failed"
        else -> "Stopped"
    }
    val showModel = !blindMode && lane.modelId.isNotBlank() &&
        lane.status != LaneStatus.IDLE && lane.status != LaneStatus.CANCELLED && lane.status != LaneStatus.ERROR
    return if (showModel) friendlyModel(lane.modelId) + " · " + base else base
}

private fun columnStatus(lane: LaneUi): String {
    val demo = isDemoLane(lane)
    return when {
        demo && lane.status == LaneStatus.DONE -> "Demo"
        demo && lane.isActive -> "Demo live"
        lane.status == LaneStatus.IDLE -> if (lane.excluded) "Skipped" else if (lane.connected) "Ready" else "Offline"
        lane.status == LaneStatus.CONNECTING -> "Connecting"
        lane.status == LaneStatus.STREAMING -> formatSeconds(lane.elapsedMs) + " live"
        lane.status == LaneStatus.DONE -> buildString {
            append(formatSeconds(lane.elapsedMs))
            if (lane.tokensOut > 0) append(" · ${lane.tokensOut}t")
        }
        lane.status == LaneStatus.ERROR -> "Failed"
        else -> "Stopped"
    }
}

private fun focusStatus(lane: LaneUi, blindMode: Boolean): String = buildString {
    if (!blindMode && lane.modelId.isNotBlank()) {
        append(friendlyModel(lane.modelId))
        append(" · ")
    }
    when (lane.status) {
        LaneStatus.IDLE -> if (!lane.connected) append("not connected") else append("ready")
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

/* ------------------------- COLUMNS TRIPTYCH ------------------------- */

private fun columnShape(index: Int): RoundedCornerShape = when (index % 3) {
    0 -> RoundedCornerShape(topStart = 18.dp, topEnd = 8.dp, bottomEnd = 18.dp, bottomStart = 8.dp)
    1 -> RoundedCornerShape(topStart = 8.dp, topEnd = 18.dp, bottomEnd = 8.dp, bottomStart = 18.dp)
    else -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 8.dp, bottomStart = 8.dp)
}

/**
 * One shared vertical offset for the three columns. Each column applies the same offset
 * clamped to its own scrollable range, so dragging any column moves all three when
 * sync scroll is enabled, and shorter answers rest at their end.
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
private fun ColumnsTriptych(
    lanes: List<LaneUi>,
    syncScroll: Boolean,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speakingProvider: ProviderId?,
    callbacks: VariantCallbacks,
    onOpenLens: (ProviderId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shared = remember(lanes.size) { TriptychScrollState() }
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        lanes.forEachIndexed { index, lane ->
            ColumnPane(
                index = index,
                lane = lane,
                shared = if (syncScroll) shared else null,
                blindMode = blindMode,
                labels = labels,
                highlightQuery = highlightQuery,
                fontScale = fontScale,
                speaking = speakingProvider == lane.provider,
                callbacks = callbacks,
                onOpenLens = { onOpenLens(lane.provider) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun ColumnPane(
    index: Int,
    lane: LaneUi,
    shared: TriptychScrollState?,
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
    val displayName = BlindLabeler.displayName(lane.provider, blindMode, labels)
    Surface(modifier = modifier, shape = columnShape(index), color = scheme.surfaceContainerLow) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surfaceContainer)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = "Open $displayName full width",
                        onClick = onOpenLens,
                    )
                    .padding(start = 8.dp, end = 2.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(
                        modifier = Modifier.size(22.dp).clip(CircleShape).background(scheme.tertiaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = labels[lane.provider] ?: "?",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onTertiaryContainer,
                        )
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 15.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(5.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = columnStatus(lane),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 8.5.sp, letterSpacing = 0.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    Box(
                        modifier = Modifier.size(24.dp).clip(CircleShape).clickable(
                            role = Role.Button,
                            onClickLabel = "Stop $displayName",
                        ) { callbacks.onStopLane(lane.provider) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                    }
                } else if (lane.text.isNotBlank()) {
                    Box(
                        modifier = Modifier.size(24.dp).clip(CircleShape).clickable(
                            role = Role.Button,
                            onClickLabel = "Copy answer",
                        ) { callbacks.onCopy(lane.text) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                    }
                }
            }
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).padding(bottom = 4.dp).height(5.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            if (shared != null) {
                val sharedState = shared
                val scrollable = rememberScrollableState { delta -> sharedState.consume(delta) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clipToBounds()
                        .scrollable(state = scrollable, orientation = Orientation.Vertical)
                        .onSizeChanged { sharedState.viewportHeight = it.height },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { sharedState.setContentHeight(index, it.height) }
                            .graphicsLayer {
                                translationY = -sharedState.offset.coerceIn(0f, sharedState.columnMax(index))
                            }
                            .padding(8.dp),
                    ) {
                        ColumnContent(
                            lane = lane,
                            blindMode = blindMode,
                            labels = labels,
                            highlightQuery = highlightQuery,
                            fontScale = fontScale,
                            callbacks = callbacks,
                            onOpenLens = onOpenLens,
                        )
                    }
                }
            } else {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(scrollState).padding(8.dp),
                ) {
                    ColumnContent(
                        lane = lane,
                        blindMode = blindMode,
                        labels = labels,
                        highlightQuery = highlightQuery,
                        fontScale = fontScale,
                        callbacks = callbacks,
                        onOpenLens = onOpenLens,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnContent(
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    callbacks: VariantCallbacks,
    onOpenLens: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    RibbonAnswer(
        lane = lane,
        callbacks = callbacks,
        compact = true,
        highlightQuery = highlightQuery,
        fontScale = fontScale,
        blindMode = blindMode,
        labels = labels,
    )
    if (lane.text.isNotBlank() && !lane.isActive) {
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClickLabel = "Open full width",
                    onClick = onOpenLens,
                )
                .padding(vertical = 6.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(13.dp))
            Text(
                text = "Focus",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.primary,
                maxLines = 1,
            )
        }
    }
    if (lane.status == LaneStatus.CANCELLED) {
        TextButton(
            onClick = { callbacks.onRetryLane(lane.provider) },
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
            modifier = Modifier.heightIn(min = 34.dp),
        ) {
            Text("Retry", style = MaterialTheme.typography.labelSmall)
        }
    }
}

/* ------------------------- FOCUS / IMMERSIVE ------------------------- */

@Composable
private fun FocusedRibbon(
    lanes: List<LaneUi>,
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    immersive: Boolean,
    callbacks: VariantCallbacks,
    onSwitch: (ProviderId) -> Unit,
    onCollapse: () -> Unit,
    onToggleImmersive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val displayName = BlindLabeler.displayName(lane.provider, blindMode, labels)
    val idx = lanes.indexOfFirst { it.provider == lane.provider }.coerceAtLeast(0)
    val nextProvider = lanes.getOrNull((idx + 1) % lanes.size.coerceAtLeast(1))?.provider
    val scrollState = rememberScrollState()

    Surface(modifier = modifier, shape = ribbonShape(0), color = scheme.surfaceContainerLow) {
        Column(Modifier.fillMaxSize()) {
            if (!immersive) {
                Column(Modifier.fillMaxWidth().background(scheme.surfaceContainer)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (blindMode) {
                            Box(
                                modifier = Modifier.size(28.dp).clip(CircleShape).background(scheme.tertiaryContainer),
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
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = focusStatus(lane, blindMode),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp),
                                color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (lane.isActive) {
                            Box(
                                modifier = Modifier.size(34.dp).clip(CircleShape).clickable(
                                    role = Role.Button,
                                    onClickLabel = "Stop $displayName",
                                ) { callbacks.onStopLane(lane.provider) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                        }
                        StudioIconAction(
                            onClick = onToggleImmersive,
                            contentDescription = "Immersive reading",
                            tint = scheme.onSurfaceVariant,
                        ) {
                            Icon(Icons.Filled.ViewAgenda, contentDescription = "Immersive reading", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                        }
                        StudioIconAction(
                            onClick = onCollapse,
                            contentDescription = "Back to all three",
                            tint = scheme.onSurfaceVariant,
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Back to all three", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (lane.isActive) {
                        LinearWavyProgressIndicator(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 6.dp).height(6.dp),
                            color = scheme.primary,
                            trackColor = scheme.surfaceContainerHighest,
                        )
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = if (immersive) 88.dp else 16.dp),
            ) {
                RibbonAnswer(
                    lane = lane,
                    callbacks = callbacks,
                    compact = false,
                    highlightQuery = highlightQuery,
                    fontScale = fontScale,
                    blindMode = blindMode,
                    labels = labels,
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
                if (lane.status == LaneStatus.CANCELLED) {
                    Spacer(Modifier.height(6.dp))
                    Text("Stopped", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(14.dp))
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
                                text = "Next: ${BlindLabeler.displayName(nextProvider, blindMode, labels)}",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------- BOTTOM COMMAND CLUSTER ------------------------- */

@Composable
private fun GlassScope.CommandCluster(
    data: VariantData,
    callbacks: VariantCallbacks,
    selectedLens: Int,
    onSelectLens: (Int) -> Unit,
    sendDraft: () -> Unit,
    composerHint: String,
    modifier: Modifier = Modifier,
) {
    val fx = callbacks.fx
    val features = data.features
    var splitMenuOpen by remember { mutableStateOf(false) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LensBarR25(
                selectedIndex = selectedLens,
                blindMode = features.blindMode,
                labels = features.blindLabels,
                onSelect = onSelectLens,
                modifier = Modifier.weight(1f),
            )
            Box {
                GlassSplitButton(
                    onLeadingClick = { if (data.streaming) callbacks.onStopAll() else sendDraft() },
                    checked = splitMenuOpen,
                    onCheckedChange = { splitMenuOpen = it },
                    size = GlassButtonSize.Small,
                    trailingContentDescription = "More send actions",
                ) {
                    Icon(
                        imageVector = if (data.streaming) Icons.Filled.Stop else Icons.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (data.streaming) "Stop" else "Send",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                    )
                }
                DropdownMenu(expanded = splitMenuOpen, onDismissRequest = { splitMenuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Stop all") },
                        onClick = { splitMenuOpen = false; callbacks.onStopAll() },
                        enabled = data.streaming,
                    )
                    DropdownMenuItem(
                        text = { Text("Share all") },
                        onClick = { splitMenuOpen = false; fx.onShare(null) },
                    )
                    DropdownMenuItem(
                        text = { Text("Export .md") },
                        onClick = { splitMenuOpen = false; fx.onExportFile() },
                    )
                    DropdownMenuItem(
                        text = { Text("New chat") },
                        onClick = { splitMenuOpen = false; fx.onOpenNewChat() },
                    )
                }
            }
        }
        GlassComposer(
            draft = features.draft,
            onDraftChange = fx.onDraftChange,
            streaming = data.streaming,
            placeholder = composerHint,
            images = features.attachedImages,
            onRemoveImage = fx.onRemoveImage,
            onSend = sendDraft,
            onStop = callbacks.onStopAll,
            onPickImages = fx.onPickImages,
            onVoice = fx.onVoiceInput,
            onTemplates = fx.onToggleTemplates,
            modifier = Modifier.fillMaxWidth(),
            showPresets = true,
            preset = features.promptPreset,
            onSelectPreset = fx.onSelectPreset,
        )
    }
}

@Composable
private fun GlassScope.LensBarR25(
    selectedIndex: Int,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(40.dp).copy(strength = 100f) }
    val density = LocalDensity.current
    val fractionAnim by animateFloatAsState(
        targetValue = selectedIndex.coerceIn(0, 3).toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 440f),
        label = "r25LensFraction",
    )
    val pillColor by animateColorAsState(
        targetValue = scheme.primary,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "r25LensPill",
    )
    val tabLabels = listOf("All") + ProviderId.entries.map { p ->
        if (blindMode) BlindLabeler.letterFor(p, labels) else p.displayName
    }

    BoxWithConstraints(
        modifier = modifier
            .height(40.dp)
            .glass(
                cornerRadius = 20.dp,
                tint = scheme.primaryContainer.copy(alpha = 0.68f),
                appearance = appearance,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        val slotWidth = maxWidth / 4f
        Box(
            modifier = Modifier
                .offset { IntOffset(with(density) { (slotWidth * fractionAnim + 3.dp).toPx() }.toInt(), 0) }
                .width(slotWidth - 6.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(pillColor),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            tabLabels.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (selected) scheme.onPrimary else scheme.onPrimaryContainer,
                    animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                    label = "r25LensText$index",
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
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
