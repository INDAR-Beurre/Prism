package app.prism.core.features

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import com.google.gson.Gson
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

/** 1. Blind A/B/C anonymization with per-turn randomized label assignment. */
object BlindLabeler {
    fun assign(seed: Long): Map<ProviderId, String> {
        val letters = listOf("A", "B", "C").shuffled(Random(seed))
        val order = listOf(ProviderId.CHATGPT, ProviderId.CLAUDE, ProviderId.GEMINI)
        return order.associateWith { letters[order.indexOf(it)] }
    }

    fun displayName(provider: ProviderId, blindMode: Boolean, labels: Map<ProviderId, String>): String =
        if (blindMode) "Model ${labels[provider] ?: "?"}" else provider.displayName

    fun letterFor(provider: ProviderId, labels: Map<ProviderId, String>): String = labels[provider] ?: "?"
}

/** 3. Deterministic Common-Ground and Unique-Points extraction (no network, no hallucination). */
data class InsightsResult(
    val commonTopics: List<String>,
    val uniqueByProvider: Map<ProviderId, List<String>>,
    val wordCounts: Map<ProviderId, Int>,
)

object AnswerInsights {
    private val stopwords = setOf(
        "about", "above", "after", "again", "against", "also", "and", "any", "are", "because", "been",
        "before", "being", "below", "between", "both", "build", "but", "can", "choose", "code", "could",
        "does", "down", "each", "either", "else", "even", "every", "file", "files", "first", "from",
        "give", "good", "have", "here", "into", "just", "keep", "less", "like", "long", "make", "more",
        "most", "much", "need", "needs", "neither", "only", "other", "over", "pick", "prefer", "quite",
        "rather", "really", "right", "same", "should", "since", "some", "such", "than", "that", "their",
        "them", "then", "there", "these", "they", "thing", "things", "this", "those", "through", "time",
        "tool", "tools", "very", "want", "well", "were", "what", "when", "where", "which", "while",
        "with", "within", "without", "would", "your", "you", "for", "the", "not", "its", "use", "using",
        "used", "useful", "important", "answer", "recommendation", "start", "take", "direct", "honest", "summary", "starting", "building", "small", "quick", "something",
    )

    private fun terms(text: String): List<String> =
        text.lowercase(Locale.US)
            .replace(Regex("```[\\s\\S]*?```"), " ")
            .replace(Regex("[^a-z0-9+#\\-\\s]"), " ")
            .split(Regex("\\s+"))
            .map { it.trim('-') }
            .filter { it.length >= 4 && it !in stopwords && it.any { c -> c.isLetter() } }

    private fun phrases(text: String): List<String> {
        val words = text.lowercase(Locale.US)
            .replace(Regex("```[\\s\\S]*?```"), " ")
            .replace(Regex("[^a-z0-9+#\\-\\s]"), " ")
            .split(Regex("\\s+"))
        val out = mutableListOf<String>()
        for (i in words.indices) {
            val w = words[i]
            if (w.length >= 4 && w !in stopwords && w.any { it.isLetter() }) out.add(w)
            if (i + 1 < words.size) {
                val w2 = words[i + 1]
                if (w.length >= 3 && w2.length >= 3 && w.any { it.isLetter() } && w2.any { it.isLetter() } && w !in stopwords && w2 !in stopwords && w2 != "the" && w2 != "and") {
                    out.add("$w $w2")
                }
            }
        }
        return out
    }

