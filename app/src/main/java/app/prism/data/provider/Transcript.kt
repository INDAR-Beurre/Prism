package app.prism.data.provider

import app.prism.core.model.ProviderId

data class ChatMessage(val role: String, val text: String)

/**
 * Builds a clean 1:1 conversation for ONE provider from the shared chat history.
 *
 * The user asked for each model to feel like it's being used on its own — never prompted with
 * a multi-bot script or shown its competitors' answers. So a provider receives ONLY:
 * - the user's questions, and
 * - its OWN previous answers (never Claude's words inside ChatGPT's history, etc.).
 */
object Transcript {
    fun forProvider(
        priorTurns: List<Pair<String, List<Triple<ProviderId, String, Boolean>>>>,
        provider: ProviderId,
        currentPrompt: String,
    ): List<ChatMessage> {
        val out = mutableListOf<ChatMessage>()
        for ((question, answers) in priorTurns) {
            val ownAnswer = answers.firstOrNull { it.first == provider && it.third && it.second.isNotBlank() }?.second
            if (ownAnswer != null) {
                out += ChatMessage("user", question)
                out += ChatMessage("assistant", ownAnswer)
            }
        }
        out += ChatMessage("user", currentPrompt)
        return normalizeAlternating(out, assistantRole = "assistant")
    }

    /** Merges adjacent same-role turns so Anthropic and Gemini role-alternation rules never reject a history. */
    fun normalizeAlternating(messages: List<ChatMessage>, assistantRole: String): List<ChatMessage> {
        val mapped = messages.map { m ->
            ChatMessage(if (m.role == "user") "user" else assistantRole, m.text)
        }.filter { it.text.isNotBlank() }
        val merged = mutableListOf<ChatMessage>()
        for (m in mapped) {
            val last = merged.lastOrNull()
            if (last != null && last.role == m.role) {
                merged[merged.lastIndex] = last.copy(text = last.text + "\n\n" + m.text)
            } else {
                merged += m
            }
        }
        // Gemini / Anthropic want the first turn to be from the user; drop any leading assistant fragment.
        while (merged.isNotEmpty() && merged.first().role != "user") {
            merged.removeAt(0)
        }
        return merged
    }
}
