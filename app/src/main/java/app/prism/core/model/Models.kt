package app.prism.core.model

import androidx.compose.ui.graphics.Color

/** The three model providers Prism fans a question out to simultaneously. */
enum class ProviderId(val displayName: String, val shortName: String, val modelLabel: String) {
    CHATGPT("ChatGPT", "GPT", "OpenAI"),
    CLAUDE("Claude", "Claude", "Anthropic"),
    GEMINI("Gemini", "Gemini", "Google"),
    DEEPSEEK("DeepSeek", "DeepSeek", "DeepSeek");

    /** Provider brand accent used sparingly for identity marks, never as page chrome. */
    val brandColor: Color
        get() = when (this) {
            CHATGPT -> Color(0xFF10A37F)
            CLAUDE -> Color(0xFFD97757)
            GEMINI -> Color(0xFF4285F4)
            DEEPSEEK -> Color(0xFF4D6BFE)
        }
}

enum class AuthMethod(val label: String) {
    NONE("Not connected"),
    OAUTH_SUBSCRIPTION("Account sign-in"),
    API_KEY("API key");

    val isConnected: Boolean get() = this != NONE
}

data class ProviderConnection(
    val provider: ProviderId,
    val authMethod: AuthMethod = AuthMethod.NONE,
    val accountLabel: String = "",
    val modelId: String = defaultModelFor(provider, authMethod),
    val isConnected: Boolean = authMethod.isConnected,
    val error: String? = null,
) {
    companion object {
        fun defaultModelFor(provider: ProviderId, authMethod: AuthMethod): String = when (provider) {
            ProviderId.CHATGPT -> if (authMethod == AuthMethod.API_KEY) "gpt-5.5" else "gpt-6.2-sol"
            ProviderId.CLAUDE -> "claude-sonnet-5-5"
            ProviderId.GEMINI -> "gemini-pro-latest"
            ProviderId.DEEPSEEK -> "deepseek-chat"
        }
    }
}

fun suggestedModels(provider: ProviderId): List<String> = when (provider) {
    ProviderId.CHATGPT -> listOf("gpt-6.2-sol", "gpt-6.3-astra", "gpt-6.1-sol", "chat-latest", "gpt-5.5")
    ProviderId.CLAUDE -> listOf("claude-sonnet-5-5", "claude-opus-5-5", "claude-haiku-5-5", "claude-sonnet-4-6")
    ProviderId.GEMINI -> listOf("gemini-pro-latest", "gemini-flash-latest", "gemini-3.1-pro-preview", "gemini-2.5-pro")
    ProviderId.DEEPSEEK -> listOf("deepseek-chat", "deepseek-reasoner")
}

enum class LaneStatus {
    IDLE,
    CONNECTING,
    STREAMING,
    DONE,
    ERROR,
    CANCELLED,
}

data class LaneUi(
    val provider: ProviderId,
    val status: LaneStatus,
    val text: String,
    val modelId: String = ProviderConnection.defaultModelFor(provider, AuthMethod.OAUTH_SUBSCRIPTION),
    val authLabel: String = "",
    val connected: Boolean = true,
    val elapsedMs: Long = 0L,
    val ttftMs: Long? = null,
    val tokensOut: Int = 0,
    val errorMessage: String? = null,
    val pinned: Boolean = false,
    val excluded: Boolean = false,
    val vote: Int = 0,
    val isBest: Boolean = false,
) {
    val isActive: Boolean get() = status == LaneStatus.CONNECTING || status == LaneStatus.STREAMING
    val wordCount: Int get() = if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).size
}

data class ChatTurn(
    val id: String,
    val question: String,
    val lanes: List<LaneUi>,
    val timestampMs: Long = System.currentTimeMillis(),
)
