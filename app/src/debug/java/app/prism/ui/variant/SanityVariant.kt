package app.prism.ui.variant

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.prism.ui.glass.PrismBackdrop
import dev.supergooey.materialglass.components.*
import dev.supergooey.materialglass.glass.GlassScope

internal object SanityVariant : VariantEntry {
    override val id = "sanity"

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier) {
        var selected by remember { mutableStateOf(0) }
        GlassScope(modifier = modifier) {
            Box(Modifier.fillMaxSize()) {
                PrismBackdrop()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Spacer(Modifier.height(40.dp))
                    Text("Sanity glass check", style = MaterialTheme.typography.headlineMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Text(
                            data.lanes.firstOrNull()?.text.orEmpty(),
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                GlassButtonGroup(
                    checked = listOf(selected == 0, selected == 1, selected == 2),
                    onCheckedChange = { i, _ -> selected = i },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
                    role = androidx.compose.ui.semantics.Role.Tab,
                ) { i ->
                    Text(listOf("GPT", "Claude", "Gemini")[i])
                }
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(52.dp)
                        .glass(26.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)),
                    contentAlignment = Alignment.Center,
                ) { Text("OK") }
            }
        }
    }
}
