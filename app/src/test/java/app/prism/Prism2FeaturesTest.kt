package app.prism

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import app.prism.core.features.*
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import app.prism.data.provider.ChatMessage
import app.prism.data.provider.ProviderPayloads
import app.prism.data.provider.StreamAccumulator
import app.prism.data.provider.StreamParsers
import com.google.gson.Gson
import com.google.gson.JsonObject
import org.junit.Assert.*
import org.junit.Test

class Prism2FeaturesTest {
    private fun lane(p: ProviderId, text: String) = LaneUi(provider = p, status = LaneStatus.DONE, text = text, elapsedMs = 5000)

    @Test
    fun `blind labels shuffle deterministically and cover every provider`() {
        val m = BlindLabeler.assign(42L)
        assertEquals(ProviderId.entries.size, m.size)
        assertEquals(setOf("A", "B", "C", "D"), m.values.toSet())
        assertEquals(m, BlindLabeler.assign(42L))
        assertEquals("Model ${m[ProviderId.CLAUDE]}", BlindLabeler.displayName(ProviderId.CLAUDE, true, m))
        assertEquals("Claude", BlindLabeler.displayName(ProviderId.CLAUDE, false, m))
    }

    @Test
    fun `judge prompt labels responses anonymously without vendor headers`() {
        val labels = BlindLabeler.assign(7)
        val lanes = listOf(lane(ProviderId.CHATGPT, "Answer from GPT about cats"), lane(ProviderId.CLAUDE, "Answer from Claude about dogs"))
        val prompt = JudgePromptBuilder.build("Question?", lanes, labels)
        assertTrue(prompt.contains("=== RESPONSE A ===") || prompt.contains("=== RESPONSE B ===") || prompt.contains("=== RESPONSE C ==="))
        assertTrue(prompt.contains("USER QUESTION:\nQuestion?"))
        assertFalse(prompt.contains("=== RESPONSE CHATGPT"))
        assertFalse(prompt.contains("=== RESPONSE CLAUDE"))
    }

    @Test
    fun `insights finds shared and unique topics`() {
        val lanes = listOf(
            lane(ProviderId.CHATGPT, "Use incremental backups with strong encryption for storage. Snapshot schedule matters."),
            lane(ProviderId.CLAUDE, "Incremental backups plus compression and verification keep archives healthy."),
            lane(ProviderId.GEMINI, "Backups should include encryption and a restore drill quarterly."),
        )
        val r = AnswerInsights.analyze(lanes)
        assertTrue(r.commonTopics.isNotEmpty())
        assertTrue(r.commonTopics.any { it.contains("backup") || it.contains("encryption") })
        assertTrue(r.uniqueByProvider[ProviderId.CLAUDE]?.any { it.contains("compression") } == true)
    }

    @Test
    fun `speech cleanup strips code urls and markdown symbols`() {
        val md = "# Heading\n**Bold** text with `code` and [link](https://example.com).\n```kotlin\nval x = 1\n```\nDone."
        val clean = SpeechText.clean(md)
        assertFalse(clean.contains("```"))
        assertFalse(clean.contains("**"))
        assertFalse(clean.contains("https://"))
        assertTrue(clean.contains("Code example omitted for speech"))
        assertTrue(clean.contains("Bold text with code"))
    }

    @Test
    fun `export formatter includes prompt and blind or real names`() {
        val l = lane(ProviderId.CHATGPT, "Hello world")
        val s1 = ExportFormatter.singleAnswer("My prompt", l, blindMode = true, blindLabel = "C")
        assertTrue(s1.contains("# Model C — response"))
        assertFalse(s1.contains("# ChatGPT"))
        val full = ExportFormatter.fullComparison("My prompt", listOf(l), blindMode = false, labels = emptyMap())
        assertTrue(full.contains("## ChatGPT"))
        assertTrue(full.contains("My prompt"))
    }

    @Test
    fun `prompt presets compose system prompt cleanly`() {
        assertEquals("custom", PromptPresets.composeSystemPrompt("balanced", "custom"))
        val c = PromptPresets.composeSystemPrompt("concise", "custom")
        assertTrue(c.startsWith("Keep answers under 200 words"))
        assertTrue(c.endsWith("custom"))
    }

    @Test
    fun `custom prompt templates survive json round trip`() {
        val custom = listOf(PromptTemplate("u1", "Mine", "sub", "Body text", isCustom = true))
        val json = PromptTemplates.toCustomJson(custom)
        val merged = PromptTemplates.merge(PromptTemplates.curated, json)
        assertEquals("Mine", merged.first().title)
        assertEquals(PromptTemplates.curated.size + 1, merged.size)
    }

