package app.prism.ui.variant

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId

data class TurnData(
    val id: String,
    val prompt: String,
    val lanes: List<LaneUi>,
)

enum class VariantPage {
    /** The multi-model comparison experience (prompt + three responses + floating controls). */
    Compare,

    /** The provider sign-in / connection management experience. */
    Connect,
}

/**
 * Shared input contract every variation renders against.
 *
 * Variation authors: implement [VariantEntry.Content] using these models and callbacks.
 * Local UI state (which tab is selected, expanded panes, layout mode, input text field state)
 * belongs in `remember` inside your composable so interactions are genuinely clickable.
 */
data class VariantData(
    val page: VariantPage = VariantPage.Compare,
    val conversationTitle: String = "",
    val prompt: String = "",
    val lanes: List<LaneUi> = emptyList(),
    val connections: List<ProviderConnection> = emptyList(),
    val streaming: Boolean = false,
    val themeSeedIndex: Int = 1,
    val demoMode: Boolean = false,
    val turns: List<TurnData> = emptyList(),
    val enabledProviders: Set<ProviderId> = ProviderId.entries.toSet(),
)

/** Implemented once per variation in `app.prism.ui.variants.vN`. */
interface VariantEntry {
    val id: String

    @Composable
    fun Content(
        data: VariantData,
        callbacks: VariantCallbacks,
        modifier: Modifier = Modifier,
    )
}

/** Actions a variation can invoke. Every button in a variation must call one of these or handle local state. */
data class VariantCallbacks(
    val onSend: (String) -> Unit = {},
    val onStopAll: () -> Unit = {},
    val onStopLane: (ProviderId) -> Unit = {},
    val onRetryLane: (ProviderId) -> Unit = {},
    val onCopy: (String) -> Unit = {},
    val onOpenConnect: () -> Unit = {},
    val onBackFromConnect: () -> Unit = {},
    val onNewChat: () -> Unit = {},
    val onSignInOAuth: (ProviderId) -> Unit = {},
    val onSaveApiKey: (ProviderId, String) -> Unit = { _, _ -> },
    val onDisconnect: (ProviderId) -> Unit = {},
    val onModelChange: (ProviderId, String) -> Unit = { _, _ -> },
    val onToggleLaneEnabled: (ProviderId, Boolean) -> Unit = { _, _ -> },
    val onToggleDarkTheme: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    val onTestConnection: (ProviderId) -> Unit = {},
    val onDemoModeChange: (Boolean) -> Unit = {},
)
