<p align="center">
  <img src="screenshots/blind_mode.png" width="0" height="0" alt="" />
</p>

<h1 align="center">Prism</h1>

<p align="center">
  <b>Three models. One question. Side by side.</b><br/>
  A native Android app that asks <b>ChatGPT</b>, <b>Claude</b>, and <b>Gemini</b> the same question at the same time —<br/>
  and streams all three answers back for comparison, styled end-to-end in <b>MaterialGlass</b>.
</p>

<p align="center">
  <a href="https://github.com/INDAR-Beurre/Prism/releases/latest"><img src="https://img.shields.io/badge/Download-v1.1%20APK-4CAF50?style=for-the-badge&logo=android&logoColor=white" alt="Download v1.1 APK" /></a>
  &nbsp;
  <a href="https://github.com/INDAR-Beurre/Prism/releases/tag/v1"><img src="https://img.shields.io/badge/First%20release-v1-8A8A8A?style=for-the-badge&logo=github&logoColor=white" alt="First release v1" /></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%2014%2B%20(API%2034)-3DDC84?style=flat-square&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Language-Kotlin%202.3-7F52FF?style=flat-square&logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203%20Expressive-4285F4?style=flat-square" />
  <img src="https://img.shields.io/badge/Design%20System-MaterialGlass%20(AGSL%20liquid%20glass)-10A37F?style=flat-square" />
  <img src="https://img.shields.io/badge/Tests-23%20passing-brightgreen?style=flat-square" />
</p>

---

## Download

| Release | APK | What's inside |
|---|---|---|
| **v1.1 (latest)** | **[Prism-v1.1.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1.1/Prism-v1.1.apk)** · 5.7 MB | **Prism 2.0** — Aurora Glass Studio redesign, 20 features, 23 unit tests. Minified release build. |
| **v1 (first release)** | **[Prism-v1.0.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1/Prism-v1.0.apk)** · 5.6 MB | **Prism 1.0** — the first working iteration (Triptych Lens winner, 3-model comparison + streaming + OAuth/API keys). |

Install with `adb install -r Prism-v1.1.apk`, or copy the APK to an **Android 14+** phone and open it (allow install from unknown sources if prompted). Both APKs are signed with the local debug key so they install immediately; add your own release keystore before Play Store distribution.

> **Heads-up:** Prism requires Android 14 (API 34)+ because MaterialGlass uses AGSL RuntimeShader liquid-glass refraction.

---

## Screenshots

<table>
  <tr>
    <td width="33%"><img src="screenshots/comparison_live_done.png" alt="Three answers side by side" /><br/><sub><b>Triptych comparison</b> — ChatGPT, Claude &amp; Gemini side by side</sub></td>
    <td width="33%"><img src="screenshots/comparison_live_streaming.png" alt="Live parallel streaming" /><br/><sub><b>Parallel streaming</b> — wavy progress, live timers, per-lane Stop</sub></td>
    <td width="33%"><img src="screenshots/blind_mode.png" alt="Blind A/B/C mode" /><br/><sub><b>Blind mode</b> — anonymized A/B/C labels with one-tap reveal</sub></td>
  </tr>
  <tr>
    <td><img src="screenshots/judge_synthesize.png" alt="Judge and synthesize" /><br/><sub><b>Judge &amp; Synthesize</b> — scores A/B/C and writes a combined answer</sub></td>
    <td><img src="screenshots/insights_sheet.png" alt="Answer insights" /><br/><sub><b>Insights</b> — shared &amp; distinctive terms, computed on-device</sub></td>
    <td><img src="screenshots/hero_empty_state.png" alt="Hero empty state" /><br/><sub><b>Hero</b> — starter prompts and feature shortcuts</sub></td>
  </tr>
  <tr>
    <td><img src="screenshots/templates_sheet.png" alt="Prompt templates" /><br/><sub><b>Templates</b> — 8 curated prompts + custom templates</sub></td>
    <td><img src="screenshots/history_sheet.png" alt="Saved conversations" /><br/><sub><b>History</b> — search, pin, rename, delete with confirm</sub></td>
    <td><img src="screenshots/connect_page.png" alt="Connections" /><br/><sub><b>Connections</b> — subscription OAuth or API key per provider</sub></td>
  </tr>
  <tr>
    <td><img src="screenshots/comparison_dark_theme.png" alt="Dark theme" /><br/><sub><b>Dark theme</b> — Material You tonal roles with light system bars</sub></td>
    <td><img src="screenshots/oauth_customtab_openai.png" alt="OAuth Custom Tab" /><br/><sub><b>OAuth</b> — real Chrome Custom Tab to the provider</sub></td>
    <td></td>
  </tr>
