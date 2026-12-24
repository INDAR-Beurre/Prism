# Deep Analysis: Implementing MaterialGlass in Prism

## 1. What MaterialGlass actually is (from source, not README guesses)

We cloned and studied `https://github.com/Rahkeen/MaterialGlass` (MIT license, commit at time of clone). It is explicitly *not* published as a Maven artifact — README calls it "an exploration, NOT a library". Its code is cleanly separated into three packages inside its `app` module, which we vendored under MIT license (see `LICENSE-MaterialGlass.txt`):

| Package (kept verbatim package `dev.supergooey.materialglass.*`) | Role |
|---|---|
| `glass/` | Rendering engine: `GlassScope`, `Modifier.glass`, `GlassGroup`, `GlassAppearance` (`sizedFor`), AGSL shader, backdrop capture |
| `components/` | `GlassButtonGroup`, `GlassIconButton`, `GlassSplitButton`, `GlassHorizontalFloatingToolbar`, `GlassFabMenu`, `GlassRadialMenu`, `GlassMediaControls` + `PressShape` / `PressSpring` |
| `ui/theme/` | `MaterialGlassTheme` (Material Kolor `DynamicMaterialExpressiveTheme` with `animate = true`, `MotionScheme.expressive()`), `Typography` (Google Sans Flex variable font with optical size axis `opsz` + IBM Plex Mono) |

### 1.1 The rendering pipeline (how the liquid glass illusion works)

1. **Scope capture, not window blur.** `GlassScope` is a `Box` backed by a custom `Modifier.Node` (`GlassScopeNode`, a `DrawModifierNode`). When it draws, `CapturedGlassBackdrop` records the scope's child content into an offscreen `GraphicsLayer` (`contentLayer`) and draws that layer to the screen.
2. **Glass elements lift into an overlay.** `Modifier.glass` registers a `GlassElementNode` with the enclosing `GlassScopeImpl`. The glass element's *own* content is captured in a separate layer; the glass shape itself is not drawn at its tree position, but rendered afterwards in `GlassScopeNode.draw()`.
   - Consequence: **glass always draws above non-glass content in the same `GlassScope`**, and ancestor alpha/clips/transforms between scope and glass element don't clip it. This is why MaterialGlass's rule "glass only on fixed floating chrome, never on scrolling content" is an architectural fact, not mere taste: a glass element inside a `LazyColumn` row gets lifted out of row clipping and draws on top of everything.
3. **SDF union + extrusion + refraction in AGSL.** `GlassScopeNode` groups elements by `GlassGroup` (batches capped at `MAX_GLASS_SHAPES = 8`) and runs one AGSL `RuntimeShader` per batch:
   - Each rounded rect (per-corner `GlassCorners` radii) becomes a signed distance function. Shapes in a group blend via **smooth union** controlled by `GlassGroup.mergeRadius` + per-element `mergeRadius` — two neighbors bridge when merge radius exceeds twice their gap.
   - The SDF is extruded into a beveled 3D height field (`bevelWidth`, `extrusion`), normals computed from the gradient, and the backdrop sampled with normal-based offsets (`strength`) plus channel offsets for **chromatic aberration** (`aberration`) and optional pre-blur (`blurRadius`), tinted by `tint` (alpha = tint strength).
4. **Bevel sizing scales with piece height.** `GlassAppearance.sizedFor(height)` interpolates bevel and extrusion across anchors `(32dp→6dp/2.5dp, 40dp→8dp/3dp, 56dp→12dp/4dp, 96dp→20dp/6dp)`. Using `GlassAppearance().sizedFor(60.dp)` on a custom composer pill makes its bevel proportional to its height instead of warped.

### 1.2 Motion and touch grammar (docs/appearance.md + docs/motion.md)

- **Pills at rest, morph on press.** Rest corner = `height / 2`. On press, `PressSpring` animates an `Animatable(0f)` to `1f` (with 0.75 release threshold so quick taps still play the full press), and `PressShape.corner(height)` morphs all corners to one even rounded rect (8dp at 32dp tall … 16dp at 56–64dp, 20dp at 96dp) while scaling uniformly **1.12×**. `scale` passed to `.glass(...)` scales radii together, so MaterialGlass components divide corner radius by scale.
- **Read animations in draw/layout, not composition.** `PressShape` values feed `Modifier.glass(...)` draw parameters so a press re-lays-out/draws rather than recomposing text. No ripples (`indication = null` with `MutableInteractionSource`).
- **Merge only while traveling.** Merge radius is **0 at rest**. When items fly out of an anchor (FAB menu, floating toolbar, split button expansion), merge radius follows a bell curve `merge = TravelMerge × 4t(1 − t)` (peaks mid-flight, 0 at endpoints). No gooey blob sitting still.
- **Progress uses Material's wavy indicator.** `LinearWavyProgressIndicator` from Material 3 Expressive — glass never masquerades as a progress bar.
- **One color family per screen.** `primaryContainer` (75% alpha tint) for resting glass pieces, `primary` for active accent, content colors drawn crisply on top.

### 1.3 Platform requirements & performance realities

