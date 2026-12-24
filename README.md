# Hyle Design System

> *Hyle* (ὕλη) — Aristotle's word for matter: pure potentiality awaiting form.

A **cross-platform** design system governed by one law:

> **State is SHOWN by material behavior, never SAID by language.**

No status words, no spinners. Hyle tells the truth about *computation* through
material. A single set of design tokens is the source of truth and compiles to
**Android, web, and iOS** from `tokens/*.json`.

Start with [docs/HYLE.md](docs/HYLE.md), the written contract, and `public/hyle/index.html`, the same thing
working.

## One monorepo, two render sides

```
tokens/*.json   ──►  scripts/build-tokens.js (Style Dictionary)  ──►  every platform
(W3C DTCG)
   │
   ├─► Android   hyle/src/main/java/com/asystemofcells/hyle/tokens/HyleTokens.kt   (Kotlin, Argb)
   │             hyle/src/main/res/values/hyle_tokens_*.xml               (colors / dimens)
   ├─► Web       build/web/tokens.css · _tokens.scss · tokens.js
   ├─► iOS       build/ios/Tokens.swift
   └─► Apple     apple/HyleTokens (Swift package, committed; see apple/README.md)
```

### Android side — `:hyle` (the native render contract)

The publishable Kotlin library (`com.asystemofcells:hyle:0.1.0`): the hand-authored
contract — `Finish` (Reflective / Radiant), `Pulse` ("heartbeat, not weather"),
`RadiantHues` — **plus** the generated `HyleTokens` object compiled from the
shared token source. `:hyle-probe` is the on-device render harness, and
`:wallpaper` ([Hyle Worlds](wallpaper/)) is a Brutalist **live wallpaper** that
runs the Form-World raymarcher (the procedural worlds) as an OpenGL ES 2.0
`WallpaperService`, themed from the same tokens.

```bash
./gradlew :hyle:test                 # JVM token tests
./gradlew :hyle:publishToMavenLocal  # prove it stands alone as com.asystemofcells:hyle:0.1.0
```
Requires an Android SDK (`local.properties` → `sdk.dir`), JDK 17.

### `:crash-recovery` — **MOVED** to Shared-Libraries-asoc

