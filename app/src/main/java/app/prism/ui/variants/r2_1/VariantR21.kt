@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_1

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
 * Round-2 Variation 1 — "Aurora Glass Studio".
 * A premium studio instrument bathed in soft aurora light: glass top bar, aurora-accented
 * prompt card, equal three-column answer triptych with shared or independent scroll,
 * focus lens with distraction-free mode, glass lens bar + composer dock, and full Connect page.
 */
object VariantR21 : VariantEntry {
    override val id: String = "r2_1"

    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        GlassScope(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                StudioBackdrop()
                AuroraVeil()
                when (data.page) {
                    VariantPage.Compare -> CompareR21(data, callbacks)
                    VariantPage.Connect -> ConnectR21(data, callbacks)
                }
                StudioSheets(data = data, callbacks = callbacks)
            }
        }
    }
}
