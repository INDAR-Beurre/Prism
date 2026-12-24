# Prism 2.0 — Critique Round 2 Evidence Pack

Project root: `/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1`

## What Prism 2.0 is
Android 14+ native app (Kotlin + Jetpack Compose, Material 3 Expressive) that asks **ChatGPT, Claude, and Gemini** the same question simultaneously, streams all three back for comparison in **MaterialGlass** (real AGSL liquid-glass refraction on floating chrome + opaque Material You tonal surfaces for reading content), with clean 1:1 per-model context isolation.

## What is new in Prism 2.0 (10x visual overhaul + 20 features)
Visual overhaul: custom geometric `PrismLogo` brand mark, "Aurora Glass Studio" shell (winner of a 6-variation × 6-zero-context-blind-judge tournament: unanimous 6–0, avg overall 8.5, design 8.5, usability 8.17, slop-freedom 8.17), floating glass top bar, aurora-accented prompt card, compact 3-column triptych with 3-line metadata headers, subtle scrollbars + bottom fade, slimmer glass lens bar + glass composer dock, reworked Connect page.

20 new features (all wired to real state/actions):
1. Blind A/B/C mode (randomized labels per turn, one-tap reveal)
2. AI Judge & Synthesize (blind-scores A/B/C + combined answer; live model or clearly labeled offline demo judge)
3. Common-Ground & Unique-Points insights (deterministic on-device analysis)
4. Thumbs up/down + Crown "Best answer" voting (persisted)
5. Read Aloud via native Android TTS
6. Share & Export `.md` (share sheet + Storage Access Framework file save)
7. One-tap lane Rewrites (Shorter / Simpler / More detail)
8. Prompt Style Presets (Balanced / Concise / Code focus / Deep analysis / Skeptical)
9. Reading Text Size S/M/L/XL (persisted; scales Markdown)
10. Find in Answers (search bar + per-lane match counts + highlight)
11. Image attachments via Android Photo Picker (multimodal payloads to all 3 providers)
12. Voice dictation into composer (Android RecognizerIntent)
13. Prompt Template library + save/delete custom templates
14. Edit Prompt & Fork branch + Remember-history toggle
15. Full-text History search + Pin + Rename + Delete confirmation
16. Per-provider usage & speed stats (requests, avg tok/s, avg seconds; live tok/s on real streams)
17. Triptych Sync-scroll toggle (independent vs synchronized columns)
18. Focus lens + distraction-free Immersive reading mode
19. Haptics toggle (real haptic ticks on lens switching)
20. Round Stats comparison card (words, time, proportional bars)

## Screenshots (all real 1080×2400 Android 14 emulator frames, hardware GPU) in `reviews/critique_r2/screenshots/`
- `final_done.png` — deterministic shell state with 3 completed answers
- `final_stream.png` — streaming state
- `final_connect.png` — Connect page (sample connected state: Gemini disconnected shown first, ChatGPT/Claude connected)
- `final_hero.png` — first-run hero empty state
- `live_streaming.png` — REAL MainActivity + ViewModel mid-stream (demo mode)
- `live_done.png` — REAL MainActivity after demo stream completes
- `live_blind_mode.png` — REAL blind A/B/C mode toggled on
- `sheet_judge.png`, `sheet_judge_result.png` — Judge & Synthesize sheet + demo judge result
- `sheet_insights.png` — Insights sheet (common ground, unique points, round stats)
- `sheet_templates.png` — Prompt templates sheet
- `more_menu.png` — top-bar overflow menu (History, Accounts, Settings, Haptics, Export .md)
- `connect_real.png` — REAL Connect screen (0 of 3 connected, all three providers visible)
Note: redaction bars over token/email-like strings are external harness privacy masking — ignore them. Placeholder-looking model-id tokens in text outputs are also external sanitizer substitutions; on-disk model IDs are real.

## Tests & builds (already run — DO NOT run Gradle)
- Unit tests XML: `app/build/test-results/testDebugUnitTest/` — **22 tests, 0 failures/errors** (`CoreLogicTest` 7, `WireProtocolTest` 5, `Prism2FeaturesTest` 10 — covering blind labels, judge prompt anonymization, insights, speech cleanup, export, presets, templates round-trip, search highlight, usage stats, multimodal payload builders for all 3 providers, SSE parsers, PKCE vector, JWT, transcript isolation, loopback OAuth redirect + wrong-state rejection).
- APKs: `Prism-debug.apk` (75 MB, includes debug variant gallery) and minified `Prism-release.apk` (5.7 MB, R8).
- Round-2 blind tournament results: `reviews/blind_round2/RESULTS.md` (winner r2_1, 6–0, avg overall 8.5).
- Round-1 tournament & critique scorecard: `reviews/blind_round1/RESULTS.md`, `docs/CRITIQUE_SCORECARD.md`.

## Key source files
- Final shell (winner r2_1 + judge fixes): `app/src/main/java/app/prism/ui/variants/r2_1/` (`VariantR21.kt`, `R21Compare.kt`, `R21Shared.kt`, `R21Connect.kt`)
- Studio components: `app/src/main/java/app/prism/ui/studio/` (`GlassStudio.kt`, `FeatureSheets.kt`, `PrismBrand.kt`)
- Markdown: `app/src/main/java/app/prism/ui/glass/MarkdownText.kt`, `app/src/main/java/app/prism/ui/production/ProductionMarkdown.kt`
- Feature logic: `app/src/main/java/app/prism/core/features/FeatureLogic.kt`
- ViewModel (all 20 features + OAuth/streaming/persistence): `app/src/main/java/app/prism/PrismViewModel.kt`
- MainActivity (TTS, Photo Picker, voice recognizer, export SAF, share intents): `app/src/main/java/app/prism/compare/MainActivity.kt`
- Providers/OAuth/security: `app/src/main/java/app/prism/data/`
- MaterialGlass rules: `docs/materialglass-rules.md`
