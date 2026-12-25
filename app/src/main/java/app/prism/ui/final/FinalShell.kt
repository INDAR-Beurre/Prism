@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.final

import androidx.activity.compose.BackHandler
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.features.PromptPresets
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.ui.glass.GlassPill
import app.prism.ui.studio.GlassSearchBar
import app.prism.ui.glass.MarkdownText
import app.prism.ui.glass.ProviderMark
import app.prism.ui.glass.formatSeconds
import app.prism.ui.studio.GlassTopBar
import app.prism.ui.studio.InsightsStrip
import app.prism.ui.studio.LaneActionRow
import app.prism.ui.studio.PrismLogo
import app.prism.ui.studio.RoundStatsCard
import app.prism.ui.studio.StudioBackdrop
import app.prism.ui.studio.StudioIconAction
import app.prism.ui.studio.StudioSheets
import app.prism.ui.variant.ImageAttachmentUi
import app.prism.ui.variant.TurnData
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Key
import app.prism.ui.web.WebAppActivity
import app.prism.ui.variant.VariantPage
import app.prism.ui.variant.fontScaleMultiplier
import app.prism.ui.variants.r2_1.ConnectR21
import app.prism.ui.variants.r2_1.friendlyModel
import app.prism.ui.variants.r2_1.isDemoLaneR21
import app.prism.ui.variants.r2_1.lensStatusR21
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/**
 * Prism Air — spacing-first, motion-first production shell.
 *
 * Layout principles:
 * - Generous 20dp margins and 12–16dp vertical rhythm; no four-tier bottom stack.
 * - Brand + 2 actions in the top bar; everything else in a tidy overflow menu.
 * - Compare mode = three spacious summary cards (readable previews + Read full answer).
 * - Focus mode = full-width swipeable pager with depth/scale page transitions.
 * - One single-row glass composer.
 */
object FinalShell : VariantEntry {
    override val id = "final_air"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                StudioBackdrop()
                AnimatedContent(
                    targetState = data.page,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.985f, animationSpec = tween(220)))
                            .togetherWith(fadeOut(tween(150)) + scaleOut(targetScale = 0.99f, animationSpec = tween(150)))
                    },
                    label = "pageTransition",
                ) { page ->
                    when (page) {
                        VariantPage.Compare -> CompareAir(data, callbacks)
                        VariantPage.Connect -> ConnectAir(data, callbacks)
                    }
                }
                StudioSheets(data = data, callbacks = callbacks)
            }
        }
    }
}

