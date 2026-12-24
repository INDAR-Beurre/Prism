package app.prism.ui.variants.v4

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.ui.glass.MarkdownText
import app.prism.ui.glass.PrismBackdrop
import app.prism.ui.glass.ProviderMark
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import dev.supergooey.materialglass.components.GlassButtonGroup
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

private enum class CompareMode { Bento, Stack }

/**
 * Bento Hero compare screen: one large hero answer pane with 28dp corners,
 * two satellite panes below at 18dp corners. Tapping a satellite promotes that
 * provider into the hero slot.
 */
@Composable
internal fun V4Compare(
    data: VariantData,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    var heroProvider by remember { mutableStateOf(ProviderId.CHATGPT) }
    var mode by remember { mutableStateOf(CompareMode.Bento) }
    var promptExpanded by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }

    val lanes = data.lanes
    val submit: () -> Unit = {
        val question = input.trim()
        if (question.isNotEmpty() && !data.streaming) {
            callbacks.onSend(question)
            input = ""
        }
    }

    GlassScope(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            PrismBackdrop()
            Box(
                Modifier
                    .fillMaxSize()
                    .imePadding(),
            ) {
                Column(Modifier.fillMaxSize()) {
                    // Fixed top bar: conversation title + floating glass layout switcher.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = data.conversationTitle.ifBlank { "Compare" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        GlassButtonGroup(
                            checked = listOf(mode == CompareMode.Bento, mode == CompareMode.Stack),
                            onCheckedChange = { index, _ ->
                                mode = if (index == 0) CompareMode.Bento else CompareMode.Stack
                            },
                            size = GlassButtonSize.Small,
                            role = Role.Tab,
                        ) { index ->
                            Text(if (index == 0) "Bento" else "Stack")
                        }
                    }

                    // Compact prompt block: 3 lines, expand on tap.
                    if (data.prompt.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                        ) {
                            Text(
                                text = data.prompt,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = if (promptExpanded) Int.MAX_VALUE else 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(
                                        onClickLabel = if (promptExpanded) "Collapse prompt" else "Expand prompt",
                                        role = Role.Button,
                                    ) { promptExpanded = !promptExpanded }
                                    .animateContentSize()
                                    .padding(vertical = 2.dp),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = callbacks.onOpenConnect,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.AccountCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Connections", style = MaterialTheme.typography.labelLarge)
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(
                                    onClick = { promptExpanded = !promptExpanded },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = if (promptExpanded) "Less" else "More",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }

                    // Bento / Stack answer area.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                    ) {
                        if (mode == CompareMode.Bento) {
                            BentoLayout(
                                lanes = lanes,
                                heroProvider = heroProvider,
                                onPromote = { heroProvider = it },
                                callbacks = callbacks,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            StackLayout(
                                lanes = lanes,
                                callbacks = callbacks,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }

                // Floating glass composer pill.
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .height(60.dp)
                        .glass(
                            cornerRadius = 30.dp,
                            tint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                            appearance = GlassAppearance().sizedFor(60.dp),
                        )
                        .padding(start = 22.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.onPrimaryContainer),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submit() }),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (input.isEmpty()) {
                                    Text(
                                        text = "Ask all three\u2026",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.64f),
                                    )
                                }
                                innerTextField()
                            }
                        },
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = {
                            if (data.streaming) callbacks.onStopAll() else submit()
                        },
                        enabled = data.streaming || input.isNotBlank(),
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                            disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.38f),
                        ),
                    ) {
                        if (data.streaming) {
                            Icon(
                                Icons.Outlined.Stop,
                                contentDescription = "Stop all responses",
                                modifier = Modifier.size(22.dp),
                            )
                        } else {
                            Icon(
                                Icons.Filled.Send,
                                contentDescription = "Send to all three",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoLayout(
    lanes: List<LaneUi>,
    heroProvider: ProviderId,
    onPromote: (ProviderId) -> Unit,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(top = 4.dp, bottom = 82.dp),
    ) {
        AnimatedContent(
            targetState = heroProvider,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.85f),
            label = "heroSwap",
        ) { provider ->
            val lane = lanes.firstOrNull { it.provider == provider } ?: lanes.firstOrNull()
            if (lane != null) {
                HeroPane(
                    lane = lane,
                    callbacks = callbacks,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        AnimatedContent(
            targetState = heroProvider,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = "satelliteSwap",
        ) { provider ->
            val satellites = lanes.filter { it.provider != provider }
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                satellites.forEach { lane ->
                    SatellitePane(
                        lane = lane,
                        onClick = { onPromote(lane.provider) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroPane(
    lane: LaneUi,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(Modifier.fillMaxSize()) {
            // Pinned header row: mark, provider name, model + status, stop/copy.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProviderMark(
                    provider = lane.provider,
                    size = 18.dp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = lane.provider.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                        if (lane.pinned) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Text(
                        text = laneMetaLine(lane),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            Icons.Outlined.Stop,
                            contentDescription = "Stop ${lane.provider.displayName}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                IconButton(
                    onClick = { callbacks.onCopy(lane.text) },
                    enabled = lane.text.isNotBlank(),
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        contentDescription = "Copy ${lane.provider.displayName} answer",
                        tint = if (lane.text.isNotBlank()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (lane.isActive) {
                WavyBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = if (lane.isActive) 10.dp else 2.dp,
                        bottom = 18.dp,
                    ),
            ) {
                LaneBody(lane = lane, callbacks = callbacks)
            }
        }
    }
}

@Composable
private fun SatellitePane(
    lane: LaneUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
        ) {
            val previewLines = when {
                maxHeight < 120.dp -> 2
                maxHeight < 148.dp -> 3
                maxHeight < 172.dp -> 4
                else -> 5
            }
            val preview = remember(lane.text) { plainPreview(lane.text) }
            Column(Modifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProviderMark(
                        provider = lane.provider,
                        size = 18.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = lane.provider.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (lane.pinned) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Icon(
                        Icons.Outlined.SwapHoriz,
                        contentDescription = "Show ${lane.provider.displayName} in main pane",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = satelliteMetaLine(lane),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (lane.isActive) {
                    Spacer(Modifier.height(4.dp))
                    WavyBar()
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = when {
                        preview.isNotBlank() -> preview
                        lane.status == LaneStatus.ERROR -> lane.errorMessage ?: "Request failed."
                        lane.isActive -> "Waiting for the first token."
                        else -> "No answer yet."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (preview.isNotBlank()) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = previewLines,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun StackLayout(
    lanes: List<LaneUi>,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        lanes.forEach { lane ->
            StackCard(
                lane = lane,
                callbacks = callbacks,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        // Let the last sheet scroll clear of the floating composer.
        Spacer(Modifier.navigationBarsPadding().height(132.dp))
    }
}

@Composable
private fun StackCard(
    lane: LaneUi,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(
                    provider = lane.provider,
                    size = 18.dp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = lane.provider.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                        if (lane.pinned) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Text(
                        text = laneMetaLine(lane),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            Icons.Outlined.Stop,
                            contentDescription = "Stop ${lane.provider.displayName}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                IconButton(
                    onClick = { callbacks.onCopy(lane.text) },
                    enabled = lane.text.isNotBlank(),
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        contentDescription = "Copy ${lane.provider.displayName} answer",
                        tint = if (lane.text.isNotBlank()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (lane.isActive) {
                Spacer(Modifier.height(4.dp))
                WavyBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 10.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
            ) {
                LaneBody(lane = lane, callbacks = callbacks)
            }
        }
    }
}

@Composable
private fun LaneBody(
    lane: LaneUi,
    callbacks: VariantCallbacks,
) {
    when {
        lane.status == LaneStatus.ERROR -> Column {
            Text(
                text = lane.errorMessage ?: "The request failed.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.height(2.dp))
            TextButton(
                onClick = { callbacks.onRetryLane(lane.provider) },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
            ) {
                Text("Retry ${lane.provider.displayName}")
            }
        }
        lane.text.isBlank() -> Column {
            if (lane.isActive) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Waiting for the first token.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = if (lane.status == LaneStatus.CANCELLED) "Stopped." else "No answer yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(
                    onClick = { callbacks.onRetryLane(lane.provider) },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                ) {
                    Text("Retry ${lane.provider.displayName}")
                }
            }
        }
        else -> MarkdownText(
            markdown = lane.text,
            onCopyCode = { callbacks.onCopy(it) },
            showCursor = lane.status == LaneStatus.STREAMING,
        )
    }
}
