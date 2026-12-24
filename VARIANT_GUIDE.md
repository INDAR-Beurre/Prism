# Prism Variation Author Guide — READ IN FULL BEFORE WRITING CODE

You are building **one design variation** of **Prism**, a real Android app that sends the same question to **ChatGPT, Claude, and Gemini at the same time** and lets the user compare the three answers.
Prism's entire visual identity is **Material Glass** (`https://github.com/Rahkeen/MaterialGlass`): Material 3 Expressive color roles, shapes, and spring motion fused with real AGSL liquid-glass refraction. The MaterialGlass engine and components are vendored and compile in this project.

## Your deliverable

Write a Kotlin implementation of `app.prism.ui.variant.VariantEntry` in your assigned package:
- Folder: `app/src/main/java/app/prism/ui/variants/vN/` (where `N` is your assigned number 1..6)
- Package: `app.prism.ui.variants.vN`
- Entry class/object: `object VariantVN : VariantEntry` (e.g. for N=3: `object VariantV3 : VariantEntry`, with `override val id: String = "v3"`).
- You MAY create additional private/internal helper files ONLY inside your own `vN/` folder.
- Your `Content(data, callbacks, modifier)` MUST render **both pages** cleanly:
  - `data.page == VariantPage.Compare`: the comparison experience. Shows the user's question (`data.prompt`), the three model answers (`data.lanes`, always in order `[CHATGPT, CLAUDE, GEMINI]`), floating glass controls, and a way to type & send a follow-up question (a text input + send button that calls `callbacks.onSend(text)`).
    - When `data.streaming == true`, lanes have `LaneStatus.STREAMING` (or DONE) — render live streaming feedback (Material wavy progress indicator, streaming cursor, partial text, stop button calling `callbacks.onStopAll()` or `callbacks.onStopLane(lane.provider)`). When `false`, lanes are `DONE` — show subtle completion metadata (elapsed seconds, model id or concise token info — keep it quiet, one line max).
  - `data.page == VariantPage.Connect`: the sign-in / connection management experience. Shows the three providers from `data.connections` (`ProviderConnection`: `provider`, `authMethod` (`NONE`, `OAUTH_SUBSCRIPTION`, `API_KEY`), `accountLabel`, `modelId`, `isConnected`). Two providers are connected via subscription OAuth in the demo data and Gemini is disconnected.
    - Disconnected provider must offer a prominent **"Sign in with Google" / "Sign in with ChatGPT" / "Sign in with Claude"** button calling `callbacks.onSignInOAuth(provider)` AND an expandable or secondary **"Use API key"** option (with a `TextField` in `remember` state and a save button calling `callbacks.onSaveApiKey(provider, key)`). Connected rows show the account label, selected model (allow picking/changing model via `callbacks.onModelChange(provider, model)` or local dropdown), and Disconnect (`callbacks.onDisconnect(provider)`).
    - Include a brief honest note that account sign-in uses the provider's subscription plan (like its official CLI) or you can use a standard API key. Include a back button calling `callbacks.onBackFromConnect()`.
- Make controls genuinely interactive with local `remember` state (selected tab, layout mode toggle, expanded key field, text field input, etc.). Wire buttons to `callbacks.*` as specified — never leave dead decorative buttons.

## Hard build & sandbox rules (critical — violations break the build for everyone)

1. **DO NOT run `./gradlew`, `gradle`, `adb`, `emulator`, `git`, `kotlinc`, or any build/device command.** Do NOT launch subagents. We compile all 6 variations together centrally.
2. **ONLY create/edit files inside `app/src/main/java/app/prism/ui/variants/vN/`.** Never touch shared files, build files, `VariantRegistry.kt`, `DemoData.kt`, or other variants.
3. Use ONLY Kotlin + Jetpack Compose APIs that exist in this project. Compose BOM `2026.12.00`, `material3:1.5.0`, `material-icons-extended:1.7.8` are available. No new Gradle dependencies. Do not use `accompanist`, `coil` (not needed), `material-icons` auto-mirrored names you aren't sure of. Stick to verified icons (list below).
4. Keep code clean and self-contained. No `@Preview` functions required, no top-level `main()`. Do not reference `android.R` or resources that don't exist — draw simple vector shapes or use Compose icons and `app.prism.ui.glass.ProviderMark`.
5. Every `Modifier.glass(...)`, `GlassIconButton(...)`, `GlassButtonGroup(...)`, `GlassSplitButton(...)`, `GlassHorizontalFloatingToolbar(...)`, and `GlassPill(...)` is an **extension on `GlassScope`**:
   - Call them ONLY inside `GlassScope { ... }` (or inside a function declared `fun GlassScope.MyThing(...)`).
   - **NEVER** write `import dev.supergooey.materialglass.glass.glass` — that import does NOT exist. Inside a `GlassScope` scope block, `Modifier.glass(...)` resolves automatically!

