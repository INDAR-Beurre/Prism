# Prism 2.0 — Round-2 Variation Author Guide (READ FULLY BEFORE CODING)

You are building **one of six competing Round-2 design variations** for **Prism 2.0**, a native Android app (Kotlin + Jetpack Compose, Material 3 Expressive) that sends one question to **ChatGPT, Claude, and Gemini** simultaneously and compares their answers, styled entirely in **MaterialGlass** (real AGSL liquid glass refraction on floating chrome + Material You tonal surfaces for reading content).

The goal of Round 2 is to make the app look **10x better** than Round 1 and expose **20 new features**. Six parallel agents build six distinct visual interpretations; then **six brand-new zero-context blind judges** pick the best one from screenshots. Your variation must be **both beautiful and 100% feature-complete**.

## Your deliverable

- Folder: `app/src/main/java/app/prism/ui/variants/r2_N/` (N is your assigned number 1..6)
- Package: `app.prism.ui.variants.r2_N`
- Entry object: `object VariantR2N : VariantEntry` with `override val id: String = "r2_N"` implementing `Content(data: VariantData, callbacks: VariantCallbacks, modifier: Modifier)`.
- You MAY create extra private helper files ONLY inside your own `r2_N/` folder.
- Must render BOTH `data.page == VariantPage.Compare` and `VariantPage.Connect`, plus `data.streaming` state and empty state.

## Hard rules (violations break the shared build)

1. **DO NOT run `./gradlew`, `gradle`, `adb`, `emulator`, `git`, `kotlinc`, or any build/device command.** Do NOT launch subagents. Compilation happens centrally.
2. **ONLY create/edit files inside `app/src/main/java/app/prism/ui/variants/r2_N/`.** Never touch shared files, `VariantRegistry`, `DemoData`, `ProductionShellV2.kt`, or other variants.
3. **NEVER import `dev.supergooey.materialglass.glass.glass`** — that import does not exist. `Modifier.glass(...)`, `GlassPill`, `GlassIconButton`, `GlassButtonGroup`, `GlassSplitButton`, `GlassTopBar`, `GlassComposer`, `GlassSearchBar` are **extensions on `GlassScope`** — call them only inside `GlassScope { ... }` or a `fun GlassScope.X()` function.
4. No new Gradle dependencies. Only icons verified in the list below. No `android.R` / nonexistent resources. No `@Preview`.
5. `VariantData` is read-only input; `callbacks` and `callbacks.fx` (FeatureCallbacks) are your actions. Local UI state (e.g., immersive mode, expanded panels) goes in `remember`/`rememberSaveable`.

## Required reading on disk

- `docs/STUDIO_SIGNATURES.txt` — exact signatures of ALL shared Prism 2.0 Studio components (READ FIRST).
- `app/src/main/java/app/prism/ui/production/ProductionShellV2.kt` — **the working reference implementation**. It compiles and wires all 20 features using the Studio components. You can reuse its patterns, but your layout and visual language must be **clearly distinct and more ambitious**.
- `app/src/main/java/app/prism/ui/studio/GlassStudio.kt`, `FeatureSheets.kt`, `PrismBrand.kt` — shared components you should use.
- `app/src/main/java/app/prism/ui/variant/VariantContract.kt` — `VariantData`, `VariantCallbacks`, `FeatureCallbacks`, `FeatureUiState`, `JudgeUiState`, `ImageAttachmentUi`, `fontScaleMultiplier`.
- `app/src/main/java/app/prism/core/features/FeatureLogic.kt` — pure logic: `BlindLabeler`, `AnswerInsights`, `SpeechText`, `ExportFormatter`, `PromptPresets`, `PromptTemplates`, `SearchHighlighter`, `ProviderUsage`, `laneMetrics`, `JudgePromptBuilder`.
- `app/src/main/java/app/prism/core/model/Models.kt` — `ProviderId`, `LaneUi` (has `vote`, `isBest`, `excluded`, `isActive`, `wordCount`), `ProviderConnection`.
- `app/src/main/java/app/prism/ui/glass/MarkdownText.kt` (`MarkdownText(markdown, modifier, onCopyCode, color, showCursor, highlightQuery, fontScale)`) and `app/src/main/java/app/prism/ui/production/ProductionMarkdown.kt` (`CompactMarkdown(..., highlightQuery, fontScale)`).
- `docs/materialglass-rules.md` — MaterialGlass design rules (glass only on floating chrome; opaque tonal surfaces for scrolling content; one primary color family per screen; pills at rest; wavy progress indicator).
- `VARIANT_GUIDE.md` — prior aesthetic/slop rules (still fully in force).

## Shared Studio components you SHOULD use (exact signatures in docs/STUDIO_SIGNATURES.txt)

