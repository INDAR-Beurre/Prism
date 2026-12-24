# Prism Critique Evidence Pack

## Screenshots (real Android 14 emulator, 1080x2400, hardware GPU)
All in `reviews/critique_round1/screenshots/` (relative to project root `/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1`):
1. `compare_done_light.png` — main comparison view (triptych, 3 completed answers, glass lens bar + composer)
2. `compare_streaming_light.png` — live streaming state (per-lane wavy progress, Stop icons, global Stop button, aligned dividers)
3. `connect_light.png` — provider Connections page (ChatGPT/Claude connected sample state, Gemini disconnected with inline Sign in with Google)
4. `compare_done_dark.png` — dark theme comparison view (with corrected light status bar icons)
5. `live_app_done.png` — REAL `MainActivity` + `PrismViewModel` run after sending a demo question (all three lanes completed with real measured elapsed/token metadata: 7.1s, 6.0s, 4.3s)
6. `settings_sheet.png` — real settings bottom sheet (theme mode, seed colors, Material You wallpaper, palette style, demo toggle)
7. `oauth_sheet_google.png` — real OAuth bottom sheet with manual paste fallback + PKCE note
8. `live_error_isolation_401.png` — real production HTTP call made from device to Anthropic with a test dummy key returning `HTTP 401: invalid x-api-key` in Claude's lane while the other two lanes continue streaming independently

Note: `VariantRenderActivity` slot `W` renders `ProductionShell` with deterministic sample data for screenshot parity; `live_app_done.png` etc. are the real ViewModel pipeline. The original `ProductionShell` is in `app/src/main/java/app/prism/ui/production/`.

## Test & build evidence (already produced — DO NOT run Gradle again)
- Unit test XML results: `app/build/test-results/testDebugUnitTest/` (`CoreLogicTest` 7 tests, `WireProtocolTest` 4 tests — all passing; read the XML files to verify test names and failures="0").
- Debug APK built: `app/build/outputs/apk/debug/app-debug.apk`
- Minified release APK built: `app/build/outputs/apk/release/app-release.apk`
- Blind tournament results (how UI was chosen): `reviews/blind_round1/RESULTS.md`

## Key source files to inspect
- UI shell: `app/src/main/java/app/prism/ui/production/ProductionShell.kt`
- Narrow markdown: `app/src/main/java/app/prism/ui/production/ProductionMarkdown.kt`
- Shared markdown: `app/src/main/java/app/prism/ui/glass/MarkdownText.kt`
- Sheets: `app/src/main/java/app/prism/ui/sheets/OAuthSheet.kt`, `AppSettingsSheet.kt`
- ViewModel: `app/src/main/java/app/prism/PrismViewModel.kt`
- MainActivity: `app/src/main/java/app/prism/compare/MainActivity.kt`
- OAuth: `app/src/main/java/app/prism/data/auth/OAuthManager.kt`, `LoopbackCallbackServer.kt`, `Pkce.kt`
- HTTP + SSE + parsers: `app/src/main/java/app/prism/data/provider/ProviderClients.kt`, `Sse.kt`, `StreamParsers.kt`, `Transcript.kt`, `DemoStreamClient.kt`
- Vault: `app/src/main/java/app/prism/data/security/KeystoreVault.kt`, `CredentialStore.kt`
- MaterialGlass rules: `docs/materialglass-rules.md`, deep analysis `docs/MATERIALGLASS_DEEP_ANALYSIS.md`
