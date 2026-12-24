package app.prism.ui.variant

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderConnection
import androidx.compose.ui.graphics.ImageBitmap
import app.prism.core.features.ProviderUsage
import app.prism.core.model.ProviderId

data class TurnData(
    val id: String,
    val prompt: String,
    val lanes: List<LaneUi>,
)


/** UI state for Prism 2.0's 20 additional features. */
data class JudgeUiState(
    val open: Boolean = false,
    val running: Boolean = false,
    val text: String = "",
    val isDemo: Boolean = false,
    val judgeLabel: String = "",
    val error: String? = null,
)

data class ImageAttachmentUi(
    val id: String,
    val thumb: ImageBitmap,
)

data class FeatureUiState(
    val blindMode: Boolean = false,
    val blindLabels: Map<ProviderId, String> = mapOf(
        ProviderId.CHATGPT to "A",
        ProviderId.CLAUDE to "B",
        ProviderId.GEMINI to "C",
    ),
    val draft: String = "",
    val promptPreset: String = "balanced",
    val fontScaleIndex: Int = 1,
    val searchOpen: Boolean = false,
    val searchQuery: String = "",
    val searchCounts: Map<ProviderId, Int> = emptyMap(),
    val contextMemory: Boolean = true,
    val syncScroll: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val statsExpanded: Boolean = false,
    val insightsOpen: Boolean = false,
    val judge: JudgeUiState = JudgeUiState(),
    val speakingProvider: ProviderId? = null,
    val attachedImages: List<ImageAttachmentUi> = emptyList(),
    val usageStats: Map<ProviderId, ProviderUsage> = emptyMap(),
    val templatesOpen: Boolean = false,
    val historyOpen: Boolean = false,
    val editPromptOpen: Boolean = false,
    val historyQuery: String = "",
    val historyResults: List<app.prism.data.store.ChatSummary>? = null,
)

fun fontScaleMultiplier(index: Int): Float = when (index.coerceIn(0, 3)) {
    0 -> 0.9f
    1 -> 1.0f
    2 -> 1.12f
    else -> 1.24f
}

/** Callbacks for all Prism 2.0 features. Defaults are no-ops so older variations still compile. */
data class FeatureCallbacks(
    val onDraftChange: (String) -> Unit = {},
    val onToggleBlind: () -> Unit = {},
    val onRevealBlind: () -> Unit = {},
    val onOpenJudge: () -> Unit = {},
    val onCloseJudge: () -> Unit = {},
    val onRunJudge: (ProviderId?) -> Unit = {},
    val onToggleInsights: () -> Unit = {},
    val onVote: (ProviderId, Int) -> Unit = { _, _ -> },
    val onVoteBest: (ProviderId) -> Unit = {},
    val onSpeak: (ProviderId) -> Unit = {},
    val onShare: (ProviderId?) -> Unit = {},
    val onExportFile: () -> Unit = {},
    val onRewriteLane: (ProviderId, String) -> Unit = { _, _ -> },
    val onSelectPreset: (String) -> Unit = {},
    val onFontScaleChange: (Int) -> Unit = {},
    val onToggleSearch: () -> Unit = {},
    val onSearchChange: (String) -> Unit = {},
    val onPickImages: () -> Unit = {},
    val onRemoveImage: (String) -> Unit = {},
    val onVoiceInput: () -> Unit = {},
    val onToggleTemplates: () -> Unit = {},
    val onUseTemplate: (String) -> Unit = {},
    val onSaveTemplate: (String, String) -> Unit = { _, _ -> },
    val onDeleteTemplate: (String) -> Unit = {},
    val onToggleHistory: () -> Unit = {},
    val onOpenNewChat: () -> Unit = {},
    val onSelectChat: (String) -> Unit = {},
    val onDeleteChatConfirmed: (String) -> Unit = {},
    val onHistorySearch: (String) -> Unit = {},
    val onTogglePinChat: (String) -> Unit = {},
    val onRenameChat: (String, String) -> Unit = { _, _ -> },
    val onToggleEditPrompt: () -> Unit = {},
    val onSubmitEditedPrompt: (String, Boolean) -> Unit = { _, _ -> },
    val onToggleContextMemory: () -> Unit = {},
    val onToggleSyncScroll: () -> Unit = {},
    val onToggleHaptics: () -> Unit = {},
    val onToggleStats: () -> Unit = {},
    val onSelectTurn: (String) -> Unit = {},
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
    val features: FeatureUiState = FeatureUiState(),
    val templates: List<app.prism.core.features.PromptTemplate> = emptyList(),
    val history: List<app.prism.data.store.ChatSummary> = emptyList(),
    val currentChatId: String? = null,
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
    val fx: FeatureCallbacks = FeatureCallbacks(),
)
