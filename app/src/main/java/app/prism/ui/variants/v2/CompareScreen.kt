package app.prism.ui.variants.v2

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.ui.glass.MarkdownText
import app.prism.ui.glass.PrismBackdrop
import app.prism.ui.glass.ProviderMark
import app.prism.ui.glass.formatSeconds
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import dev.supergooey.materialglass.components.GlassButtonGroup
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex
import kotlinx.coroutines.launch

private val JumpProviders = listOf(ProviderId.CHATGPT, ProviderId.CLAUDE, ProviderId.GEMINI)

@Composable
internal fun CompareScreen(
    data: VariantData,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var promptExpanded by remember { mutableStateOf(true) }
    var selectedJump by remember { mutableStateOf(-1) }
    var collapsed by remember { mutableStateOf(setOf<ProviderId>()) }
    var input by remember { mutableStateOf("") }

    val streaming = data.streaming || data.lanes.any {
        it.status == LaneStatus.STREAMING || it.status == LaneStatus.CONNECTING
    }
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    GlassScope(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            PrismBackdrop()

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topInset + 12.dp,
                    bottom = 216.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "question") {
                    QuestionHeader(
                        conversationTitle = data.conversationTitle,
                        prompt = data.prompt,
                        lanes = data.lanes,
                        expanded = promptExpanded,
                        onToggleExpanded = { promptExpanded = !promptExpanded },
                        onOpenConnect = callbacks.onOpenConnect,
                    )
                }
                itemsIndexed(
                    items = data.lanes,
                    key = { _, lane -> lane.provider.name },
                ) { _, lane ->
                    AnswerSheet(
                        lane = lane,
                        expanded = lane.provider !in collapsed,
                        onToggleExpanded = {
                            collapsed = if (lane.provider in collapsed) {
                                collapsed - lane.provider
                            } else {
                                collapsed + lane.provider
                            }
                        },
                        callbacks = callbacks,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassButtonGroup(
                    checked = List(JumpProviders.size) { selectedJump == it },
                    onCheckedChange = { index, checked ->
                        if (checked) {
                            selectedJump = index
                            val target = (index + 1).coerceAtMost(data.lanes.size)
                            if (target >= 1) {
                                scope.launch { listState.animateScrollToItem(target) }
                            }
                        }
                    },
                    size = GlassButtonSize.Small,
                    role = Role.Tab,
                ) { index ->
                    Text(text = JumpProviders[index].shortName)
                }

                ComposerBar(
                    input = input,
                    onInputChange = { input = it },
                    streaming = streaming,
                    onSend = {
                        val trimmed = input.trim()
                        if (trimmed.isNotEmpty()) {
                            callbacks.onSend(trimmed)
                            input = ""
                        }
                    },
                    onStop = { callbacks.onStopAll() },
                )
            }
        }
    }
}

