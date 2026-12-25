# Prism

**Ask ChatGPT, Claude, and Gemini the same question. Compare the answers, pick a winner, and get one combined answer — in a quiet, spacious, MaterialGlass interface.**

<p>
<img alt="Platform" src="https://img.shields.io/badge/Android-14%2B-3DDC84?logo=android&logoColor=white" />
<img alt="Version" src="https://img.shields.io/badge/release-v1.7-4C7A4C" />
<img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white" />
<img alt="Design" src="https://img.shields.io/badge/design-MaterialGlass-9AA79A" />
</p>

---

## Download

| Release | APK | Notes |
| --- | --- | --- |
| **v1.7 (latest)** | **[Prism-v1.7.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1.7/Prism-v1.7.apk)** | Web relay + edit prompt — type a question once in Prism and it is sent into ChatGPT, Claude, and Gemini's embedded web apps automatically; edit the prefilled prompt right from the Web apps toolbar |
| v1.6 | [Prism-v1.6.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1.6/Prism-v1.6.apk) | DeepSeek + web relay (superseded — DeepSeek removed in v1.7) |
| v1.5 | [Prism-v1.5.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1.5/Prism-v1.5.apk) | Web app tabs — switch between ChatGPT, Claude, and Gemini inside one web screen; each tab keeps its own session and page alive, with the question prefilled in each |
| v1.4 | [Prism-v1.4.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1.4/Prism-v1.4.apk) | Web replies land in Compare + New chat — answers from a provider's embedded web app are captured and merged into Prism's comparison; top-bar New chat button resets to a fresh conversation |
| v1.3 | [Prism-v1.3.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1.3/Prism-v1.3.apk) | Web apps — open ChatGPT, Claude, or Gemini's real web UI inside Prism, with your own sign-in, prompt prefill, and one-tap access |
| v1.2 | [Prism-v1.2.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1.2/Prism-v1.2.apk) | Prism Air — spaced-out minimal redesign, Apple-style motion, icon-first chrome, minimal Connect page |
| v1.1 | [Prism-v1.1.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1.1/Prism-v1.1.apk) | Prism 2.0 — Aurora Glass Studio + 20 features |
| v1 | [Prism-v1.0.apk](https://github.com/INDAR-Beurre/Prism/releases/download/v1/Prism-v1.0.apk) | First release — Triptych Lens |

Android 14 (API 34) or newer. `adb install -r Prism-v1.7.apk` — or copy the APK to your phone and tap it. Release builds are signed with a local debug key (see Build).

---

## Screenshots

<table>
<tr>
<td width="33%"><img src="screenshots/comparison_live_done.png" alt="Compare — three answers" /><br/><sub><b>Compare</b> — one card per model, 4-line answer preview</sub></td>
<td width="33%"><img src="screenshots/comparison_live_streaming.png" alt="Streaming live" /><br/><sub><b>Live</b> — parallel streaming, stop any lane</sub></td>
<td width="33%"><img src="screenshots/focus_reading.png" alt="Focus reading view" /><br/><sub><b>Focus</b> — swipe or tap for the full answer</sub></td>
</tr>
<tr>
<td><img src="screenshots/hero_empty_state.png" alt="Hero empty state" /><br/><sub><b>Start</b> — three lines, three starter prompts</sub></td>
<td><img src="screenshots/connect_page.png" alt="Connections" /><br/><sub><b>Connections</b> — minimal rows, model chips, sign-in</sub></td>
<td><img src="screenshots/judge_synthesize.png" alt="Judge" /><br/><sub><b>Judge</b> — blind A/B/C scoring + combined answer</sub></td>
</tr>
<tr>
<td><img src="screenshots/insights_sheet.png" alt="Insights" /><br/><sub><b>Insights</b> — shared and distinctive terms</sub></td>
<td><img src="screenshots/comparison_dark_theme.png" alt="Dark theme" /><br/><sub><b>Dark theme</b> — Material You tonal surfaces</sub></td>
<td><img src="screenshots/blind_mode.png" alt="Blind A/B/C mode" /><br/><sub><b>Blind mode</b> — hide names, reveal when ready</sub></td>
</tr>
<tr>
<td><img src="screenshots/web_relay_compare.png" alt="Web relay in Compare" /><br/><sub><b>Web relay</b> — one prompt fans out into the web apps, replies land in Compare</sub></td>
<td><img src="screenshots/web_apps_edit_prompt.png" alt="Edit prompt in Web apps" /><br/><sub><b>Edit prompt</b> — pencil button re-inserts an edited question into the web composer</sub></td>
<td><img src="screenshots/web_apps_chooser.png" alt="Web apps chooser" /><br/><sub><b>Web apps</b> — open each provider's real web UI</sub></td>
<td><img src="screenshots/web_apps_chatgpt_composer.png" alt="ChatGPT web composer prefilled" /><br/><sub><b>Prefilled composer</b> — question inserted, not sent</sub></td>
<td><img src="screenshots/web_apps_chatgpt_reply.png" alt="ChatGPT web reply inside Prism" /><br/><sub><b>Web reply</b> — full chatgpt.com session inside Prism</sub></td>
</tr>
<tr>
<td><img src="screenshots/web_reply_in_compare.png" alt="Web reply in Compare" /><br/><sub><b>Web reply</b> — web-app answers merge into Compare, labeled Web app</sub></td>
<td><img src="screenshots/new_chat_hero.png" alt="New chat" /><br/><sub><b>New chat</b> — resets to the start screen</sub></td>
<td><img src="screenshots/web_apps_tabs.png" alt="Web app tabs" /><br/><sub><b>Tabs</b> — switch ChatGPT · Claude · Gemini in one screen</sub></td>
<td><img src="screenshots/web_apps_claude.png" alt="Claude web" /><br/><sub><b>Claude web</b> — claude.ai sign-in and chat</sub></td>
<td><img src="screenshots/web_apps_gemini.png" alt="Gemini web" /><br/><sub><b>Gemini web</b> — gemini.google.com with consent</sub></td>
<td><img src="screenshots/templates_sheet.png" alt="Templates" /><br/><sub><b>Templates</b> — structured prompts in one tap</sub></td>
<td><img src="screenshots/history_sheet.png" alt="History" /><br/><sub><b>History</b> — search, pin, reopen past comparisons</sub></td>
<td><img src="screenshots/oauth_customtab_openai.png" alt="OAuth" /><br/><sub><b>Sign in</b> — real OAuth via Custom Tab</sub></td>
</tr>
</table>

---

## What it does

- **Side by side, or one at a time.** Compare tab shows every model's answer; tap a card or swipe the pager to focus one model.
- **Three models, one question.** ChatGPT, Claude, and Gemini each receive a clean 1:1 transcript — no model ever sees another's answer. Connect any provider with an API key / OAuth for native streaming, or let its embedded web app answer instead.
- **Blind judging.** Labels are shuffled per judge. Scores on accuracy, usefulness, and clarity, plus a combined best answer.
- **On-device insights.** Shared and distinctive terms, all local.
- **Minimal by construction.** Top bar is the wordmark and two icons. Cards are one surface. Text is trimmed to what you need to decide what to read next.
- **Web relay — Prism as the middleman.** Send a prompt from Compare and Prism drives each provider's real web app: it opens the provider, waits for the page to hydrate, inserts your question, submits it, and streams the answer back into that model's lane (labeled **Web app**). Providers connected via API key/OAuth stream natively instead; unconnected ones use the web relay. If a provider needs sign-in, its lane tells you to sign in via Web apps and Retry.
- **Web apps, in-app.** Each provider's real web UI (chatgpt.com, claude.ai, gemini.google.com) opens inside Prism with its own persistent session — sign in once per provider. The current question is prefilled into the web composer automatically (never auto-submitted), with clipboard fallback. A pencil button in the toolbar opens **Edit prompt**: change the question and Insert to re-insert it into the active web app (and into the other tabs as you switch to them), with the new text copied to the clipboard. Overflow menu: Desktop site, Open in browser, Copy link, Open link…, Clear site data.
- **One screen, three tabs.** The embedded web apps live in a single Web apps screen with a segmented ChatGPT · Claude · Gemini switcher. Each provider's page stays alive in its own WebView, so switching is instant and keeps scroll position, in-flight replies, and your sign-in. The current question is prefilled into each provider as you open its tab.
- **Web replies land in Compare.** When you send a question in a provider's web app, the answer is captured from the page and merged into Prism's comparison as that provider's lane (labeled **Web app**). Same question → fills the lane in place; a new question → starts a new turn under the question you typed on the web.
- **New chat.** A single tap on the compose icon in the top bar (or the overflow menu) banks the current conversation and returns to the empty start screen with fresh lanes.
- **Motion that respects the system.** Apple-HIG-style springs (standard, gentle, bouncy, spatial), staggered card appearance, press-scale without ripples, and `LocalReduceMotion` honoring the OS animator scale.

### Features

| | |
| --- | --- |
| Compare / ChatGPT / Claude / Gemini tabs with spring-sliding pill | Swipeable full-width Focus cards |
| Single-row glass composer (attach, mic, send/stop image thumbnails) | Immersive reading mode |
| Prompt edit & fork with turn chips | Prompt styles (Balanced, Concise, Deep, List, ELI5) |
| Blind A/B/C mode + reveal | Judge & synthesize (single judge or panel) |
| Round stats | Insights (shared + distinctive terms) |
| Templates | History (search, pin, rename, reopen) |
| Connections: OAuth + API key per provider, model chips, custom Model ID, Test, Disconnect | Demo mode for unconnected models |
| Vote helpful / not helpful, pick best | Read aloud (TTS) |
| Share all, Share one, Export Markdown | Search inside answers |

---

## Design system

- **MaterialGlass** — AGSL liquid glass on floating chrome only (top bar, tab pill, composer). Scrolling content uses opaque Material You tonal surfaces (`surfaceContainerLow`) so text stays crisp.
- **No AI slop** — no emojis, gradients, glowing dots, badge spam, or marketing copy. One accent, one type ramp, generous spacing.
- **Spacing first** — 20dp screen margins, 24dp card corners, 12dp card gaps, single header line per card (name + status inline, no stacked metadata).

### Motion

`app/src/main/java/app/prism/ui/final/PrismMotion.kt`

| Token | Feel |
| --- | --- |
| `PrismMotion.standard()` | default state changes (damping 0.82, stiffness 420) |
| `PrismMotion.gentle()` | content fades and lifts |
| `PrismMotion.bouncy()` | selection pill, press feedback |
| `PrismMotion.spatialSize()` / `spatialOffset()` / `spatialFloat()` | expand, shrink, slide, pager scroll |
| `StaggeredAppear` | 55ms cascade for answer cards, fade + lift + scale |
| `Modifier.pressScale()` | 0.965× press, no ripple |
| `LocalReduceMotion` | disables springs when the OS animation scale is 0 |

---

## Architecture

```text
app/src/main/java/app/prism/
├── MainActivity.kt / PrismViewModel.kt     State, SSE streams, judge, persistence
├── core/
│   ├── model/        ProviderId, LaneUi, LaneStatus, Conversation
│   ├── features/     PromptPresets, BlindLabeler, SearchHighlighter, term insights
│   └── ...
├── data/
│   ├── auth/         OAuthManager (PKCE + loopback), LoopbackCallbackServer
│   ├── provider/     ProviderClients, SSE parsers, Transcript.forProvider, DemoStreamClient
│   ├── security/     KeystoreVault (AES-GCM), CredentialStore
│   └── store/        ConversationStore
└── ui/
    ├── final/        FinalShell (Prism Air), PrismMotion  ← shipping shell
    ├── glass/        GlassPill, MarkdownText, PrismBackdrop, ProviderMark/BrandMarks
    ├── studio/       GlassStudio, FeatureSheets, PrismBrand
    ├── theme/        PrismTheme (Material You dynamic color)
    └── variants/     Tournament variants (kept in repo, debug-only)
```

**Credentials** live in `KeystoreVault` (AES-256-GCM, Android Keystore). Google OAuth client ID/secret are injected at build time from `local.properties` and never committed.

**Tests** — 35 JVM unit tests (`CoreLogicTest`, `WireProtocolTest`, `Prism2FeaturesTest`, `WebTargetsTest`): transcript isolation, OAuth PKCE/state, SSE parsers (OpenAI, Claude, Gemini), blind labels, judge aggregation, history search, term insights, feature contract, web composer/reply/submit selectors, hydration + consent helpers, prefill escaping, host scoping, and web-reply turn merging.

---

## Build

```bash
export ANDROID_HOME=$HOME/Android/Sdk
export JAVA_HOME=$HOME/.local/jdk-17
./gradlew :app:assembleRelease        # -> app/build/outputs/apk/release/app-release.apk
./gradlew :app:testDebugUnitTest      # 35 tests
```

`local.properties` (git-ignored):

```properties
sdk.dir=/path/to/Android/Sdk
PRISM_GOOGLE_OAUTH_CLIENT_ID=your-google-client-id
PRISM_GOOGLE_OAUTH_CLIENT_SECRET=your-google-client-secret
```

Use your own Google OAuth client (installed-app type) for Gemini sign-in, or connect Gemini with an API key from the Connections page. ChatGPT and Claude use their public OAuth clients; API keys work too.

---

## Releases

| Tag | App | Highlights |
| --- | --- | --- |
| [v1](https://github.com/INDAR-Beurre/Prism/releases/tag/v1) | Prism 1.0 | Triptych Lens — side-by-side comparison, OAuth + API keys, Keystore vault, judge |
| [v1.1](https://github.com/INDAR-Beurre/Prism/releases/tag/v1.1) | Prism 2.0 | Aurora Glass Studio, 20 features, critic pass |
| [v1.7](https://github.com/INDAR-Beurre/Prism/releases/tag/v1.7) | Web relay + edit prompt | Back to ChatGPT, Claude, and Gemini (DeepSeek removed); Edit prompt pencil in Web apps toolbar re-inserts an edited question into the active web composer and each tab as you switch; web relay retained |
| [v1.6](https://github.com/INDAR-Beurre/Prism/releases/tag/v1.6) | DeepSeek + web relay | DeepSeek as a 4th provider (web app, API key, blind labels, demo, models); prompt typed in Prism is injected and submitted in each embedded web app automatically and replies stream back into Compare; consent/hydration handling and low-RAM worker management |
| [v1.5](https://github.com/INDAR-Beurre/Prism/releases/tag/v1.5) | Web app tabs | ChatGPT · Claude · Gemini tab switcher inside the web apps screen; each tab keeps its WebView, session, and page state alive |
| [v1.4](https://github.com/INDAR-Beurre/Prism/releases/tag/v1.4) | Web replies + New chat | Web-app answers captured into Compare (Web app lane, same-turn merge or new turn), top-bar New chat reset |
| [v1.3](https://github.com/INDAR-Beurre/Prism/releases/tag/v1.3) | Web apps | Embedded provider web UIs (ChatGPT, Claude, Gemini), persistent per-provider sign-in, prompt prefill, desktop-site toggle, clear site data |
| [v1.2](https://github.com/INDAR-Beurre/Prism/releases/tag/v1.2) | Prism Air | Spaced-out minimal redesign, motion overhaul, icon-first chrome, minimal Connections |