## Required reading (files on disk — read them before coding)

- `app/src/main/java/app/prism/ui/variant/VariantContract.kt` and `app/src/main/java/app/prism/ui/variant/DemoData.kt`
- `app/src/main/java/app/prism/core/model/Models.kt`
- `docs/MATERIALGLASS_SIGNATURES.txt` (exact signatures of vendored glass components)
- `app/src/main/java/app/prism/ui/glass/PrismBackdrop.kt`, `app/src/main/java/app/prism/ui/glass/BrandMarks.kt`, `app/src/main/java/app/prism/ui/glass/GlassPill.kt`, `app/src/main/java/app/prism/ui/glass/MarkdownText.kt`
- `docs/materialglass-rules.md` (exact MaterialGlass appearance and motion rules)
- For the full glass engine API, read `app/src/main/java/dev/supergooey/materialglass/glass/GlassScope.kt` and `GlassAppearance.kt` (`GlassAppearance().sizedFor(height)`).

## MaterialGlass design rules you MUST follow

1. **Glass floats above content — never on scrolling content.** Put `.glass(...)` and `Glass*` components ONLY on fixed/floating chrome: bottom composer pill, floating mode switcher (`GlassButtonGroup`), top-right floating action buttons (`GlassIconButton`), floating toolbars (`GlassHorizontalFloatingToolbar`), FAB menus, or fixed floating Connect-page CTA bars. Scrolling answer sheets/panes use Material You **tonal `Surface`s** (`surface`, `surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh`) with crisp text contrast.
2. **Draw the backdrop inside `GlassScope`.** Structure your screen like:
   ```kotlin
   GlassScope(modifier = modifier.fillMaxSize()) {
       Box(Modifier.fillMaxSize()) {
           PrismBackdrop() // draws inside GlassScope so glass refracts dot grid + tonal washes
           // Scrolling content (Column.verticalScroll or LazyColumn) with top/bottom contentPadding
           // so content can scroll under floating glass chrome without getting permanently hidden.
           // Floating glass chrome aligned at BottomCenter / TopCenter / TopEnd etc.
       }
   }
   ```
   Note: glass draws in an overlay **above** non-glass content in the same `GlassScope`. Give scrollable areas enough `contentPadding` (e.g. top 96.dp for a floating top bar, bottom 132.dp for a floating composer) so nothing is permanently obscured.
3. **One color family per screen.** Default to `primaryContainer` / `onPrimaryContainer` for resting glass pieces and `primary` / `onPrimary` for active accent pieces (`GlassButtonGroupDefaults.primaryColors()` does this automatically). Do NOT mix primary/secondary/tertiary glass families in adjacent controls.
4. **Press & shape language:** Pills at rest (corner = half height). Sizes: `GlassButtonSize.Small` = 40dp (good for segmented switchers), `GlassButtonSize.Medium` = 56dp (good for icon buttons and main composer). For custom `.glass` shapes use `appearance = GlassAppearance().sizedFor(yourHeight)` and `tint = containerColor.copy(alpha = 0.75f)`. Progress indication uses Material's wavy indicator (`androidx.compose.material3.LinearWavyProgressIndicator`, annotate your function with `@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)`), never glass progress bars.
5. **Typography & Brand:** `MaterialTheme.typography` is Google Sans Flex; `dev.supergooey.materialglass.ui.theme.plex` is IBM Plex Mono (great for model IDs, latency, code). Headings get emphasis from weight, not huge sizes. Use `app.prism.ui.glass.ProviderMark(provider = lane.provider, size = 18.dp, color = ...)` for brand identity — never emojis and never text labels like "🤖". Use provider accent colors sparingly (tiny marks or active indicators), not giant colored backgrounds that fight the Material You palette.
6. **Dark/light correctness:** Use `MaterialTheme.colorScheme` roles everywhere; never hardcode `Color.White` backgrounds or `Color.Black` text.

