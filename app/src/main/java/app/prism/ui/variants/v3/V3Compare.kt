@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package app.prism.ui.variants.v3

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.ViewColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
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
import app.prism.ui.glass.formatSeconds
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun CompareContent(
    data: VariantData,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val lanes = data.lanes
    val pagerState = rememberPagerState(pageCount = { lanes.size })
    val scope = rememberCoroutineScope()

    var overviewMode by remember { mutableStateOf(false) }
    var promptExpanded by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }

    val currentPage = pagerState.currentPage.coerceIn(0, (lanes.size - 1).coerceAtLeast(0))
    val copyText = if (overviewMode) {
        lanes.joinToString("\n\n") { "${it.provider.displayName}\n${it.text}" }
    } else {
        lanes.getOrNull(currentPage)?.text.orEmpty()
    }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1400)
            copied = false
        }
    }

    fun submit() {
        val trimmed = input.trim()
        if (trimmed.isNotEmpty()) {
            callbacks.onSend(trimmed)
            input = ""
        }
    }

    GlassScope(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            PrismBackdrop()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
                // Compact prompt summary + floating Connect entry point.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    PromptSummaryCard(
                        data = data,
                        expanded = promptExpanded,
                        onToggle = { promptExpanded = !promptExpanded },
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassIconButton(
                        onClick = callbacks.onOpenConnect,
                        size = GlassButtonSize.Medium,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Connections",
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Live pulse strip: one compact tappable indicator per provider.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    lanes.forEachIndexed { index, lane ->
                        PulseChip(
                            provider = lane.provider,
                            lane = lane,
                            selected = !overviewMode && index == currentPage,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                overviewMode = false
                                scope.launch { pagerState.animateScrollToPage(index) }
                            },
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))

                // Page position hint + Compare all / Focus view switch.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(lanes.size) { index ->
                            Box(
                                Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (!overviewMode && index == currentPage) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (overviewMode) "All answers" else "${currentPage + 1} of ${lanes.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = plex,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = { overviewMode = !overviewMode },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Icon(
                            imageVector = if (overviewMode) Icons.Outlined.ViewColumn else Icons.Outlined.Compare,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (overviewMode) "Focus view" else "Compare all",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                if (lanes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No answers yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else if (overviewMode) {
                    OverviewList(
                        lanes = lanes,
                        onOpen = { index ->
                            overviewMode = false
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        pageSpacing = 10.dp,
                    ) { page ->
                        val lane = lanes.getOrNull(page)
                        if (lane != null) {
                            AnswerPage(lane = lane, callbacks = callbacks)
                        }
                    }
                }
            }

            // Floating glass composer + copy current answer.
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .glass(
                            cornerRadius = 28.dp,
                            tint = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.75f),
                            appearance = remember { GlassAppearance().sizedFor(56.dp) },
                        )
                        .padding(start = 18.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submit() }),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (input.isEmpty()) {
                                    Text(
                                        text = "Ask all three",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                                innerTextField()
                            }
                        },
                    )
                    if (data.streaming) {
                        IconButton(
                            onClick = callbacks.onStopAll,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Stop,
                                contentDescription = "Stop all",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    } else {
                        val canSend = input.isNotBlank()
                        IconButton(
                            onClick = { submit() },
                            enabled = canSend,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = "Send to all three",
                                tint = if (canSend) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                },
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                GlassIconButton(
                    onClick = {
                        callbacks.onCopy(copyText)
                        copied = true
                    },
                    size = GlassButtonSize.Medium,
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                        contentDescription = if (overviewMode) "Copy all answers" else "Copy current answer",
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PromptSummaryCard(
    data: VariantData,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "promptChevron",
    )
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onToggle),
        shape = shape,
        color = scheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = data.conversationTitle.ifBlank { "Prompt" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse prompt" else "Expand prompt",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(rotation),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = data.prompt,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PulseChip(
    provider: ProviderId,
    lane: LaneUi?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerLow,
        contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(
                    provider = provider,
                    size = 16.dp,
                    color = provider.brandColor,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = provider.shortName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(4.dp))
            val status = lane?.status
            if (lane == null) {
                Text(
                    text = "Not sent",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = plex,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                )
            } else if (status == LaneStatus.STREAMING || status == LaneStatus.CONNECTING) {
                Box(
                    modifier = Modifier.height(14.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.width(38.dp),
                        color = scheme.primary,
                        trackColor = scheme.surfaceContainerHighest,
                    )
                }
            } else {
                val label = when (status) {
                    LaneStatus.DONE -> "Done · ${formatSeconds(lane.elapsedMs)}"
                    LaneStatus.ERROR -> "Error"
                    LaneStatus.CANCELLED -> "Stopped"
                    LaneStatus.IDLE -> "Idle"
                    else -> ""
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = plex,
                    color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AnswerPage(
    lane: LaneUi,
    callbacks: VariantCallbacks,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 132.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AnswerMasthead(lane = lane)

                if (lane.status == LaneStatus.STREAMING || lane.status == LaneStatus.CONNECTING) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                when {
                    lane.status == LaneStatus.ERROR -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = lane.errorMessage ?: "No response from ${lane.provider.displayName}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = { callbacks.onRetryLane(lane.provider) }) {
                                Text("Retry")
                            }
                        }
                    }

                    lane.text.isBlank() && !lane.isActive -> {
                        Text(
                            text = if (lane.status == LaneStatus.CANCELLED) {
                                "Stopped before an answer arrived."
                            } else {
                                "No answer yet."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    else -> {
                        MarkdownText(
                            markdown = lane.text,
                            onCopyCode = { callbacks.onCopy(it) },
                            showCursor = lane.status == LaneStatus.STREAMING,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnswerMasthead(lane: LaneUi) {
    val scheme = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        ProviderMark(
            provider = lane.provider,
            size = 22.dp,
            color = lane.provider.brandColor,
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = lane.provider.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
            )
            val subtitle = buildString {
                append(lane.modelId)
                if (lane.authLabel.isNotBlank()) {
                    append(" · ")
                    append(lane.authLabel)
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = plex,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        val meta = when (lane.status) {
            LaneStatus.DONE -> "${formatSeconds(lane.elapsedMs)} · ${lane.tokensOut} tokens"
            LaneStatus.STREAMING, LaneStatus.CONNECTING -> "Streaming"
            LaneStatus.ERROR -> "Error"
            LaneStatus.CANCELLED -> "Stopped"
            LaneStatus.IDLE -> "Idle"
        }
        Text(
            text = meta,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = plex,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun OverviewList(
    lanes: List<LaneUi>,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        lanes.forEachIndexed { index, lane ->
            val shape = RoundedCornerShape(24.dp)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .clickable { onOpen(index) },
                shape = shape,
                color = scheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProviderMark(
                            provider = lane.provider,
                            size = 20.dp,
                            color = lane.provider.brandColor,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = lane.provider.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = if (lane.status == LaneStatus.STREAMING) {
                                "Streaming"
                            } else {
                                formatSeconds(lane.elapsedMs)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = plex,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    if (lane.status == LaneStatus.STREAMING || lane.status == LaneStatus.CONNECTING) {
                        LinearWavyProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = scheme.primary,
                            trackColor = scheme.primaryContainer,
                        )
                    }
                    Text(
                        text = summaryOf(lane.text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Read full answer",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.primary,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.ArrowForward,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun summaryOf(text: String): String {
    if (text.isBlank()) return "No answer yet."
    val firstBlock = text.trim()
        .split(Regex("\\n\\s*\\n"))
        .firstOrNull { it.isNotBlank() && !it.trimStart().startsWith("```") }
        ?: text.trim()
    val clean = firstBlock
        .replace("**", "")
        .replace("`", "")
        .replace(Regex("^[#>\\-\\s]+"), "")
        .replace(Regex("\\s+"), " ")
        .trim()
    return if (clean.length > 240) clean.take(240).trimEnd() + "…" else clean
}
