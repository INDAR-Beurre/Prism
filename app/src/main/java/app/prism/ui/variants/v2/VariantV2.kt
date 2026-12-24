package app.prism.ui.variants.v2

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage

/**
 * Variation 2 — "Editorial Stack".
 *
 * A calm, reading-first comparison: one vertical feed of flat Material You answer
 * sheets under an editorial prompt block, with a compact floating glass quick-jump
 * group and composer pill at the bottom. The Connect page uses the same typographic
 * language as an editorial connections list separated by hairline dividers.
 */
object VariantV2 : VariantEntry {
    override val id: String = "v2"

    @Composable
    override fun Content(
        data: VariantData,
        callbacks: VariantCallbacks,
        modifier: Modifier,
    ) {
        when (data.page) {
            VariantPage.Compare -> CompareScreen(
                data = data,
                callbacks = callbacks,
                modifier = modifier,
            )

            VariantPage.Connect -> ConnectScreen(
                data = data,
                callbacks = callbacks,
                modifier = modifier,
            )
        }
    }
}