</table>

---

## What is Prism?

Prism is for people who constantly bounce between AI chatbots. Instead of switching tabs and re-asking the same question three times, you ask **once**:

- All three models (**ChatGPT**, **Claude**, **Gemini**) answer **simultaneously** in independent streams.
- Answers land in an equal-weight **three-column triptych** (or a focused full-width reading view), with latency, token counts, and model info in clean headers.
- Each model lives in its **own private 1:1 conversation** — it receives only your questions and *its own* previous answers, never its competitors' text. No "you are one of three models" prompts.
- The entire UI is **MaterialGlass**: real AGSL liquid-glass refraction and chromatic aberration on floating chrome, over calm opaque Material You tonal surfaces for reading.

---

## Prism 2.0 — what changed in v1.1

v1.1 is a **10x visual redesign plus 20 new features**, selected by a fresh six-variation design tournament and refined through a four-critic review panel.

### Visual overhaul — "Aurora Glass Studio"
- Custom geometric **Prism logo** (light beam hitting a prism, dispersing into three tonal rays).
- Aurora-toned backdrop + floating **glass top bar** holding brand, live status subtitle, and feature actions.
- Aurora-accented prompt card with edit/fork and turn history.
- Refined **three-column answer cards**: 3-line metadata headers (time / tokens / model), soft scrollbars, bottom fade, brand marks or blind A/B/C badges.
- Slim glass **lens bar** (`All / ChatGPT / Claude / Gemini` — or A/B/C in blind mode) with sliding primary pill + glass composer dock with attachments, voice, templates, and collapsible style presets.
- Reworked **Connections** page: compact provider cards, unconnected providers surfaced first, model chips and **Test connection** available even before signing in, inline actions, and decimal model names (`Claude Sonnet 5.5`).

### 20 new features (all wired to real state, persistence, and actions)

| # | Feature | What it does |
|---|---|---|
| 1 | **Blind A/B/C mode** | Randomizes labels per turn so you judge content over brand; one-tap session-only reveal. |
| 2 | **AI Judge & Synthesize** | Blind-scores anonymous A/B/C on accuracy/usefulness/clarity and writes a combined best answer (live model, or clearly labeled illustrative demo). |
| 3 | **Answer Insights** | On-device shared-term and distinctive-term analysis, deduplicated and topic-aware. |
| 4 | **Votes & Best answer** | Thumbs up/down + Crown "Best" per lane; persisted with the chat. |
| 5 | **Read Aloud** | Native Android TextToSpeech with Markdown-to-speech cleanup. |
| 6 | **Share & Export `.md`** | Android share sheet + Storage Access Framework Markdown save; blind-safe exports. |
| 7 | **Lane Rewrites** | One-tap *Shorter / Simpler / More detail* streamed in place (real or demo). |
| 8 | **Prompt Style Presets** | Balanced, Concise, Code focus, Deep analysis, Skeptical. |
| 9 | **Reading Text Size** | S / M / L / XL, persisted, scales all Markdown; Aa dropdown menu. |
| 10 | **Find in Answers** | Glass search bar with per-lane match counts and highlight spans. |
| 11 | **Image attachments** | Android Photo Picker (up to 3 images, downscaled JPEG) sent as multimodal payloads to all three providers. |
| 12 | **Voice dictation** | Android `RecognizerIntent` appends speech to the composer. |
| 13 | **Prompt Templates** | 8 curated templates + save/delete your own. |
| 14 | **Edit Prompt & Fork** | Edit the question and fork a new branch, with a Remember-history switch. |
| 15 | **History** | Debounced full-text search, pin, rename, delete confirmation; restores latest chat on launch. |
| 16 | **Usage & Speed Stats** | Per-provider requests, average tok/s, average seconds — persisted (shown on Connections). |
| 17 | **Sync-scroll toggle** | Shared vs independent triptych column scrolling. |
| 18 | **Focus lens + Immersive mode** | Full-width reading with Rewrite chips, Regenerate, Next, distraction-free mode with floating exit pill, Back support. |
| 19 | **Haptics toggle** | Gentle haptic ticks on lens switching, persisted. |
| 20 | **Round Stats card** | Word counts, seconds, and proportional length bars. |

