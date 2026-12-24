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
        val full = when (provider) {
            ProviderId.CHATGPT -> gptSample(request)
            ProviderId.CLAUDE -> claudeSample(request)
            ProviderId.GEMINI -> geminiSample(request)
        }
        val chunks = full.split("(?<=\\s)|(?=[,.;:)\\n])".toRegex()).filter { it.isNotEmpty() }
        val sb = StringBuilder()
        val startDelay = when (provider) {
            ProviderId.GEMINI -> 380L
            ProviderId.CHATGPT -> 650L
            ProviderId.CLAUDE -> 820L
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

    private fun topic(q: String): String =
        if (q.length > 90) q.take(88).trimEnd() + "…" else q

    private fun gptSample(req: StreamRequest) = """Here's a direct take on "${topic(req.messages.lastOrNull()?.text.orEmpty())}".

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

    private fun claudeSample(req: StreamRequest) = """My honest take on **${topic(req.messages.lastOrNull()?.text.orEmpty())}**: the tradeoff usually comes down to how much you value iteration speed versus tight guarantees up front.

Two things worth separating:

- The decision you have to make **today** (scope and interface)
- The decision you can safely defer (storage, scale, clever abstractions)

If you share constraints like team familiarity, deadline, or expected load, I can make this recommendation sharper and less generic."""

    private fun geminiSample(req: StreamRequest) = """**Quick summary:** good starting point, with a few practical constraints to check first.

| Option | Strength | Watch out for |
|---|---|---|
| Minimal version | Fast to validate | Can need rework later |
| Full framework | Batteries included | Steeper ramp-up |

For your question ("${topic(req.messages.lastOrNull()?.text.orEmpty())}"), I'd test with real inputs from your daily workflow before committing to tooling."""
}