    @Test
    fun `search highlighter counts matches and highlights annotated string`() {
        assertEquals(3, SearchHighlighter.countMatches("Go then go and GO", "go"))
        val hl = SearchHighlighter.highlight(AnnotatedString("Go and go"), "go", Color.Yellow, Color.Black)
        assertEquals(2, hl.spanStyles.size)
        assertEquals(0, hl.spanStyles[0].start)
        assertEquals(2, hl.spanStyles[0].end)
    }

    @Test
    fun `usage stats aggregate requests tokens and throughput`() {
        val u1 = ProviderUsage.record(null, 500, 100, 5000, 300)
        val u2 = ProviderUsage.record(u1, 500, 100, 5000, 400)
        assertEquals(2, u2.requests)
        assertEquals(1000, u2.outputTokens)
        assertEquals(5.0, u2.avgSeconds, 0.001)
        assertEquals(100.0, u2.avgTokensPerSec, 0.001)
    }

    @Test
    fun `multimodal payload builders include images on last user message only`() {
        val messages = listOf(ChatMessage("user", "first"), ChatMessage("assistant", "reply"), ChatMessage("user", "look at this"))
        val images = listOf("BASE64DATA")

        val oai = Gson().fromJson(ProviderPayloads.buildOpenAiBody("gpt-test", "sys", messages, images), JsonObject::class.java)
        val input = oai.getAsJsonArray("input")
        assertEquals(2, input[2].asJsonObject.getAsJsonArray("content").size())
        assertEquals("input_image", input[2].asJsonObject.getAsJsonArray("content")[0].asJsonObject.get("type").asString)
        assertEquals(1, input[0].asJsonObject.getAsJsonArray("content").size())

        val claudeOauth = Gson().fromJson(ProviderPayloads.buildClaudeBody("claude-test", "sys", messages, images, true), JsonObject::class.java)
        assertTrue(claudeOauth.getAsJsonArray("system").size() == 2)
        val cLastContent = claudeOauth.getAsJsonArray("messages")[2].asJsonObject.getAsJsonArray("content")
        assertEquals("image", cLastContent[0].asJsonObject.get("type").asString)
        assertEquals("image/jpeg", cLastContent[0].asJsonObject.getAsJsonObject("source").get("media_type").asString)

        val gem = ProviderPayloads.buildGeminiInnerRequest("sys", messages.map { ChatMessage(if (it.role == "assistant") "model" else "user", it.text) }, images)
        val gLastParts = gem.getAsJsonArray("contents")[2].asJsonObject.getAsJsonArray("parts")
        assertEquals("image/jpeg", gLastParts[0].asJsonObject.getAsJsonObject("inlineData").get("mimeType").asString)
        assertEquals("model", gem.getAsJsonArray("contents")[1].asJsonObject.get("role").asString)
    }

    @Test
    fun `demo rewrite emits genuinely shorter answer without echoing instruction`() = kotlinx.coroutines.test.runTest {
        val client = app.prism.data.provider.DemoStreamClient()
        val req = app.prism.data.provider.StreamRequest(
            modelId = "gpt-test",
            systemPrompt = "",
            messages = listOf(
                ChatMessage("user", "Should I write my sync tool in Rust or Go?"),
                ChatMessage("assistant", "Original long answer about Rust and Go."),
                ChatMessage("user", "Rewrite your previous answer so it is at most half as long. Keep the core recommendation."),
            ),
        )
        val sb = StringBuilder()
        val out = client.stream(ProviderId.CHATGPT, req) { sb.append(it) }
        assertTrue(out.text.contains("Shorter version", ignoreCase = true))
        assertFalse(out.text.contains("Rewrite your previous answer", ignoreCase = true))
        assertTrue(out.text.length < 420)
    }

    @Test
    fun `deepseek payload is openai chat compatible and parser streams deltas`() {
        val body = ProviderPayloads.buildDeepSeekBody(
            "deepseek-chat",
            "Be brief.",
            listOf(ChatMessage("user", "Hello")),
            emptyList(),
        )
        assertTrue(body.contains("\"model\":\"deepseek-chat\""))
        assertTrue(body.contains("\"stream\":true"))
        assertTrue(body.contains("\"role\":\"system\""))
        val acc = StreamAccumulator()
        val out = StringBuilder()
        val obj1 = com.google.gson.JsonParser.parseString("{\"choices\":[{\"delta\":{\"content\":\"Hi\"}}]}").asJsonObject
        val obj2 = com.google.gson.JsonParser.parseString("{\"choices\":[{\"delta\":{\"content\":\" there\"}}],\"usage\":{\"completion_tokens\":2,\"prompt_tokens\":5}}").asJsonObject
        assertNull(StreamParsers.feedDeepSeek(obj1, { out.append(it); acc.append(it) }, acc))
        assertNull(StreamParsers.feedDeepSeek(obj2, { out.append(it); acc.append(it) }, acc))
        assertEquals("Hi there", out.toString())
        assertEquals(2, acc.outputTokens)
        assertEquals(5, acc.inputTokens)
    }
}