---

## Design system — MaterialGlass

Prism uses the actual [MaterialGlass](https://github.com/Rahkeen/MaterialGlass) rendering engine and components (MIT, vendored under `dev.supergooey.materialglass`):

- **Real liquid glass**: `GlassScope` captures the backdrop into a graphics layer; a single AGSL `RuntimeShader` builds a signed distance field from every glass shape, extrudes it into a beveled surface, and bends the backdrop through surface normals with refraction strength and chromatic aberration.
- **Glass floats on chrome only**: top bar, lens bar, composer, search bar, and floating actions are glass; scrolling answers sit on opaque Material You `surfaceContainer` tonal surfaces for maximum legibility.
- **One color family per screen**: `primaryContainer` glass tints with `primary` accents, Material Kolor `DynamicMaterialExpressiveTheme` (Tonal Spot / Expressive, wallpaper dynamic colors, seed palettes, animated roles), Google Sans Flex + IBM Plex Mono.
- **Expressive motion**: `PressShape` / `PressSpring` press physics on glass pills, sliding primary lens capsule, animated content morph into Focus lens, Material 3 wavy progress indicators, and spring `animateContentSize`.

Deeper write-up: [`docs/MATERIALGLASS_DEEP_ANALYSIS.md`](docs/MATERIALGLASS_DEEP_ANALYSIS.md) · rules: [`docs/materialglass-rules.md`](docs/materialglass-rules.md)

---

## How it was designed (the tournament process)

### Round 1 — Prism 1.0
Six **DeepSeek V4.1 Flash 1214** sub-agents built six distinct variations (`v1`–`v6`) in parallel. Six brand-new zero-context blind judges each reviewed shuffled screenshots (3 scenarios × 6 variants). **`v1` Triptych Lens won 6–0** (mean 7.71/10). Five critic sub-agents (design, usability, hands-on QA, AI slop hunter, holistic re-audit) then drove iterative fixes.

### Round 2 — Prism 2.0
A shared **Prism 2.0 Studio** component library and 20-feature contract were built first. Then **six new DeepSeek V4.1 Flash 1214** sub-agents produced six new visual directions, rendered on a real Android 14 emulator (hardware GPU, 1080×2400) across 4 scenarios each — **24 screenshots per judge**, with per-judge randomized labels:

| Variant | 1st-choice votes | Design | Usability | Slop-freedom (10=clean) | Overall |
|---|---|---|---|---|---|
| **r2_1 Aurora Glass Studio** | **6 / 6** | **8.50** | **8.17** | **8.17** | **8.50** |
| r2_6 Atelier Minimal | 0 | 7.33 | 6.67 | 7.67 | 7.00 |
| r2_2 Broadsheet 2.0 | 0 | 7.17 | 6.50 | 7.00 | 6.67 |
| r2_3 Command Deck | 0 | 6.00 | 6.17 | 5.50 | 5.83 |
| r2_4 Bento Prism 2.0 | 0 | 6.00 | 5.33 | 5.17 | 5.33 |
| r2_5 Living Glass Ribbons 2.0 | 0 | 5.33 | 4.17 | 5.00 | 4.67 |

**Winner: r2_1 Aurora Glass Studio, unanimous 6–0.** The final app is built on r2_1 with every judge-cited fix applied. Full ballots: [`reviews/blind_round2/RESULTS.md`](reviews/blind_round2/RESULTS.md).

### Critic panel on Prism 2.0 (4 fresh zero-context sub-agents)

| Critic | Design | Usability | Works | AI slop level (1 = none) |
|---|---|---|---|---|
| Design & MaterialGlass | 7.2 | 6.5 | 8.0 | 3.0 |
| Usability & Flows | 7.8 | 6.3 | 6.8 | 3.2 |
| AI Slop Hunter (`kill-ai-slop` rubric) | 8.4 | 7.8 | 8.6 | **1.7** |
| Hands-on Functional QA (adb on emulator) | 8.4 | 7.3 | 8.0 | 2.2 |
| **Mean** | **7.95** | **6.97** | **7.85** | **2.52** |

AI Slop Hunter verdict: *"classic AI slop is nearly absent."* Every finding from all four critics was fixed and verified — single-surface Insights with deduplicated topic-aware terms, fitted ≤5-column tables, heuristic content-derived demo judge with illustrative disclaimer, hoisted `selectedTurnId` so Judge/Share/Export/Search match the displayed turn, History sheet close-on-open + debounced search, explicit vote state, blind-safe export + session-only reveal, Aa S/M/L/XL menu, clickable chevron, BackHandler for Focus/immersive, larger touch targets, disconnected-provider model chips + Test, and a fixed demo rewrite path (covered by a regression test).

Full records: [`docs/CRITIQUE_SCORECARD.md`](docs/CRITIQUE_SCORECARD.md) · [`reviews/blind_round1/RESULTS.md`](reviews/blind_round1/RESULTS.md) · [`reviews/blind_round2/RESULTS.md`](reviews/blind_round2/RESULTS.md)

---

## Connecting your accounts

Open **Connections** (first run, or top-bar ⋮ → Accounts). Each provider supports **subscription OAuth sign-in** *or* an **API key** — mix freely per provider — plus model chips, Custom ID, and live **Test connection**.

| Provider | Account sign-in (PKCE S256, Chrome Custom Tabs) | API key option |
|---|---|---|
| **ChatGPT (OpenAI)** | OpenAI public OAuth client (`app_EMoamEEZ73f0CkXaXp7hrann`), loopback `127.0.0.1:1455/auth/callback` caught by an in-app `ServerSocket` + paste-URL fallback → `chatgpt.com/backend-api/codex/responses` (Codex headers, JWT account id, `store:false`). Uses your ChatGPT Plus/Pro plan. | `sk-...` → `api.openai.com/v1/responses` SSE |
| **Claude (Anthropic)** | Claude Pro/Max public client, loopback `localhost:<port>/callback` or **copy-code login** → `api.anthropic.com/v1/messages` with OAuth beta headers. | `sk-ant-...` via `x-api-key` → `/v1/messages` SSE |
| **Gemini (Google)** | Google OAuth (Gemini CLI installed-app client), loopback `127.0.0.1:<ephemeral>/oauth2callback` → Code Assist `loadCodeAssist`/`onboardUser` project provisioning → `cloudcode-pa.googleapis.com/v1internal:streamGenerateContent`. | `AIza...` via `x-goog-api-key` → AI Studio SSE |

### Security & honesty notes
- **Isolation:** `Transcript.forProvider` sends each model only your questions and its own previous answers (unit-tested); system prompts are neutral assistant instructions.
- **OAuth hardening:** PKCE S256, strict `state` verification (missing/mismatched state rejected in both loopback HTTP handler and token exchange), refresh tokens rotated under per-provider mutexes, proactive + 401-reactive refresh.
- **Storage:** every OAuth token and API key is encrypted with **AES-256-GCM using a non-exportable Android Keystore key**; `android:allowBackup="false"`; Disconnect wipes credentials.
- **Subscription OAuth** uses the same public-client flows as each vendor's official CLI; tokens go directly from your phone to the provider (no proxy). Plan rate limits and terms apply (e.g. Google's unpaid-services data-use terms). Vendors can change these contracts — if rejected, lanes show classified errors with **Retry** and **Accounts** actions, and API keys remain a first-class alternative.
- **Demo mode** streams clearly labeled offline samples (`Demo · sample`) for unconnected models so you can try parallel comparison immediately.