- `StudioBackdrop()` — rich Material You tonal backdrop drawn INSIDE `GlassScope` behind content.
- `GlassScope.GlassTopBar(title, modifier, subtitle, tintAlpha, actions)` — floating glass top bar with the custom `PrismLogo` brand mark and trailing `StudioIconAction` buttons.
- `StudioIconAction(onClick, contentDescription, modifier, tint, active, activeColor, content)` — 38dp icon action.
- `GlassScope.GlassComposer(draft, onDraftChange, streaming, placeholder, images, onRemoveImage, onSend, onStop, onPickImages, onVoice, onTemplates, modifier, tintAlpha, showPresets, preset, onSelectPreset)` — the complete glass composer with attachments, mic, templates, presets, Send/Stop.
- `GlassScope.GlassSearchBar(query, onQueryChange, counts, blindMode, labels, onClose, modifier)`.
- `PresetChipRow(selected, onSelect, modifier)`.
- `StudioEmptyHero(modifier, demoMode, onStarterClick, onOpenTemplates, onToggleBlind, blindMode)`.
- `LaneActionRow(lane, blindMode, labels, speaking, callbacks, fx, modifier, compact)` — vote up/down, best crown, read-aloud, copy, share, rewrite chips (Shorter/Simpler/More detail), retry.
- `RoundStatsCard(lanes, blindMode, labels, modifier)` and `InsightsStrip(lanes, blindMode, labels, modifier)`.
- `PrismLogo(modifier, size, beamColor, colorPrimary, colorSecondary, colorTertiary)`.
- `StudioSheets(data, callbacks)` — **call ONCE inside your root GlassScope**; it renders all 5 bottom sheets (`JudgeSheet`, `InsightsSheet`, `TemplatesSheet`, `HistorySheet`, `EditPromptSheet`) based on `data.features.*` open flags.

## The 20 features — ALL must be reachable & wired in your Compare page (plus Connect)

`data.features: FeatureUiState` holds state; `callbacks.fx: FeatureCallbacks` holds actions.

1. **Blind A/B/C mode** — header action calls `fx.onToggleBlind()`. When `data.features.blindMode`, hide provider names and brand-colored marks in lanes; show `BlindLabeler.displayName(provider, true, data.features.blindLabels)` with an A/B/C letter badge; when blind mode is on, tapping the badge or a small button calls `fx.onRevealBlind()`.
2. **AI Judge & Synthesize** — header action calls `fx.onOpenJudge()` (sheet handled by `StudioSheets`).
3. **Common-Ground & Unique-Points insights** — action/button calls `fx.onToggleInsights()` (sheet handled by `StudioSheets`; you may also render `InsightsStrip` inline).
4. **Thumbs up/down + Crown best** — use `LaneActionRow` (calls `fx.onVote`, `fx.onVoteBest`).
5. **Read Aloud (TTS)** — `LaneActionRow` speak button calls `fx.onSpeak`.
6. **Share & Export `.md`** — `LaneActionRow` share button; also expose `fx.onShare(null)` (share all) and `fx.onExportFile()` (e.g., in header or a small row near stats).
7. **Lane Rewrites** — `LaneActionRow(compact = false)` shows Shorter/Simpler/More detail chips (Focus lens must use `compact = false`).
8. **Prompt Style Presets** — `GlassComposer(preset = data.features.promptPreset, onSelectPreset = fx.onSelectPreset)`.
9. **Reading Text Size S/M/L/XL** — an `Aa` action (e.g., in header actions) calling `fx.onFontScaleChange((index + 1) % 4)`; pass `fontScale = fontScaleMultiplier(data.features.fontScaleIndex)` to `MarkdownText`/`CompactMarkdown`.
10. **Find in Answers** — header action calls `fx.onToggleSearch()`; when `data.features.searchOpen`, render `GlassSearchBar(query = data.features.searchQuery, onQueryChange = fx.onSearchChange, counts = data.features.searchCounts, blindMode = ..., labels = ..., onClose = fx.onToggleSearch)`; pass `highlightQuery = data.features.searchQuery` to markdown renderers.
11. **Image attachments** — `GlassComposer(images = data.features.attachedImages, onRemoveImage = fx.onRemoveImage, onPickImages = fx.onPickImages)`.
12. **Voice dictation** — `GlassComposer(onVoice = fx.onVoiceInput)`.
13. **Prompt Templates** — `GlassComposer(onTemplates = fx.onToggleTemplates)`.
14. **Edit Prompt & Fork** — an edit button in the prompt header calling `fx.onToggleEditPrompt()`.
15. **History (search/pin/rename/delete)** — header action calls `fx.onToggleHistory()`.
16. **Per-provider usage & speed stats** — toggle button calls `fx.onToggleStats()` and shows `RoundStatsCard` when `data.features.statsExpanded`; in Connect, you may show `data.features.usageStats[provider]` (requests, avg tok/s).
17. **Sync-scroll toggle** — control calling `fx.onToggleSyncScroll()`. Your triptych MUST honor `data.features.syncScroll`: when `true`, dragging one column scrolls all three (shared offset, each clamped to its own max); when `false`, each column scrolls independently. (Reference: `TriptychScrollState` in Round-1 `ProductionShell.kt`.)
18. **Swipeable Focus pager / Immersive reading** — bottom lens bar switches All vs focused model; in Focus you may add a local distraction-free toggle that hides the top bar and composer leaving a floating exit button.
19. **Haptics toggle** — expose `fx.onToggleHaptics()` / `data.features.hapticsEnabled` (e.g., in Connect footer row or header overflow) and optionally use `LocalHapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)` on vote taps when enabled.
20. **Round Stats comparison card** — `RoundStatsCard` (toggled by `fx.onToggleStats()`).