## KILL AI SLOP — strict aesthetic discipline

Judges will explicitly score how much AI slop your design looks like. These are instant deductions:
- **NO emojis anywhere** in code, strings, labels, or icons.
- **NO glowing status dots** (`Modifier.shadow` glow, blurred circles pulsing), NO neon indigo-to-violet gradients, NO gradient-clip text.
- **NO badge/pill spam.** One quiet metadata line per response (`6.4s · 486 tokens` or `Streaming`) — not 3 stacked rounded badges per header.
- **NO pastel rounded-square icon tiles** on every provider row/header. Use `ProviderMark` plainly at 18–22dp next to the provider name.
- **NO colored-left-border callout boxes** (4.dp accent bar on left of a card) and NO `01 / 02 / 03` section numbering, NO ALL-CAPS kickers like `COMPARE MODELS` above headings.
- **NO cards inside cards.** Avoid nesting bordered Surface inside Surface inside Surface. Use clean flat tonal surfaces separated by 8–12dp of space or hairline `HorizontalDivider` (`outlineVariant`).
- **NO marketing/AI copy voice:** never write "Not just X — it's Y", "Unleash the power of...", "The best of both worlds", or taglines on the Compare screen. Label things literally (`Ask all three`, `Connections`, `Send to`, `Connected via ChatGPT Plus`, etc.). Short, specific, calm copy.
- Prefer **clean flat Material You surfaces + authentic floating MaterialGlass controls** over fake frosted cards everywhere. If everything is translucent glass, nothing is legible and it looks like generic web glassmorphism slop.

## Verified icons you can safely use

`androidx.compose.material.icons.Icons` core (`Icons.Filled.*` or `Icons.Default.*`):
`Add, AccountCircle, ArrowBack, ArrowDropDown, ArrowForward, Check, CheckCircle, Close, Delete, Done, Edit, Home, Info, KeyboardArrowDown, KeyboardArrowLeft, KeyboardArrowRight, KeyboardArrowUp, List, Lock, Menu, MoreVert, Person, PlayArrow, Refresh, Search, Send, Settings, Share, Star, Warning, Clear, ExitToApp`
`Icons.Outlined` from material-icons-extended (verified present):
`Icons.Outlined.Stop, Icons.Outlined.ContentCopy, Icons.Outlined.Compare, Icons.Outlined.ViewColumn, Icons.Outlined.ViewList, Icons.Outlined.Key, Icons.Outlined.SwapHoriz, Icons.Outlined.ExpandMore, Icons.Outlined.Terminal, Icons.Outlined.DarkMode, Icons.Outlined.LightMode, Icons.Outlined.Tune`
For `ArrowBack` prefer `Icons.AutoMirrored.Filled.ArrowBack` or `Icons.Filled.ArrowBack` (both compile; `Icons.AutoMirrored.Outlined.Send` also exists — if unsure use `Icons.Filled.Send`).

## Shared helpers you should reuse

- `MarkdownText(markdown = lane.text, onCopyCode = { callbacks.onCopy(it) }, showCursor = lane.status == LaneStatus.STREAMING, modifier = ...)` — renders Markdown headings, bold, inline code, fenced code blocks with header + copy button, lists, blockquotes, and tables cleanly on tonal surfaces.
- `PrismBackdrop()` — draws the MaterialGlass ambient dot-grid backdrop inside `GlassScope`.
- `ProviderMark(provider, color = MaterialTheme.colorScheme.onSurface, size = 18.dp)` — clean geometric brand marks.
- `GlassPill(onClick = ..., height = 56.dp, containerColor = ..., contentColor = ...) { ... }` — custom pressable glass pill (must be called inside `GlassScope`).
- `formatSeconds(ms)` in `app.prism.ui.glass` formats latency like `6.4s`.
