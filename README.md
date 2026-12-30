# Hyle Design System

> *Hyle* (ὕλη) — Aristotle's word for matter: pure potentiality awaiting form.

A **cross-platform** design system governed by one law:

> **State is SHOWN by material behavior, never SAID by language.**

No status words, no spinners. Hyle tells the truth about *computation* through
material. A single set of design tokens is the source of truth and compiles to
**Android, web, and iOS** from `tokens/*.json`.

Start with [docs/HYLE.md](docs/HYLE.md), the written contract, and `page/built/index.html`, the same thing
working.

## Use it on the web

Nothing to build and nothing else to fetch. Hyle is not on npm yet, so install it from this repository:

```bash
npm install github:mbaliga/Hyle-Design-System
```

With any bundler that reads CSS (Vite, esbuild, webpack, Parcel):

<!-- samples/web-quick-start/main.js -->
```js
import 'hyle-design-system/hyle.css';
import 'hyle-design-system';

document.querySelector('hy-cells').addEventListener('click', () => console.log('Published'));
```

<!-- samples/web-quick-start/index.html -->
```html
<!doctype html>
<html lang="en">
  <body style="background: var(--hy-ground); color: var(--hy-ink)">
    <hy-cells><button data-act="send" data-form="primary">Publish</button></hy-cells>
    <script type="module" src="./main.js"></script>
  </body>
</html>
```

Without one, link the two files straight from the package:

<!-- samples/web-quick-start/no-bundler.html -->
```html
<!doctype html>
<html lang="en">
  <head><link rel="stylesheet" href="./node_modules/hyle-design-system/web/hyle.css"></head>
  <body style="background: var(--hy-ground); color: var(--hy-ink)">
    <hy-cells><button data-act="send" data-form="primary">Publish</button></hy-cells>
    <script type="module" src="./node_modules/hyle-design-system/web/hyle/index.js"></script>
  </body>
</html>
```

What to know before you build with them:

- **Your nodes stay yours.** A control adds its own drawing beside what you put in it and moves nothing, so React, Vue and
  the rest can go on changing it. Values, options, words and `disabled` can change at any time. Tried in React 19 and Vue 3.
  A control shows what was pressed at once and then tells you. If your app says no, call `preventDefault()` on `hy-change` and it
  goes back. For types in React, add `import type {} from 'hyle-design-system/react'` once.
- **Forms.** `name`, `value`, `required`, `disabled`, `<label>`, a reset and `checkValidity()` work as they do on the browser's
  own, and a `<button>` alone in `hy-cells` submits its form unless you give it `type="button"`. Every one of them shows what
  `setCustomValidity` says.
  In React and Vue a reset goes back to the last value your app gave, and `hy-change` tells you when that changed something.
- **Narrow screens.** A group that does not fit stands up by itself, and long names take more lines.
- **Right to left** follows `dir`.
- **A strict content policy** needs no exception for the controls: `script-src 'self'; style-src 'self'` is enough. Put
  `data-hy-strict` on `<html>` and the browser logs nothing either. Trusted Types are not supported yet.
- **Shadow roots.** A control inside one dresses it.
- **Copied markup.** A page that is cloned, saved and put back, or brought up to date in place, as Turbo and htmx do, keeps one
  of each control, whole.
- **Room to open.** A menu or a list opens over the whole page, so a dialog or a box that scrolls does not cut it off. In a browser
  without `popover` (before 2024) it opens inside its parent.
- **On a server** the package loads and does nothing. The controls start in the browser.
- **Light and dark can meet.** `data-theme` on any part of a page changes that part. In a shadow root, put it on the host.
- **Other languages.** The few words Hyle says itself are in `words`: `Object.assign(words, { needed: 'Requis' })`, at any
  time. On Android the words of the cell controls, fields, lists, toggle rows, stepper and theme switch are string resources whose
  names start with `hyle_`. The rest of the Android library still speaks English.