@Composable
private fun QuestionHeader(
    conversationTitle: String,
    prompt: String,
    lanes: List<LaneUi>,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onOpenConnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLong = prompt.length > 110
    val modelsLine = if (lanes.isEmpty()) {
        "ChatGPT · Claude · Gemini"
    } else {
        lanes.joinToString(" · ") { it.provider.displayName }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = conversationTitle.ifBlank { "New conversation" },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onOpenConnect,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("Connections")
                }
            }

            Spacer(Modifier.height(2.dp))

            Text(
                text = prompt,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 28.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = if (expanded || !isLong) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
            )

            if (isLong) {
                TextButton(
                    onClick = onToggleExpanded,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                ) {
                    Text(if (expanded) "Collapse question" else "Show full question")
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = modelsLine,
                fontFamily = plex,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AnswerSheet(
    lane: LaneUi,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val active = lane.status == LaneStatus.STREAMING || lane.status == LaneStatus.CONNECTING

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
        ) {
            if (active) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = scheme.primary,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 8.dp,
                        top = if (active) 10.dp else 16.dp,
                        bottom = 12.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProviderMark(
                    provider = lane.provider,
                    size = 20.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lane.provider.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = lane.modelId,
                        fontFamily = plex,
                        fontSize = 11.sp,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (active) {
                    Text(
                        text = formatSeconds(lane.elapsedMs),
                        fontFamily = plex,
                        fontSize = 12.sp,
                        color = scheme.onSurfaceVariant,
                    )
                    QuietIconButton(
                        onClick = { callbacks.onStopLane(lane.provider) },
                        contentDescription = "Stop ${lane.provider.displayName}",
                        icon = Icons.Outlined.Stop,
                    )
                } else {
                    if (lane.elapsedMs > 0L) {
                        Text(
                            text = formatSeconds(lane.elapsedMs),
                            fontFamily = plex,
                            fontSize = 12.sp,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    if (lane.connected && lane.status != LaneStatus.IDLE) {
                        QuietIconButton(
                            onClick = { callbacks.onRetryLane(lane.provider) },
                            contentDescription = "Retry ${lane.provider.displayName}",
                            icon = Icons.Filled.Refresh,
                        )
                    }
                }

                QuietIconButton(
                    onClick = onToggleExpanded,
                    contentDescription = if (expanded) {
                        "Collapse ${lane.provider.displayName} answer"
                    } else {
                        "Expand ${lane.provider.displayName} answer"
                    },
                    icon = Icons.Outlined.ExpandMore,
                    rotationDegrees = if (expanded) 180f else 0f,
                )
            }

            if (expanded) {
                SheetBody(lane = lane, callbacks = callbacks)
            }
        }
    }
}

@Composable
private fun SheetBody(
    lane: LaneUi,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth()) {
        when {
            !lane.connected -> {
                Text(
                    text = "${lane.provider.displayName} isn't connected yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
                )
                TextButton(
                    onClick = callbacks.onOpenConnect,
                    modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
                ) {
                    Text("Connect ${lane.provider.displayName}")
                }
            }

            lane.status == LaneStatus.ERROR -> {
                Text(
                    text = lane.errorMessage ?: "No response from ${lane.provider.displayName}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.error,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
                )
                TextButton(
                    onClick = { callbacks.onRetryLane(lane.provider) },
                    modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
                ) {
                    Text("Try again")
                }
            }

            lane.status == LaneStatus.CANCELLED -> {
                Text(
                    text = "Stopped before finishing.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
                )
                if (lane.text.isNotBlank()) {
                    MarkdownText(
                        markdown = lane.text,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
                        onCopyCode = { callbacks.onCopy(it) },
                        color = scheme.onSurface,
                        showCursor = false,
                    )
                }
            }

            lane.text.isBlank() && lane.status == LaneStatus.CONNECTING -> {
                Text(
                    text = "Connecting to ${lane.provider.displayName}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 18.dp),
                )
            }

            lane.text.isBlank() && lane.status == LaneStatus.STREAMING -> {
                Text(
                    text = "Waiting for the first token.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 18.dp),
                )
            }

            lane.text.isBlank() -> {
                Text(
                    text = "No answer yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 18.dp),
                )
            }

            else -> {
                MarkdownText(
                    markdown = lane.text,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 14.dp),
                    onCopyCode = { callbacks.onCopy(it) },
                    color = scheme.onSurface,
                    showCursor = lane.status == LaneStatus.STREAMING,
                )
                if (lane.status == LaneStatus.DONE) {
                    Text(
                        text = "${lane.tokensOut} tokens",
                        fontFamily = plex,
                        fontSize = 11.sp,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 18.dp),
                    )
                } else {
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun GlassScope.ComposerBar(
    input: String,
    onInputChange: (String) -> Unit,
    streaming: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val contentColor = scheme.onPrimaryContainer
    val appearance = remember { GlassAppearance().sizedFor(56.dp) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .glass(
                    cornerRadius = 28.dp,
                    tint = scheme.primaryContainer.copy(alpha = 0.75f),
                    appearance = appearance,
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            TextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Ask a follow-up",
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.7f),
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = contentColor,
                    fontSize = 15.sp,
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = { if (!streaming) onSend() },
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = contentColor,
                    focusedTextColor = contentColor,
                    unfocusedTextColor = contentColor,
                    focusedPlaceholderColor = contentColor.copy(alpha = 0.7f),
                    unfocusedPlaceholderColor = contentColor.copy(alpha = 0.7f),
                ),
            )
        }

        GlassIconButton(
            onClick = { if (streaming) onStop() else onSend() },
            size = GlassButtonSize.Medium,
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary,
        ) {
            Icon(
                imageVector = if (streaming) Icons.Outlined.Stop else Icons.Filled.Send,
                contentDescription = if (streaming) "Stop all answers" else "Send question",
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun QuietIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    rotationDegrees: Float = 0f,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.38f),
            modifier = Modifier
                .size(20.dp)
                .rotate(rotationDegrees),
        )
    }
}