---

## Architecture

```
app/src/main/java/app/prism/
├── core/
│   ├── model/Models.kt              ProviderId, LaneUi, ProviderConnection
│   └── features/FeatureLogic.kt     BlindLabeler, AnswerInsights, SpeechText,
│                                    ExportFormatter, PromptPresets, PromptTemplates,
│                                    SearchHighlighter, ProviderUsage, JudgePromptBuilder
├── data/
│   ├── auth/                        OAuthManager (ChatGPT/Claude/Google PKCE flows),
│   │                                LoopbackCallbackServer, Pkce
│   ├── provider/                    NetworkProviderClients (OkHttp SSE), Sse,
│   │                                StreamParsers, Transcript, ProviderPayloads, DemoStreamClient
│   ├── security/                    KeystoreVault (AES-GCM), CredentialStore
│   ├── store/ConversationStore.kt   Atomic JSON chat history, search, pin, rename
│   └── TtsController.kt             Native TextToSpeech wrapper
├── ui/
│   ├── variants/r2_1/               FINAL shell (Aurora Glass Studio winner + judge fixes)
│   ├── studio/                      GlassStudio, FeatureSheets, PrismBrand (Studio components)
│   ├── glass/                       MarkdownText, ProviderMark, PrismBackdrop, GlassPill
│   ├── theme/PrismTheme.kt          Material Kolor Expressive theme + system bars
│   ├── sheets/                      OAuthSheet, AppSettingsSheet
│   └── variant/                     VariantContract (VariantData/Callbacks/FeatureCallbacks)
├── PrismViewModel.kt                All app state, streaming fan-out, 20 features, persistence
└── compare/MainActivity.kt          TTS, Photo Picker, voice, SAF export, share, Custom Tabs

dev/supergooey/materialglass/        Vendored MaterialGlass engine + components (MIT)
```

