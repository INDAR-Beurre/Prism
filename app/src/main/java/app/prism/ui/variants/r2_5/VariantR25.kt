package app.prism.ui.variants.r2_5

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.prism.ui.studio.StudioBackdrop
import app.prism.ui.studio.StudioSheets
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage
import dev.supergooey.materialglass.glass.GlassScope

/**
 * Prism 2.0 — Round-2 Variation 5: "Living Glass Ribbons 2.0".
 * Playful MaterialGlass chrome, spring accordion ribbons for the three answers,
 * a glass sliding lens bar and a glass split send control.
 */
object VariantR25 : VariantEntry {
    override val id: String = "r2_5"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                StudioBackdrop()
                when (data.page) {
                    VariantPage.Compare -> CompareR25(data, callbacks)
                    VariantPage.Connect -> ConnectR25(data, callbacks)
                }
                StudioSheets(data = data, callbacks = callbacks)
            }
        }
    }
}

/** Three distinct asymmetric ribbon silhouettes, cycled by lane order. */
internal fun ribbonShape(index: Int): RoundedCornerShape = when (index % 3) {
    0 -> RoundedCornerShape(topStart = 26.dp, topEnd = 10.dp, bottomEnd = 26.dp, bottomStart = 10.dp)
    1 -> RoundedCornerShape(topStart = 10.dp, topEnd = 26.dp, bottomEnd = 10.dp, bottomStart = 26.dp)
    else -> RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomEnd = 10.dp, bottomStart = 10.dp)
}

/** Local display helper for provider model ids — never invents or hardcodes ids. */
internal fun friendlyModel(model: String): String {
    val raw = model.trim()
    if (raw.isEmpty()) return "Default"
    fun titleParts(value: String): String =
        value.split('-', '_', ' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                if (part.firstOrNull()?.isDigit() == true) part
                else part.replaceFirstChar { it.uppercase() }
            }
    return when {
        raw.startsWith("gpt-", ignoreCase = true) -> "GPT-" + titleParts(raw.drop(4))
        raw.startsWith("claude-", ignoreCase = true) -> "Claude " + titleParts(raw.drop(7))
        raw.startsWith("gemini-", ignoreCase = true) -> "Gemini " + titleParts(raw.drop(7))
        else -> raw
    }
}
