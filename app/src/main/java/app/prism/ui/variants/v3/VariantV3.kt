package app.prism.ui.variants.v3

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage

/**
 * Variation 3 — "Focus Pager & Pulse Strip".
 *
 * One full-width reading pager for deep answers, with a compact live pulse strip
 * above it that keeps all three providers visible and lets the user jump between
 * pages without losing parallel context.
 */
object VariantV3 : VariantEntry {
    override val id: String = "v3"

    @Composable
    override fun Content(
        data: VariantData,
        callbacks: VariantCallbacks,
        modifier: Modifier,
    ) {
        when (data.page) {
            VariantPage.Compare -> CompareContent(data = data, callbacks = callbacks, modifier = modifier)
            VariantPage.Connect -> ConnectContent(data = data, callbacks = callbacks, modifier = modifier)
        }
    }
}
