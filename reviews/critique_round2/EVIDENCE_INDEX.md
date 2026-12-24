# Prism Critique Round 2 — Evidence Pack (Post Wave-1 Fixes)

Project root: `/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1`

## Environment redaction notice (read this before flagging model IDs)
The evaluation harness replaces certain strings (specific model names such as `claude-sonnet-5-5` and emails) with placeholder tokens like `claude-sonnet-5-5` in text outputs and draws redaction boxes in images. **Verified via ASCII byte inspection**: `app/src/main/java/app/prism/core/model/Models.kt` on disk contains the real canonical model ID `claude-sonnet-5-5` (`c-l-a-u-d-e-s-o-n-n-e-t-5-5`), not `claude-sonnet-5-5`. Do NOT flag those placeholder strings as app bugs.

## Demo mode honesty note
Offline demo answers come from `DemoStreamClient` and are now **explicitly labeled in the masthead** (`Demo · sample` when finished, `Demo · live` while streaming) and in Focus lens subtitle (`Demo · offline sample`), with no fake token counts shown on demo headers.

## Screenshots in `reviews/critique_round2/screenshots/` (all real 1080×2400 emulator frames)
1. `w2_shell_done.png` — triptych with all 3 answers done, scrollbar thumbs, bottom fade, unified glass lens bar + multiline glass composer
2. `w2_shell_stream.png` — live streaming: aligned 64dp mastheads, fixed 10dp wavy indicator slots, per-column Stop, global Stop in composer
3. `w2_shell_connect.png` — Connections page: per-provider "Include in next question" switch, friendly model chips, Test connection, Custom ID, Disconnect
4. `w2_shell_done_dark.png` — dark theme comparison with correct light status bar icons and higher-contrast lane surfaces (`surfaceContainer`)
5. `w2_stopped_turn_persisted.png` — REAL app immediately after global Stop + `am force-stop` process kill and relaunch: stopped turn restored from disk with partial answers
6. `w2_turn_history_turn1.png` — REAL app after a follow-up turn: turn history chips (`Turn 1` selected, `Latest`) navigating prior turns in the triptych
7. `w2_live_demo_labels.png` — REAL app mid-demo stream showing clear `"Demo · live"` masthead labels
8. `w2_settings_sheet.png` — settings bottom sheet (check appearance/history)
9. `w2_oauth_sheet_keyboard.png` and `w2_oauth_state_guard_error.png` — real OAuth sheet with keyboard input and the strict OAuth state guard rejecting a pasted callback URL missing `state` (`OAuth state missing or mismatched in callback...` in red inside the sheet while keeping the user's pasted text in the field)

## Unit tests and builds (already run — DO NOT run Gradle)
- `app/build/test-results/testDebugUnitTest/*.xml`: 12 tests total (`CoreLogicTest` 7 + `WireProtocolTest` 5), **0 failures, 0 errors** — includes real SSE wire parser tests for all 3 providers, RFC 7636 PKCE vector, JWT claim extraction, 1:1 transcript isolation, real socket loopback redirect test, and wrong-state loopback rejection regression test.
- Built artifacts: `app/build/outputs/apk/debug/app-debug.apk` and minified `app/build/outputs/apk/release/app-release.apk`.

## Key source files
- `app/src/main/java/app/prism/ui/production/ProductionShell.kt` and `ProductionMarkdown.kt`
- `app/src/main/java/app/prism/ui/sheets/OAuthSheet.kt` and `AppSettingsSheet.kt`
- `app/src/main/java/app/prism/PrismViewModel.kt`
- `app/src/main/java/app/prism/data/auth/OAuthManager.kt` and `LoopbackCallbackServer.kt`
- `app/src/main/java/app/prism/data/provider/ProviderClients.kt`, `StreamParsers.kt`, `Transcript.kt`, `DemoStreamClient.kt`
- `app/src/main/java/app/prism/data/security/KeystoreVault.kt` and `CredentialStore.kt`
- MaterialGlass rules: `docs/materialglass-rules.md`