**What each one takes, and what it tells you.** Every attribute here is a property of the same name too, which is how React 19 and
Vue 3 set them. An empty choice or select sends nothing under its name. In `value` for a choice of `any`, commas part the values; for a value with a comma in it, set `values`. Events bubble. The fields, choices, selects and switches also fire the browser's
own `input` and `change`.

| Element | Attributes | Properties and methods | Events |
| --- | --- | --- | --- |
| `hy-cells` | `choice="one\|any"`, `name`, `value`, `required`, `disabled`, `label`, `hint`, `shape="square\|capsule"`, `size="large"`, `fill`, `mute`, `organism` | `value`, `values`, `checkValidity()`, `setCustomValidity()`, `work(promise, button?)` | `hy-change` `{ value, label, on }` · `hy-pick` `{ value, label }` from a menu |
| a `<button>` in it | `data-form="primary\|more\|open\|dormant"`, `data-act="send\|back\|copy\|join\|reduce\|find\|share\|keep\|remove"`, `data-where="local\|cloud"`, `data-menu="mv=Move,Copy"` (no commas in a label), `value`, `aria-checked="true"` if it starts chosen (or `aria-pressed` in a choice of `any`), `disabled` | | `click` |
| `hy-capsule` | `hint`, `needed`; everything else goes on your `<input>`, which can be any kind that takes typed text | `value`, `check`, `report()`, `settle()` | your input's own |
| `hy-select` | `options="A,B"` or `<option>`s, `name`, `value`, `required`, `disabled`, `label`, `placeholder`, `hint` | `value`, `checkValidity()`, `report()` | `hy-change` `{ value, label }` |
| `hy-switch` | `on`, `loss`, `name`, `value`, `required`, `disabled`, `label`, `hint` | `on`, `checked`, `checkValidity()` | `hy-change` `{ on, value, label }` |
| `hy-light` | `kind="local\|cloud\|open\|dead"`, `label`, `live` | | |
| `hy-mitosis` | `label` | `start(regions)`, `stage()`, `land(id)`, `stall(id)`, `fail(id)`, `clear()` | `hy-retry` `{ id }` · `hy-whole` |
| `hy-subsurface` | `on`, `kind="local\|cloud"`, `amount="0..1"` | | |
| `hy-theme` | | | `hy-theme` on `document` when the light, the accent or the theme changes, with `{ mode, theme }` |

Three functions go with them: `setMode('dark' | 'light' | 'auto')`, `wearTheme(theme, part?)`, and
`await confirmSheet('This lets it go for good.', 'Let it go')`, which answers `true` or `false`. `setSound(true)` turns the sounds on, and `setTouch(false)` stops a phone from
buzzing. The light and sound choices are kept in `localStorage`.

```js
const send = document.querySelector('hy-cells');                 // <hy-cells><button data-act="send">Publish</button></hy-cells>
const publish = async () => { const r = await fetch('/publish', { method: 'POST' }); if (!r.ok) throw new Error(r.statusText); };
send.addEventListener('click', () => send.work(publish()).catch(console.error));   // it says Done, or Did not work

const more = document.querySelector('#more');                    // <hy-cells id="more"><button data-form="more" data-menu="mv=Move,rm=Remove">More</button></hy-cells>
more.addEventListener('hy-pick', (e) => console.log(e.detail.value));   // mv or rm
```

If a server renders your markup and React or Vue takes it over in the browser, import Hyle after that has happened: the
controls add their drawing as soon as they load.

`hy-mitosis` covers the part of the page it stands in, so give that part `position: relative`. Its regions are boxes in that part's own
pixels, by name: `loader.start({ map: { x: 0, y: 0, w: 320, h: 180, label: 'Map' }, notes: { x: 0, y: 192, w: 320, h: 90, cloud: true } })`, and
then `loader.land('map')` when the map is there. If the part changes size, call `start` again. `hy-subsurface` is light alone: say in words, or with `aria-busy`, that work goes on.

Dark or light follows the system. Set `data-theme="dark"` or `"light"` on `<html>` to choose, and import
`hyle-design-system/themes/brine.json` with `wearTheme` to change everything else.