> **This module is now a tombstone.** The real implementation lives in
> [`mbaliga/Shared-Libraries-asoc`](https://github.com/mbaliga/Shared-Libraries-asoc)
> as `com.asystemofcells:crash-recovery:1.5.0`. See [crash-recovery/MOVED.md](crash-recovery/MOVED.md)
> for the migration steps.

It was always a reliability utility rather than a design-system dependency — **zero dependency
on `:hyle`**, no Compose, no Material, plain `android.widget` views only — precisely so that apps
which must never depend on Hyle (Animalcules, Clackpad — Personal-Tracker DECISIONS.md **D-L**)
could still use it. D-O put it in this repo because there was nowhere else to put it.

That left those apps carrying the **entire Hyle submodule** to reach a module with nothing to do
with Hyle. Shared-Libraries-asoc is the neutral home that removes the contradiction (**D-V**,
superseding D-O).

What remains here keeps the `com.asystemofcells:crash-recovery` coordinate resolvable so that composite
substitution still matches and consumers get an actionable compile error naming the new home,
rather than an unhelpful `Could not find com.asystemofcells:crash-recovery`. It deliberately does **not**
fail at configuration time — Gradle configures every project in an `includeBuild`, so that would
break consumers who only use `:hyle`.

```bash
./gradlew :crash-recovery:assembleRelease   # the tombstone still has to build for consumers
```

### Web side — tokens, Lit components & Storybook

The current controls are plain custom elements in [`src/hyle`](src/hyle): capsule, cells, switch, light,
loaders, voice and theme, with no dependencies. The older **Lit** elements consume the same tokens. Their two
material layers:

- **The Field** (`<hy-field>`) — the living layer *behind the pane to indicate
  movement*; hosts the **Form-World** WebGL engine ([`field/`](field/)).
- **The Pane** (`<hy-pane>`) — frosted glass over the Field, carrying readable
  controls (its old `<hy-chip>`, `<hy-button>` and `<hy-input>` are retired in favour of `<hy-cells>` and `<hy-capsule>`).
- **The Tactile Kit** ([`kit/`](kit/)) — the physical-control language ("soft
  brutalism"): knobs, faders, toggles, crater buttons, meters in honest materials.

```bash
npm install
npm run tokens:build   # compile tokens → :hyle module + build/{web,ios}
npm run storybook      # browse the Field, Pane, tokens, components at :6006
```

#### Component inventory

| Group     | Elements                                                                 |
| --------- | ------------------------------------------------------------------------ |
| Material  | `hy-field` · `hy-pane`                                                    |
| Controls  | `hy-chip` · `hy-button` · `hy-input` · `hy-slider`                        |
| Tactile   | `hy-knob` · `hy-fader` · `hy-toggle` · `hy-key` · `hy-joystick` · `hy-dial` · `hy-transport` |
| Displays  | `hy-meter` · `hy-vu` · `hy-waveform` · `hy-screen`                        |
| Surfaces  | `hy-card` · `hy-grille` · `hy-jack`                                       |

Two larger, app-specific pieces from the Tactile Kit are intentionally **left
living in [`kit/`](kit/)** rather than reimplemented as components: the full HSL
**colour picker** (ring/slice/palette) and the **folders** browser. They're
better used as references or embedded whole than distilled into primitives.
Mock apps that compose the components live under **Storybook → Mock Apps**.

## Project layout

| Path                      | What it is                                                       |
| ------------------------- | ---------------------------------------------------------------- |
| `tokens/`                 | **Source of truth** — W3C DTCG tokens (field, ink, accent, motion). |
| `scripts/build-tokens.js` | Style Dictionary pipeline → Kotlin / Android res / web / iOS.     |
| `hyle/`                   | Android library: `Finish`/`Pulse`/`RadiantHues` + generated tokens. |
| `hyle-probe/`             | Android on-device render harness.                                |
| `wallpaper/`              | **Hyle Worlds** — Brutalist live wallpaper (Form-World via GLES2).|
| `src/components/`         | Lit web components, one folder per component, with stories.      |
| `field/`                  | The Form-World engine + its README / ARCHITECTURE / ROADMAP.     |
| `kit/`                    | The Tactile Kit (physical-control language) + its README.        |
| `public/`                 | Engine + kit served to Storybook (`<hy-field>`, Tactile Kit story). |
| `docs/PHILOSOPHY.md`      | Hyle — Ethos & Lineage (the theory behind the law).              |
| `docs/PORTING_PLAN.md`    | Multi-platform porting plan (Ubuntu Touch, Linux, iOS/iPadOS, macOS, Windows) — a plan only, nothing built. |
| `stories/`                | Storybook Introduction + Foundations (token) docs.               |
| `build/`                  | **Generated** web/iOS token artifacts (git-ignored).             |
| `assets/primitives/`      | Raw third-party icon/logo reference pack — not wired into components or Storybook. See `assets/primitives/LICENSE-NOTE.txt`. |
| `assets/baliga-portfolio-assets/` | Scaffold for your own logos — mdhv.xyz, the asystemofcells brand, and per-product folders. Empty until real assets are added; see its own `README.md`. |

## Shared tokens, one source

Tokens use the [W3C DTCG](https://www.designtokens.org/) format. Colours carry
alpha; dimensions are stored **unitless** so each platform applies its own unit
(`dp`/`sp` Android · `px` web · `pt` iOS); durations compile to `ms` on web and
`Int` on Kotlin. Editing a token and running `npm run tokens:build` updates the
Kotlin `HyleTokens`, the Android resources, the web CSS, and the iOS Swift at once.

The provenance hues are aligned across platforms: `provenance.native`
(`#C7EF9E`) matches `RadiantHues.RADIUM`, `provenance.cloud` (`#35E0FF`) matches
`RadiantHues.COLD_CYAN`.

Fractional dimensions (e.g. `font.size.micro` = 9.5) compile to a rounded `Int` AND an
exact `...Exact: Float` constant on Kotlin (`HyleTokens.Dimension.fontSizeMicroExact`).

### Desktop-parity foundations (wave W0, see `CHANGELOG.md`)

`HyleSlope`, `HyleRoles` (dark from tokens, light PROPOSED), the `HyleMark` glyph set,
`hyleGlow` / `hyleStatusPulse`, `HyleDensity`, and the pure helpers `HyleCodeTextSize`,
`HyleGestureGuard`, `planTabWindow`, `pickMarker`. JVM-tested; look and feel are
owner-verified on a device (the probe's Foundations tab).

### Desktop-parity atoms A (wave W1a, see `CHANGELOG.md`)

`HyleStatusLabel` + `HyleStatuses` (nine shared words) + `HyleFileChangeMark`,
`HyleProvenanceMark` (+ `Provenance.Network`), `HyleCheckbox`, `HyleToggle` words,
`HyleOptionToggle`, `HyleSegmentedMeter` (+ `hyleStripes`), `HyleKey` + `HyleModifierMachine`.
Every state keeps a glyph AND a word. JVM-tested logic; gestures, key repeat, haptics,
TalkBack phrasing and render are owner-verified (probe tab "Atoms A").

### Desktop-parity composites B (wave W3b, see `CHANGELOG.md`)
`HyleSplitPane` / `HyleSplitDivider` / `HylePaneFrame`, `HyleMatchText`, `HyleWrapGutter`,
`HyleStepper` / `HyleLadderStepper`. Pure logic is JVM-tested; pointer, key, glow and TalkBack behaviour
are owner-verified (probe tab "Composites B").

### Desktop-parity layout A (wave W2a, see `CHANGELOG.md`)

`HyleConfirmDialog` + `planHyleConfirm` (safe first and focused, risky last and outlined, tick or
typed gate), `HyleBanner` (persistent notice, up to three actions, ERROR is assertive),
`HyleChoiceCard` + `HyleChoiceGroup` (radio card with SELECTED / NOT AVAILABLE words) and
`HyleCardTone` on `HyleCard`. JVM-tested logic; scrim, IME, focus restoration, Back and TalkBack
are owner-verified (probe tab "Layout A").

### Desktop-parity component set (waves W0 to W3, summary)

Added in waves W0 to W3, all additive and default-compatible (see `CHANGELOG.md` for each wave):
foundations (`HyleSlope`, `HyleRoles`, `HyleMark`, `hyleGlow`, `HyleDensity`), atoms (`HyleStatusLabel`,
`HyleFileChangeMark`, `HyleProvenanceMark`, `HyleCheckbox`, `HyleOptionToggle`, `HyleSegmentedMeter`,
`HyleKey`, `HyleTypedConfirmField`, `HyleSnackbar`, `HyleButton` style/tone, `HyleField` slots), layout
(`HyleConfirmDialog`, `HyleBanner`, `HyleChoiceCard`, `HyleCardTone`, `HyleTree` / `HyleContextMenu` /
`HyleSlashTabBar` / `HyleSegmentedToggle` options) and composites (`HyleTabStrip`, `HyleSwipeActionRow`,
`HyleInlineNameRow`, `HyleSplitPane`, `HyleMatchText`, `HyleWrapGutter`, `HyleStepper`). Rule for every
state: a drawn glyph AND a word, never hue or glow alone. Light roles are PROPOSED, not adopted.
`:hyle-probe` opens on an index grouped by wave with theme / density / font scale / reduced motion / RTL
toggles; `-Dhyle.renders=true` also writes Robolectric PNGs. Which core file adopts what, the default
flips awaiting owner approval and the device checklist: `docs/CORE-ADOPTION.md`.

### Accessibility (hard gates from the ethos)

- Provenance must **never** carry meaning by colour alone — pair every hue with a
  second non-colour channel (form, motion, position, icon). WCAG 1.4.1.
- UI surfaces sit at `#121212`-class, never pure black, to reduce halation.
- Verify ≥4.5:1 text / ≥3:1 non-text contrast per theme with real testing.

## Scripts

| Script                    | Does                                              |
| ------------------------- | ------------------------------------------------- |
| `npm run tokens:build`    | Compile tokens for every platform.                |
| `npm run storybook`       | Run Storybook (rebuilds tokens first).            |
| `npm run build-storybook` | Static Storybook build into `storybook-static/`.  |
| `./gradlew :hyle:test`    | JVM token tests for the Android library.          |

> Both large authored artifacts (the Form-World engine and the Tactile Kit) are
> **generated/standalone HTML** — see their own READMEs under `field/` and `kit/`.
