package app.prism

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import app.prism.ui.theme.PrismTheme
import app.prism.ui.variant.DemoData
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import app.prism.ui.variant.VariantPage
import app.prism.ui.variant.VariantSlots

/**
 * Renders one blind variant slot (A..F) with zero debug chrome, for blind screenshot
 * review and for comparing variations side by side on a device or emulator.
 */
class VariantRenderActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val slot = intent.getStringExtra("slot") ?: "A"
        val scenario = intent.getStringExtra("scenario") ?: "done"
        val dark = intent.getBooleanExtra("dark", false)
        setContent {
            PrismTheme(darkTheme = dark, seedIndex = 1) {
                val entry = VariantSlots.entries[slot]
                Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
                    if (entry == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Slot $slot not registered")
                        }
                    } else {
                        val data: VariantData = when (scenario) {
                            "stream" -> DemoData.streaming()
                            "connect" -> DemoData.connect()
                            "hero" -> DemoData.hero()
                            else -> DemoData.compare()
                        }
                        entry.Content(
                            data = data,
                            callbacks = VariantCallbacks(),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}