| Import | What it is |
| --- | --- |
| `hyle-design-system` | the controls, no dependencies, with types |
| `hyle-design-system/hyle.css` | tokens and the dark and light roles, all the controls need |
| `hyle-design-system/tokens` | every token as a JavaScript constant |
| `hyle-design-system/samples` | the older Lit elements; needs `lit`, `chroma-js` and `iwanthue` |

## Use it on Android

Hyle is not on Maven yet. Keep it beside your app and let Gradle build it. JDK 17, Android SDK 36, minSdk 31.

```bash
git submodule add https://github.com/mbaliga/Hyle-Design-System.git
```

<!-- samples/android-quick-start/settings.gradle.kts -->
```kotlin
// settings.gradle.kts
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = "quick-start"
includeBuild(providers.gradleProperty("hyle").getOrElse("Hyle-Design-System"))
```

<!-- samples/android-quick-start/gradle.properties -->
```properties
android.useAndroidX=true
```

<!-- samples/android-quick-start/build.gradle.kts -->
```kotlin
// build.gradle.kts of the module that draws
plugins {
    id("com.android.library") version "8.9.1"
    id("org.jetbrains.kotlin.android") version "2.1.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.0"
}

android {
    namespace = "com.example.quickstart"
    compileSdk = 36
    defaultConfig { minSdk = 31 }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.05.01"))
    implementation("androidx.compose.foundation:foundation")
    implementation("com.asystemofcells:hyle:0.3.0")
}
```

<!-- samples/android-quick-start/src/main/java/com/example/quickstart/Publish.kt -->
```kotlin
package com.example.quickstart

import androidx.compose.runtime.Composable
import com.asystemofcells.hyle.cells.HyleAct
import com.asystemofcells.hyle.cells.HyleCellButton
import com.asystemofcells.hyle.theme.HyleTheme
import com.asystemofcells.hyle.theme.HyleVerdict
import com.asystemofcells.hyle.theme.HyleWear

private val hyle = HyleTheme.HYLE.grow() as HyleVerdict.Grown

@Composable
fun Publish(onPublish: () -> Unit) = HyleWear(hyle) {
    HyleCellButton("Publish", onPublish, act = HyleAct.SEND, primary = true)
}
```

Every block above is a file in [`samples/`](samples/), installed or built from nothing on each change.

## What is in here

```
tokens/*.json   ──►  scripts/build-tokens.js (Style Dictionary)  ──►  every platform
(W3C DTCG)
   │
   ├─► Android   hyle/src/main/java/com/asystemofcells/hyle/tokens/HyleTokens.kt   (Kotlin, Argb)
   │             hyle/src/main/res/values/hyle_tokens_*.xml               (colors / dimens)
   ├─► Web       web/   (committed, what an install gets)
   ├─► iOS       build/ios/Tokens.swift
   └─► Apple     apple/HyleTokens (Swift package, committed; see apple/README.md)
```

### Android side: `:hyle`

The Kotlin library `com.asystemofcells:hyle`: the controls (`HyleCellButton`, `HyleCellChoice`, `HyleField` and the
rest), themes, the material contract (`Finish`, `Pulse`, `RadiantHues`) and the generated `HyleTokens`. `:hyle-probe`
is the on-device render harness, and `:wallpaper` ([Hyle Worlds](wallpaper/)) is a live wallpaper drawn from the same
tokens.

```bash
./gradlew :hyle:test                 # JVM tests
./gradlew :hyle:publishToMavenLocal  # prove it stands alone
```

### `:crash-recovery` — **MOVED** to Shared-Libraries-asoc

