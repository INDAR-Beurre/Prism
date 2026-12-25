@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.production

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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.features.BlindLabeler
import app.prism.core.features.PromptPresets
import app.prism.core.features.SpeechText
import app.prism.ui.variant.fontScaleMultiplier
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
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

/**
 * Prism 2.0 reference production shell ("Studio Glass"):
 * glass top bar with brand mark + feature actions, hero empty state, blind A/B/C triptych,
 * per-lane action toolbars, inline insights/stats/search, rich glass composer with presets,
 * attachments, voice, templates, and all feature sheets.
 */
object ProductionShellV2 : VariantEntry {
    override val id = "production_v2"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                StudioBackdrop()
                when (data.page) {
                    VariantPage.Compare -> CompareV2(data, callbacks)
                    VariantPage.Connect -> ConnectV2(data, callbacks)
                }
                StudioSheets(data = data, callbacks = callbacks)
            }
        }
    }
}

private fun isDemoLane(lane: LaneUi): Boolean = lane.authLabel.contains("Demo", ignoreCase = true)

@Composable
private fun GlassScope.CompareV2(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val features = data.features
    val scheme = MaterialTheme.colorScheme
    var focusedName by rememberSaveable { mutableStateOf("") }
    val focused: ProviderId? = focusedName.takeIf { it.isNotBlank() }?.let { runCatching { ProviderId.valueOf(it) }.getOrNull() }
    var viewingTurnId by rememberSaveable { mutableStateOf("") }
    val viewingPrior: TurnData? = data.turns.firstOrNull { it.id == viewingTurnId }
    val activePrompt = viewingPrior?.prompt ?: data.prompt
    val activeLanes = viewingPrior?.lanes ?: data.lanes
    var promptExpanded by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val fontScale = fontScaleMultiplier(features.fontScaleIndex)

    LaunchedEffect(data.prompt) { viewingTurnId = "" }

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
    val isBlind = features.blindMode
    val labels = features.blindLabels

    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Glass studio top bar with brand + feature actions
        GlassTopBar(
            title = "Prism",
            subtitle = if (data.demoMode) "Demo mode · offline samples" else "${usableTargets.size} model${if (usableTargets.size == 1) "" else "s"} ready",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            actions = {
                StudioIconAction(onClick = fx.onToggleBlind, contentDescription = if (isBlind) "Reveal model names" else "Blind mode", active = isBlind, tint = scheme.onPrimaryContainer, activeColor = scheme.primary) {
                    Text(
                        text = if (isBlind) "A/B/C" else "ABC",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = if (isBlind) scheme.primary else scheme.onPrimaryContainer,
                    )
                }
                StudioIconAction(onClick = fx.onOpenJudge, contentDescription = "Judge and synthesize", tint = scheme.onPrimaryContainer) {
                    Icon(Icons.Filled.Star, contentDescription = "Judge and synthesize", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                }
                StudioIconAction(onClick = fx.onToggleSearch, contentDescription = "Find in answers", active = features.searchOpen, tint = scheme.onPrimaryContainer, activeColor = scheme.primary) {
                    Icon(Icons.Filled.Search, contentDescription = "Find in answers", tint = if (features.searchOpen) scheme.primary else scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                }
                StudioIconAction(onClick = fx.onToggleHistory, contentDescription = "History", tint = scheme.onPrimaryContainer) {
                    Icon(Icons.Outlined.BookmarkBorder, contentDescription = "History", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                }
                StudioIconAction(onClick = callbacks.onOpenConnect, contentDescription = "Accounts", tint = scheme.onPrimaryContainer) {
                    Icon(Icons.Outlined.Person, contentDescription = "Accounts", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                }
                StudioIconAction(onClick = callbacks.onOpenSettings, contentDescription = "Settings", tint = scheme.onPrimaryContainer) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                }
            },
        )

        // Prompt card with edit/fork action (hidden on pristine empty hero)
        if (hasAnyAnswer || data.prompt.isNotBlank()) {
            PromptHeaderV2(
                title = if (viewingPrior != null) "Earlier turn" else data.conversationTitle,
                prompt = activePrompt,
                expanded = promptExpanded,
                onToggle = { promptExpanded = !promptExpanded },
                onEdit = { fx.onToggleEditPrompt() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            )
        }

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
                data.turns.forEachIndexed { index, t ->
                    val selected = viewingPrior?.id == t.id
                    TurnChipV2(label = "Turn ${index + 1}", selected = selected, onClick = { viewingTurnId = if (selected) "" else t.id })
                }
                TurnChipV2(label = "Latest", selected = viewingPrior == null, onClick = { viewingTurnId = "" })
            }
        }

        // Main body: hero empty state (scrollable) or bounded triptych/lens with internal scrolling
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
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (features.statsExpanded) {
                    RoundStatsCard(activeLanes, isBlind, labels, modifier = Modifier.padding(horizontal = 2.dp))
                }
                if (features.insightsOpen) {
                    InsightsStrip(activeLanes, isBlind, labels, modifier = Modifier.padding(horizontal = 2.dp))
                }
                if (focused == null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        activeLanes.forEach { lane ->
                            TriptychPaneV2(
                                lane = lane,
                                blindMode = isBlind,
                                labels = labels,
                                highlightQuery = features.searchQuery,
                                fontScale = fontScale,
                                speaking = features.speakingProvider == lane.provider,
                                callbacks = callbacks,
                                onOpenLens = { focusedName = lane.provider.name },
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                    }
                    if (activeLanes.any { it.text.isNotBlank() }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(onClick = fx.onToggleStats, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                Text(if (features.statsExpanded) "Hide stats" else "Round stats", style = MaterialTheme.typography.labelMedium)
                            }
                            TextButton(onClick = fx.onToggleInsights, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                Text(if (features.insightsOpen) "Hide insights" else "Insights", style = MaterialTheme.typography.labelMedium)
                            }
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { fx.onShare(null) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                Text("Share all", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                } else {
                    val targetLane = activeLanes.firstOrNull { it.provider == focused }
                    if (targetLane != null) {
                        FocusedLensV2(
                            lanes = activeLanes,
                            lane = targetLane,
                            blindMode = isBlind,
                            labels = labels,
                            highlightQuery = features.searchQuery,
                            fontScale = fontScale,
                            speaking = features.speakingProvider == targetLane.provider,
                            callbacks = callbacks,
                            onSwitch = { p -> focusedName = p.name },
                            onCollapse = { focusedName = "" },
                            modifier = Modifier.fillMaxWidth().weight(1f),
                        )
                    }
                }
            }
        }

        // Dedicated bottom band: lens bar + rich glass composer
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
            LensSegmentedBarV2(
                selectedTab = selectedTab,
                blindMode = isBlind,
                labels = labels,
                onSelect = { index ->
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
private fun TurnChipV2(label: String, selected: Boolean, onClick: () -> Unit) {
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
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp), color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PromptHeaderV2(title: String, prompt: String, expanded: Boolean, onToggle: () -> Unit, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = scheme.surfaceContainer) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    role = Role.Button,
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
private fun GlassScope.LensSegmentedBarV2(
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
        label = "lensTabFractionV2",
    )
    val pillColor by animateColorAsState(targetValue = scheme.primary, animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(), label = "lensPillColorV2")
    val tabLabels = listOf("All") + ProviderId.entries.map { BlindLabeler.displayName(it, blindMode, labels) }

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
                val textColor by animateColorAsState(targetValue = if (isSelected) scheme.onPrimary else scheme.onPrimaryContainer, animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(), label = "lensTextV2$index")
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight().clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Tab,
                        onClickLabel = if (index == 0) "Show all three answers" else "Focus $label",
                    ) { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun TriptychPaneV2(
    lane: LaneUi,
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
    val scrollState = rememberScrollState()
    val demo = isDemoLane(lane)
    val letter = labels[lane.provider] ?: "?"

    Surface(modifier = modifier, shape = RoundedCornerShape(20.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)).clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClickLabel = "Open ${BlindLabeler.displayName(lane.provider, blindMode, labels)} full width",
                    onClick = onOpenLens,
                ).padding(start = 9.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(modifier = Modifier.size(26.dp).clip(CircleShape).background(scheme.tertiaryContainer), contentAlignment = Alignment.Center) {
                        Text(letter, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = scheme.onTertiaryContainer)
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 17.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(6.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = BlindLabeler.displayName(lane.provider, blindMode, labels),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = paneStatusV2(lane, demo, blindMode),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.5.sp, letterSpacing = 0.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                when {
                    lane.isActive -> Box(modifier = Modifier.size(34.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Stop ${lane.provider.displayName}") { callbacks.onStopLane(lane.provider) }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                    lane.text.isNotBlank() -> Box(modifier = Modifier.size(34.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Copy answer") { callbacks.onCopy(lane.text) }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(8.dp), contentAlignment = Alignment.Center) {
                if (lane.isActive) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(7.dp), color = scheme.primary, trackColor = scheme.surfaceContainerHighest)
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(start = 9.dp, end = 9.dp, top = 8.dp, bottom = 20.dp),
                ) {
                    LaneAnswerV2(lane, callbacks, compact = true, highlightQuery = highlightQuery, fontScale = fontScale)
                    if (lane.text.isNotBlank() && !lane.isActive) {
                        LaneActionRow(lane, blindMode, labels, speaking, callbacks, callbacks.fx, compact = true, modifier = Modifier.padding(top = 6.dp))
                    }
                    if (lane.status == LaneStatus.CANCELLED) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Text("Stopped", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                            Spacer(Modifier.width(6.dp))
                            TextButton(onClick = { callbacks.onRetryLane(lane.provider) }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp), modifier = Modifier.heightIn(min = 36.dp)) {
                                Text("Retry", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(18.dp).background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainer))))
            }
        }
    }
}

@Composable
private fun FocusedLensV2(
    lanes: List<LaneUi>,
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    callbacks: VariantCallbacks,
    onSwitch: (ProviderId) -> Unit,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val idx = lanes.indexOfFirst { it.provider == lane.provider }.coerceAtLeast(0)
    val nextProvider = lanes.getOrNull((idx + 1) % lanes.size.coerceAtLeast(1))?.provider
    val demo = isDemoLane(lane)

    Surface(modifier = modifier, shape = RoundedCornerShape(22.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().height(68.dp).padding(start = 16.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (blindMode) {
                    Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(scheme.tertiaryContainer), contentAlignment = Alignment.Center) {
                        Text(labels[lane.provider] ?: "?", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = scheme.onTertiaryContainer)
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 22.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(BlindLabeler.displayName(lane.provider, blindMode, labels), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = if (demo) (if (lane.isActive) "Demo · streaming sample" else "Demo · offline sample") else lensStatusV2(lane),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    IconButton(onClick = { callbacks.onStopLane(lane.provider) }) { Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onSurfaceVariant) }
                }
                IconButton(onClick = onCollapse) { Icon(Icons.Filled.Close, contentDescription = "Back to all three", tint = scheme.onSurfaceVariant) }
            }
            Box(modifier = Modifier.fillMaxWidth().height(8.dp), contentAlignment = Alignment.Center) {
                if (lane.isActive) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(7.dp), color = scheme.primary, trackColor = scheme.surfaceContainerHighest)
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(scrollState).padding(horizontal = 16.dp, vertical = 12.dp)) {
                LaneAnswerV2(lane, callbacks, compact = false, highlightQuery = highlightQuery, fontScale = fontScale)
                if (lane.text.isNotBlank() && !lane.isActive) {
                    Spacer(Modifier.height(10.dp))
                    LaneActionRow(lane, blindMode, labels, speaking, callbacks, callbacks.fx, compact = false)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!lane.isActive) {
                        Button(onClick = { callbacks.onRetryLane(lane.provider) }, shape = RoundedCornerShape(22.dp), modifier = Modifier.heightIn(min = 44.dp)) {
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

@Composable
private fun LaneAnswerV2(lane: LaneUi, callbacks: VariantCallbacks, compact: Boolean, highlightQuery: String, fontScale: Float) {
    val scheme = MaterialTheme.colorScheme
    val bodyStyle = if (compact) MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 17.sp) else MaterialTheme.typography.bodyLarge
    when {
        lane.excluded && lane.status == LaneStatus.IDLE -> Text("Not asked this turn.", style = bodyStyle.copy(fontSize = if (compact) 12.sp else 15.sp), color = scheme.onSurfaceVariant)
        lane.status == LaneStatus.ERROR -> {
            Column {
                Text(lane.errorMessage?.takeIf { it.isNotBlank() } ?: "No response from ${lane.provider.displayName}.", style = bodyStyle.copy(fontSize = if (compact) 12.sp else 15.sp), color = scheme.error)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { callbacks.onRetryLane(lane.provider) }, shape = RoundedCornerShape(20.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp), modifier = Modifier.heightIn(min = 40.dp)) { Text("Retry", style = MaterialTheme.typography.labelLarge) }
                    TextButton(onClick = callbacks.onOpenConnect, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp), modifier = Modifier.heightIn(min = 40.dp)) { Text("Accounts", style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
        lane.text.isBlank() -> when {
            lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> Text(
                if (isDemoLane(lane)) "Demo · streaming sample…" else if (lane.status == LaneStatus.CONNECTING) "Connecting…" else "Waiting for first token…",
                style = bodyStyle, color = scheme.onSurfaceVariant,
            )
            !lane.connected -> {
                Column {
                    Text("Account not connected.", style = bodyStyle, color = scheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = callbacks.onOpenConnect, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp), modifier = Modifier.heightIn(min = 40.dp)) { Text("Connect", style = MaterialTheme.typography.labelLarge) }
                }
            }
            lane.status == LaneStatus.CANCELLED -> Text("Stopped.", style = bodyStyle, color = scheme.onSurfaceVariant)
            else -> Text("Ask below to compare.", style = bodyStyle, color = scheme.onSurfaceVariant)
        }
        compact -> CompactMarkdown(markdown = lane.text, onCopyCode = { callbacks.onCopy(it) }, showCursor = lane.status == LaneStatus.STREAMING, highlightQuery = highlightQuery, fontScale = fontScale)
        else -> MarkdownText(markdown = lane.text, onCopyCode = { callbacks.onCopy(it) }, showCursor = lane.status == LaneStatus.STREAMING, highlightQuery = highlightQuery, fontScale = fontScale)
    }
}

private fun paneStatusV2(lane: LaneUi, demo: Boolean, blindMode: Boolean): String = when {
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

private fun lensStatusV2(lane: LaneUi): String = buildString {
    append(friendlyModelNameV2(lane.modelId))
    when (lane.status) {
        LaneStatus.IDLE -> if (!lane.connected) append(" · not connected")
        LaneStatus.CONNECTING -> append(" · connecting")
        LaneStatus.STREAMING -> { append(" · streaming · "); append(formatSeconds(lane.elapsedMs)) }
        LaneStatus.DONE -> { append(" · "); append(formatSeconds(lane.elapsedMs)); if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tokens") }
        LaneStatus.ERROR -> append(" · failed")
        LaneStatus.CANCELLED -> append(" · stopped")
    }
}

/* ------------------------- CONNECT ------------------------- */

@Composable
private fun GlassScope.ConnectV2(data: VariantData, callbacks: VariantCallbacks) {
    val connections = data.connections
    val connectedCount = connections.count { it.isConnected }
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassIconButton(onClick = callbacks.onBackFromConnect, size = GlassButtonSize.Small, tintAlpha = 0.62f) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to compare", modifier = Modifier.size(18.dp))
            }
            GlassTopBar(
                title = "Connections",
                subtitle = "$connectedCount of ${connections.size} connected",
                modifier = Modifier.weight(1f),
                actions = {
                    StudioIconAction(onClick = callbacks.onOpenSettings, contentDescription = "Settings", tint = scheme.onPrimaryContainer) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                    }
                },
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            connections.forEach { connection -> ProviderBlockV2(connection, connection.provider in data.enabledProviders, callbacks) }

            Surface(color = scheme.surfaceContainerLow, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text("Demo mode (no accounts needed)", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(2.dp))
                        Text("Streams clearly labeled offline sample answers for unconnected models.", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                    }
                    Switch(checked = data.demoMode, onCheckedChange = callbacks.onDemoModeChange)
                }
            }

            Text(
                text = "Account sign-in uses your subscription plan through the provider's official OAuth flow (the same mechanism its official CLI uses); plan limits and terms apply. API keys are billed per token by the provider. Tokens and keys are encrypted with Android Keystore on this device.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }

        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            GlassPill(onClick = callbacks.onBackFromConnect, modifier = Modifier.fillMaxWidth(), height = 52.dp, tintAlpha = 0.62f, contentPadding = PaddingValues(horizontal = 20.dp)) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Done", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
private fun ProviderBlockV2(connection: ProviderConnection, included: Boolean, callbacks: VariantCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    val connected = connection.isConnected
    var keyExpanded by remember(provider) { mutableStateOf(false) }
    var customExpanded by remember(provider) { mutableStateOf(false) }
    var confirmDisconnect by remember(provider) { mutableStateOf(false) }
    var apiKey by remember(provider) { mutableStateOf("") }
    var customModel by remember(provider) { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = if (connected) scheme.surfaceContainer else scheme.surfaceContainerHigh) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(provider = provider, size = 24.dp, color = provider.brandColor)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(provider.displayName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold))
                    Text(connectionStatusLineV2(connection), style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp), color = if (connected) scheme.primary else scheme.onSurfaceVariant)
                }
                if (connected) Icon(Icons.Filled.CheckCircle, contentDescription = "Connected", tint = scheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))

            if (connected) {
                if (connection.accountLabel.isNotBlank()) {
                    Text(connection.accountLabel, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                    Text("Include in next question", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Switch(checked = included, onCheckedChange = { callbacks.onToggleLaneEnabled(provider, it) })
                }
                Text("Model", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                FriendlyModelChipsV2(provider, connection.modelId) { callbacks.onModelChange(provider, it) }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { callbacks.onTestConnection(provider) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp), modifier = Modifier.heightIn(min = 44.dp)) { Text("Test connection", style = MaterialTheme.typography.labelLarge) }
                    TextButton(onClick = { customExpanded = !customExpanded }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp), modifier = Modifier.heightIn(min = 44.dp)) { Text(if (customExpanded) "Hide custom ID" else "Custom ID", style = MaterialTheme.typography.labelLarge) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { confirmDisconnect = true }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp), modifier = Modifier.heightIn(min = 44.dp)) { Text("Disconnect", style = MaterialTheme.typography.labelLarge, color = scheme.error) }
                }
                AnimatedVisibility(visible = customExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = customModel, onValueChange = { customModel = it }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("Model ID (e.g. ${suggestedModels(provider).first()})", style = MaterialTheme.typography.bodySmall) }, shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { if (customModel.isNotBlank()) { callbacks.onModelChange(provider, customModel.trim()); customModel = ""; customExpanded = false } }, enabled = customModel.isNotBlank()) { Text("Set") }
                    }
                }
            } else {
                Text(
                    when (provider) {
                        ProviderId.GEMINI -> "Use your Google account (Gemini plan or Code Assist tier) via secure OAuth, or paste an AI Studio API key."
                        ProviderId.CHATGPT -> "Use your ChatGPT Plus/Pro subscription via OpenAI sign-in, or a platform API key."
                        ProviderId.CLAUDE -> "Use your Claude Pro/Max subscription via Anthropic sign-in, or an Anthropic API key."
                    

                        ProviderId.DEEPSEEK -> "Paste a DeepSeek API key, or use the embedded DeepSeek web app."},
                    style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { callbacks.onSignInOAuth(provider) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(26.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)) {
                    Text(signInLabelV2(provider), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                }
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = LocalIndication.current, role = Role.Button) { keyExpanded = !keyExpanded }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Key, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Use API key instead", style = MaterialTheme.typography.labelLarge, color = scheme.onSurface, modifier = Modifier.weight(1f))
                    Icon(if (keyExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                }
                AnimatedVisibility(visible = keyExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                        OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation(), shape = RoundedCornerShape(14.dp), label = { Text("API key") }, placeholder = { Text(apiKeyHintV2(provider)) })
                        Text("Get a key at ${apiKeyDomainV2(provider)}", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { apiKey = ""; keyExpanded = false }) { Text("Cancel") }
                            Spacer(Modifier.width(6.dp))
                            Button(onClick = { callbacks.onSaveApiKey(provider, apiKey.trim()); apiKey = ""; keyExpanded = false }, enabled = apiKey.isNotBlank()) { Text("Save key") }
                        }
                    }
                }
            }
        }
    }

    if (confirmDisconnect) {
        AlertDialog(
            onDismissRequest = { confirmDisconnect = false },
            title = { Text("Disconnect ${provider.displayName}?") },
            text = { Text("Removes this account's saved credentials from this device. You can sign in again anytime.") },
            confirmButton = { TextButton(onClick = { confirmDisconnect = false; callbacks.onDisconnect(provider) }) { Text("Disconnect", color = scheme.error) } },
            dismissButton = { TextButton(onClick = { confirmDisconnect = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun FriendlyModelChipsV2(provider: ProviderId, selected: String, onSelect: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val models = remember(provider, selected) {
        val base = suggestedModels(provider)
        if (selected.isNotBlank() && selected !in base) base + selected else base
    }
    FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        models.forEach { model ->
            val isSelected = model == selected
            val chipColor = if (isSelected) scheme.primary else scheme.surfaceContainerHighest
            val chipContent = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant
            Row(
                modifier = Modifier.clip(RoundedCornerShape(50)).background(chipColor).heightIn(min = 38.dp).clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    role = Role.RadioButton,
                    onClickLabel = "Use model $model",
                ) { if (!isSelected) onSelect(model) }.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isSelected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = chipContent, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(text = friendlyModelNameV2(model), style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = chipContent, maxLines = 1)
            }
        }
    }
}

internal fun friendlyModelNameV2(model: String): String = when (model) {
    "gpt-6.2-sol" -> "GPT-6.2 Sol"
    "gpt-6.3-astra" -> "GPT-6.3 Astra"
    "gpt-6.1-sol" -> "GPT-6.1 Sol"
    "chat-latest" -> "Chat Latest"
    "gpt-5.5" -> "GPT-5.5"
    "claude-sonnet-5-5" -> "Sonnet 5.5"
    "claude-opus-5-5" -> "Opus 5.5"
    "claude-haiku-5-5" -> "Haiku 5.5"
    "claude-sonnet-4-6" -> "Sonnet 4.6"
    "gemini-pro-latest" -> "Pro (latest)"
    "gemini-flash-latest" -> "Flash (latest)"
    "gemini-3.1-pro-preview" -> "3.1 Pro"
    "gemini-2.5-pro" -> "2.5 Pro"
    else -> model
}

private fun connectionStatusLineV2(connection: ProviderConnection): String = when {
    !connection.isConnected -> "Not connected"
    connection.authMethod == AuthMethod.API_KEY -> "Connected · API key"
    else -> "Connected · Account sign-in"
}

private fun signInLabelV2(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Sign in with ChatGPT"
    ProviderId.CLAUDE -> "Sign in with Claude"
    ProviderId.GEMINI -> "Sign in with Google"

    ProviderId.DEEPSEEK -> "Add API key"}

private fun apiKeyHintV2(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "sk-…"
    ProviderId.CLAUDE -> "sk-ant-…"
    ProviderId.GEMINI -> "AIza…"

    ProviderId.DEEPSEEK -> "sk-…"}

private fun apiKeyDomainV2(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "platform.openai.com/api-keys"
    ProviderId.CLAUDE -> "console.anthropic.com/settings/keys"
    ProviderId.GEMINI -> "aistudio.google.com/apikey"

    ProviderId.DEEPSEEK -> "platform.deepseek.com/api_keys"}