    fun analyze(lanes: List<LaneUi>): InsightsResult {
        val nonEmpty = lanes.filter { it.text.isNotBlank() }
        val docSets: Map<ProviderId, Set<String>> = nonEmpty.associate { l ->
            l.provider to phrases(l.text).toSet()
        }
        val allCounts = nonEmpty.associate { l ->
            l.provider to terms(l.text).size
        }

        val docFreq = mutableMapOf<String, Int>()
        for (set in docSets.values) {
            for (term in set) docFreq[term] = (docFreq[term] ?: 0) + 1
        }

        val rawCommon = docFreq.entries
            .filter { it.value >= maxOf(2, (nonEmpty.size * 0.66).toInt()) }
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.key.contains(' ') }.thenByDescending { it.value })
            .map { it.key }
            .distinct()
        val bigramWords = rawCommon.filter { it.contains(' ') }.flatMap { it.split(' ') }.toSet()
        val common = rawCommon.filter { it.contains(' ') || it !in bigramWords }.take(5)

        val unique = nonEmpty.associate { lane ->
            val ownCounts = phrases(lane.text).groupingBy { it }.eachCount()
            val othersSets = nonEmpty.filter { it.provider != lane.provider }.map { docSets[it.provider] ?: emptySet() }
            val rawUnique = ownCounts.entries
                .filter { e -> othersSets.all { e.key !in it } }
                .sortedByDescending { it.value }
                .map { it.key }
                .filter { it !in common && it !in bigramWords }
                .distinct()
            val uniqBigramWords = rawUnique.filter { it.contains(' ') }.flatMap { it.split(' ') }.toSet()
            val uniqueTerms = rawUnique.filter { it.contains(' ') || it !in uniqBigramWords }.take(4)
            lane.provider to uniqueTerms
        }

        return InsightsResult(commonTopics = common, uniqueByProvider = unique, wordCounts = allCounts)
    }
}

/** 5. Markdown-to-speech cleanup so TTS reads prose instead of symbols and raw braces. */
object SpeechText {
    fun clean(markdown: String, maxChars: Int = 5000): String {
        var s = markdown.replace("\r\n", "\n")
        s = s.replace(Regex("```[\\s\\S]*?```"), " Code example omitted for speech. ")
        s = s.replace(Regex("\\|(.+)\\|")) { m ->
            m.groupValues[1].replace("|", ", ")
        }
        s = s.replace(Regex("https?://\\S+"), "link")
        s = s.replace(Regex("!?\\[([^\\]]*)\\]\\([^)]*\\)")) { it.groupValues[1] }
        s = s.replace("`", "").replace("#", " ").replace("*", "")
        s = s.replace(Regex("^\\s*>\\s?", RegexOption.MULTILINE), "")
        s = s.replace(Regex("\\s+"), " ").trim()
        return if (s.length > maxChars) s.take(maxChars).substringBeforeLast(' ').ifBlank { s.take(maxChars) } + "." else s
    }
}

/** 6. Clean Markdown export for one lane or full comparison. */
object ExportFormatter {
    fun singleAnswer(prompt: String, lane: LaneUi, blindMode: Boolean, blindLabel: String = ""): String {
        val who = if (blindMode) "Model $blindLabel" else lane.provider.displayName
        return buildString {
            appendLine("# $who — response")
            appendLine()
            appendLine("> $prompt")
            appendLine()
            appendLine(lane.text)
            appendLine()
            appendLine("---")
            if (!blindMode) appendLine("Model: ${lane.modelId} · Time: ${"%.1f".format(lane.elapsedMs / 1000.0)}s")
        }
    }

    fun fullComparison(prompt: String, lanes: List<LaneUi>, blindMode: Boolean, labels: Map<ProviderId, String>, title: String = "Prism comparison"): String {
        return buildString {
            appendLine("# $title")
            appendLine()
            appendLine("## Question")
            appendLine()
            appendLine(prompt)
            appendLine()
            lanes.filter { it.text.isNotBlank() || it.errorMessage != null }.forEach { lane ->
                val name = if (blindMode) "Model ${labels[lane.provider] ?: "?"}" else lane.provider.displayName
                appendLine("---")
                appendLine()
                appendLine("## $name")
                appendLine()
                if (lane.text.isNotBlank()) appendLine(lane.text) else appendLine(lane.errorMessage.orEmpty())
                appendLine()
            }
            appendLine("---")
            appendLine("Exported with Prism (MaterialGlass multi-model comparison).")
        }
    }
}

