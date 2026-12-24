# Critique Panel Scorecard — 5 Independent Sub-Agents

Five fresh sub-agent critics (no prior context) rated Prism on **Design (1–10)**, **Usability (1–10)**, **Does It Actually Work (1–10)**, and **AI Slop Level (1–10, where 1 = zero AI slop and 10 = pure slop)**.

They critiqued the app in two waves, with the team implementing fixes between waves (and a final polish pass after Wave 2):

## Per-Critic Scores

| Critic | Wave | Lens | Design | Usability | Works | AI slop level (1 = none) |
|---|---|---|---|---|---|---|
| Critic 1 | Wave 1 (before fixes) | Design & MaterialGlass | 7.6 | 6.1 | 6.4 | 2.3 |
| Critic 2 | Wave 1 (before fixes) | Usability & Flows | 8.2 | 6.2 | 6.9 | 2.1 |
| Critic 3 | Wave 1 (before fixes) | Hands-on Functional QA (adb) | 8.4 | 7.5 | 8.2 | 2.0 |
| **Wave 1 mean** | — | — | **8.07** | **6.6** | **7.17** | **2.13** |
| Critic 4 | Wave 2 (after Wave 1 fixes) | AI Slop Hunter & MaterialGlass | 8.1 | 7.5 | 8.5 | 1.8 |
| Critic 5 | Wave 2 (after Wave 1 fixes) | Holistic Hands-on Re-audit | 8.2 | 7.6 | 8.0 | 2.8 |
| **Wave 2 mean** | — | — | **8.15** | **7.55** | **8.25** | **2.3** |

Raw ballots are on disk in `reviews/critique_round1/critic_{1,2,3}.json` and `reviews/critique_round2/critic_{4,5}.json`.

## Wave 1 findings that we fixed (verified on-device)

1. **Invisible multi-turn / saved chat history** — prior turns now pass into `VariantData.turns` and render a compact `Turn 1 … Latest` selector strip; opening or restarting the app restores the latest saved conversation from disk. Each model still receives only its own 1:1 transcript (`Transcript.forProvider`).
2. **Stale retry race** — all lane jobs (initial + per-lane retry) are cancelled on new sends and guarded by a `turnToken` generation so stale coroutines can never overwrite a newer prompt's lanes or persist after a newer generation starts.
3. **Demo answers confused with live model responses** — demo lanes now display `Demo · sample` / `Demo · live` in mastheads and `Demo · offline sample` in Focus lens, omit simulated token/latency benchmark numbers from headers, and no longer repeat boilerplate disclaimers inside answer bodies.
4. **401/403/429 dead-ending on Retry** — friendly classified errors (`Key or sign-in rejected`, `Rate limit`, `Model not found`) with both `Retry` and `Accounts` buttons; rate-limit/auth errors no longer dump raw URLs into narrow columns.
5. **Global Stop not persisted before process death** (found by Critic 3's live repro) — `stopAll()` persists synchronously before cancelling jobs. Re-verified on-device: chat file exists on disk immediately after `am force-stop`, and relaunch restores the stopped turn + partial text.
6. **OAuth `state` skipped when omitted** (found by Critic 3) — loopback server rejects wrong/missing state with HTTP 400 without completing the flow (covered by new unit test #12), and URL/callback inputs require exact state match. Verified on-device by pasting a callback URL missing `state` (`OAuth state missing or mismatched` shown in sheet while preserving pasted text).
7. **Touch targets, focus header crowding, alignment, contrast & sheets** — fixed sheet inset order before `verticalScroll` (plus top-right close button and non-squashed indicator), dark-mode status bar icons, `surfaceContainer` lane contrast, independent per-column scroll with visible scrollbar thumbs and bottom fade, uniform segmented glass lens bar, concise Focus header (Regenerate moved to bottom action row and hidden while streaming + bottom fade), larger touch targets with ripple, multiline `rememberSaveable` composer, `SkipPartiallyExpanded` settings sheet, Disconnect and Delete confirmation dialogs, and persisted `Include in next question` toggles.
8. **Release packaging hygiene & R8 correctness** — moved `VariantRenderActivity`, `VariantSlots`, and `SanityVariant` into `src/debug/` so release APK has only `MainActivity`; R8 strips all `v1`–`v6` and `DemoData` classes from release DEX (verified 0 matches via `apkanalyzer`); fixed ProGuard keep rules for Gson `StoredOAuth`/`Persisted*` classes and verified persistence round-trip inside the minified release APK on device.

## Final polish after Wave 2 (from Critic 4 & Critic 5 remaining tells)
- Crisp filled Stop glyph (no tofu-like hollow outline square), cleaner ChatGPT rosette mark without polka-dot center, plain typographic Sign-in CTA labels (no fallback `G` letter or tiny glyph on button).
- Narrow-column body tuned to `12.sp` so bold words like `Recommendation:` don't split mid-word; `labelMedium` sans labels for status consistency.
- Calmer backdrop (`dotAlpha` 0.06, `washAlpha` 0.12) so margins read as clean Material You space while glass bevels still refract.
- Composer placeholder alpha raised to 0.76 and glass tint to 0.72 (closer to MaterialGlass's ~0.75 spec) for legibility; composer hint now computed from actual usable targets (`Ask all three` / `Ask selected two` / `Ask <Provider>` / `Select models to ask`), and excluded lanes show `Not asked this turn.`.

## Verification evidence (final build)
- **Unit tests:** 12/12 passing (0 failures/errors), including SSE wire parsers for all 3 providers, RFC 7636 PKCE vector, JWT account-id extraction, 1:1 transcript isolation, real socket loopback OAuth redirect + wrong-state rejection, and EOF/multi-line SSE edge cases.
- **Builds:** `assembleDebug`, minified `assembleRelease` (5.6 MB), and `testDebugUnitTest` all `BUILD SUCCESSFUL`.
- **Hands-on critic verification (27 checks across Critic 3 & Critic 5 on Android 14 emulator):**
  - Chrome Custom Tabs opened live `auth.openai.com` (`Welcome back - OpenAI`) and `accounts.google.com` (`Sign in to continue to Gemini Code Assist and Gemini CLI` consent page) with PKCE S256 parameters in the intent URL.
  - Pasting an invalid code hit OpenAI's real token endpoint (`platform` 401) and displayed the provider's HTTP 401 inside `OAuthSheet` without crashing or clearing user input.
  - Dummy API keys stored via UI were verified via `run-as` to be AES-GCM ciphertext (`iv:ct` Base64) in `prism_secure_vault.xml` with zero plaintext; `Test connection` hit live OpenAI and Google endpoints and surfaced authentic 401 / 400 errors; Disconnect cleared vault entries.
  - Unauthenticated probes to Codex Responses, OpenAI Responses, Anthropic Messages, Code Assist, AI Studio, and Google/Claude token endpoints all returned authentic provider-native responses (confirming endpoints/paths are live).
  - Final minified release APK tested on emulator: cold start `TotalTime` ≈ 2.7s, all 3 demo streams completed, and stopped/completed conversations restored after `force-stop` (proving R8 Gson keeps work).
- **What cannot be verified here:** a successful end-to-end paid ChatGPT/Claude/Google login and subscription answer stream requires your personal account credentials, which no automated critic has. OAuth consent pages and token endpoints are real and reachable; subscription OAuth also relies on vendor CLI client contracts (`codex_cli_rs`, Claude Code OAuth beta, Google Code Assist), which vendors can rate-limit or change policy on. Standard API keys remain a first-class per-provider option inside the app, and `Test connection` checks them live.