> **This module is now a tombstone.** The real implementation lives in
> [`mbaliga/Shared-Libraries-asoc`](https://github.com/mbaliga/Shared-Libraries-asoc)
> as `com.asystemofcells:crash-recovery:1.5.0`. See [crash-recovery/MOVED.md](crash-recovery/MOVED.md)
> for the migration steps.

It was always a reliability utility rather than a design-system dependency — **zero dependency
on `:hyle`**, no Compose, no Material, plain `android.widget` views only — precisely so that apps
which must never depend on Hyle could still use it. It was put in this repo because there was nowhere else to put it.

That left those apps carrying the **entire Hyle submodule** to reach a module with nothing to do
with Hyle. Shared-Libraries-asoc is the neutral home that removes the contradiction.

What remains here keeps the `com.asystemofcells:crash-recovery` coordinate resolvable so that composite
substitution still matches and consumers get an actionable compile error naming the new home,
rather than an unhelpful `Could not find com.asystemofcells:crash-recovery`. It deliberately does **not**
fail at configuration time — Gradle configures every project in an `includeBuild`, so that would
break consumers who only use `:hyle`.

```bash
./gradlew :crash-recovery:assembleRelease   # the tombstone still has to build for consumers
```

### Web side: the current controls, and the Lit samples

The current controls are plain custom elements in [`src/hyle`](src/hyle) with no dependencies. `node
scripts/build-web.mjs` compiles them into `web/`, which is committed.

| Current control | Element |
| --- | --- |
| Buttons, groups, choices, menus | `hy-cells` |
| Text field, select, switch | `hy-capsule` · `hy-select` · `hy-switch` |
| Where it came from | `hy-light` |
| Loading | `hy-mitosis` · `hy-subsurface` |
| Light and dark | `hy-theme` |

The older **Lit** elements read the same tokens. They are samples: material studies to look at and borrow from, not
controls to ship. The knob, dial, fader, slider and joystick answer the arrow keys and say their value to a screen reader,
and all the tactile ones wear the page's theme; the rest answer a pointer only. None of them goes with a form.

| Samples | Elements |
| --- | --- |
| Material | `hy-field` (the [Form-World](field/) engine) · `hy-pane` |
| Tactile | `hy-knob` · `hy-fader` · `hy-slider` · `hy-key` · `hy-joystick` · `hy-dial` · `hy-transport` · `hy-scroll-wheel` · `hy-crater` |
| Displays | `hy-meter` · `hy-vu` · `hy-waveform` · `hy-screen` · `hy-display` · `hy-digital-display` · `hy-mini-display` |
| Surfaces | `hy-card` · `hy-grille` · `hy-jack` |
| Retired | `hy-button`, `hy-chip`, `hy-input` and `hy-toggle`: use the current controls |

```bash
npm install
npm run storybook      # the field, the pane, tokens and samples at :6006
```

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
| `src/hyle/`               | The current web controls, themes, colour and sound.              |
| `web/`                    | **Generated and committed**: what an install gets.               |
| `themes/`                 | Finished themes, one JSON file each.                             |
| `samples/`                | Quick starts for web and Android, and sample notes.              |
| `fonts/`                  | Typefaces, each with its own licence. See `NOTICE`.              |
| `src/components/`         | The Lit samples, one folder each, with stories.                  |
| `field/`                  | The Form-World engine + its README / ARCHITECTURE / ROADMAP.     |
| `kit/`                    | The Tactile Kit (physical-control language) + its README.        |
| `public/`                 | Engine + kit served to Storybook (`<hy-field>`, Tactile Kit story). |
| `docs/PHILOSOPHY.md`      | Hyle — Ethos & Lineage (the theory behind the law).              |
| `docs/PORTING_PLAN.md`    | Multi-platform porting plan (Ubuntu Touch, Linux, iOS/iPadOS, macOS, Windows) — a plan only, nothing built. |
| `stories/`                | Storybook Introduction + Foundations (token) docs.               |
| `build/`                  | **Generated** web/iOS token artifacts (git-ignored).             |
| `assets/baliga-portfolio-assets/` | Scaffold for your own logos — mdhv.xyz, the asystemofcells brand, and per-product folders. Empty until real assets are added; see its own `README.md`. |

## Shared tokens, one source

Tokens use the [W3C DTCG](https://www.designtokens.org/) format. Colours carry
alpha; dimensions are stored **unitless** so each platform applies its own unit
(`dp`/`sp` Android · `px` web · `pt` iOS); durations compile to `ms` on web and
`Int` on Kotlin. Editing a token and running `npm run tokens:build` updates the
Kotlin `HyleTokens`, the Android resources, the web CSS, and the iOS Swift at once.

The provenance hues are the same everywhere: radium `#CCEC75` for on-device, alien `#3ED4FF` for the cloud.

Fractional dimensions (e.g. `font.size.micro` = 9.5) compile to a rounded `Int` AND an
exact `...Exact: Float` constant on Kotlin (`HyleTokens.Dimension.fontSizeMicroExact`).

### Android foundations

`HyleSlope`, `HyleRoles` (dark from tokens, light PROPOSED), the `HyleMark` glyph set,
`hyleGlow` / `hyleStatusPulse`, `HyleDensity`, and the pure helpers `HyleCodeTextSize`,
`HyleGestureGuard`, `planTabWindow`, `pickMarker`. JVM-tested; look and feel are
not yet checked on a device (the probe's Foundations tab is for that).

### Android small parts

`HyleStatusLabel` + `HyleStatuses` (nine shared words) + `HyleFileChangeMark`,
`HyleProvenanceMark` (+ `Provenance.Network`), `HyleCheckbox`, `HyleToggle` words,
`HyleOptionToggle`, `HyleSegmentedMeter` (+ `hyleStripes`), `HyleKey` + `HyleModifierMachine`.
Every state keeps a glyph AND a word. JVM-tested logic; gestures, key repeat, haptics,
TalkBack phrasing and render are not yet checked on a device (probe tab "Atoms A").

### Android composites
`HyleSplitPane` / `HyleSplitDivider` / `HylePaneFrame`, `HyleMatchText`, `HyleWrapGutter`,
`HyleStepper` / `HyleLadderStepper`. Pure logic is JVM-tested; pointer, key, glow and TalkBack behaviour
are not yet checked on a device (probe tab "Composites B").

### Android layout

`HyleConfirmDialog` + `planHyleConfirm` (safe first and focused, risky last and outlined, tick or
typed gate), `HyleBanner` (persistent notice, up to three actions, ERROR is assertive),
`HyleChoiceCard` + `HyleChoiceGroup` (radio card with SELECTED / NOT AVAILABLE words) and
`HyleCardTone` on `HyleCard`. JVM-tested logic; scrim, IME, focus restoration, Back and TalkBack
are not yet checked on a device (probe tab "Layout A").

### The older Android set, in one list

All additive, with the old defaults kept (`CHANGELOG.md` has each step):
foundations (`HyleSlope`, `HyleRoles`, `HyleMark`, `hyleGlow`, `HyleDensity`), atoms (`HyleStatusLabel`,
`HyleFileChangeMark`, `HyleProvenanceMark`, `HyleCheckbox`, `HyleOptionToggle`, `HyleSegmentedMeter`,
`HyleKey`, `HyleTypedConfirmField`, `HyleSnackbar`, `HyleButton` style/tone, `HyleField` slots), layout
(`HyleConfirmDialog`, `HyleBanner`, `HyleChoiceCard`, `HyleCardTone`, `HyleTree` / `HyleContextMenu` /
`HyleSlashTabBar` / `HyleSegmentedToggle` options) and composites (`HyleTabStrip`, `HyleSwipeActionRow`,
`HyleInlineNameRow`, `HyleSplitPane`, `HyleMatchText`, `HyleWrapGutter`, `HyleStepper`). Rule for every
state: a drawn glyph AND a word, never hue or glow alone. Light roles are PROPOSED, not adopted.
`:hyle-probe`, the sample app, opens on an index with theme / density / font scale / reduced motion / RTL
toggles; `-Dhyle.renders=true` also writes Robolectric PNGs. The device checklist is in `docs/CORE-ADOPTION.md`.

### Accessibility (hard gates from the ethos)

- Provenance must **never** carry meaning by colour alone — pair every hue with a
  second non-colour channel (form, motion, position, icon). WCAG 1.4.1.
- The dark ground is `#07070A`, never pure black. Only the glance species, for wrists and OLED, uses `#000000`.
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