- **Streaming:** OkHttp calls + coroutine SSE parsing; stop all / stop one lane / retry one lane; `turnToken` generation guard prevents stale coroutines overwriting newer prompts; stopped turns persist synchronously before cancellation.
- **Multimodal:** `ProviderPayloads` builds OpenAI `input_image`, Anthropic base64 `image` blocks, and Gemini `inlineData` on the last user message only (unit-tested).
- **Release hygiene:** `VariantRenderActivity` and all tournament variants live in `src/debug` / are stripped by R8 from the release APK (verified 0 matches in release DEX).

---

## Build & test

Requirements: **JDK 17+**, Android SDK with `platforms/android-37.1` and `build-tools/37.0.0`.

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/Android/Sdk

./gradlew :app:assembleDebug        # -> app/build/outputs/apk/debug/app-debug.apk (includes variant gallery)
./gradlew :app:assembleRelease      # -> app/build/outputs/apk/release/app-release.apk (minified, R8)
./gradlew :app:testDebugUnitTest    # 23 unit tests
```

**Tests (23 passing):**
- `CoreLogicTest` (7): RFC 7636 PKCE vector, input parsing, JWT account-id extraction, SSE multi-line/CRLF/DONE, EOF flush, 1:1 transcript isolation, role alternation.
- `WireProtocolTest` (5): OpenAI Responses / Anthropic Messages / Gemini (Code Assist + AI Studio) SSE parsers, real TCP loopback OAuth callback, wrong-state loopback rejection.
- `Prism2FeaturesTest` (11): blind labels, anonymized judge prompt, insights dedupe, speech cleanup, export formatting, preset composition, template JSON round-trip, search highlight spans, usage stats, multimodal payload builders for all three providers, demo rewrite regression.

Useful `adb` entry points:
```bash
adb shell am start -n app.prism.compare/.MainActivity --es open connect           # open Connections
adb shell am start -n app.prism.compare/.MainActivity --es scenario demo_stream   # live parallel demo streams
```

Minimum SDK: **Android 14 (API 34)** — required by MaterialGlass AGSL / Compose rendering.

---

## Credits & license

- [MaterialGlass](https://github.com/Rahkeen/MaterialGlass) by Rahkeen — MIT license (see `LICENSE-MaterialGlass.txt`); engine and components vendored under `dev.supergooey.materialglass`.
- Google Sans Flex and IBM Plex Mono — SIL Open Font License.
- [Material Kolor](https://github.com/jordond/MaterialKolor) for Material 3 Expressive color schemes.

<p align="center"><sub>Built with the MaterialGlass design system · Ask once, compare three.</sub></p>

## Building from source

Google account sign-in needs your own Google OAuth desktop client credentials in `local.properties` (not committed):

```properties
PRISM_GOOGLE_OAUTH_CLIENT_ID=your-client-id.apps.googleusercontent.com
PRISM_GOOGLE_OAUTH_CLIENT_SECRET=your-client-secret
```