/** 8. Prompt style presets combined with user's custom instructions. */
data class PromptPreset(val id: String, val label: String, val instruction: String)

object PromptPresets {
    val all: List<PromptPreset> = listOf(
        PromptPreset("balanced", "Balanced", ""),
        PromptPreset("concise", "Concise", "Keep answers under 200 words. Lead with the direct answer in the first sentence, then concise bullet points. Skip filler."),
        PromptPreset("code", "Code focus", "Prioritize idiomatic, production-grade code with brief explanations, edge cases, and exact commands where relevant."),
        PromptPreset("deep", "Deep analysis", "Give a thorough analysis of tradeoffs: compare alternatives explicitly, weigh pros and cons, and conclude with a clear recommendation."),
        PromptPreset("skeptical", "Skeptical", "Be a candid skeptic. Question weak assumptions, point out hidden risks and failure modes, and avoid cheerleading."),
    )

    fun instructionFor(id: String): String = all.firstOrNull { it.id == id }?.instruction.orEmpty()

    fun composeSystemPrompt(presetId: String, customPrompt: String): String {
        val preset = instructionFor(presetId)
        return listOf(preset, customPrompt).filter { it.isNotBlank() }.joinToString("\n\n")
    }
}

/** 13. Prompt template model + curated starter library. */
data class PromptTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val body: String,
    val isCustom: Boolean = false,
)

object PromptTemplates {
    val curated: List<PromptTemplate> = listOf(
        PromptTemplate("c-review", "Code review", "Find bugs, security issues, and cleaner patterns", "Review this code for correctness, security, performance, and readability. Rank findings by severity and show fixed code:\n\n[paste code]"),
        PromptTemplate("c-options", "Compare options", "Structured tradeoff table + pick", "Compare these options for my situation. Give a comparison table, key tradeoffs, and one clear recommendation:\n\n"),
        PromptTemplate("c-el5", "Explain simply", "ELI5 analogy + real example", "Explain this simply with one everyday analogy, then one concrete example:\n\n"),
        PromptTemplate("c-tests", "Write unit tests", "Happy path + edge cases", "Write thorough unit tests covering happy paths, boundary values, and error cases for:\n\n"),
        PromptTemplate("c-debug", "Debug error", "Root cause + minimal fix", "Here is an error and the code causing it. Explain the root cause in plain English and give the minimal fix:\n\n"),
        PromptTemplate("c-plan", "Plan a project", "Milestones, risks, first steps", "Break this project into concrete milestones, estimate relative effort, list top risks, and give the exact first 3 steps:\n\n"),
        PromptTemplate("c-sum", "Summarize", "Key points + action items", "Summarize this into 5 key points and a short list of action items:\n\n"),
        PromptTemplate("c-sql", "SQL query", "Dialect + explanation", "Write an efficient SQL query for the following schema and task. Explain how it works and suggest an index if useful:\n\n"),
    )

    fun merge(curated: List<PromptTemplate>, customJson: String?, gson: Gson = Gson()): List<PromptTemplate> {
        val custom = try {
            val arr = gson.fromJson(customJson, Array<PromptTemplate>::class.java)
            arr?.filter { it != null && it.isCustom && it.id.isNotBlank() }?.toList() ?: emptyList()
        } catch (_: Exception) { emptyList() }
        return custom + curated
    }

    fun toCustomJson(list: List<PromptTemplate>, gson: Gson = Gson()): String =
        gson.toJson(list.filter { it.isCustom })
}

/** 10. Find-in-answers case-insensitive match counting and highlighting ranges. */
object SearchHighlighter {
    fun countMatches(text: String, query: String): Int {
        val q = query.trim()
        if (q.length < 2) return 0
        var count = 0
        var idx = text.indexOf(q, ignoreCase = true)
        while (idx >= 0) {
            count++
            idx = text.indexOf(q, idx + q.length, ignoreCase = true)
        }
        return count
    }

