@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.studio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import app.prism.core.features.AnswerInsights
import app.prism.core.features.BlindLabeler
import app.prism.core.features.PromptPresets
import app.prism.core.features.laneMetrics
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.ui.glass.GlassPill
import app.prism.ui.glass.ProviderMark
import app.prism.ui.glass.formatSeconds
import app.prism.ui.variant.FeatureCallbacks
import app.prism.ui.variant.FeatureUiState
import app.prism.ui.variant.ImageAttachmentUi
import app.prism.ui.variant.VariantCallbacks
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import dev.supergooey.materialglass.ui.theme.plex

/**
 * Prism 2.0 "Studio" backdrop — deeper, calmer Material You tonal lighting inside GlassScope:
 * two diagonal light beams, three soft tonal glows and a fine 26dp dot field.
 */
@Composable
fun StudioBackdrop(
    modifier: Modifier = Modifier,
    dotAlpha: Float = 0.055f,
    washAlpha: Float = 0.16f,
) {
    val scheme = MaterialTheme.colorScheme
    val base = scheme.surface
    val wash1 = lerp(scheme.primary, scheme.tertiary, 0.35f)
    val wash2 = scheme.secondary
    val wash3 = scheme.tertiary
    val dotColor = scheme.onSurfaceVariant.copy(alpha = dotAlpha)
    val beamColor = scheme.primary.copy(alpha = 0.05f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(base)
            .drawBehind {
                val w = size.width
                val h = size.height
                drawRect(Brush.radialGradient(listOf(wash1.copy(alpha = washAlpha), Color.Transparent), center = Offset(w * 0.12f, h * 0.08f), radius = w * 1.0f))
                drawRect(Brush.radialGradient(listOf(wash3.copy(alpha = washAlpha * 0.85f), Color.Transparent), center = Offset(w * 0.92f, h * 0.55f), radius = w * 0.95f))
                drawRect(Brush.radialGradient(listOf(wash2.copy(alpha = washAlpha * 0.7f), Color.Transparent), center = Offset(w * 0.35f, h * 0.98f), radius = w * 0.9f))
                // Subtle diagonal prism light beam
                drawLine(beamColor, Offset(0f, h * 0.24f), Offset(w, h * 0.36f), strokeWidth = w * 0.16f)
                val step = 26.dp.toPx()
                val r = 1.1.dp.toPx()
                var y = (h % step) / 2f
                while (y < h) {
                    var x = (w % step) / 2f
                    while (x < w) {
                        drawCircle(dotColor, r, Offset(x, y))
                        x += step
                    }
                    y += step
                }
            },
    )
}

/** Floating MaterialGlass top bar with Prism brand mark, title/subtitle and trailing icon actions. */
@Composable
fun GlassScope.GlassTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tintAlpha: Float = 0.68f,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(52.dp).copy(strength = 105f) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .glass(cornerRadius = 26.dp, tint = scheme.primaryContainer.copy(alpha = tintAlpha), appearance = appearance)
            .padding(start = 12.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PrismLogo(size = 24.dp, beamColor = scheme.onPrimaryContainer, colorPrimary = scheme.primary, colorSecondary = scheme.secondary, colorTertiary = scheme.tertiary)
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.5.sp), color = scheme.onPrimaryContainer.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        actions()
    }
}

