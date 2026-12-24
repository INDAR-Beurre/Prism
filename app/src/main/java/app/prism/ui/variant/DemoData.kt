package app.prism.ui.variant

import app.prism.core.model.AuthMethod
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId

object DemoData {
    const val QUESTION =
        "I'm building a small CLI tool that syncs files between two laptops over Wi-Fi. " +
            "Should I write it in Rust or Go? I know Python well but neither Rust nor Go. " +
            "Give me a straight recommendation and show me the core network loop."

    private val gptFull = """Go. For a Wi-Fi file sync tool written by someone coming from Python, Go gets you to a working binary tonight; Rust is the better *long-term systems* bet, not the better first-weekend bet.

**Why Go wins for this specific tool**
- `net` and `os` give you TCP sockets and file walking with almost no ceremony.
- Cross-compiling a static binary for the other laptop is one command (`GOOS=darwin GOARCH=arm64 go build`).
- Goroutines make one-connection-per-transfer concurrency trivial without `async` runtimes or lifetimes.

The only Rust advantage that matters here — zero-cost safety on untrusted input — matters most once you expose this beyond your own two laptops.

```go
func serve(addr string, root string) error {
    ln, err := net.Listen("tcp", addr)
    if err != nil {
        return err
    }
    for {
        conn, err := ln.Accept()
        if err != nil {
            return err
        }
        go handle(conn, root)
    }
}
```

Later, add TLS (`crypto/tls` with a pinned self-signed cert) and resumable chunks before you sync anything you care about."""

    private val claudeFull = """My straight answer: **Go if you want the tool, Rust if you want to learn systems programming along the way.** You framed this as wanting the tool, so I'd start in Go — and keep the protocol simple enough that rewriting it in Rust later is a weekend, not a month.

The part Python developers underestimate in Go isn't syntax, it's explicit error handling and reading/writing exact byte counts (`io.ReadFull` instead of assuming one `Read` gets a whole message). In Rust, the friction is borrow lifetimes around buffers shared across tasks.

Here is the same listener loop in Rust, using std only:

```rust
let listener = TcpListener::bind("0.0.0.0:7878")?;
for stream in listener.incoming() {
    let mut stream = stream?;
    thread::spawn(move || {
        if let Err(e) = handle(&mut stream) {
            eprintln!("peer error: {e}");
        }
    });
}
```

Whichever you pick: frame every message with a 4-byte length prefix. Never parse file paths or sizes straight off a raw TCP read."""

    private val geminiFull = """**Recommendation: Go.** It has the shortest path from Python habits to a reliable cross-platform binary for LAN file sync.

| What matters | Go | Rust |
|---|---|---|
| Time to first working sync | ~1 evening | ~3–4 evenings |
| Cross-compile to Mac/Linux | Built into toolchain | Needs cross targets/linkers |
| Concurrency model | Goroutines (built-in) | `std::thread` or Tokio |
| Binary safety on bad input | Good (memory safe) | Strongest guarantees |

**One thing both ecosystems leave to you:** finding the other laptop on Wi-Fi. Hardcoding an IP works twice and then breaks when DHCP reassigns leases. Look at mDNS (DNS-SD) for local discovery — Go has `hashicorp/mdns` or `grandcolline/mdns`, and Rust has `mdns-sd`.

For the first version, skip discovery, skip encryption on trusted home Wi-Fi, and just send `(relative_path, modified_unix_ms, sha256, bytes)` records over one TCP connection."""

    fun compareLanes(): List<LaneUi> = listOf(
        LaneUi(
            provider = ProviderId.CHATGPT,
            status = LaneStatus.DONE,
            text = gptFull,
            modelId = "gpt-6.2-sol",
            authLabel = "ChatGPT Plus",
            elapsedMs = 6420,
            ttftMs = 780,
            tokensOut = 486,
        ),
        LaneUi(
            provider = ProviderId.CLAUDE,
            status = LaneStatus.DONE,
            text = claudeFull,
            modelId = "claude-sonnet-5-5",
            authLabel = "Claude Pro",
            elapsedMs = 7180,
            ttftMs = 910,
            tokensOut = 512,
        ),
        LaneUi(
            provider = ProviderId.GEMINI,
            status = LaneStatus.DONE,
            text = geminiFull,
            modelId = "gemini-pro-latest",
            authLabel = "Google AI Pro",
            elapsedMs = 5390,
            ttftMs = 640,
            tokensOut = 341,
        ),
    )

    fun streamingLanes(): List<LaneUi> {
        val base = compareLanes()
        return listOf(
            base[0],
            base[1].copy(
                status = LaneStatus.STREAMING,
                text = claudeFull.take(240).trimEnd(),
                tokensOut = 58,
                elapsedMs = 3100,
            ),
            base[2].copy(
                status = LaneStatus.STREAMING,
                text = geminiFull.take(190).trimEnd(),
                tokensOut = 44,
                elapsedMs = 2800,
            ),
        )
    }

    fun connections(mixed: Boolean = true): List<ProviderConnection> = listOf(
        ProviderConnection(
            provider = ProviderId.CHATGPT,
            authMethod = AuthMethod.OAUTH_SUBSCRIPTION,
            accountLabel = "Personal account · ChatGPT Plus",
            modelId = "gpt-6.2-sol",
        ),
        ProviderConnection(
            provider = ProviderId.CLAUDE,
            authMethod = if (mixed) AuthMethod.OAUTH_SUBSCRIPTION else AuthMethod.OAUTH_SUBSCRIPTION,
            accountLabel = "Personal account · Claude Pro",
            modelId = "claude-sonnet-5-5",
        ),
        ProviderConnection(
            provider = ProviderId.GEMINI,
            authMethod = if (mixed) AuthMethod.NONE else AuthMethod.OAUTH_SUBSCRIPTION,
            accountLabel = if (mixed) "" else "Google account",
            modelId = "gemini-pro-latest",
            isConnected = !mixed,
        ),
    )

    fun compare(): VariantData = VariantData(
        page = VariantPage.Compare,
        conversationTitle = "Rust or Go for LAN sync",
        prompt = QUESTION,
        lanes = compareLanes(),
        connections = connections(mixed = false),
        streaming = false,
    )

    fun streaming(): VariantData = VariantData(
        page = VariantPage.Compare,
        conversationTitle = "Rust or Go for LAN sync",
        prompt = QUESTION,
        lanes = streamingLanes(),
        connections = connections(mixed = false),
        streaming = true,
    )

    fun hero(): VariantData = VariantData(
        page = VariantPage.Compare,
        conversationTitle = "",
        prompt = "",
        lanes = emptyList(),
        connections = connections(mixed = false),
        streaming = false,
    )

    fun connect(): VariantData = VariantData(
        page = VariantPage.Connect,
        conversationTitle = "Rust or Go for LAN sync",
        prompt = QUESTION,
        lanes = compareLanes().mapIndexed { i, l ->
            if (i == 2) l.copy(connected = false, status = LaneStatus.IDLE, text = "") else l
        },
        connections = connections(mixed = true),
        streaming = false,
    )
}