    fun ranges(text: String, query: String, cap: Int = 100): List<IntRange> {
        val q = query.trim()
        if (q.length < 2) return emptyList()
        val out = mutableListOf<IntRange>()
        var idx = text.indexOf(q, ignoreCase = true)
        while (idx >= 0 && out.size < cap) {
            out.add(idx until idx + q.length)
            idx = text.indexOf(q, idx + q.length, ignoreCase = true)
        }
        return out
    }

    fun highlight(annotated: AnnotatedString, query: String, bg: Color, fg: Color): AnnotatedString {
        val hits = ranges(annotated.text, query)
        if (hits.isEmpty()) return annotated
        return buildAnnotatedString {
            append(annotated)
            for (r in hits) {
                addStyle(SpanStyle(background = bg, color = fg), r.first, r.last + 1)
            }
        }
    }
}

/** 16. Per-provider usage & performance telemetry persisted locally. */
data class ProviderUsage(
    val requests: Int = 0,
    val outputTokens: Int = 0,
    val inputTokens: Int = 0,
    val totalMs: Long = 0L,
    val lastTtftMs: Long = 0L,
) {
    val avgSeconds: Double get() = if (requests == 0) 0.0 else totalMs / 1000.0 / requests
    val avgTokensPerSec: Double get() = if (totalMs <= 0) 0.0 else outputTokens * 1000.0 / totalMs

    companion object {
        fun record(prev: ProviderUsage?, outputTokens: Int, inputTokens: Int, elapsedMs: Long, ttftMs: Long): ProviderUsage {
            val p = prev ?: ProviderUsage()
            return ProviderUsage(
                requests = p.requests + 1,
                outputTokens = p.outputTokens + outputTokens,
                inputTokens = p.inputTokens + inputTokens,
                totalMs = p.totalMs + elapsedMs,
                lastTtftMs = ttftMs,
            )
        }
    }
}

/** 20. Derived comparison metrics for the Round Stats card. */
data class LaneMetric(val provider: ProviderId, val label: String, val words: Int, val seconds: Double, val wordShare: Float)

fun laneMetrics(lanes: List<LaneUi>, blindMode: Boolean, blindLabels: Map<ProviderId, String>): List<LaneMetric> {
    val items = lanes.filter { it.text.isNotBlank() }
    val totalWords = items.sumOf { it.wordCount }.coerceAtLeast(1)
    return items.map { l ->
        LaneMetric(
            provider = l.provider,
            label = BlindLabeler.displayName(l.provider, blindMode, blindLabels),
            words = l.wordCount,
            seconds = (l.elapsedMs / 100.0).roundToInt() / 10.0,
            wordShare = l.wordCount.toFloat() / totalWords,
        )
    }
}

/** 2. Builds a blind judge prompt: judge sees only A/B/C, never vendor headers. */
object JudgePromptBuilder {
    fun build(question: String, lanes: List<LaneUi>, labels: Map<ProviderId, String>): String {
        val sb = StringBuilder()
        sb.appendLine("You are an impartial evaluator comparing three anonymous AI responses to the same question.")
        sb.appendLine("Score each anonymous response from 1-10 on accuracy, usefulness, and clarity, give one concise sentence on its main strength and weakness, and then write a single synthesized best answer that combines the strongest parts.")
        sb.appendLine("Format in Markdown with a short table of scores (Response A, Response B, Response C), brief notes, then a '## Best combined answer' section. Never guess which company made which response.")
        sb.appendLine()
        sb.appendLine("USER QUESTION:")
        sb.appendLine(question)
        sb.appendLine()
        for (lane in lanes) {
            if (lane.text.isBlank()) continue
            val letter = labels[lane.provider] ?: "?"
            sb.appendLine("=== RESPONSE $letter ===")
            sb.appendLine(lane.text)
            sb.appendLine()
        }
        return sb.toString()
    }
}
