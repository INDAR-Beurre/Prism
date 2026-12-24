# Prism — Three models. One question. Side by side.

**Prism** is a native Android app (Kotlin, Jetpack Compose, Material 3 Expressive) that asks **ChatGPT, Claude, and Gemini** the same question at the exact same time and streams all three answers back to compare — styled throughout in **[MaterialGlass](https://github.com/Rahkeen/MaterialGlass)** (AGSL liquid glass refraction fused with Material You).

Ask once. Compare three answers side by side (or focus any one full-width with a tap). Each model holds its own clean 1:1 conversation with you — it never sees its competitors' answers or a multi-bot prompt.

## Ready-to-install APKs (built & tested on an Android 14 emulator)

Both are in this directory root:

| File | Size | What it is |
|---|---|---|
| **`Prism-release.apk`** | **5.6 MB** | Minified R8 release build. **Recommended.** Ships only production screens (tournament variants and gallery activity stripped and verified absent in DEX/manifest). |
| **`Prism-debug.apk`** | 71 MB | Unminified debug build. Also includes the debug-only design gallery (`VariantRenderActivity` slots `A`–`F` for the six tournament variants, `W` for the production shell). |

Install via `adb install -r Prism-release.apk`, or copy onto an **Android 14+ (API 34)** phone and tap to install (allow install from unknown sources if prompted). Both are currently signed with the **local Android debug key** so they install out of the box; for Play Store or long-term distribution, set your own release `signingConfig` in `app/build.gradle.kts` and run `./gradlew :app:assembleRelease`.

Verified release screenshots (real minified release `MainActivity` running on emulator):
- `screenshots/comparison_live_done.png` — three completed answers, turn history, glass lens bar & composer
- `screenshots/comparison_live_streaming.png` — three concurrent streams with wavy indicators and Stop button
- `screenshots/comparison_dark_theme.png` — dark theme with MaterialGlass refraction
- `screenshots/oauth_customtab_openai.png` — real Chrome Custom Tab to OpenAI's authorization server (`auth.openai.com`)

## How it was built (the exact process you asked for)

### 1. Deep MaterialGlass analysis first
We cloned and studied Rahkeen's MaterialGlass source (`glass/` AGSL SDF smooth-union + bevel + refraction + chromatic-aberration engine, `CapturedGlassBackdrop` graphics-layer capture, `GlassGroup` travel merging, `PressShape`/`PressSpring` press physics, Material Kolor + Google Sans Flex typography). Full analysis: **[`docs/MATERIALGLASS_DEEP_ANALYSIS.md`](docs/MATERIALGLASS_DEEP_ANALYSIS.md)**.
Key MaterialGlass rules honored in Prism:
- Glass floats on fixed chrome only (composer, lens segmented bar, Accounts pill, floating icon buttons) — **never on scrolling content**, which sits on opaque `surfaceContainer` Material You surfaces.
- `PrismBackdrop` drawn inside `GlassScope` gives glass bevels real tonal washes + faint dot lattice to refract (or glass refracts passing content on debug compositions).
- Single `primaryContainer` / `primary` color family per screen, `GlassAppearance().sizedFor(height)` bevel scaling, Material's wavy progress indicator for loading, Google Sans Flex + IBM Plex Mono, Material Kolor Tonal Spot / Expressive with animated color roles, wallpaper dynamic colors, and seed palette choices.

### 2. Six variations by six DeepSeek V4.1 Flash 1214 (routing group) sub-agents
Six parallel `delegate_task` agents on **`magpie/group/deepseek-v4.1-flash-1214`** built six distinct variations in isolated folders (`app/src/main/java/app/prism/ui/variants/v1` … `v6`) against a shared MaterialGlass contract:
1. **v1 — Triptych Lens**: three equal side-by-side columns + `All / ChatGPT / Claude / Gemini` lens filter and glass composer
2. **v2 — Editorial Stack**: full-width typographic feed with floating jump group
3. **v3 — Focus Pager & Pulse Strip**: horizontal pager with live status pulse strip
4. **v4 — Bento Hero**: asymmetric hero + two satellite bento panes
5. **v5 — Living Ribbons & Command FAB**: spring accordion ribbons + `GlassSplitButton` composer
6. **v6 — Precision Bench**: summary benchmark table + target toggles

### 3. Six new zero-context blind judges picked a winner blindly
All six variations were merged, compiled into one app, and rendered on a real Android 14 emulator (hardware Intel GPU, AGSL shaders active) at 1080×2400 across **three scenarios each** (answers done, mid-stream, Connect page — 18 real screenshots total).
Six brand-new sub-agents with **zero prior context** judged them — each judge received its own **independently shuffled label permutation** (`A`–`F`), was forbidden from reading source code or other folders, and wrote its ballot to JSON.

**Result: `v1` (Triptych Lens) won 6–0 unanimously**, mean overall score **7.71 / 10** (runner-up v3 = 6.46).
Full unblinded ballots, scores, and reasons: **[`reviews/blind_round1/RESULTS.md`](reviews/blind_round1/RESULTS.md)** (`reviews/blind_round1/ballots/`, `summary.json`).

Why v1 won and how we built on it:
- Judges unanimously chose v1 because it made **simultaneous three-way comparison the default** (equal-weight columns with aligned latency/token headers), gave the **clearest parallel streaming feedback** (per-column wavy bars, timers, cursors, per-column Stop + prominent global Stop), and kept bottom controls in a **dedicated band that never covered answer text**, with clean Connect model chips.
- Judges' shared criticisms of v1 were then fixed iteratively: mid-word breaks (`one-connection-p / er`), mismatched filter pill shapes (`All` stadium vs squarer siblings), floating `Sign in with Google` bar covering the billing footnote, detached top-right tune circle, missing per-model copy action, and overly busy dot background.
- We built `ProductionShell` on v1 (preserving `v1` in `ui/variants/v1` untouched as tournament source) and later iterated it again through the critic panel.

### 4. Multi-sub-agent critique panel (design, usability, works, AI slop) and de-slopping
Five fresh critic sub-agents (each with all four 1–10 axes) reviewed the app across two waves, with fixes implemented in between:
- Wave 1: Design & MaterialGlass critic, Usability & Flows critic, and a Hands-on Functional QA critic (drove `adb` on the live emulator).
- Wave 2 (fresh context): an **AI Slop Hunter** using the `kill-ai-slop` rubric, and a Holistic Hands-on Re-auditor who also tested the app live on the emulator.

| | Design (1–10) | Usability (1–10) | Works (1–10) | AI slop level (1 = none, 10 = max) |
|---|---|---|---|---|
| Wave 1 mean (3 critics) | 8.07 | 6.60 | 7.17 | **2.13** |
| Wave 2 mean (2 fresh critics, after Wave 1 fixes) | 8.15 | 7.55 | 8.25 | **2.30** |

In addition, **all remaining concrete flaws flagged by Wave 2 critics** (sheet inset order clipping bottom buttons, tofu-like hollow Stop square, `Recommendation:` mid-word split, backdrop speckle, washed-out composer placeholder, raw 401 URL text in narrow columns, misleading composer hint & excluded lane copy, non-persisted target toggles, Focus lens bottom clipping, bare `"G"` letter on sign-in button, redundant demo footers, and tournament scaffolding in release APK) were **fixed in a final polish pass** after the Wave 2 scores were recorded and verified in the final release APK.

Detailed scorecard, raw ballots, verified evidence, and honest limits: **[`docs/CRITIQUE_SCORECARD.md`](docs/CRITIQUE_SCORECARD.md)**.

## Signing in with Google, ChatGPT, and Claude

Open **Accounts** in the app. Each provider offers both subscription OAuth sign-in and API key auth (you can mix them per provider):

| Provider | Account sign-in (OAuth PKCE S256, Chrome Custom Tabs) | API key option |
|---|---|---|
| **ChatGPT (OpenAI)** | **Sign in with ChatGPT** — OpenAI public OAuth client (`app_EMoamEEZ73f0CkXaXp7hrann`), loopback redirect `http://127.0.0.1:1455/auth/callback` caught by an in-app `127.0.0.1` HTTP `ServerSocket`, plus paste-URL fallback. Streams from `chatgpt.com/backend-api/codex/responses` with Codex headers (`originator: codex_cli_rs`, `chatgpt-account-id` from JWT, `OpenAI-Beta: responses=experimental`, `store: false`). Uses your ChatGPT subscription plan. | `sk-...` → `https://api.openai.com/v1/responses` SSE |
| **Claude (Anthropic)** | **Sign in with Claude** — Claude Code public client (`9d1c250a-...`), automatic loopback `localhost:<port>/callback` or **copy-code mode** (`platform.claude.com/oauth/code/callback`) that works in any browser. Streams from `api.anthropic.com/v1/messages` with OAuth beta headers and required Claude Code identity block. | `sk-ant-...` via `x-api-key` → `/v1/messages` SSE |
| **Gemini (Google)** | **Sign in with Google** — Google OAuth PKCE via Gemini CLI installed-app client, loopback `http://127.0.0.1:<ephemeral>/oauth2callback`. Automatically calls Code Assist `loadCodeAssist` + free-tier `onboardUser` (managed Google project) so regular Google accounts work, then streams `cloudcode-pa.googleapis.com/v1internal:streamGenerateContent?alt=sse`. | `AIza...` via `x-goog-api-key` → `generativelanguage.googleapis.com/v1beta/models/...:streamGenerateContent` |

### Important things to know about account sign-in (honest disclosure)
- **"Each model thinks it's talking only to you"** — each model receives only the user's questions and **its own** previous answers (`Transcript.forProvider`), verified by a unit test. System prompts are neutral assistant instructions (Anthropic subscription OAuth mandates its Claude Code identity header/beta, which Anthropic's servers require to accept subscription tokens).
- **Subscription OAuth uses the same public-client flows as each vendor's official CLI** (Codex, Claude Code, Gemini CLI). Tokens go straight from your phone to OpenAI / Anthropic / Google — there is no proxy server. Your plan's rate limits, quota, and terms apply (for Google consumer accounts, Google's Unpaid Services terms allow logging/review of prompts and responses — surfaced in docs).
- Subscription OAuth endpoints are vendor CLI backend contracts; vendors can change policy or enforce additional checks at any time. If a subscription endpoint rejects a request (401/403/plan restriction), the lane shows a clear error with **Retry** and **Accounts** actions, and you can switch that provider to an official API key in one tap and hit **Test connection** to verify it live.
- **Security:** PKCE S256 + strict `state` verification (missing/mismatched state rejected both in loopback HTTP handler and token exchange), refresh tokens rotated atomically under per-provider mutex locks and auto-refreshed before expiry and once on 401. Every OAuth token and API key is **encrypted with AES-256-GCM using a non-exportable Android Keystore key** (`KeystoreVault`) — verified on-device via `run-as` to contain only Base64 ciphertext, zero plaintext, and wiped on Disconnect. `android:allowBackup="false"`.
- **Custom model IDs:** suggested model chips per provider plus an editable **Custom ID** field per provider (so model version bumps never strand you).

## Features

- **Simultaneous independent streams** via OkHttp + coroutine SSE parsing (`Sse`, `StreamParsers`). Stop all, stop a single lane, or retry/regenerate a single lane independently without disturbing the other two. Stopped partial answers are preserved and saved to disk immediately.
- **Conversation history & 1:1 context** — multi-turn follow-ups, `Turn 1 … Latest` turn navigation, automatic restore of your latest conversation on app launch, saved chat history in Settings with delete confirmation, atomic JSON storage.
- **Choose which models to ask** — `Include in next question` switches per provider (persisted across restarts) without disconnecting accounts; composer hint and lane states reflect actual targets.
- **Model management** — model chips, custom model IDs, live **Test connection** ping per provider, OAuth status and error sheets with manual code/URL paste fallback.
- **Native Markdown** — headings, bold/italic/inline code, fenced code blocks with copy buttons, lists, blockquotes, and tables (folded cleanly into hairline-divided label/value rows in narrow columns, full tables in Focus lens), streaming cursors, bottom fade + scrollbar thumbs.
- **Settings & Material You** — System/Light/Dark (with matching system bar icons), six seed palettes or dynamic wallpaper colors, Tonal Spot / Expressive style, shared system instructions editor, Demo mode toggle.
- **Demo mode** — streams clearly labeled offline sample answers (`Demo · sample`) for unconnected providers so you can try parallel comparison immediately without keys.

## Build & test

Requirements: **JDK 17+** (`JAVA_HOME=/path/to/jdk-17`), Android SDK with `platforms/android-37.1` and `build-tools/37.0.0` (or Android Studio).

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/Android/Sdk

./gradlew :app:assembleDebug        # -> app/build/outputs/apk/debug/app-debug.apk (includes variant gallery)
./gradlew :app:assembleRelease      # -> app/build/outputs/apk/release/app-release.apk (minified, R8, signed debug key)
./gradlew :app:testDebugUnitTest    # 12 unit tests (SSE, OAuth PKCE/JWT/state, loopback TCP, transcript isolation)
```

Useful `adb` test entry points on an installed debug/release app:
```bash
adb shell am start -n app.prism.compare/.MainActivity --es open connect           # open Accounts
adb shell am start -n app.prism.compare/.MainActivity --es scenario demo_stream   # run parallel demo streams live
# Debug builds only: render a blind tournament slot (A..F) or production shell (W)
adb shell am start -n app.prism.compare/app.prism.VariantRenderActivity --es slot A --es scenario done
```

Minimum SDK is **Android 14 (API 34)** — required by MaterialGlass's AGSL / Compose rendering pipeline.

## Credits & licenses
- [MaterialGlass](https://github.com/Rahkeen/MaterialGlass) by Rahkeen — MIT license (`LICENSE-MaterialGlass.txt`); engine and components vendored in `dev.supergooey.materialglass`.
- Google Sans Flex and IBM Plex Mono — SIL Open Font License.
- [Material Kolor](https://github.com/jordond/MaterialKolor) for Material 3 Expressive color schemes.

## Building from source

Google account sign-in needs your own Google OAuth desktop client credentials in `local.properties` (not committed):

```properties
PRISM_GOOGLE_OAUTH_CLIENT_ID=your-client-id.apps.googleusercontent.com
PRISM_GOOGLE_OAUTH_CLIENT_SECRET=your-client-secret
```
