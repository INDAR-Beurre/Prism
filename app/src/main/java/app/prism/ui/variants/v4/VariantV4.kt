package app.prism.ui.variants.v4

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage

/**
 * Variation 4 — "Bento Hero".
 * Asymmetric Material 3 Expressive geometry: one large hero surface with
 * generous 28dp corners plus two compact satellite tiles with 18dp corners,
 * under floating MaterialGlass chrome.
 */
object VariantV4 : VariantEntry {
    override val id: String = "v4"

    @Composable
    override fun Content(
        data: VariantData,
        callbacks: VariantCallbacks,
        modifier: Modifier,
    ) {
        when (data.page) {
            VariantPage.Compare -> V4Compare(
                data = data,
                callbacks = callbacks,
                modifier = modifier,
            )
            VariantPage.Connect -> V4Connect(
                data = data,
                callbacks = callbacks,
                modifier = modifier,
            )
        }
    }
}
