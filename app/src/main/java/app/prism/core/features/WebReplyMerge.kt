package app.prism.core.features

/** Pure rules for merging a reply captured from a provider's web app into Compare state. */
object WebReplyMerge {
    /**
     * True when a web reply belongs to the conversation currently shown in Compare, so it should
     * fill that provider's lane in place rather than start a new turn.
     *
     * Matches when Prism has no active prompt yet, when the two prompts are equal ignoring case
     * and whitespace, or when the web prompt was derived from the Prism prompt (prefill appended
     * or truncated). A genuinely different question returns false.
     */
    fun shouldMergeIntoCurrent(currentPrompt: String, webPrompt: String): Boolean {
        val a = normalize(currentPrompt)
        val b = normalize(webPrompt)
        if (a.isEmpty()) return true
        if (b.isEmpty()) return true
        if (a == b) return true
        val shorter = if (a.length <= b.length) a else b
        val longer = if (a.length <= b.length) b else a
        return shorter.length >= 12 && longer.startsWith(shorter)
    }

    /** True when a lane already carrying native streamed text should not be overwritten by a shorter scrape. */
    fun shouldKeepNativeLane(nativeActive: Boolean, nativeLength: Int, webLength: Int): Boolean =
        nativeActive && nativeLength > webLength

    private fun normalize(s: String): String =
        s.trim().lowercase().replace(Regex("\\s+"), " ")
}
