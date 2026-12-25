@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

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
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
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
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
import kotlinx.coroutines.launch

/**
 * Production shell built on the unanimous blind-tournament winner (v1 "Triptych Lens"),
 * refined through blind-judge ballots and multi-critic QA / UX / design reviews.
 */
object ProductionShell : VariantEntry {
    override val id = "production"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                PrismBackdrop()
                when (data.page) {
                    VariantPage.Compare -> CompareProduction(data, callbacks)
                    VariantPage.Connect -> ConnectProduction(data, callbacks)
                }
            }
        }
    }
}

private val TAB_LABELS = listOf("All", "ChatGPT", "Claude", "Gemini")

private fun isDemoLane(lane: LaneUi): Boolean = lane.authLabel.contains("Demo", ignoreCase = true)

@Composable
private fun GlassScope.CompareProduction(data: VariantData, callbacks: VariantCallbacks) {
    var focusedName by rememberSaveable { mutableStateOf("") }
    val focused: ProviderId? = focusedName.takeIf { it.isNotBlank() }?.let {
        runCatching { ProviderId.valueOf(it) }.getOrNull()
    }
    var viewingTurnId by rememberSaveable { mutableStateOf("") }
    val viewingPrior: TurnData? = data.turns.firstOrNull { it.id == viewingTurnId }

    val activePrompt = viewingPrior?.prompt ?: data.prompt
    val activeLanes = viewingPrior?.lanes ?: data.lanes

    var promptExpanded by remember { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(data.prompt) { viewingTurnId = "" }

    val sendDraft = {
        val question = draft.trim()
        if (question.isNotEmpty()) {
            callbacks.onSend(question)
            draft = ""
            viewingTurnId = ""
            focusManager.clearFocus()
        }
    }

    val usableTargets = ProviderId.entries.filter { p ->
        p in data.enabledProviders && (data.demoMode || data.connections.firstOrNull { c -> c.provider == p }?.isConnected == true)
    }
    val composerHint = when (usableTargets.size) {
        3 -> "Ask all three"
        2 -> "Ask selected two"
        1 -> "Ask ${usableTargets[0].displayName}"
        else -> "Select models to ask"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 12.dp, top = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Prism",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            GlassPill(
                onClick = callbacks.onOpenConnect,
                height = 40.dp,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                tintAlpha = 0.62f,
                contentPadding = PaddingValues(horizontal = 13.dp),
            ) {
                Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Accounts", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp))
            }
            Spacer(Modifier.width(8.dp))
            GlassIconButton(
                onClick = callbacks.onOpenSettings,
                size = GlassButtonSize.Small,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                tintAlpha = 0.62f,
            ) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings and history", modifier = Modifier.size(18.dp))
            }
        }

        PromptHeader(
            title = if (viewingPrior != null) "Earlier turn" else data.conversationTitle,
            prompt = activePrompt,
            expanded = promptExpanded,
            onToggle = { promptExpanded = !promptExpanded },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        )

        // Compact turn-history strip: browse prior Q&A turns of this conversation without losing 1:1 layout.
        if (data.turns.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                data.turns.forEachIndexed { index, t ->
                    val selected = viewingPrior?.id == t.id
                    TurnChip(
                        label = "Turn ${index + 1}",
                        selected = selected,
                        onClick = { viewingTurnId = if (selected) "" else t.id },
                    )
                }
                TurnChip(label = "Latest", selected = viewingPrior == null, onClick = { viewingTurnId = "" })
            }
        } else {
            Spacer(Modifier.height(6.dp))
        }

        AnimatedContent(
            targetState = focused,
            modifier = Modifier.fillMaxWidth().weight(1f),
            transitionSpec = {
                (fadeIn(tween(160)) + scaleIn(initialScale = 0.97f, animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)))
                    .togetherWith(fadeOut(tween(110)) + scaleOut(targetScale = 0.98f, animationSpec = tween(100)))
            },
            label = "productionLensMorph",
        ) { target ->
            val targetLane = activeLanes.firstOrNull { it.provider == target }
            if (target == null || targetLane == null) {
                Triptych(
                    lanes = activeLanes,
                    turnKey = activePrompt,
                    callbacks = callbacks,
                    onOpenLens = { p -> focusedName = p.name },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                FocusedLens(
                    lanes = activeLanes,
                    lane = targetLane,
                    turnKey = activePrompt,
                    callbacks = callbacks,
                    onSwitch = { p -> focusedName = p.name },
                    onCollapse = { focusedName = "" },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Dedicated bottom band in layout flow: never overlaps answer text.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val selectedTab = when (focused) {
                null -> 0
                ProviderId.CHATGPT -> 1
                ProviderId.CLAUDE -> 2
                ProviderId.GEMINI -> 3
                ProviderId.DEEPSEEK -> 4
            }
            LensSegmentedBar(
                selectedTab = selectedTab,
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
            ComposerPill(
                value = draft,
                onValueChange = { draft = it },
                streaming = data.streaming,
                placeholder = composerHint,
                onSend = { sendDraft() },
                onStop = callbacks.onStopAll,
                modifier = Modifier.fillMaxWidth(),
            )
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
private fun GlassScope.LensSegmentedBar(selectedTab: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(50.dp).copy(strength = 110f) }
    val density = LocalDensity.current
    val fractionAnim by animateFloatAsState(
        targetValue = selectedTab.coerceIn(0, 3).toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 440f),
        label = "lensTabFraction",
    )
    val pillColor by animateColorAsState(
        targetValue = scheme.primary,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "lensPillColor",
    )

    BoxWithConstraints(
        modifier = modifier
            .height(50.dp)
            .glass(
                cornerRadius = 25.dp,
                tint = scheme.primaryContainer.copy(alpha = 0.62f),
                appearance = appearance,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        val slotWidth = maxWidth / 4f
        Box(
            modifier = Modifier
                .offset {
                    val dx = with(density) { (slotWidth * fractionAnim + 3.dp).toPx() }
                    IntOffset(dx.toInt(), 0)
                }
                .width(slotWidth - 6.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(pillColor),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            TAB_LABELS.forEachIndexed { index, label ->
                val isSelected = index == selectedTab
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) scheme.onPrimary else scheme.onPrimaryContainer,
                    animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                    label = "lensTextColor$index",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Tab,
                            onClickLabel = if (index == 0) "Show all three answers" else "Focus $label full width",
                        ) { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PromptHeader(title: String, prompt: String, expanded: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = scheme.surfaceContainer) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClick = onToggle,
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).animateContentSize()) {
                if (title.isNotBlank() && (prompt.isBlank() || !prompt.startsWith(title.take(18)))) {
                    Text(text = title, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                modifier = Modifier.padding(start = 8.dp).size(20.dp),
            )
        }
    }
}

private fun Modifier.laneScrollbar(scroll: ScrollState, color: Color): Modifier =
    drawWithContent {
        drawContent()
        val max = scroll.maxValue.toFloat()
        if (max > 1f) {
            val trackH = size.height
            val total = trackH + max
            val thumbH = (trackH * trackH / total).coerceAtLeast(28f).coerceAtMost(trackH)
            val thumbY = (scroll.value.toFloat() / max) * (trackH - thumbH)
            val w = 2.5.dp.toPx()
            drawRoundRect(
                color = color,
                topLeft = Offset(size.width - w - 2.dp.toPx(), thumbY),
                size = Size(w, thumbH),
                cornerRadius = CornerRadius(w / 2, w / 2),
            )
        }
    }

@Composable
private fun Triptych(lanes: List<LaneUi>, turnKey: String, callbacks: VariantCallbacks, onOpenLens: (ProviderId) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(start = 8.dp, end = 8.dp, top = 2.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        lanes.forEachIndexed { _, lane ->
            TriptychPane(
                lane = lane,
                turnKey = turnKey,
                callbacks = callbacks,
                onOpenLens = { onOpenLens(lane.provider) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun TriptychPane(lane: LaneUi, turnKey: String, callbacks: VariantCallbacks, onOpenLens: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val demo = isDemoLane(lane)

    LaunchedEffect(turnKey) { scrollState.scrollTo(0) }

    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            PaneMasthead(
                lane = lane,
                demo = demo,
                onClick = onOpenLens,
                onStop = { callbacks.onStopLane(lane.provider) },
                onCopy = { callbacks.onCopy(lane.text) },
            )
            Box(modifier = Modifier.fillMaxWidth().height(10.dp), contentAlignment = Alignment.Center) {
                if (lane.isActive) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(8.dp),
                        color = scheme.primary,
                        trackColor = scheme.surfaceContainerHighest,
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .laneScrollbar(scrollState, scheme.onSurfaceVariant.copy(alpha = 0.30f))
                        .verticalScroll(scrollState)
                        .padding(start = 10.dp, end = 11.dp, top = 10.dp, bottom = 22.dp),
                ) {
                    LaneAnswer(lane = lane, callbacks = callbacks, compact = true)
                    if (lane.status == LaneStatus.CANCELLED) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Text("Stopped", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                            Spacer(Modifier.width(6.dp))
                            TextButton(
                                onClick = { callbacks.onRetryLane(lane.provider) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 36.dp),
                            ) { Text("Retry", style = MaterialTheme.typography.labelMedium) }
                        }
                    }
                }
                // Soft bottom fade so lines never hard-clip mid-glyph at pane edge.
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(20.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainer))),
                )
            }
        }
    }
}

@Composable
private fun PaneMasthead(lane: LaneUi, demo: Boolean, onClick: () -> Unit, onStop: () -> Unit, onCopy: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Button,
                onClickLabel = "Open ${lane.provider.displayName} full width",
                onClick = onClick,
            )
            .padding(start = 10.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(provider = lane.provider, size = 15.dp, color = lane.provider.brandColor)
                Spacer(Modifier.width(5.dp))
                Text(
                    text = lane.provider.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = livePaneStatusLine(lane, demo),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.5.sp, letterSpacing = 0.sp),
                color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        when {
            lane.isActive -> MastheadIconButton(onClick = onStop, label = "Stop ${lane.provider.displayName}") {
                Icon(Icons.Filled.Stop, contentDescription = "Stop ${lane.provider.displayName}", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
            lane.text.isNotBlank() -> MastheadIconButton(onClick = onCopy, label = "Copy ${lane.provider.displayName} answer") {
                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy ${lane.provider.displayName} answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun MastheadIconButton(onClick: () -> Unit, label: String, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Button,
                onClickLabel = label,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun FocusedLens(
    lanes: List<LaneUi>,
    lane: LaneUi,
    turnKey: String,
    callbacks: VariantCallbacks,
    onSwitch: (ProviderId) -> Unit,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    LaunchedEffect(turnKey, lane.provider) { scrollState.scrollTo(0) }
    val idx = lanes.indexOfFirst { it.provider == lane.provider }.coerceAtLeast(0)
    val nextProvider = lanes.getOrNull(((idx + 1) % lanes.size.coerceAtLeast(1)))?.provider
    val demo = isDemoLane(lane)

    Surface(modifier = modifier.padding(start = 8.dp, end = 8.dp, top = 2.dp, bottom = 4.dp), shape = RoundedCornerShape(20.dp), color = scheme.surfaceContainer) {
        Column(Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().height(68.dp).padding(start = 16.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(provider = lane.provider, size = 20.dp, color = lane.provider.brandColor)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(lane.provider.displayName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = if (demo) (if (lane.isActive) "Demo · streaming offline sample" else "Demo · offline sample") else lensStatusLine(lane.copy(modelId = friendlyModelName(lane.modelId))),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp, letterSpacing = 0.sp),
                        color = if (lane.status == LaneStatus.ERROR) scheme.error else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (lane.isActive) {
                    IconButton(onClick = { callbacks.onStopLane(lane.provider) }) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop ${lane.provider.displayName}", tint = scheme.onSurfaceVariant)
                    }
                } else if (lane.text.isNotBlank()) {
                    IconButton(onClick = { callbacks.onCopy(lane.text) }) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onCollapse) {
                    Icon(Icons.Filled.Close, contentDescription = "Back to all three", tint = scheme.onSurfaceVariant)
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(10.dp), contentAlignment = Alignment.Center) {
                if (lane.isActive) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(8.dp),
                        color = scheme.primary,
                        trackColor = scheme.surfaceContainerHighest,
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(horizontal = 18.dp, vertical = 14.dp),
                ) {
                    LaneAnswer(lane = lane, callbacks = callbacks, compact = false)
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!lane.isActive) {
                            Button(
                                onClick = { callbacks.onRetryLane(lane.provider) },
                                shape = RoundedCornerShape(22.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.heightIn(min = 44.dp),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Regenerate", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        if (nextProvider != null) {
                            TextButton(onClick = { onSwitch(nextProvider) }, modifier = Modifier.heightIn(min = 44.dp)) {
                                Text("Next: ${nextProvider.displayName}", style = MaterialTheme.typography.labelLarge)
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp).padding(start = 4.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.surfaceContainer))),
                )
            }
        }
    }
}

@Composable
private fun LaneAnswer(lane: LaneUi, callbacks: VariantCallbacks, compact: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val bodyStyle = if (compact) MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 17.sp) else MaterialTheme.typography.bodyLarge

    Column(modifier = modifier.fillMaxWidth()) {
        when {
            lane.excluded && lane.status == LaneStatus.IDLE -> {
                Text("Not asked this turn.", style = bodyStyle.copy(fontSize = if (compact) 12.sp else 15.sp), color = scheme.onSurfaceVariant)
            }

            lane.status == LaneStatus.ERROR -> {
                Text(
                    text = lane.errorMessage?.takeIf { it.isNotBlank() } ?: "No response from ${lane.provider.displayName}.",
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
                    ) { Text("Retry", style = MaterialTheme.typography.labelLarge) }
                    TextButton(
                        onClick = callbacks.onOpenConnect,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) { Text("Accounts", style = MaterialTheme.typography.labelLarge) }
                }
            }

            lane.text.isBlank() -> {
                when {
                    lane.status == LaneStatus.CONNECTING || lane.status == LaneStatus.STREAMING -> Text(
                        text = if (isDemoLane(lane)) "Demo · streaming sample…" else if (lane.status == LaneStatus.CONNECTING) "Connecting…" else "Waiting for first token…",
                        style = bodyStyle,
                        color = scheme.onSurfaceVariant,
                    )
                    !lane.connected -> {
                        Text(text = "Account not connected.", style = bodyStyle, color = scheme.onSurfaceVariant)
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

@Composable
private fun livePaneStatusLine(lane: LaneUi, demo: Boolean): String {
    if (demo) {
        return when (lane.status) {
            LaneStatus.DONE -> "Demo · sample"
            LaneStatus.STREAMING, LaneStatus.CONNECTING -> "Demo · live"
            LaneStatus.ERROR -> "Failed"
            LaneStatus.CANCELLED -> "Stopped"
            LaneStatus.IDLE -> "Demo"
        }
    }
    if (!lane.isActive) return paneStatusLine(lane)
    var tick by remember { mutableIntStateOf(0) }
    val startMs = remember { System.currentTimeMillis() - lane.elapsedMs }
    LaunchedEffect(lane.provider, lane.isActive) {
        while (true) {
            tick = tick + 1
            kotlinx.coroutines.delay(1000)
        }
    }
    @Suppress("UNUSED_EXPRESSION") tick
    val liveMs = (System.currentTimeMillis() - startMs).coerceAtLeast(0)
    return if (lane.status == LaneStatus.CONNECTING) {
        if (liveMs > 1500) "Connecting ${liveMs / 1000}s" else "Connecting"
    } else {
        formatSeconds(liveMs) + " live"
    }
}

private fun paneStatusLine(lane: LaneUi): String = when (lane.status) {
    LaneStatus.IDLE -> if (lane.connected) "Ready" else "Offline"
    LaneStatus.CONNECTING -> "Connecting"
    LaneStatus.STREAMING -> formatSeconds(lane.elapsedMs) + " live"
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
        LaneStatus.STREAMING -> { append(" · streaming · "); append(formatSeconds(lane.elapsedMs)) }
        LaneStatus.DONE -> {
            append(" · "); append(formatSeconds(lane.elapsedMs))
            if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tokens")
        }
        LaneStatus.ERROR -> append(" · failed")
        LaneStatus.CANCELLED -> append(" · stopped")
    }
}

@Composable
private fun GlassScope.ComposerPill(
    value: String,
    onValueChange: (String) -> Unit,
    streaming: Boolean,
    placeholder: String,
    onSend: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(56.dp).copy(strength = 110f) }
    val canSend = value.isNotBlank()
    val actionEnabled = streaming || canSend

    Row(
        modifier = modifier
            .heightIn(min = 56.dp)
            .glass(
                cornerRadius = 28.dp,
                tint = scheme.primaryContainer.copy(alpha = 0.62f),
                appearance = appearance,
            )
            .padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
            minLines = 1,
            maxLines = 4,
            singleLine = false,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onPrimaryContainer),
            placeholder = {
                Text(text = placeholder, style = MaterialTheme.typography.bodyMedium, color = scheme.onPrimaryContainer.copy(alpha = 0.76f), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                focusedPlaceholderColor = scheme.onPrimaryContainer.copy(alpha = 0.76f),
                unfocusedPlaceholderColor = scheme.onPrimaryContainer.copy(alpha = 0.76f),
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
            keyboardActions = KeyboardActions(),
        )
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (actionEnabled) scheme.primary else scheme.onPrimaryContainer.copy(alpha = 0.12f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    enabled = actionEnabled,
                    role = Role.Button,
                    onClickLabel = if (streaming) "Stop all responses" else "Send question",
                    onClick = { if (streaming) onStop() else onSend() },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (streaming) Icons.Filled.Stop else Icons.Filled.Send,
                contentDescription = if (streaming) "Stop all responses" else "Send",
                tint = if (actionEnabled) scheme.onPrimary else scheme.onPrimaryContainer.copy(alpha = 0.38f),
                modifier = Modifier.size(if (streaming) 20.dp else 18.dp),
            )
        }
    }
}

/* ------------------------- CONNECT ------------------------- */

@Composable
private fun GlassScope.ConnectProduction(data: VariantData, callbacks: VariantCallbacks) {
    val connections = data.connections
    val connectedCount = connections.count { it.isConnected }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(onClick = callbacks.onBackFromConnect, size = GlassButtonSize.Small, tintAlpha = 0.62f) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to compare", modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Connections", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold))
                Text("$connectedCount of ${connections.size} connected", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            GlassIconButton(onClick = callbacks.onOpenSettings, size = GlassButtonSize.Small, tintAlpha = 0.62f) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings and saved chats", modifier = Modifier.size(18.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            connections.forEach { connection ->
                ProviderProductionBlock(
                    connection = connection,
                    included = connection.provider in data.enabledProviders,
                    callbacks = callbacks,
                )
            }

            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text("Demo mode (no accounts needed)", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(2.dp))
                        Text("Streams clearly labeled offline sample answers for unconnected models.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = data.demoMode, onCheckedChange = callbacks.onDemoModeChange)
                }
            }

            Text(
                text = "Account sign-in uses your subscription plan through the provider's official OAuth flow (the same mechanism its official CLI uses); plan limits and terms apply. API keys are billed per token by the provider. Tokens and keys are encrypted with Android Keystore on this device.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
            Spacer(Modifier.height(6.dp))
        }

        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            GlassPill(
                onClick = callbacks.onBackFromConnect,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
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
private fun ProviderProductionBlock(connection: ProviderConnection, included: Boolean, callbacks: VariantCallbacks) {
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
                    Text(connectionStatusLine(connection), style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp), color = if (connected) scheme.primary else scheme.onSurfaceVariant)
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
                connection.error?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = scheme.error)
                    Spacer(Modifier.height(6.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                    Text("Include in next question", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Switch(checked = included, onCheckedChange = { callbacks.onToggleLaneEnabled(provider, it) })
                }
                Text("Model", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                FriendlyModelChips(provider = provider, selected = connection.modelId, onSelect = { callbacks.onModelChange(provider, it) })
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = { callbacks.onTestConnection(provider) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) { Text("Test connection", style = MaterialTheme.typography.labelLarge) }
                    TextButton(
                        onClick = { customExpanded = !customExpanded },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) { Text(if (customExpanded) "Hide custom ID" else "Custom ID", style = MaterialTheme.typography.labelLarge) }
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = { confirmDisconnect = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) { Text("Disconnect", style = MaterialTheme.typography.labelLarge, color = scheme.error) }
                }
                AnimatedVisibility(visible = customExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = customModel,
                            onValueChange = { customModel = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = { Text("Model ID (e.g. ${suggestedModels(provider).first()})", style = MaterialTheme.typography.bodySmall) },
                            shape = RoundedCornerShape(14.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { if (customModel.isNotBlank()) { callbacks.onModelChange(provider, customModel.trim()); customModel = ""; customExpanded = false } },
                            enabled = customModel.isNotBlank(),
                        ) { Text("Set") }
                    }
                }
            } else {
                Text(
                    text = when (provider) {
                        ProviderId.GEMINI -> "Use your Google account (Gemini plan or Code Assist tier) via secure OAuth, or paste an AI Studio API key."
                        ProviderId.CHATGPT -> "Use your ChatGPT Plus/Pro subscription via OpenAI sign-in, or a platform API key."
                        ProviderId.CLAUDE -> "Use your Claude Pro/Max subscription via Anthropic sign-in, or an Anthropic API key."
                    

                        ProviderId.DEEPSEEK -> "Paste a DeepSeek API key, or use the embedded DeepSeek web app."},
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
                    Text(signInLabel(provider), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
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
                    Icon(if (keyExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                }
                AnimatedVisibility(visible = keyExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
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
                        Text("Get a key at ${apiKeyDomain(provider)}", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { apiKey = ""; keyExpanded = false }) { Text("Cancel") }
                            Spacer(Modifier.width(6.dp))
                            Button(
                                onClick = { callbacks.onSaveApiKey(provider, apiKey.trim()); apiKey = ""; keyExpanded = false },
                                enabled = apiKey.isNotBlank(),
                            ) { Text("Save key") }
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
            confirmButton = {
                TextButton(onClick = { confirmDisconnect = false; callbacks.onDisconnect(provider) }) {
                    Text("Disconnect", color = scheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDisconnect = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
                        onClickLabel = "Use model $model",
                    ) { if (!isSelected) onSelect(model) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isSelected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = chipContent, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(text = friendlyModelName(model), style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = chipContent, maxLines = 1)
            }
        }
    }
}

private fun friendlyModelName(model: String): String = when (model) {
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
