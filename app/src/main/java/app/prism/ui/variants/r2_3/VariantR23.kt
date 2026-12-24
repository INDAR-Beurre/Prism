package app.prism.ui.variants.r2_3

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.prism.ui.studio.StudioBackdrop
import app.prism.ui.studio.StudioSheets
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantEntry
import app.prism.ui.variant.VariantPage
import dev.supergooey.materialglass.glass.GlassScope

/**
 * Round-2 Variation 3 — "Command Deck":
 * an instrument-grade comparison cockpit with a live pulse strip, sync-scrollable
 * triptych, swipeable Focus pager, immersive reading, and a provider console.
 */
object VariantR23 : VariantEntry {
    override val id: String = "r2_3"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                StudioBackdrop()
                when (data.page) {
                    VariantPage.Compare -> CompareDeck(data = data, callbacks = callbacks)
                    VariantPage.Connect -> ConnectConsole(data = data, callbacks = callbacks)
                }
                StudioSheets(data = data, callbacks = callbacks)
            }
        }
    }
}