/** Small 38dp icon action used inside GlassTopBar and lane toolbars. */
@Composable
fun StudioIconAction(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    active: Boolean = false,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (active) activeColor.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Horizontal row of prompt-style presets (Balanced / Concise / Code / Deep / Skeptical). */
@Composable
fun PresetChipRow(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PromptPresets.all.forEach { preset ->
            val isSelected = preset.id == selected
            Surface(
                color = if (isSelected) scheme.secondaryContainer else scheme.surfaceContainerHigh,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.RadioButton,
                        onClickLabel = "Style: ${preset.label}",
                    ) { if (!isSelected) onSelect(preset.id) },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 11.dp)) {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                        color = if (isSelected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Rich floating glass composer: multiline input, attachment thumbs, attach/mic/template tools, presets row. */
@Composable
fun GlassScope.GlassComposer(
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
    onTemplates: () -> Unit,
    modifier: Modifier = Modifier,
    tintAlpha: Float = 0.74f,
    showPresets: Boolean = true,
    preset: String = "balanced",
    onSelectPreset: (String) -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(60.dp).copy(strength = 110f) }
    val canSend = draft.isNotBlank() || images.isNotEmpty()
    val actionEnabled = streaming || canSend

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showPresets) {
            PresetChipRow(selected = preset, onSelect = onSelectPreset, modifier = Modifier.padding(horizontal = 4.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(cornerRadius = 28.dp, tint = scheme.primaryContainer.copy(alpha = tintAlpha), appearance = appearance)
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            if (images.isNotEmpty()) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, bottom = 6.dp).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    images.forEach { img ->
                        Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))) {
                            Image(bitmap = img.thumb, contentDescription = "Attached image", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            Box(
                                modifier = Modifier.align(Alignment.TopEnd).size(20.dp).clip(CircleShape).background(scheme.surface.copy(alpha = 0.85f))
                                    .clickable(role = Role.Button, onClickLabel = "Remove image") { onRemoveImage(img.id) },
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Filled.Close, contentDescription = "Remove image", tint = scheme.onSurface, modifier = Modifier.size(12.dp)) }
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                TextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier.weight(1f),
                    minLines = 1,
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onPrimaryContainer),
                    placeholder = {
                        Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = scheme.onPrimaryContainer.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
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
                Box(
                    modifier = Modifier
                        .size(46.dp)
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
                        modifier = Modifier.size(if (streaming) 18.dp else 17.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                StudioIconAction(onClick = onPickImages, contentDescription = "Attach image", tint = scheme.onPrimaryContainer) {
                    Icon(Icons.Outlined.Image, contentDescription = "Attach image", tint = scheme.onPrimaryContainer, modifier = Modifier.size(19.dp))
                }
                StudioIconAction(onClick = onVoice, contentDescription = "Voice input", tint = scheme.onPrimaryContainer) {
                    Icon(Icons.Outlined.Mic, contentDescription = "Voice input", tint = scheme.onPrimaryContainer, modifier = Modifier.size(19.dp))
                }
                StudioIconAction(onClick = onTemplates, contentDescription = "Prompt templates", tint = scheme.onPrimaryContainer) {
                    Icon(Icons.Outlined.ViewCarousel, contentDescription = "Prompt templates", tint = scheme.onPrimaryContainer, modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Find-in-answers bar: glass field plus per-lane match counts. */
@Composable
fun GlassScope.GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    counts: Map<ProviderId, Int>,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val appearance = remember { GlassAppearance().sizedFor(46.dp).copy(strength = 100f) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .glass(cornerRadius = 23.dp, tint = scheme.surfaceContainerHigh.copy(alpha = 0.82f), appearance = appearance)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        androidx.compose.foundation.text.BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(scheme.primary),
            decorationBox = { inner ->
                Box {
                    if (query.isBlank()) Text("Find in answers…", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                    inner()
                }
            },
        )
        if (query.length >= 2) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(horizontal = 6.dp)) {
                ProviderId.entries.forEach { p ->
                    val c = counts[p] ?: 0
                    if (c > 0 || labels.containsKey(p)) {
                        Text(
                            text = "${if (blindMode) labels[p] ?: "?" else p.shortName} $c",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp),
                            color = if (c > 0) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                    }
                }
            }
        }
        IconButton(onClick = onClose, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Filled.Close, contentDescription = "Close search", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

/** Per-lane action toolbar: vote, best, TTS, copy, share, rewrite chips, retry. */
@Composable
fun LaneActionRow(
    lane: LaneUi,
    blindMode: Boolean,
    labels: Map<ProviderId, String>,
    speaking: Boolean,
    callbacks: VariantCallbacks,
    fx: FeatureCallbacks,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val canAct = lane.text.isNotBlank() && !lane.isActive
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 0.dp else 4.dp),
        ) {
            if (canAct) {
                StudioIconAction(onClick = { fx.onVote(lane.provider, 1) }, contentDescription = "Helpful", active = lane.vote > 0, tint = if (lane.vote > 0) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(if (compact) 32.dp else 36.dp)) {
                    Icon(Icons.Filled.ThumbUp, contentDescription = "Helpful", tint = if (lane.vote > 0) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(if (compact) 14.dp else 16.dp))
                }
                StudioIconAction(onClick = { fx.onVote(lane.provider, -1) }, contentDescription = "Not helpful", active = lane.vote < 0, tint = if (lane.vote < 0) scheme.error else scheme.onSurfaceVariant, modifier = Modifier.size(if (compact) 32.dp else 36.dp)) {
                    Icon(Icons.Filled.ThumbDown, contentDescription = "Not helpful", tint = if (lane.vote < 0) scheme.error else scheme.onSurfaceVariant, modifier = Modifier.size(if (compact) 14.dp else 16.dp))
                }
                StudioIconAction(onClick = { fx.onVoteBest(lane.provider) }, contentDescription = "Mark best answer", active = lane.isBest, tint = if (lane.isBest) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(if (compact) 32.dp else 36.dp)) {
                    Icon(Icons.Filled.Star, contentDescription = "Mark best answer", tint = if (lane.isBest) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(if (compact) 15.dp else 17.dp))
                }
                StudioIconAction(onClick = { fx.onSpeak(lane.provider) }, contentDescription = if (speaking) "Stop reading aloud" else "Read aloud", active = speaking, tint = if (speaking) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(if (compact) 32.dp else 36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = if (speaking) "Stop reading aloud" else "Read aloud", tint = if (speaking) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(if (compact) 15.dp else 17.dp))
                }
                if (!compact) {
                    StudioIconAction(onClick = { callbacks.onCopy(lane.text) }, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                    StudioIconAction(onClick = { fx.onShare(lane.provider) }, contentDescription = "Share answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share answer", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
            } else if (lane.status == LaneStatus.CANCELLED || lane.status == LaneStatus.ERROR) {
                StudioIconAction(onClick = { callbacks.onRetryLane(lane.provider) }, contentDescription = "Retry ${lane.provider.displayName}", tint = scheme.onSurfaceVariant, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Retry", tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.weight(1f))
            if (canAct && lane.isBest) {
                Text("Best", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.primary)
            }
        }
        if (canAct && !compact) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Rewrite", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                listOf("shorter" to "Shorter", "eli5" to "Simpler", "detail" to "More detail").forEach { (mode, label) ->
                    Surface(
                        color = scheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(28.dp).clip(RoundedCornerShape(50)).clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            role = Role.Button,
                            onClickLabel = "Rewrite $label",
                        ) { fx.onRewriteLane(lane.provider, mode) },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

/** Hero empty state when no question has been asked yet. */
@Composable
fun StudioEmptyHero(
    modifier: Modifier = Modifier,
    demoMode: Boolean,
    onStarterClick: (String) -> Unit,
    onOpenTemplates: () -> Unit,
    onToggleBlind: () -> Unit,
    blindMode: Boolean,
) {
    val scheme = MaterialTheme.colorScheme
    val starters = listOf(
        "Explain the tradeoffs between Rust and Go for a CLI file-sync tool",
        "Write a production-ready retry helper with exponential backoff and jitter",
        "Review my architecture: a mobile app with offline sync and conflict resolution",
    )
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(color = scheme.surfaceContainer, shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PrismLogo(size = 40.dp)
                Text("Three models. One question.", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                Text(
                    "Ask once — ChatGPT, Claude, and Gemini answer in parallel, each in its own private 1:1 conversation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    Surface(color = if (blindMode) scheme.primary else scheme.secondaryContainer, shape = RoundedCornerShape(50), modifier = Modifier.height(34.dp).clip(RoundedCornerShape(50)).clickable(role = Role.Button) { onToggleBlind() }) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(if (blindMode) Icons.Filled.Check else Icons.Filled.MoreHoriz, contentDescription = null, tint = if (blindMode) scheme.onPrimary else scheme.onSecondaryContainer, modifier = Modifier.size(14.dp))
                            Text(if (blindMode) "Blind mode on" else "Try blind mode", style = MaterialTheme.typography.labelMedium, color = if (blindMode) scheme.onPrimary else scheme.onSecondaryContainer)
                        }
                    }
                    Surface(color = scheme.secondaryContainer, shape = RoundedCornerShape(50), modifier = Modifier.height(34.dp).clip(RoundedCornerShape(50)).clickable(role = Role.Button) { onOpenTemplates() }) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Outlined.ViewCarousel, contentDescription = null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(14.dp))
                            Text("Templates", style = MaterialTheme.typography.labelMedium, color = scheme.onSecondaryContainer)
                        }
                    }
                }
            }
        }
        starters.forEachIndexed { idx, starter ->
            Surface(color = scheme.surfaceContainerLow, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(role = Role.Button) { onStarterClick(starter) }) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(starter, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/** Round Stats card — words, time, proportional word share bars. */
@Composable
fun RoundStatsCard(lanes: List<LaneUi>, blindMode: Boolean, labels: Map<ProviderId, String>, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val metrics = remember(lanes, blindMode, labels) { laneMetrics(lanes, blindMode, labels) }
    if (metrics.isEmpty()) return
    Surface(color = scheme.surfaceContainer, shape = RoundedCornerShape(18.dp), modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Round stats", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
            metrics.forEach { m ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(m.label, style = MaterialTheme.typography.labelMedium, color = scheme.onSurface, modifier = Modifier.weight(1f))
                        Text("${m.words} words · ${"%.1f".format(m.seconds)}s", style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp), color = scheme.onSurfaceVariant)
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(scheme.surfaceContainerHighest)) {
                        Box(modifier = Modifier.fillMaxWidth(m.wordShare.coerceIn(0.05f, 1f)).height(5.dp).clip(RoundedCornerShape(3.dp)).background(scheme.primary.copy(alpha = 0.8f)))
                    }
                }
            }
        }
    }
}

/** Inline Common-Ground / Unique-Points strip shown when Insights is toggled on. */
@Composable
fun InsightsStrip(lanes: List<LaneUi>, blindMode: Boolean, labels: Map<ProviderId, String>, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val insights = remember(lanes, blindMode, labels) { AnswerInsights.analyze(lanes) }
    Surface(color = scheme.surfaceContainer, shape = RoundedCornerShape(18.dp), modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Shared terms", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
            if (insights.commonTopics.isEmpty()) {
                Text("Not enough shared text yet to detect shared terms.", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    insights.commonTopics.forEach { topic ->
                        Surface(color = scheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                            Text(topic, style = MaterialTheme.typography.labelSmall, color = scheme.onSecondaryContainer, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                }
            }
            Text("Distinctive terms", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
            insights.uniqueByProvider.forEach { (provider, terms) ->
                if (terms.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(BlindLabeler.displayName(provider, blindMode, labels), style = MaterialTheme.typography.labelMedium, color = scheme.primary, modifier = Modifier.width(74.dp))
                        Text(terms.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
