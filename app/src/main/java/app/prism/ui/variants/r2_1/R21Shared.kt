@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_1

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.model.AuthMethod
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId
import app.prism.ui.glass.formatSeconds

/** Soft diagonal aurora ribbons layered over StudioBackdrop's tonal washes. */
@Composable
internal fun AuroraVeil(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val primary = scheme.primary
    val tertiary = scheme.tertiary
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val w = size.width
                val h = size.height
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, primary.copy(alpha = 0.07f), tertiary.copy(alpha = 0.06f), Color.Transparent),
                        start = Offset(0f, h * 0.18f),
                        end = Offset(w, h * 0.42f),
                    ),
                    start = Offset(-w * 0.12f, h * 0.30f),
                    end = Offset(w * 1.12f, h * 0.10f),
                    strokeWidth = w * 0.22f,
                )
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, tertiary.copy(alpha = 0.06f), primary.copy(alpha = 0.05f), Color.Transparent),
                        start = Offset(w, h * 0.62f),
                        end = Offset(0f, h * 0.88f),
                    ),
                    start = Offset(-w * 0.12f, h * 0.80f),
                    end = Offset(w * 1.12f, h * 0.60f),
                    strokeWidth = w * 0.28f,
                )
            },
    )
}

/** Thin primary → tertiary hairline accent used at the top edge of aurora cards (never on text). */
@Composable
internal fun AuroraHairline(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.5.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        scheme.primary.copy(alpha = 0.50f),
                        scheme.tertiary.copy(alpha = 0.32f),
                        Color.Transparent,
                    ),
                ),
            ),
    )
}

/** Functional action chip used in the triptych action row. */
@Composable
internal fun AuroraActionChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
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
                role = Role.Button,
                onClickLabel = label,
                onClick = onClick,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Turn selector chip shown inside the aurora prompt block. */
@Composable
internal fun TurnChipR21(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = if (selected) scheme.primary else scheme.surfaceContainerHigh,
        shape = RoundedCornerShape(50),
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Tab,
                onClickLabel = label,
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

/** Friendly display name for a model id derived from suggestedModels(), never hardcoded. */
internal fun friendlyModel(model: String): String {
    val lower = model.lowercase()
    val prefix: String
    val rest: String
    when {
        lower.startsWith("gpt-") -> { prefix = "GPT-"; rest = model.substring(4) }
        lower.startsWith("claude-") -> { prefix = "Claude "; rest = model.substring(7) }
        lower.startsWith("gemini-") -> { prefix = "Gemini "; rest = model.substring(7) }
        lower.startsWith("chat-") -> { prefix = "Chat "; rest = model.substring(5) }
        else -> { prefix = ""; rest = model }
    }
    val raw = rest.split('-', '_').filter { it.isNotBlank() }
    val merged = mutableListOf<String>()
    var i = 0
    while (i < raw.size) {
        if (i + 1 < raw.size && raw[i].all { it.isDigit() } && raw[i + 1].all { it.isDigit() }) {
            merged.add(raw[i] + "." + raw[i + 1])
            i += 2
        } else {
            merged.add(raw[i])
            i++
        }
    }
    val pretty = merged.joinToString(" ") { token ->
        if (token.all { it.isDigit() || it == '.' }) token
        else token.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase() else c.toString() }
    }
    return (prefix + pretty).ifBlank { model }
}

internal fun isDemoLaneR21(lane: LaneUi): Boolean = lane.authLabel.contains("Demo", ignoreCase = true)

internal fun paneStatusR21(lane: LaneUi, demo: Boolean, blindMode: Boolean): String = when {
    demo && lane.status == LaneStatus.DONE -> "Demo"
    demo && lane.isActive -> "Demo"
    lane.status == LaneStatus.IDLE -> if (lane.excluded) "Skipped" else if (lane.connected) "Ready" else "Offline"
    lane.status == LaneStatus.CONNECTING -> "Connecting"
    lane.status == LaneStatus.STREAMING -> formatSeconds(lane.elapsedMs) + " live"
    lane.status == LaneStatus.DONE -> formatSeconds(lane.elapsedMs)
    lane.status == LaneStatus.ERROR -> "Failed"
    else -> "Stopped"
}

/** Third metadata line in a triptych masthead: token count or model name (never truncated away). */
internal fun paneMetaLine(lane: LaneUi, demo: Boolean, blindMode: Boolean): String = when {
    demo -> if (lane.isActive) "live sample" else "sample"
    lane.status == LaneStatus.DONE && lane.tokensOut > 0 -> "${lane.tokensOut} tok"
    blindMode -> "anonymous"
    lane.modelId.isNotBlank() -> friendlyModel(lane.modelId)
    else -> ""
}

internal fun lensStatusR21(lane: LaneUi, blindMode: Boolean = false): String {
    val tail = when (lane.status) {
        LaneStatus.IDLE -> if (!lane.connected) "not connected" else "ready"
        LaneStatus.CONNECTING -> "connecting"
        LaneStatus.STREAMING -> "streaming · ${formatSeconds(lane.elapsedMs)}"
        LaneStatus.DONE -> buildString {
            append(formatSeconds(lane.elapsedMs))
            if (lane.tokensOut > 0) append(" · ${lane.tokensOut} tokens")
        }
        LaneStatus.ERROR -> "failed"
        LaneStatus.CANCELLED -> "stopped"
    }
    return if (blindMode) {
        tail.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    } else {
        "${friendlyModel(lane.modelId)} · $tail"
    }
}

internal fun connectionStatusR21(connection: ProviderConnection): String = when {
    !connection.isConnected -> "Not connected"
    connection.authMethod == AuthMethod.API_KEY -> "Connected · API key"
    else -> "Connected · Account sign-in"
}

internal fun signInLabelR21(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Sign in with ChatGPT"
    ProviderId.CLAUDE -> "Sign in with Claude"
    ProviderId.GEMINI -> "Sign in with Google"

    ProviderId.DEEPSEEK -> "Add API key"}

internal fun apiKeyHintR21(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "sk-…"
    ProviderId.CLAUDE -> "sk-ant-…"
    ProviderId.GEMINI -> "AIza…"

    ProviderId.DEEPSEEK -> "sk-…"}

internal fun apiKeyDomainR21(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "platform.openai.com/api-keys"
    ProviderId.CLAUDE -> "console.anthropic.com/settings/keys"
    ProviderId.GEMINI -> "aistudio.google.com/apikey"

    ProviderId.DEEPSEEK -> "platform.deepseek.com/api_keys"}

internal const val BILLING_FOOTNOTE =
    "Account sign-in uses your subscription plan through the provider's official OAuth flow " +
        "(the same mechanism its official CLI uses); plan limits and terms apply. API keys are " +
        "billed per token by the provider. Tokens and keys are encrypted with Android Keystore on this device."
