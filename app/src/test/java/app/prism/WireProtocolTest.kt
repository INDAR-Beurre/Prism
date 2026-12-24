package app.prism

import app.prism.data.auth.LoopbackCallbackServer
import app.prism.data.provider.Sse
import app.prism.data.provider.StreamAccumulator
import app.prism.data.provider.StreamParsers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.HttpURLConnection
import java.net.URL

class WireProtocolTest {

    @Test
    fun `OpenAI Responses SSE stream accumulates deltas and usage`() = runTest {
        val sse = buildString {
            append("event: response.created\ndata: {\"type\":\"response.created\"}\n\n")
            append("event: response.output_text.delta\ndata: {\"type\":\"response.output_text.delta\",\"delta\":\"Go \"}\n\n")
            append("data: {\"type\":\"response.output_text.delta\",\"delta\":\"wins.\"}\n\n")
            append("event: response.completed\ndata: {\"type\":\"response.completed\",\"response\":{\"usage\":{\"input_tokens\":42,\"output_tokens\":120}}}\n\n")
            append("data: [DONE]\n\n")
        }
        val acc = StreamAccumulator()
        Sse.read(Buffer().writeUtf8(sse)) { ev ->
            val obj = StreamParsers.fromJsonOrNull(ev.data) ?: return@read
            val err = StreamParsers.feedOpenAi(obj, ev.event, { piece -> acc.append(piece) }, acc)
            assertEquals(null, err)
        }
        assertEquals("Go wins.", acc.toOutcome().text)
        assertEquals(120, acc.toOutcome().outputTokens)
        assertEquals(42, acc.toOutcome().inputTokens)
    }

    @Test
    fun `Anthropic Messages SSE stream handles text deltas and ignores thinking`() = runTest {
        val sse = buildString {
            append("event: message_start\ndata: {\"type\":\"message_start\",\"message\":{\"usage\":{\"input_tokens\":31}}}\n\n")
            append("data: {\"type\":\"content_block_delta\",\"index\":0,\"delta\":{\"type\":\"thinking_delta\",\"thinking\":\"internal\"}}\n\n")
            append("data: {\"type\":\"content_block_delta\",\"index\":1,\"delta\":{\"type\":\"text_delta\",\"text\":\"Start in \"}}\n\n")
            append("data: {\"type\":\"content_block_delta\",\"index\":1,\"delta\":{\"type\":\"text_delta\",\"text\":\"Go.\"}}\n\n")
            append("data: {\"type\":\"message_delta\",\"usage\":{\"output_tokens\":88}}\n\n")
            append("event: message_stop\ndata: {\"type\":\"message_stop\"}\n\n")
        }
        val acc = StreamAccumulator()
        Sse.read(Buffer().writeUtf8(sse)) { ev ->
            val obj = StreamParsers.fromJsonOrNull(ev.data) ?: return@read
            StreamParsers.feedClaude(obj, ev.event, { piece -> acc.append(piece) }, acc)
        }
        assertEquals("Start in Go.", acc.toOutcome().text)
        assertEquals(88, acc.toOutcome().outputTokens)
        assertEquals(31, acc.toOutcome().inputTokens)
    }

    @Test
    fun `Gemini Code Assist wrapped chunks and thought filtering`() = runTest {
        val sse = buildString {
            append("data: {\"response\":{\"candidates\":[{\"content\":{\"role\":\"model\",\"parts\":[{\"thought\":true,\"text\":\"THINKING\"}]}}]}}\n\n")
            append("data: {\"response\":{\"candidates\":[{\"content\":{\"role\":\"model\",\"parts\":[{\"text\":\"Go is \"}]} }]}}\n\n")
            append("data: {\"response\":{\"candidates\":[{\"content\":{\"role\":\"model\",\"parts\":[{\"text\":\"faster.\"}]} }],\"usageMetadata\":{\"candidatesTokenCount\":64,\"promptTokenCount\":20}}}\n\n")
            // Also accept unwrapped AI Studio chunks
            append("data: {\"candidates\":[{\"content\":{\"role\":\"model\",\"parts\":[{\"text\":\" Studio.\"}]}}]}\n\n")
        }
        val acc = StreamAccumulator()
        Sse.read(Buffer().writeUtf8(sse)) { ev ->
            val obj = StreamParsers.fromJsonOrNull(ev.data) ?: return@read
            StreamParsers.feedGemini(obj, { piece -> acc.append(piece) }, acc)
        }
        assertEquals("Go is faster. Studio.", acc.toOutcome().text)
        assertEquals(64, acc.toOutcome().outputTokens)
        assertEquals(20, acc.toOutcome().inputTokens)
    }

    @Test
    fun `Loopback OAuth callback server catches real HTTP redirect with code and state`() = runBlocking {
        val server = LoopbackCallbackServer(0, "127.0.0.1", "/oauth2callback")
        server.use { srv ->
            val scope = this
            srv.startListening(scope)
            val codeAndState = async {
                srv.awaitCallback(timeoutMs = 5000)
            }
            // Hit an unrelated path first (favicon probe) — must NOT complete the flow
            val base = "http://127.0.0.1:${srv.port}"
            (URL("$base/favicon.ico").openConnection() as HttpURLConnection).apply {
                connectTimeout = 2000; readTimeout = 2000
                responseCode
                disconnect()
            }
            val conn = URL("$base/oauth2callback?code=abc123&state=xyz").openConnection() as HttpURLConnection
            conn.connectTimeout = 2000
            conn.readTimeout = 3000
            assertEquals(200, conn.responseCode)
            val html = conn.inputStream.bufferedReader().readText()
            assertTrue(html.contains("Connected to Prism"))
            conn.disconnect()

            val result = codeAndState.await()
            assertEquals("abc123", result.code)
            assertEquals("xyz", result.state)
        }
    }

    @Test
    fun `Loopback server rejects wrong state without completing and accepts matching state`() = runBlocking {
        val server = LoopbackCallbackServer(0, "127.0.0.1", "/callback", expectedState = "expected-state-123")
        server.use { srv ->
            srv.startListening(this)
            val deferred = async { srv.awaitCallback(timeoutMs = 5000) }

            // Wrong state arrives first: server must respond 400 and keep waiting.
            val bad = URL("http://127.0.0.1:${srv.port}/callback?code=evil&state=wrong-state").openConnection() as HttpURLConnection
            bad.connectTimeout = 2000; bad.readTimeout = 3000
            assertEquals(400, bad.responseCode)
            bad.disconnect()

            // Correct state next: must be delivered.
            val good = URL("http://127.0.0.1:${srv.port}/callback?code=legit&state=expected-state-123").openConnection() as HttpURLConnection
            good.connectTimeout = 2000; good.readTimeout = 3000
            assertEquals(200, good.responseCode)
            good.disconnect()

            val res = deferred.await()
            assertEquals("legit", res.code)
            assertEquals("expected-state-123", res.state)
        }
    }
}
