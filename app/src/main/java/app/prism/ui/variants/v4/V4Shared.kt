package app.prism.ui.variants.v4

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.ui.glass.formatSeconds

/**
 * Strips markdown down to a clean prose preview for the compact satellite panes.
 * Fenced code and tables are dropped so the tiny tiles read as sentences, not symbols.
 */
internal fun plainPreview(markdown: String): String {
    if (markdown.isBlank()) return ""
    val withoutCode = markdown.replace(Regex("```[\\s\\S]*?```"), " ")
    val parts = mutableListOf<String>()
    for (raw in withoutCode.lines()) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) continue
        if (trimmed.startsWith("|")) {
            // Tables do not read as prose; end the preview before them.
            if (parts.isNotEmpty()) break
            continue
        }
        var line = trimmed
        line = line.replace(Regex("^#{1,6}\\s+"), "")
        line = line.replace(Regex("^>+\\s*"), "")
        line = line.replace(Regex("^[-*\u2022]\\s+"), "")
        line = line.replace(Regex("^\\d+\\.\\s+"), "")
        line = line.replace("**", "").replace("__", "").replace("`", "").replace("*", "")
        line = line.replace(Regex("\\s+"), " ").trim()
        if (line.isNotEmpty()) parts.add(line)
        if (parts.size >= 4) break
    }
    return parts.joinToString(" ")
}

/** One quiet hero/stack metadata line: model id plus elapsed seconds or status. */
internal fun laneMetaLine(lane: LaneUi): String {
    val status = when (lane.status) {
        LaneStatus.STREAMING -> "Streaming"
        LaneStatus.CONNECTING -> "Connecting"
        LaneStatus.ERROR -> "Failed"
        LaneStatus.CANCELLED -> "Stopped"
        LaneStatus.IDLE -> "Idle"
        LaneStatus.DONE -> if (lane.elapsedMs > 0L) formatSeconds(lane.elapsedMs) else "Done"
    }
    return "${lane.modelId} \u00B7 $status"
}

/** Compact satellite metadata: elapsed and tokens, so the model id does not crowd the tile. */
internal fun satelliteMetaLine(lane: LaneUi): String = when (lane.status) {
    LaneStatus.STREAMING -> "Streaming"
    LaneStatus.CONNECTING -> "Connecting"
    LaneStatus.ERROR -> "Failed"
    LaneStatus.CANCELLED -> "Stopped"
    LaneStatus.IDLE -> "Idle"
    LaneStatus.DONE -> when {
        lane.elapsedMs > 0L && lane.tokensOut > 0 -> "${formatSeconds(lane.elapsedMs)} \u00B7 ${lane.tokensOut} tokens"
        lane.elapsedMs > 0L -> formatSeconds(lane.elapsedMs)
        else -> "Done"
    }
}

/** The label for the primary account sign-in button on the Connections page. */
internal fun signInLabel(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Sign in with ChatGPT"
    ProviderId.CLAUDE -> "Sign in with Claude"
    ProviderId.GEMINI -> "Sign in with Google"

    ProviderId.DEEPSEEK -> "Add API key"}

/** The account name used in the short connect explanation. */
internal fun signInAccountName(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "ChatGPT"
    ProviderId.CLAUDE -> "Claude"
    ProviderId.GEMINI -> "Google"

    ProviderId.DEEPSEEK -> "DeepSeek"}

/** Material wavy progress bar for streaming panes (never glass). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun WavyBar(modifier: Modifier = Modifier) {
    LinearWavyProgressIndicator(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )
}