Also required on **Connect page** (`VariantPage.Connect`):
- Provider blocks with `ProviderMark`, connected/account status, **Sign in with ChatGPT / Claude / Google** button (`callbacks.onSignInOAuth(provider)`), expandable **API key** field with `PasswordVisualTransformation` + Save (`callbacks.onSaveApiKey`), model chips (`callbacks.onModelChange`), Custom ID field, **Test connection** (`callbacks.onTestConnection`), **Include in next question** switch (`callbacks.onToggleLaneEnabled`), **Disconnect** with confirmation dialog (`callbacks.onDisconnect`), Demo mode switch (`callbacks.onDemoModeChange`), honest subscription/API billing footnote, Back (`callbacks.onBackFromConnect`) and Settings (`callbacks.onOpenSettings`).
- Note: model IDs in `suggestedModels(provider)` may display as masked placeholder tokens in your file-reading tool (harness privacy filter). **Do not type literal model ID strings** — always derive chips from `suggestedModels(provider)` and display labels with a local `friendlyModel(model)` helper (e.g., map `gpt-` → title-case, `claude-` → title-case, `gemini-` → title-case, unknown → raw string). Never invent fake IDs.

## Aesthetic bar: 10x better, zero AI slop

What "10x better" means here:
- A **distinct, confident visual concept** (your assigned direction) with real hierarchy: a rich but calm tonal canvas, a branded glass top bar with the `PrismLogo`, expressive large prompt typography, beautifully composed answer cards with clear mastheads, and a tactile glass composer dock.
- **Intentional motion**: animate tab pill, animated content morph into Focus, subtle `animateContentSize` on expandable sections, spring scale on key actions. Keep animations cheap (no heavy shaders beyond MaterialGlass chrome).
- **Crafted details**: aligned mastheads across columns, scrollbar thumbs + soft bottom fade, generous breathing room, consistent 20dp outer corners / 12dp inner corners, hairline `outlineVariant` dividers only where useful, dark-mode contrast via `surfaceContainer` cards on `surface` backdrop.
- **Strict MaterialGlass compliance**: glass on floating chrome only (top bar, composer, lens bar, search bar, floating actions); scrolling answers on opaque `surfaceContainer`/`surfaceContainerLow` surfaces. Never put `.glass` on lane cards.
- **Zero AI slop** (instant deductions): no emojis; no indigo→violet gradients; no gradient-clipped text; no glowing/pulsing status dots; no badge/pill spam (only functional chips: presets, models, turns); no pastel rounded icon tiles; no cards-inside-cards (except code blocks inside answers); no colored-left-border callouts; no kickers in ALL CAPS above headings; no "01 / 02 / 03" decorative markers; no marketing taglines ("Not just X — it's Y", "Unleash…"). Copy stays literal and short.

## Verified icons you may import

- `androidx.compose.material.icons.filled.*`: `Add, AccountCircle, ArrowBack (use AutoMirrored), ArrowDropDown, ArrowForward (AutoMirrored), Check, CheckCircle, Close, Delete, Edit, Home, Info, KeyboardArrowDown, KeyboardArrowUp, List, Lock, Menu, MoreVert, Person, PlayArrow, Refresh, Search, Send, Settings, Share, Star, ThumbUp, ThumbDown, Warning, Clear, ExitToApp, Stop, Bolt, Tune, MoreHoriz, EmojiEmotions, Psychology, Terminal, ViewAgenda, GridView, Compare, ViewColumn, ViewList, AutoAwesome, ChatBubble`
- `androidx.compose.material.icons.outlined.*`: `Stop, ContentCopy, Compare, ViewColumn, ViewList, Key, SwapHoriz, ExpandMore, Terminal, DarkMode, LightMode, Tune, Person, Image, Mic, Share, Translate, ViewCarousel, BookmarkBorder, Edit, Delete`
- `androidx.compose.material.icons.automirrored.filled.*`: `ArrowBack, ArrowForward, VolumeUp, Send`
- `Icons.Filled.Send` and `Icons.Filled.Stop` exist; `Icons.Outlined.Stop` also exists.

## Self-check before finishing

Re-read every file you wrote. Verify:
- Every `Glass*` call is inside a `GlassScope` receiver/scope; no `glass.glass` import.
- All 20 feature controls are present and call the right `fx.*`/`callbacks.*` functions with matching parameter types (e.g., `fx.onVote(provider, +1)`, `fx.onFontScaleChange((index + 1) % 4)`, `fx.onSearchChange(query)`, `fx.onSelectPreset(id)`, `fx.onRewriteLane(provider, "shorter")`).
- `StudioSheets(data, callbacks)` is called exactly once in your root.
- No unused imports referencing nonexistent symbols; no typo'd parameter names against `docs/STUDIO_SIGNATURES.txt`.
- Imports for `LocalIndication` = `androidx.compose.foundation.LocalIndication`; `fontScaleMultiplier` = `app.prism.ui.variant.fontScaleMultiplier`.