- **minSdk 34 (Android 14).** `GlassBackdrop` uses `RenderEffect` + `GraphicsLayer` pipelines and the project's Compose 1.13 stack (with progressive blur dependencies) compiles against `compileSdk 37.1` (`compileSdk { version = release(37) { minorApiLevel = 1 } }` — exact syntax from MaterialGlass).
- **GPU shader cost.** MaterialGlass's own `AGENTS.md` notes glass cost is almost entirely GPU fragment shading. On an emulator with `swiftshader_indirect` (software GLES), refraction renders *correctly* (verified on our API 34 emulator screenshots) but slower than a physical Adreno/Mali GPU.
- **Prism budget.** With three models streaming simultaneously, we:
  - Cap visible `.glass` shapes on screen to a handful of fixed controls (never per-response-item glass cards).
  - Throttle stream text state commits to ~45 ms intervals (~22 updates/sec) so Compose recomposition + SDF redraw coexist smoothly.
  - Keep scrolling response text on **opaque Material You tonal `Surface`s** — legibility for code, tables, and long prose is never sacrificed to frosted blur.

## 2. How Prism maps MaterialGlass onto multi-AI comparison

1. **Backdrop with real optical content:** `PrismBackdrop` draws inside `GlassScope` (so it enters `contentLayer` capture) using theme-derived tonal washes (`primary`/`tertiary`/`secondary` at low alpha) and a crisp 22dp dot lattice (`surface` background). Scrolling response sheets pass under the floating glass composer and mode switcher, visibly bending and refracting text edges and dots.
2. **Typography:** Google Sans Flex throughout `MaterialTheme.typography` (`Typography` from MaterialGlass), IBM Plex Mono (`plex`) for model IDs, latency, and token counts — avoiding generic Inter/Roboto AI-app sameness.
3. **Color:** Material Kolor `DynamicMaterialExpressiveTheme` (`TonalSpot` default, `Expressive` optional) with seed or dynamic wallpaper colors. Brand colors for OpenAI/Anthropic/Google are restricted to tiny `ProviderMark` geometric marks (18–20dp), never competing page backgrounds.
4. **Honest constraints documented:** Requires Android 14+ (API 34). Not claiming MaterialGlass supports older Android — an API 26 static-blur fallback would dilute the exact AGSL refraction texture the user specifically loves.

## 3. Auth & "each model thinks it's talking only to you" architecture

The user wants to sign in with Google, ChatGPT, and Claude, and have each respond as if used alone.

**Clean 1:1 transcripts (`Transcript.forProvider`):** each model receives only (a) the user's questions and (b) *its own* previous assistant answers. Competitor answers are never placed in its context (verified by unit test `each provider only sees its own previous answers`). The system prompt is a neutral assistant instruction (plus Claude Code's required identity block on subscription OAuth, which Anthropic mandates for OAuth tokens). Nothing in the prompt says "you are one of three models being compared."

**Three connection paths per provider:**

| Provider | Subscription / account OAuth (PKCE S256, Chrome Custom Tab + local `127.0.0.1` `ServerSocket` loopback + manual paste fallback) | Standard API key |
|---|---|---|
| ChatGPT | OpenAI Codex public client `app_EMoamEEZ73f0CkXaXp7hrann` via `auth.openai.com/oauth/authorize` → `chatgpt.com/backend-api/codex/responses` SSE with `originator: codex_cli_rs`, `OpenAI-Beta: responses=experimental`, `chatgpt-account-id` extracted from JWT, `store: false` | `api.openai.com/v1/responses` SSE with Bearer key |
| Claude | Claude Pro/Max client `9d1c250a-e61b-44d9-88ed-5944d1962f5e` via `claude.ai/oauth/authorize` (loopback `localhost:<port>/callback` or copy-code `platform.claude.com/oauth/code/callback`) → `api.anthropic.com/v1/messages` SSE with `anthropic-beta: claude-code-20250219,oauth-2025-04-20`, `user-agent: claude-cli/...` | `api.anthropic.com/v1/messages` SSE with `x-api-key` |
| Gemini | Google OAuth installed-app client (configured via `local.properties` → `BuildConfig`, loopback `127.0.0.1:<ephemeral>/oauth2callback`) → Code Assist `loadCodeAssist` + automatic free-tier `onboardUser` project provisioning (polls operation LRO) → `cloudcode-pa.googleapis.com/v1internal:streamGenerateContent?alt=sse` (handles `response` wrapper and `thought` parts) | `generativelanguage.googleapis.com/v1beta/models/...:streamGenerateContent?alt=sse` with `x-goog-api-key` |

- **Token lifecycle:** access tokens refreshed proactively 3–5 min before expiry and reactively once on HTTP 401, serialized under per-provider `Mutex` so concurrent lanes never race rotating refresh tokens. Token responses (`refresh_token` rotation) persisted atomically.
- **Secrets storage:** `KeystoreVault` encrypts every token and API key with AES-256-GCM using a non-exportable Android Keystore key. `allowBackup=false` in manifest. Error strings redact body lengths (no token dumping).
- **Terms transparency:** subscription OAuth uses the same public-client flows as each vendor's official CLI; plans' own rate limits and terms apply (e.g. Google's unpaid-services data-use terms, OpenAI/Anthropic plan limits). The UI states this plainly and offers official API keys as the unrestricted billing alternative.