@Composable
private fun GlassScope.CompareAir(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val features = data.features
    val scheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var focusedName by rememberSaveable { mutableStateOf("") }
    val focused: ProviderId? = focusedName.takeIf { it.isNotBlank() }?.let { runCatching { ProviderId.valueOf(it) }.getOrNull() }
    var viewingTurnId by rememberSaveable { mutableStateOf("") }
    val viewingPrior: TurnData? = data.turns.firstOrNull { it.id == viewingTurnId }
    val activePrompt = viewingPrior?.prompt ?: data.prompt
    val activeLanes = viewingPrior?.lanes ?: data.lanes
    val isBlind = features.blindMode
    val labels = remember(viewingPrior?.id, features.blindLabels) {
        if (viewingPrior != null) app.prism.core.features.BlindLabeler.assign(viewingPrior.id.hashCode().toLong()) else features.blindLabels
    }
    val fontScale = fontScaleMultiplier(features.fontScaleIndex)

    var promptExpanded by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var styleSheetOpen by remember { mutableStateOf(false) }
    var immersive by remember { mutableStateOf(false) }
    var refineLane by remember { mutableStateOf<ProviderId?>(null) }
    var webChooserOpen by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(pageCount = { ProviderId.entries.size })
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (focusedName.isNotBlank()) {
                val p = ProviderId.entries.getOrNull(page)
                if (p != null && focusedName != p.name) focusedName = p.name
            }
        }
    }
    LaunchedEffect(data.prompt) { viewingTurnId = ""; fx.onSelectTurn("") }
    LaunchedEffect(focused) { if (focused == null) immersive = false }

    val usableTargets = ProviderId.entries.filter { p -> p in data.enabledProviders }
    val streamingCount = activeLanes.count { it.isActive }
    val doneCount = activeLanes.count { it.status == LaneStatus.DONE }
    val subtitle = when {
        streamingCount > 0 -> "$streamingCount streaming · $doneCount done"
        isBlind -> "Blind labels · ${usableTargets.size} ready"
        data.demoMode -> "Demo mode · ${usableTargets.size} ready"
        usableTargets.size == 0 -> "No models enabled"
        else -> "${usableTargets.size} model${if (usableTargets.size == 1) "" else "s"} ready"
    }
    val composerHint = when (usableTargets.size) {
        4 -> "Ask all four…"
        3 -> "Ask all three…"
        2 -> "Ask two…"
        1 -> "Ask ${usableTargets[0].displayName}…"
        else -> "Enable a model…"
    }
    val hasAnyAnswer = activeLanes.any { it.text.isNotBlank() || it.isActive || it.errorMessage != null }
    val showEmpty = !hasAnyAnswer && activePrompt.isBlank()
    val inImmersive = immersive && focused != null && !showEmpty

    BackHandler(enabled = inImmersive || focused != null) {
        if (inImmersive) immersive = false else focusedName = ""
    }

    val selectTab: (Int) -> Unit = { index ->
        if (features.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (index == 0) {
            focusedName = ""
            focusManager.clearFocus()
        } else {
            val p = ProviderId.entries[index - 1]
            focusedName = p.name
            scope.launch { pagerState.animateScrollToPage(index - 1, animationSpec = PrismMotion.spatialFloat()) }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
        ) {
            // ---------- Top bar (brand + 2 actions) ----------
            AnimatedVisibility(
                visible = !inImmersive,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(140)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 10.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PrismLogo(size = 24.dp)
                    Spacer(Modifier.width(9.dp))
                    Text("Prism", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 20.sp), color = scheme.onSurface, modifier = Modifier.weight(1f))
                    StudioIconAction(
                        onClick = callbacks.onNewChat,
                        contentDescription = "New chat",
                        tint = scheme.onSurfaceVariant,
                    ) { Icon(Icons.Outlined.AddComment, contentDescription = "New chat", tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp)) }
                    val searchSource = remember { MutableInteractionSource() }
                    StudioIconAction(
                        onClick = fx.onToggleSearch,
                        contentDescription = "Find in answers",
                        active = features.searchOpen,
                        activeColor = scheme.primary,
                        tint = scheme.onSurfaceVariant,
                    ) { Icon(Icons.Filled.Search, contentDescription = "Find in answers", tint = if (features.searchOpen) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(20.dp)) }
                    Box {
                        StudioIconAction(onClick = { menuOpen = true }, contentDescription = "More actions", tint = scheme.onSurfaceVariant) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "More actions", tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, containerColor = scheme.surfaceContainerHigh) {
                            MenuItem("New chat", Icons.Outlined.AddComment) { menuOpen = false; callbacks.onNewChat() }
                            MenuItem("Judge", Icons.Filled.Star) { menuOpen = false; fx.onOpenJudge() }
                            MenuItem("Style", Icons.Filled.Tune) { menuOpen = false; styleSheetOpen = true }
                            MenuItem("Stats", Icons.Filled.ViewColumn) { menuOpen = false; fx.onToggleStats() }
                            MenuItem("Insights", Icons.Filled.ViewAgenda) { menuOpen = false; fx.onToggleInsights() }
                            MenuItem("Templates", Icons.Outlined.ViewCarousel) { menuOpen = false; fx.onToggleTemplates() }
                            MenuItem("Web apps", Icons.Filled.Language) { menuOpen = false; webChooserOpen = true }
                            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))
                            MenuItem(if (isBlind) "Reveal names" else "Blind mode", Icons.Filled.Check) { menuOpen = false; if (isBlind) fx.onRevealBlind() else fx.onToggleBlind() }
                            MenuItem("History", Icons.Outlined.BookmarkBorder) { menuOpen = false; fx.onToggleHistory() }
                            MenuItem("Accounts", Icons.Outlined.Person) { menuOpen = false; callbacks.onOpenConnect() }
                            MenuItem("Settings", Icons.Filled.Settings) { menuOpen = false; callbacks.onOpenSettings() }
                            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))
                            MenuItem("Share", Icons.Outlined.Share) { menuOpen = false; fx.onShare(null) }
                            MenuItem("Export .md", Icons.Outlined.Terminal) { menuOpen = false; fx.onExportFile() }
                            MenuItem(if (features.hapticsEnabled) "Haptics: on" else "Haptics: off", Icons.Filled.Tune) { menuOpen = false; fx.onToggleHaptics() }
                        }
                    }
                }
            }

            // ---------- Prompt card ----------
            AnimatedVisibility(
                visible = !showEmpty && !inImmersive,
                enter = fadeIn(tween(220)) + expandVertically(PrismMotion.spatialSize()),
                exit = fadeOut(tween(140)) + shrinkVertically(PrismMotion.spatialSize()),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 12.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = scheme.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 8.dp)
                            .animateContentSize(PrismMotion.spatialSize()),
                    ) {
                        Text(
                            text = activePrompt,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurface,
                            maxLines = if (promptExpanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth().padding(end = 10.dp).clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClick = { promptExpanded = !promptExpanded },
                            ),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
                            if (data.turns.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    data.turns.forEachIndexed { index, t ->
                                        val selected = viewingPrior?.id == t.id
                                        TurnChipAir("Turn ${index + 1}", selected) { val next = if (selected) "" else t.id; viewingTurnId = next; fx.onSelectTurn(next) }
                                    }
                                    TurnChipAir("Latest", viewingPrior == null) { viewingTurnId = ""; fx.onSelectTurn("") }
                                }
                            } else Spacer(Modifier.weight(1f))
                            StudioIconAction(onClick = fx.onToggleEditPrompt, contentDescription = "Edit prompt", modifier = Modifier.size(36.dp), tint = scheme.onSurfaceVariant) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit prompt", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                            StudioIconAction(onClick = { promptExpanded = !promptExpanded }, contentDescription = if (promptExpanded) "Collapse" else "Expand", modifier = Modifier.size(36.dp), tint = scheme.onSurfaceVariant) {
                                Icon(if (promptExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            // ---------- Search bar (animated in) ----------
            AnimatedVisibility(
                visible = features.searchOpen && !inImmersive,
                enter = fadeIn(tween(180)) + expandVertically(PrismMotion.spatialSize()),
                exit = fadeOut(tween(140)) + shrinkVertically(PrismMotion.spatialSize()),
            ) {
                GlassSearchBar(
                    query = features.searchQuery,
                    onQueryChange = fx.onSearchChange,
                    counts = features.searchCounts,
                    blindMode = isBlind,
                    labels = labels,
                    onClose = fx.onToggleSearch,
                    modifier = Modifier.padding(horizontal = 20.dp).padding(top = 10.dp),
                )
            }

            // ---------- Model tab bar ----------
            AnimatedVisibility(
                visible = !showEmpty && !inImmersive,
                enter = fadeIn(tween(220)) + expandVertically(PrismMotion.spatialSize()),
                exit = fadeOut(tween(140)) + shrinkVertically(PrismMotion.spatialSize()),
            ) {
                AirTabBar(
                    selectedTab = if (focused == null) 0 else ProviderId.entries.indexOf(focused) + 1,
                    blindMode = isBlind,
                    labels = labels,
                    onSelect = selectTab,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 14.dp),
                )
            }

            // ---------- Content ----------
            when {
                showEmpty -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 18.dp),
                    ) {
                        HeroAir(onStarterClick = { fx.onDraftChange(it) })
                        Spacer(Modifier.height(12.dp))
                    }
                }

                focused != null -> {
                    val lane = activeLanes.firstOrNull { it.provider == focused }
                    if (lane != null) {
                        val pageIndex = ProviderId.entries.indexOf(focused)
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp),
                            pageSpacing = 16.dp,
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            beyondViewportPageCount = 1,
                        ) { page ->
                            val pageLane = activeLanes.firstOrNull { it.provider == ProviderId.entries[page] } ?: lane
                            val offset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                            val reduce = LocalReduceMotion.current
                            Box(
                                modifier = Modifier.fillMaxSize().graphicsLayer {
                                    if (!reduce) {
                                        val s = 1f - 0.05f * offset
                                        scaleX = s; scaleY = s
                                        alpha = 1f - 0.35f * offset
                                    }
                                    transformOrigin = TransformOrigin.Center
                                },
                            ) {
                                FocusCardAir(
                                    lane = pageLane,
                                    blindMode = isBlind,
                                    labels = labels,
                                    highlightQuery = features.searchQuery,
                                    fontScale = fontScale,
                                    speaking = features.speakingProvider == pageLane.provider,
                                    immersive = inImmersive,
                                    callbacks = callbacks,
                                    onToggleImmersive = { immersive = !immersive },
                                    onRefine = { refineLane = pageLane.provider },
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 12.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AnimatedVisibility(
                            visible = features.statsExpanded,
                            enter = fadeIn(tween(200)) + expandVertically(PrismMotion.spatialSize()),
                            exit = fadeOut(tween(140)) + shrinkVertically(PrismMotion.spatialSize()),
                        ) {
                            RoundStatsCard(lanes = activeLanes, blindMode = isBlind, labels = labels, modifier = Modifier.fillMaxWidth())
                        }
                        activeLanes.forEachIndexed { idx, lane ->
                            StaggeredAppear(index = idx, key = activePrompt.ifBlank { "turn-${lane.provider.name}" }) {
                                SummaryCardAir(
                                    lane = lane,
                                    blindMode = isBlind,
                                    labels = labels,
                                    highlightQuery = features.searchQuery,
                                    callbacks = callbacks,
                                    onOpen = {
                                        focusedName = lane.provider.name
                                        if (features.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch { pagerState.animateScrollToPage(ProviderId.entries.indexOf(lane.provider), animationSpec = PrismMotion.spatialFloat()) }
                                    },
                                )
                            }
                        }

                    }
                }
            }

            // ---------- Single-row glass composer ----------
            AnimatedVisibility(
                visible = !inImmersive,
                enter = fadeIn(tween(220)) + slideInVertically(PrismMotion.spatialOffset()) { it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(PrismMotion.spatialOffset()) { it / 2 },
            ) {
                AirComposer(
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
                    modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)).padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 10.dp),
                )
            }
        }

        // Immersive floating exit pill
        AnimatedVisibility(
            visible = inImmersive,
            enter = fadeIn(tween(220)) + slideInVertically(PrismMotion.spatialOffset()) { it },
            exit = fadeOut(tween(140)) + slideOutVertically(PrismMotion.spatialOffset()) { it },
            modifier = Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.navigationBars).padding(bottom = 16.dp),
        ) {
            GlassPill(
                onClick = { immersive = false },
                height = 46.dp,
                tintAlpha = 0.7f,
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Exit reading", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }

    if (styleSheetOpen) {
        PromptStyleSheet(
            selected = features.promptPreset,
            onSelect = { fx.onSelectPreset(it); styleSheetOpen = false },
            onClose = { styleSheetOpen = false },
        )
    }
    refineLane?.let { provider ->
        val lane = activeLanes.firstOrNull { it.provider == provider }
        if (lane != null) {
            RefineSheet(
                lane = lane,
                onRewrite = { mode -> fx.onRewriteLane(provider, mode); refineLane = null },
                onRegenerate = { callbacks.onRetryLane(provider); refineLane = null },
                onClose = { refineLane = null },
            )
        }
    }
    if (webChooserOpen) {
        WebChooserSheet(prompt = activePrompt, onClose = { webChooserOpen = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WebChooserSheet(prompt: String, onClose: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = scheme.surfaceContainerLow) {
        Column(
            modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Web apps", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
            Text("Provider sites with your own sign-in.", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            ProviderId.entries.forEach { p ->
                Surface(
                    color = scheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button) {
                        onClose()
                        context.startActivity(WebAppActivity.intent(context, p, prompt))
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ProviderMark(provider = p, size = 20.dp, color = p.brandColor)
                        Text(p.displayName, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = scheme.onSurface, modifier = Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val tint = if (active) scheme.primary else scheme.onSurfaceVariant
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier.size(42.dp).pressScale(source).clip(CircleShape).clickable(
            interactionSource = source, indication = null, role = Role.Button, onClickLabel = label, onClick = onClick,
        ),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(19.dp)) }
}

@Composable
private fun HeroAir(onStarterClick: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val starters = remember {
        listOf(
            "Explain the tradeoffs between Rust and Go for a CLI file-sync tool",
            "Write a production-ready retry helper with exponential backoff and jitter",
            "Review my architecture: a mobile app with offline sync and conflict resolution",
        )
    }
    Column(modifier = Modifier.fillMaxWidth().padding(top = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Spacer(Modifier.height(6.dp))
        Text("Four models.\nOne question.", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, lineHeight = 34.sp), color = scheme.onSurface)
        Text("ChatGPT, Claude, Gemini, and DeepSeek answer in parallel.", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        starters.forEach { starter ->
            Surface(color = scheme.surfaceContainerLow, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(role = Role.Button) { onStarterClick(starter) }) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(starter, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp), color = scheme.onSurface, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RefineSheet(lane: LaneUi, onRewrite: (String) -> Unit, onRegenerate: () -> Unit, onClose: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = scheme.surfaceContainerLow) {
        Column(
            modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Refine", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
            listOf("shorter" to "Shorter", "eli5" to "Simpler", "detail" to "More detailed").forEach { (mode, label) ->
                Surface(color = scheme.surfaceContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button) { onRewrite(mode) }) {
                    Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                        Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = scheme.onSurface)
                    }
                }
            }
            Surface(color = scheme.surfaceContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button) { onRegenerate() }) {
                Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                    Text("Regenerate", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = scheme.onSurface)
                }
            }
        }
    }
}

/** Minimal Connections page: provider mark + name, one status, compact actions, no marketing copy. */
@Composable
private fun GlassScope.ConnectAir(data: VariantData, callbacks: VariantCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val fx = callbacks.fx
    val connections = data.connections
    val context = LocalContext.current
    var keyProvider by remember { mutableStateOf<ProviderId?>(null) }
    var apiKey by remember { mutableStateOf("") }
    var confirmDisconnect by remember { mutableStateOf<ProviderId?>(null) }
    var customProvider by remember { mutableStateOf<ProviderId?>(null) }
    var customModel by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StudioIconAction(onClick = callbacks.onBackFromConnect, contentDescription = "Back", tint = scheme.onSurface, modifier = Modifier.size(44.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = scheme.onSurface, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(6.dp))
            Text("Connections", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface, modifier = Modifier.weight(1f))
            StudioIconAction(onClick = callbacks.onOpenSettings, contentDescription = "Settings", tint = scheme.onSurfaceVariant, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 10.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            connections.forEach { conn ->
                val provider = conn.provider
                Surface(color = scheme.surfaceContainerLow, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProviderMark(provider = provider, size = 22.dp, color = provider.brandColor)
                            Spacer(Modifier.width(10.dp))
                            Text(provider.displayName, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = scheme.onSurface, modifier = Modifier.weight(1f))
                            if (conn.isConnected) {
                                Icon(Icons.Filled.Check, contentDescription = "Connected", tint = scheme.primary, modifier = Modifier.size(18.dp))
                            } else {
                                Text("Not connected", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                            }
                        }
                        if (conn.isConnected) {
                            if (conn.accountLabel.isNotBlank()) Text(conn.accountLabel, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val models = remember(provider, conn.modelId) { val base = app.prism.core.model.suggestedModels(provider); if (conn.modelId.isNotBlank() && conn.modelId !in base) base + conn.modelId else base }
                                models.forEach { model ->
                                    val sel = model == conn.modelId
                                    Surface(
                                        color = if (sel) scheme.primary else scheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.height(34.dp).clip(RoundedCornerShape(50)).clickable(role = Role.RadioButton) { callbacks.onModelChange(provider, model) },
                                    ) {
                                        Box(Modifier.padding(horizontal = 11.dp), contentAlignment = Alignment.Center) {
                                            Text(friendlyModel(model), style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = if (sel) scheme.onPrimary else scheme.onSurfaceVariant, maxLines = 1)
                                        }
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { callbacks.onTestConnection(provider) }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)) { Text("Test", style = MaterialTheme.typography.labelMedium) }
                                TextButton(onClick = { customProvider = if (customProvider == provider) null else provider; customModel = "" }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)) { Text("Model ID", style = MaterialTheme.typography.labelMedium) }
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { context.startActivity(WebAppActivity.intent(context, provider)) }, modifier = Modifier.size(40.dp)) {
                                    Icon(Icons.Filled.Language, contentDescription = "Open ${provider.displayName} web", tint = scheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                                }
                                TextButton(onClick = { confirmDisconnect = provider }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)) { Text("Disconnect", style = MaterialTheme.typography.labelMedium, color = scheme.error) }
                            }
                            if (customProvider == provider) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = customModel, onValueChange = { customModel = it }, singleLine = true, placeholder = { Text("Model ID", style = MaterialTheme.typography.bodySmall) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                                    Button(onClick = { if (customModel.isNotBlank()) { callbacks.onModelChange(provider, customModel.trim()); customProvider = null; customModel = "" } }, enabled = customModel.isNotBlank()) { Text("Set") }
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                if (provider == ProviderId.DEEPSEEK) {
                                    Button(onClick = { keyProvider = if (keyProvider == provider) null else provider; apiKey = "" }, shape = RoundedCornerShape(24.dp), modifier = Modifier.height(46.dp).weight(1f)) {
                                        Text("Add API key", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                                    }
                                } else {
                                    Button(onClick = { callbacks.onSignInOAuth(provider) }, shape = RoundedCornerShape(24.dp), modifier = Modifier.height(46.dp).weight(1f)) {
                                        Text("Sign in with ${if (provider == ProviderId.GEMINI) "Google" else provider.displayName}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                                    }
                                    IconButton(onClick = { keyProvider = if (keyProvider == provider) null else provider; apiKey = "" }, modifier = Modifier.size(44.dp)) {
                                        Icon(Icons.Outlined.Key, contentDescription = "API key", tint = scheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                                    }
                                }
                                IconButton(onClick = { context.startActivity(WebAppActivity.intent(context, provider)) }, modifier = Modifier.size(44.dp)) {
                                    Icon(Icons.Filled.Language, contentDescription = "Open ${provider.displayName} web", tint = scheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                                }
                            }
                            if (keyProvider == provider) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, singleLine = true, visualTransformation = PasswordVisualTransformation(), placeholder = { Text("API key", style = MaterialTheme.typography.bodySmall) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                                    Button(onClick = { callbacks.onSaveApiKey(provider, apiKey.trim()); apiKey = ""; keyProvider = null }, enabled = apiKey.isNotBlank()) { Text("Save") }
                                }
                            }
                        }
                    }
                }
            }
            Surface(color = scheme.surfaceContainerLow, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text("Demo mode", style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface, modifier = Modifier.weight(1f))
                        Switch(checked = data.demoMode, onCheckedChange = callbacks.onDemoModeChange)
                    }
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text("Haptics", style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface, modifier = Modifier.weight(1f))
                        Switch(checked = data.features.hapticsEnabled, onCheckedChange = { fx.onToggleHaptics() })
                    }
                }
            }
            Text("Credentials are encrypted on this device with Android Keystore.", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
        }
    }

    confirmDisconnect?.let { provider ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDisconnect = null },
            title = { Text("Disconnect ${provider.displayName}?") },
            confirmButton = { TextButton(onClick = { callbacks.onDisconnect(provider); confirmDisconnect = null }) { Text("Disconnect", color = scheme.error) } },
            dismissButton = { TextButton(onClick = { confirmDisconnect = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun MenuItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        onClick = onClick,
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
    )
}

@Composable
private fun TurnChipAir(label: String, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val bg by animateColorAsState(if (selected) scheme.primary else scheme.surfaceContainerHigh, PrismMotion.fade(), label = "turnChipBg")
    val fg by animateColorAsState(if (selected) scheme.onPrimary else scheme.onSurfaceVariant, PrismMotion.fade(), label = "turnChipFg")
    Surface(color = bg, shape = RoundedCornerShape(50), modifier = Modifier.height(30.dp).clip(RoundedCornerShape(50)).clickable(role = Role.Tab, onClick = onClick)) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp), color = fg)
        }
    }
}

/** Segmented tab bar with a spring-driven sliding pill: All · each enabled provider. */
@Composable
private fun AirTabBar(
    selectedTab: Int,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val reduce = LocalReduceMotion.current
    val fraction by animateFloatAsState(
        targetValue = selectedTab.coerceIn(0, 3).toFloat(),
        animationSpec = if (reduce) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.76f, stiffness = 430f),
        label = "airTabFraction",
    )
    val tabLabels = listOf("All") + ProviderId.entries.map { p -> if (blindMode) labels[p] ?: "?" else p.displayName }

    BoxWithConstraints(
        modifier = modifier.height(46.dp).clip(RoundedCornerShape(23.dp)).background(scheme.surfaceContainerHigh),
    ) {
        val slot = maxWidth / tabLabels.size.toFloat()
        Box(
            modifier = Modifier
                .offset { IntOffset(with(density) { (slot * fraction + 3.dp).toPx() }.toInt(), 0) }
                .padding(vertical = 3.dp)
                .width(slot - 6.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(scheme.primary),
        )
        Row(Modifier.fillMaxSize()) {
            tabLabels.forEachIndexed { index, label ->
                val isSelected = index == selectedTab
                val fg by animateColorAsState(if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant, PrismMotion.fade(), label = "airTabFg$index")
                val source = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .weight(1f).fillMaxHeight()
                        .pressScale(source)
                        .clickable(interactionSource = source, indication = null, role = Role.Tab, onClick = { onSelect(index) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Spacious summary card shown in Compare mode: readable preview + Read full answer. */
@Composable
private fun SummaryCardAir(
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    callbacks: VariantCallbacks,
    onOpen: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val demo = isDemoLaneR21(lane)
    val displayName = app.prism.core.features.BlindLabeler.displayName(lane.provider, blindMode, labels)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(if (pressed && !reduce) 0.985f else 1f, spring(dampingRatio = 0.75f, stiffness = 500f), label = "summaryPress")

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().graphicsLayer { scaleX = scale; scaleY = scale }.clip(RoundedCornerShape(24.dp)).clickable(
            interactionSource = source, indication = null, role = Role.Button,
            onClickLabel = "Read full $displayName answer", onClick = onOpen,
        ),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (blindMode) {
                    Box(Modifier.size(30.dp).clip(CircleShape).background(scheme.tertiaryContainer), contentAlignment = Alignment.Center) {
                        Text(labels[lane.provider] ?: "?", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = scheme.onTertiaryContainer)
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 22.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(10.dp))
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(displayName, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold), color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = summaryStatus(lane, demo),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 11.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(scheme.primary).clickable(role = Role.Button, onClickLabel = "Stop ${lane.provider.displayName}") { callbacks.onStopLane(lane.provider) },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onPrimary, modifier = Modifier.size(16.dp)) }
                } else if (lane.text.isNotBlank()) {
                    StudioIconAction(onClick = { callbacks.onCopy(lane.text) }, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    }
                }
            }
            if (lane.isActive) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp).height(10.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            Spacer(Modifier.height(10.dp))
            when {
                lane.excluded && lane.status == LaneStatus.IDLE -> Text("Not asked this turn.", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                lane.status == LaneStatus.ERROR -> Text(lane.errorMessage?.takeIf { it.isNotBlank() } ?: "No response.", style = MaterialTheme.typography.bodyMedium, color = scheme.error, maxLines = 4, overflow = TextOverflow.Ellipsis)
                lane.text.isBlank() -> Text(
                    when {
                        lane.authLabel == "Web app" && lane.isActive -> "Opening ${lane.provider.displayName} web…"
                        lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> if (demo) "Streaming sample…" else "Connecting…"
                        lane.status == LaneStatus.CANCELLED -> "Stopped."
                        !lane.connected -> "Account not connected."
                        else -> "No answer yet."
                    },
                    style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant,
                )
                else -> {
                    val preview = remember(lane.text) { plainPreview(lane.text, maxChars = 420) }
                    Text(
                        text = highlightPlain(preview, highlightQuery, scheme),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp, lineHeight = 22.sp),
                        color = scheme.onSurface.copy(alpha = 0.86f),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (lane.text.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Read full answer", tint = scheme.primary, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

private fun summaryStatus(lane: LaneUi, demo: Boolean): String = when {
    lane.authLabel == "Web app" && (lane.status == LaneStatus.DONE || lane.status == LaneStatus.CONNECTING) -> "Web app"
    demo && lane.isActive -> "Live"
    demo && lane.status == LaneStatus.DONE -> "Sample"
    lane.status == LaneStatus.STREAMING -> formatSeconds(lane.elapsedMs)
    lane.status == LaneStatus.DONE -> formatSeconds(lane.elapsedMs)
    lane.status == LaneStatus.CONNECTING -> "Connecting"
    lane.status == LaneStatus.ERROR -> "Failed"
    lane.status == LaneStatus.CANCELLED -> "Stopped"
    lane.status == LaneStatus.IDLE -> if (lane.excluded) "Skipped" else if (lane.connected) "Ready" else "Offline"
    else -> ""
}

/** Full-width Focus card inside the swipeable pager. */
@Composable
private fun FocusCardAir(
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    highlightQuery: String,
    fontScale: Float,
    speaking: Boolean,
    immersive: Boolean,
    callbacks: VariantCallbacks,
    onToggleImmersive: () -> Unit,
    onRefine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val fx = callbacks.fx
    val demo = isDemoLaneR21(lane)
    val displayName = app.prism.core.features.BlindLabeler.displayName(lane.provider, blindMode, labels)
    val scrollState = rememberScrollState()

    Surface(modifier = modifier, shape = RoundedCornerShape(28.dp), color = scheme.surfaceContainerLow) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp, top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (blindMode) {
                    Box(Modifier.size(32.dp).clip(CircleShape).background(scheme.tertiaryContainer), contentAlignment = Alignment.Center) {
                        Text(labels[lane.provider] ?: "?", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = scheme.onTertiaryContainer)
                    }
                } else {
                    ProviderMark(provider = lane.provider, size = 24.dp, color = lane.provider.brandColor)
                }
                Spacer(Modifier.width(12.dp))
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(displayName, style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, fontWeight = FontWeight.SemiBold), color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (lane.authLabel == "Web app") "Web app" else if (demo) (if (lane.isActive) "Live" else "Sample") else lensStatusR21(lane, blindMode),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(CircleShape).background(scheme.primary).clickable(role = Role.Button, onClickLabel = "Stop ${lane.provider.displayName}") { callbacks.onStopLane(lane.provider) },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = scheme.onPrimary, modifier = Modifier.size(17.dp)) }
                } else if (lane.text.isNotBlank()) {
                    StudioIconAction(onClick = { callbacks.onCopy(lane.text) }, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(42.dp)) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
                StudioIconAction(onClick = onToggleImmersive, contentDescription = if (immersive) "Exit reading mode" else "Reading mode", active = immersive, activeColor = scheme.primary, tint = scheme.onSurfaceVariant, modifier = Modifier.size(42.dp)) {
                    Icon(if (immersive) Icons.Filled.Close else Icons.Filled.ViewAgenda, contentDescription = "Reading mode", tint = if (immersive) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
            AnimatedVisibility(visible = lane.isActive, enter = fadeIn(tween(150)) + expandVertically(PrismMotion.spatialSize()), exit = fadeOut(tween(150)) + shrinkVertically(PrismMotion.spatialSize())) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 6.dp).height(10.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 20.dp),
                ) {
                    when {
                        lane.excluded && lane.status == LaneStatus.IDLE -> Text("Not asked this turn.", style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
                        lane.status == LaneStatus.ERROR -> {
                            Text(lane.errorMessage?.takeIf { it.isNotBlank() } ?: "No response from $displayName.", style = MaterialTheme.typography.bodyLarge, color = scheme.error)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                androidx.compose.material3.Button(onClick = { callbacks.onRetryLane(lane.provider) }, shape = RoundedCornerShape(22.dp), modifier = Modifier.heightIn(min = 44.dp)) { Text("Retry") }
                                TextButton(onClick = callbacks.onOpenConnect, modifier = Modifier.heightIn(min = 44.dp)) { Text("Accounts") }
                            }
                        }
                        lane.text.isBlank() -> Text(
                            when {
                                lane.authLabel == "Web app" && lane.isActive -> "Waiting for ${displayName} web…"
                                lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> if (demo) "Streaming sample…" else "Waiting for first token…"
                                lane.status == LaneStatus.CANCELLED -> "Stopped."
                                !lane.connected -> "Account not connected."
                                else -> "Ask below to compare."
                            },
                            style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant,
                        )
                        else -> {
                            MarkdownText(
                                markdown = lane.text,
                                onCopyCode = { callbacks.onCopy(it) },
                                showCursor = lane.status == LaneStatus.STREAMING,
                                highlightQuery = highlightQuery,
                                fontScale = fontScale,
                            )
                            if (!lane.isActive) {
                                Spacer(Modifier.height(18.dp))
                                HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.45f))
                                Spacer(Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                    FocusAction(Icons.Filled.ThumbUp, "Helpful", active = lane.vote > 0) { fx.onVote(lane.provider, 1) }
                                    FocusAction(Icons.Filled.ThumbDown, "Not helpful", active = lane.vote < 0) { fx.onVote(lane.provider, -1) }
                                    FocusAction(Icons.Filled.Star, "Best answer", active = lane.isBest) { fx.onVoteBest(lane.provider) }
                                    FocusAction(Icons.AutoMirrored.Filled.VolumeUp, if (speaking) "Stop reading aloud" else "Read aloud", active = speaking) { fx.onSpeak(lane.provider) }
                                    FocusAction(Icons.Outlined.ContentCopy, "Copy") { callbacks.onCopy(lane.text) }
                                    FocusAction(Icons.Outlined.Share, "Share") { fx.onShare(lane.provider) }
                                    FocusAction(Icons.Filled.Tune, "Refine") { onRefine() }
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(24.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainerLow))),
                )
            }
        }
    }
}

/** Single-row glass composer: attach · input · mic · Send/Stop (plus attachment thumbnails when present). */
@Composable
private fun GlassScope.AirComposer(
    draft: String,
    onDraftChange: (String) -> Unit,
    streaming: Boolean,
    placeholder: String,
    images: List<ImageAttachmentUi>,
    onRemoveImage: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onPickImages: () -> Unit,
    onVoice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(60.dp).copy(strength = 110f) }
    val canSend = draft.isNotBlank() || images.isNotEmpty()
    val actionEnabled = streaming || canSend
    val sendSource = remember { MutableInteractionSource() }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AnimatedVisibility(
            visible = images.isNotEmpty(),
            enter = fadeIn(tween(180)) + expandVertically(PrismMotion.spatialSize()),
            exit = fadeOut(tween(140)) + shrinkVertically(PrismMotion.spatialSize()),
        ) {
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(start = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                images.forEach { img ->
                    Box(Modifier.size(54.dp).clip(RoundedCornerShape(14.dp))) {
                        Image(bitmap = img.thumb, contentDescription = "Attached image", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).size(20.dp).clip(CircleShape).background(scheme.surface.copy(alpha = 0.9f)).clickable(role = Role.Button, onClickLabel = "Remove image") { onRemoveImage(img.id) },
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Filled.Close, contentDescription = "Remove image", tint = scheme.onSurface, modifier = Modifier.size(12.dp)) }
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .glass(cornerRadius = 30.dp, tint = scheme.primaryContainer.copy(alpha = 0.74f), appearance = appearance)
                .padding(start = 6.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StudioIconAction(onClick = onPickImages, contentDescription = "Attach image", tint = scheme.onPrimaryContainer, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Outlined.Image, contentDescription = "Attach image", tint = scheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
            }
            TextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier.weight(1f),
                minLines = 1,
                maxLines = 3,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, color = scheme.onPrimaryContainer),
                placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), color = scheme.onPrimaryContainer.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent, errorContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent, errorIndicatorColor = Color.Transparent,
                    cursorColor = scheme.primary, focusedTextColor = scheme.onPrimaryContainer, unfocusedTextColor = scheme.onPrimaryContainer,
                    focusedPlaceholderColor = scheme.onPrimaryContainer.copy(alpha = 0.72f), unfocusedPlaceholderColor = scheme.onPrimaryContainer.copy(alpha = 0.72f),
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                keyboardActions = KeyboardActions(),
            )
            StudioIconAction(onClick = onVoice, contentDescription = "Voice input", tint = scheme.onPrimaryContainer, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Outlined.Mic, contentDescription = "Voice input", tint = scheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .pressScale(sendSource, enabled = actionEnabled)
                    .clip(CircleShape)
                    .background(if (actionEnabled) scheme.primary else scheme.onPrimaryContainer.copy(alpha = 0.12f))
                    .clickable(
                        interactionSource = sendSource, indication = null, enabled = actionEnabled, role = Role.Button,
                        onClickLabel = if (streaming) "Stop all responses" else "Send question",
                        onClick = { if (streaming) onStop() else onSend() },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (streaming) Icons.Filled.Stop else Icons.Filled.Send,
                    contentDescription = if (streaming) "Stop all responses" else "Send",
                    tint = if (actionEnabled) scheme.onPrimary else scheme.onPrimaryContainer.copy(alpha = 0.38f),
                    modifier = Modifier.size(if (streaming) 18.dp else 17.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PromptStyleSheet(selected: String, onSelect: (String) -> Unit, onClose: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = scheme.surfaceContainerLow) {
        Column(
            modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Style", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
            PromptPresets.all.forEach { preset ->
                val isSel = preset.id == selected
                Surface(
                    color = if (isSel) scheme.primaryContainer else scheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(16.dp)).clickable(role = Role.RadioButton) { onSelect(preset.id) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(preset.label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = if (isSel) scheme.onPrimaryContainer else scheme.onSurface, modifier = Modifier.weight(1f))
                        if (isSel) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = scheme.primary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/** Strips Markdown syntax to a clean plain-text preview for Compare summary cards. */
private fun plainPreview(markdown: String, maxChars: Int = 420): String {
    var s = markdown.replace("\r\n", "\n")
    s = s.replace(Regex("```[\\s\\S]*?```"), " [code] ")
    s = s.replace(Regex("\\[([^\\]]*)\\]\\([^)]*\\)"), "$1")
    s = s.replace(Regex("(?m)^#{1,6}\\s*"), "")
    s = s.replace(Regex("(?m)^\\s*[-*•]\\s+"), "• ")
    s = s.replace("**", "").replace("__", "").replace("`", "").replace("*", "")
    s = s.replace(Regex("[ \\t]+"), " ").replace(Regex("\\n{2,}"), "\n").trim()
    if (s.length > maxChars) {
        val cut = s.take(maxChars).substringBeforeLast(' ').ifBlank { s.take(maxChars) }
        return cut.trimEnd(' ', ',', ';', '.', ':') + "…"
    }
    return s
}

private fun highlightPlain(text: String, query: String, scheme: androidx.compose.material3.ColorScheme): androidx.compose.ui.text.AnnotatedString {
    val base = androidx.compose.ui.text.AnnotatedString(text)
    if (query.trim().length < 2) return base
    return app.prism.core.features.SearchHighlighter.highlight(base, query, scheme.primary.copy(alpha = 0.32f), scheme.onSurface)
}
