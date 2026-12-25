package app.prism.data.provider

import app.prism.core.model.ProviderId
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

/**
 * Offline sample streamer so users can experience Prism's parallel fan-out, per-lane stop/retry,
 * and MaterialGlass live streaming states before entering credentials.
 * Clearly labeled "Demo" in UI — never presented as a live API response.
 */
class DemoStreamClient {
    suspend fun stream(provider: ProviderId, request: StreamRequest, onDelta: (String) -> Unit): StreamOutcome {
        val lastUser = request.messages.lastOrNull { it.role == "user" }?.text.orEmpty()
        val firstUser = request.messages.firstOrNull { it.role == "user" }?.text.orEmpty()
        val isRewrite = request.messages.size >= 3 && request.messages.any { it.role == "assistant" }
        val mode = when {
            !isRewrite -> "normal"
            lastUser.startsWith("Rewrite your previous answer so it is at most half", ignoreCase = true) -> "shorter"
            lastUser.startsWith("Rewrite your previous answer so a smart beginner", ignoreCase = true) -> "eli5"
            lastUser.startsWith("Expand your previous answer", ignoreCase = true) -> "detail"
            else -> "normal"
        }
        val full = if (isRewrite) {
            when (mode) {
                "shorter" -> """**Shorter version:** Go is the practical pick for a LAN file-sync CLI — it compiles to a single binary, has TCP sockets in the standard library, and goroutines handle concurrent transfers simply. Start with a length-prefixed message format over TCP; add TLS before syncing anything sensitive."""
                "eli5" -> """Imagine two laptops talking over Wi-Fi like friends passing notes. **Go** is the easiest language to teach them to pass files: one small program, no extra helpers to install. You open a connection, send the file name and bytes in order, and the other laptop writes them to disk. Later, lock the messages with a shared password (TLS) so nobody else on the Wi-Fi can read them."""
                else -> """Here is a more detailed take on the LAN file-sync tool.

**Protocol details**
- Frame each message with a 4-byte big-endian length prefix, then a JSON header (path, size, SHA-256, mtime), then raw bytes.
- Send files in 1 MiB chunks; the receiver acknowledges every chunk so transfers can resume after Wi-Fi drops.
- Reject `..` path segments and absolute paths before writing anything.

**Safety and robustness**
- Use `crypto/tls` with a self-signed certificate fingerprint shown once on the sender screen; pin it on the receiver.
- Set read/write deadlines on every connection so a stalled peer cannot hang the server goroutine.

**Next steps**
1. Implement a single-file transfer first, then add directory walking.
2. Add mDNS discovery so users don't type IP addresses.
3. Test with large files and interrupted Wi-Fi."""
            }
        } else {
            when (provider) {
                ProviderId.CHATGPT -> gptSample(request)
                ProviderId.CLAUDE -> claudeSample(request)
                ProviderId.GEMINI -> geminiSample(request)
                ProviderId.DEEPSEEK -> deepseekSample(request)
            }
        }
        val chunks = full.split("(?<=\\s)|(?=[,.;:)\\n])".toRegex()).filter { it.isNotEmpty() }
        val sb = StringBuilder()
        val startDelay = when (provider) {
            ProviderId.GEMINI -> 380L
            ProviderId.CHATGPT -> 650L
            ProviderId.CLAUDE -> 820L
            ProviderId.DEEPSEEK -> 700L
        }
        delay(startDelay)
        for ((i, chunk) in chunks.withIndex()) {
            coroutineContext.ensureActive()
            sb.append(chunk)
            onDelta(chunk)
            val base = when (provider) {
                ProviderId.GEMINI -> 22L
                ProviderId.CHATGPT -> 32L
                else -> 28L
            }
            delay(base + (i % 5) * 5L)
        }
        val tokens = (sb.length / 4).coerceAtLeast(1)
        return StreamOutcome(sb.toString(), tokens, request.messages.sumOf { it.text.length } / 4)
    }

    private fun topicFrom(req: StreamRequest): String =
        topic(req.messages.firstOrNull { it.role == "user" }?.text.orEmpty())

    private fun topic(q: String): String =
        if (q.length > 90) q.take(88).trimEnd() + "…" else q

    private fun gptSample(req: StreamRequest) = """Here's a direct take on "${topicFrom(req)}".

**Short answer:** pick the smallest approach you can test in one afternoon, then expand only what breaks.

1. Start with a narrow scope — write down the one workflow that has to work end to end.
2. Keep state in one obvious place so failures are easy to trace.
3. Measure before adding abstraction.

```bash
# quick sanity check loop
for i in 1 2 3; do
  echo "run ${'$'}i ok"
done
```"""

    private fun claudeSample(req: StreamRequest) = """My honest take on **${topicFrom(req)}**: the tradeoff usually comes down to how much you value iteration speed versus tight guarantees up front.

Two things worth separating:

- The decision you have to make **today** (scope and interface)
- The decision you can safely defer (storage, scale, clever abstractions)

If you share constraints like team familiarity, deadline, or expected load, I can make this recommendation sharper and less generic."""

    private fun geminiSample(req: StreamRequest) = """**Quick summary:** good starting point, with a few practical constraints to check first.

| Option | Strength | Watch out for |
|---|---|---|
| Minimal version | Fast to validate | Can need rework later |
| Full framework | Batteries included | Steeper ramp-up |

For your question ("${topicFrom(req)}"), I'd test with real inputs from your daily workflow before committing to tooling."""

    private fun deepseekSample(req: StreamRequest) = """Let's break **${topicFrom(req)}** down step by step.

**Core idea**
Start from the constraint that matters most — reliability or speed — and let that pick the default. Everything else is tuning.

**Practical plan**
1. Build the smallest end-to-end version and measure it.
2. Add the safety checks (error handling, limits) before optimizing.
3. Keep the interface stable so you can swap the internals later.

**Trade-off to watch**
The fancy option usually costs more upfront in complexity than it saves on the first iteration. Choose the boring path until the bottleneck is real."""
}
