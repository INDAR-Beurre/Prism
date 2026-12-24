package app.prism

import app.prism.core.model.ProviderId
import app.prism.data.auth.OAuthManager
import app.prism.data.auth.Pkce
import app.prism.data.provider.ChatMessage
import app.prism.data.provider.Sse
import app.prism.data.provider.SseEvent
import app.prism.data.provider.Transcript
import kotlinx.coroutines.test.runTest
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class CoreLogicTest {

    @Test
    fun `PKCE matches RFC 7636 Appendix B vector`() {
        val verifier = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", Pkce.challengeS256(verifier))
    }

    @Test
    fun `PKCE parses full URL, code hash state, query, and bare code`() {
        val (c1, s1) = Pkce.parseAuthorizationInput("http://127.0.0.1:1455/auth/callback?code=abc%2B123&state=xyz")
        assertEquals("abc+123", c1)
        assertEquals("xyz", s1)

        val (c2, s2) = Pkce.parseAuthorizationInput("mycode#mystate")
        assertEquals("mycode", c2)
        assertEquals("mystate", s2)

        val (c3, s3) = Pkce.parseAuthorizationInput("code=qqq&state=sss")
        assertEquals("qqq", c3)
        assertEquals("sss", s3)

        val (c4, s4) = Pkce.parseAuthorizationInput("plaincode-99")
        assertEquals("plaincode-99", c4)
        assertEquals(null, s4)
    }

    @Test
    fun `OpenAI account id extracted from JWT auth claim`() {
        fun b64(s: String) = Base64.getUrlEncoder().withoutPadding().encodeToString(s.toByteArray())
        val header = b64("{\"alg\":\"RS256\",\"typ\":\"JWT\"}")
        val payload = b64("{\"https://api.openai.com/auth\":{\"chatgpt_account_id\":\"org_12345\"},\"sub\":\"user_1\"}")
        val jwt = "$header.$payload.signature"
        assertEquals("org_12345", OAuthManager.extractChatGptAccountId(jwt))
    }

    @Test
    fun `SSE parses multi-line data, comments, CRLF and DONE sentinel`() = runTest {
        val raw = buildString {
            append(": ping keepalive\r\n")
            append("event: message_start\r\n")
            append("data: {\"a\":1}\r\n\r\n")
            append("data: first\n")
            append("data: second\n\n")
            append("data: [DONE]\n\n")
            append("data: ignored-after-done\n\n")
        }
        val events = mutableListOf<SseEvent>()
        Sse.read(Buffer().writeUtf8(raw)) { ev -> events.add(ev) }
        assertEquals(2, events.size)
        assertEquals("message_start", events[0].event)
        assertEquals("{\"a\":1}", events[0].data)
        assertEquals("first\nsecond", events[1].data)
    }

    @Test
    fun `SSE flushes trailing event at EOF without trailing newline`() = runTest {
        val events = mutableListOf<SseEvent>()
        Sse.read(Buffer().writeUtf8("data: trailing")) { ev -> events.add(ev) }
        assertEquals(1, events.size)
        assertEquals("trailing", events[0].data)
    }

    @Test
    fun `each provider only sees its own previous answers`() {
        val prior = listOf(
            "q1" to listOf(
                Triple(ProviderId.CHATGPT, "GPT_PRIVATE_ANSWER", true),
                Triple(ProviderId.CLAUDE, "CLAUDE_PRIVATE_ANSWER", true),
                Triple(ProviderId.GEMINI, "GEMINI_PRIVATE_ANSWER", true),
            ),
        )
        val forGpt = Transcript.forProvider(prior, ProviderId.CHATGPT, "q2")
        val allText = forGpt.joinToString(" ") { it.text }
        assertTrue(allText.contains("GPT_PRIVATE_ANSWER"))
        assertFalse(allText.contains("CLAUDE_PRIVATE_ANSWER"))
        assertFalse(allText.contains("GEMINI_PRIVATE_ANSWER"))
        assertEquals("user", forGpt.first().role)
        assertEquals("q2", forGpt.last().text)
    }

    @Test
    fun `role alternation merges consecutive roles and drops leading assistant`() {
        val input = listOf(
            ChatMessage("assistant", "stray"),
            ChatMessage("user", "u1"),
            ChatMessage("user", "u2"),
            ChatMessage("model", "a1"),
            ChatMessage("model", "a2"),
            ChatMessage("user", "u3"),
        )
        val norm = Transcript.normalizeAlternating(input, "model")
        assertEquals(3, norm.size)
        assertEquals(ChatMessage("user", "u1\n\nu2"), norm[0])
        assertEquals(ChatMessage("model", "a1\n\na2"), norm[1])
        assertEquals(ChatMessage("user", "u3"), norm[2])
    }
}
