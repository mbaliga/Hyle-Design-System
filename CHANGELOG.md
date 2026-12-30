# Changelog

## 0.3.0: one palette, the web catches up, sound and touch (not released yet)

### Upgrading to 0.3.0

Android and web now share this number. Android was 0.2.1 and web was 0.1.0.

- **Colours change on every screen, with no code change.** Compare a screen before and after. To keep an accent of your
  own, grow a theme and wear it: `HyleTheme("Yours", HyleSpecies.GLASS, "#b0417a").grow()`.
- **Light screens change most.** The page is white and cards are `#F4F4F6`, on Android as on the web; Android had the two the
  other way round. A filled button is the deeper violet `#5B45D6` with white words on both; the web had the pale violet.
- **Web: `hy-change` gives `{ value, label }`.** `value` is the tile's or option's own `value` when it has one, and its
  words when it does not, so nothing changes until you add values.
- **Web: import `hyle-design-system/hyle.css`.** `tokens.css` and `themes.css` still exist, now as real files in the
  package. The old paths pointed at files an install never had.
- **Web: `hyle-design-system` is now the current controls alone.** The older Lit elements moved to
  `hyle-design-system/samples`, and `lit`, `chroma-js` and `iwanthue` are only needed there.
- **Web: `Theme` is the theme file's type.** The older generated palette's types are `Palette` and `PaletteOptions`.
- **Android: nothing was renamed or removed.** `HylePill` and `HyleChoicePill` stay; new work uses the cell controls.
- **Retired on the web:** `hy-button`, `hy-chip`, `hy-input` and `hy-toggle`. Use `hy-cells`, `hy-capsule` and `hy-switch`.

### What changed


- Colour comes from `tokens/` alone. The 7 October palette replaces five sets that disagreed. `Color.kt`,
  `HyleRoles.kt`, `RadiantHues`, the toggle and the capsule now read the tokens. **Apps will look different:** the
  ground goes from `#0E0F12` to `#07070A`, on-device from `#C7EF9E` to `#CCEC75`, cloud from `#35E0FF` and `#08FED5`
  to `#3ED4FF`, error and warning become one carnelian told apart by shape, and every green becomes `#30A568`.
- `tokens/theme.json`: dark and light roles, written to `web/hyle.css` as `--hy-*`.
- `scripts/check-colour.mjs`: contrast in both themes, and every pair of colours tellable apart in red-green vision.
- `src/hyle`: `<hy-capsule>`, `<hy-select>`, `<hy-switch>`, `<hy-cells>`, `<hy-light>`, `<hy-mitosis>`,
  `<hy-subsurface>`, `<hy-theme>`, `confirmSheet`, `voice`, `setAccent`. No dependencies.
- `hy-button`, `hy-chip`, `hy-input` and `hy-toggle` are retired: still exported, marked deprecated.
- `voice/hyle.registry.json`: thirteen events of sound and touch in HAfx's format. `HyleHaptics.play(HyleEvent.DONE)`
  on Android. Felt on no device yet.
- Failed, empty and waiting screens, `tray()` for places that are empty or full, and `samples/field-notes.json`:
  twelve insect notes for screens and tests.
- Violet is lit from above wherever it fills a shape, and a violet shape whose work runs on this device has a radium edge.
  Both on dark only. New roles: `accent-top`, `accent-foot`, `accent-held`, `local-rim`.
- `hy-cells choice`, `hy-select` and `hy-switch` go with their form: `name`, `value`, `required`, `disabled`, reset.
- `hy-select` is read aloud option by option, takes `<option>` children, and has Home and End. Menus move by arrow keys.
- Controls follow changes made from outside: words, options, `disabled`, what is chosen, tiles added or taken away.
- `hy-capsule` waits until a field is left before calling it wrong.
- What is switched off, asleep or already working never reaches the listener on the button itself.
- The web controls leave the page's own nodes where they are, so React and Vue can go on changing them. They load on a server,
  work under a strict content policy and inside a shadow root, follow `dir="rtl"`, and keep their state visible in forced
  colours. The words Hyle says itself are in `words`.
- A field, a switch and a choice that hold a form back always show why and say it. `hy-switch required` is enforced, a
  field's `check` is part of its validity, and a long message goes under the field.
- `hy-cells` takes a `value` before its tiles are there, says when work starts, ends and fails, and leaves a lone button's
  `type` alone, so in a form it submits.
- A choice, a select and a switch fire `input` and `change` as well as `hy-change`, so a listener on the form hears them. The
  README lists every attribute, property and event.
- Swapping the page's body for another, as routers do, leaves every control lit. A select keeps number values, options that
  arrive selected, and `<optgroup>`.
- Markup that is copied, or saved and put back, keeps one of each control. A `<label>` can go round any of them. When the
  chosen tile is off, Tab goes to the first one that is not. A menu opens under its own button in a group.
- A tile an app hides is not drawn, and no key goes to it. `preventDefault()` on `hy-change` puts an answer back. Choices, lists and switches
  have `setCustomValidity`. A button in a tight row is never narrower than its longest word.
- A single button in a choice is filled when it is chosen. A list or a field whose contents are all replaced puts itself back. In React and
  Vue a reset goes back to the value the app gave, and `hy-change` says so when that changes something. A light you put in a button is yours.
- An open menu or list lies over the whole page, so a dialog or a box that scrolls no longer cuts it off, and it follows its button.
  A menu shuts when another button beside it is used. What a loader says is outside the part it marks busy.
- An empty `hint` counts as none. In a group, `work(promise)` splits the button that was pressed, and the others still answer.
- A choice waits for its tiles when an app loads them again. A long name takes more lines, on Android too. A loader that is taken
  off the page and put back goes on. Types for React: `hyle-design-system/react`.
- `checkValidity()` asks quietly: nothing turns red and focus stays. A group that is stretched answers over its whole width, and one
  with `fill` stands up when its words do not fit. A list near the edge of the screen moves away from it.
- Every documented attribute is a property as well, as React 19 and Vue 3 need. A field has a width of its own beside a button. An
  option that is off, like "Choose a country", is shown and not sent. What was chosen or switched off comes back with the page.
- A long switch label wraps. The focus ring stands off a violet button, so it can be seen. A part of a page that wears a theme
  keeps its own light or dark. Menus open with the arrow keys and find an entry by its first letter.
- Android: `HyleCellButton(failed = true)`. TalkBack hears that work goes on, that it is done and that it did not work.
- `data-theme` on a part of a page gives that part its own light. `words` can change at any time.
- Android: a list can be `enabled = false` and carry an `error`, the words the fields, lists, switches, cell controls and theme switch say are string resources, and a theme's
  `size` reaches fields, lists and switch rows.
- A group that does not fit stands up by itself (`foldable` is no longer needed). A menu stays on the screen.
- `hy-mitosis`: a region that stalled or died is a real button, reached by keyboard and named to a screen reader.
- Android fields, lists and switch rows grow with the phone's text size, say their name, that they are needed and what is
  wrong on the field itself, and mirror right to left. A long error goes under the field, whole. List rows say which is chosen.
- The older knob, dial, fader, slider and joystick have a keyboard and a screen reader name, move when `value` is set in
  code, and wear the page's theme.
- `web/` is committed: an install from git or a packed copy works with no build step. `scripts/test-install.mjs` proves it
  in an empty project, and `samples/android-quick-start` does the same for Android.
- Every typeface in `fonts/` carries its whole licence, and `NOTICE` says which families are not open under the OFL alone.
- `fonts/HyleDeco` is 3.007, the same drawing the page uses.
- `docs/HYLE.md`: the written contract. `page/built/index.html`: the page.
- `<hy-cells>`: a group is one hard outside, `shape="square"` or `shape="capsule"`, with irregular seams inside. The
  chosen tile is filled and its name set in contrast. `size="large"` is 64 high.
- `data-act` on a button gives it a shape made of squares and circles: the square is the thing, the round part is what
  happens to it. Nine acts: send, back, copy, join, reduce, find, share, keep, remove. 300ms.
- `<hy-theme>`: the light and dark switch and Auto are fused by a neck, full while Auto is on and thin once set by hand.
  `docs/HYLE.md` says when controls join.
- Themes: one flat JSON file with a species and up to five choices grows a whole set of colours, dark and light, the same on
  the web (`wearTheme`) and Android (`HyleWear`). A theme that breaks contrast or could be mistaken for one of the four
  lights in red-green sight is corrected and says so, or refused. `themes/` has Hyle, Brine, Loam and Orchid.
- `accentRamp` no longer gets stuck on black.
- Android has the same controls: `HyleCellButton` (nine acts), `HyleCellGroup`, `HyleCellChoice`, `HyleCellSwitches`,
  `HyleCellMenuButton` and `HyleThemeSwitch`. Shapes match the web point for point. `HylePill` is unchanged.
- The 196 round flags are now circle-flags (MIT). The old set came from a Figma file whose maker and terms could not be
  confirmed, and two were wrong (Bhutan, Morocco). Same names, same size.
- `assets/primitives` is gone: 2,569 third-party icons and company logos that nothing used, under terms that could not be
  confirmed. Earlier commits still have them.
- `package.json` said MIT; the repository is Apache-2.0, so it says that now.

### Capsule actions (2026-12-22)

The actions that belong beside the capsule field, additive but for the last line.

- `HylePill`: capsule button (primary, secondary, words only, danger). Label is black or white by contrast.
- `HyleChoicePill`: one of a few small options, no edge.
- `HyleWordTabs`: a room's sections as words set apart by space; the chosen one is violet, heavier and underlined.
- `HyleGlyph`, `HyleGlyphIcon`, `HyleGlyphButton`: line icons for actions, so apps stop typing glyphs into text.
- `HylePanel`: a quiet grouping on the field's own ground, soft corners, no edge.
- `HyleComposer`: the message capsule, one pill that holds its actions and grows with the text.
- `HyleField` with several lines: the badge stays beside the first line at its own size, and the ends keep one
  line's curve. Both used to grow with the field, which put the dot under the text.

Compile and unit tests in CI only; not seen on a device.

## Unreleased: capsule fields (owner's `fields` SVG, 2026-12-07)

One silhouette for every form control: a full-height pill, a white status badge on the left, an optional disc
on the right. Replaces the skewed-cap field everywhere. Compile-verified in CI only; nothing here has been seen
on a device (NEEDS-DEVICE-VALIDATION). The live reference is `docs/reference/capsule-fields.html`.

- Valid field: the tick badge with a fixed green glow (#A6FFB5 into #F9F9F9, 1.25 pill heights deep from the badge
  centre) per the owner's design, replacing the wider flood.
- Settings rows: on keeps the dot (black in dark mode) and gets a fixed green glow around it (222 of 320 height units) instead of the wider flood.
- Badge glyphs (variant to try): error and valid are a smaller filled circle (.53 of the pill height) with a white mark; the mandatory asterisk is a bare violet mark on the pill, no disc. The earlier white-disc versions are in git history.
- Country flag in the badge and the popover's focused row is the same size as the tick circle (.53 of the pill height; rows 0.34 at rest). In the HTML reference the select disc is also tick-sized everywhere, the toggle disc is tick-sized on desktop (over 760px) and keeps its larger size on phones, and the theme switch is a capsule: lime sun glow in light, white moon glow in dark. Not yet in Compose.
- Valid field: the green glow reaches exactly as far as the violet focus glow, so the colour changes without the size changing.
- Valid field: while it still has focus the tick circle and the glow stay violet; they turn green when the field is left.
- Disc toggle: the pill turns clockwise to switch on and anticlockwise to switch off.

- `HyleField`: capsule, no asterisks (the mandatory star lives in the badge). Value and label 0.445 of the pill
  height, error hint 0.25, text starts 1.08 pill heights in. On error the value fades to 20% and the message
  slides in. Disabled shows a horizontal capsule in the badge instead of the dot.
- Wash: a light switching on at the badge centre, full strength at once, then spreading (640ms); reach per state
  (error 78%, valid 40%, focus 55%, settings row 59% of the badge-to-far-corner ray). Drains back going off.
- `HyleDropdownField` is now a popover: the frame (badge and chevron disc) stays put and the list scrolls through
  it. Short lists stop at their ends; long lists loop. New params `looped`, `optionPainter`. Choosing the
  placeholder row calls `onSelect(-1)`.
- `HyleCountryField` / `HyleCountries`: 196 round flags (`drawable-nodpi/hyle_flag_xx.webp`, 128px). The focused
  row's flag fills the badge; the other rows show theirs smaller.
- `HyleDiscToggle`: colour switches instantly (a light turning on); inner and pill shadows at the SVG's values. `HyleToggleRow`
  is the settings row.
- Focus rings show only while the keyboard (Tab) is driving.

## Unreleased (desktop-parity W0 to W3 consolidated; wave W4: probe index, renders, docs)

Plan version for the whole set: 0.3.0 (NOT bumped here; the owner ships it). This section is the
one-page summary of the five wave entries below. Everything is additive; every new parameter defaults
to the shipped look. Code-complete and JVM-tested; no render, glow, gesture, IME or TalkBack behaviour
has been seen on a device (NEEDS-DEVICE-VALIDATION; checklist in `docs/CORE-ADOPTION.md`).

W4 added:
- `hyle-probe` is now a two-level index (`ProbeHome` grouped by wave, `ProbeIndex.kt`) with a shared
  `ProbeScaffold`: theme (light values are PROPOSED), TOUCH/POINTER density, font scale 100/150/200
  (a simulation), reduced motion, RTL, system Back to the index. The old 10-tab pager is kept as
  "Existing (legacy)" (`LegacyProbe.kt`). Probe screens are per wave family; the index line names every
  component on each screen.
- `HyleWaveRenderTest` (`-Dhyle.renders=true` only, same opt-in as `HyleKitRenderTest`): 14 scenes of
  the W1 to W3 components in dark and light, asserts compose without throwing, nonzero size and
  semantics present; PNGs in `hyle/build/renders/wave-*`.
- `docs/CORE-ADOPTION.md`: core file per component, default-flip candidates, naming note, device checklist.
- README: component overview and pointer to the adoption list.

Consumers affected, whole set (plan Q13): `Provenance` gained `Network` and `HyleFieldColorRole` gained
`WATCHED` (exhaustive `when` needs a branch); `HyleCard` gained `tone` before the trailing lambda;
`HyleTreeItem`, `HyleTreeRow`, `HyleFieldDecision` gained trailing defaulted fields (data class
`copy` / destructuring only). No existing default was flipped: `HyleButton` stays CLASSIC (Q4),
`HyleSeam.SLOPE` stays 0.2714 (Q2), `showPointerOnSelected` stays false, segmented height stays 36 dp.
Dark roles follow `tokens/*.json`; light roles are PROPOSED (Q1). `PHILOSOPHY.md` is not amended (Q12;
see `docs/PROPOSAL-status-words.md`).

Deviation from the plan (W4): probe screens are one per wave family, not one file per component
(the plan allows "component or component family"; 25-plus tiny files would add no information).
Roles/slope/greyscale marks live on the Foundations screen. Probe screens that had their own theme
and motion toggles now read the scaffold's.
## Unreleased (desktop-parity wave W3c: fixes from the W3 review)

No API breaks; all additions have defaults. Code-complete and JVM-tested; gesture, TalkBack and
reduced-motion behaviour are NEEDS-DEVICE-VALIDATION.

- `HyleInlineNameRow`: new `rejectionNonce: Int = 0`. The rejection effect is keyed on (rejection,
  nonce) so two equal rejections in a row no longer leave the row stuck COMMITTING; hosts bump the
  nonce per rejection. The field label is now a `stateDescription` so TalkBack still reads the typed
  text. Unused `val c` removed.
- `HyleSwipeActionRow`: underlay hidden from TalkBack with `clearAndSetSemantics`; action label uses
  the type scale (no `11.sp`); edge-exclusion x adds the reveal offset (`swipeDownX`); snaps instead of
  tweening under reduced motion (`LocalHyleReducedMotion` or system animations off).
- `HyleTabStrip`: rail pinned-height arithmetic extracted to pure `railPinnedDp` / `railRowsFit`.
- `HyleSegmentedToggle`: pure `segmentedToggleHeight`: an explicit height below 48 dp is raised to 48.
  The shipped 36 dp default passes through unchanged (deviation: flipping it would change every
  existing caller's look; revisit at the next version bump).
- Tests: choice-card min height >= 48 pinned; reducer test for repeated equal rejections.
- Not done: optional adjustable semantics on `HyleStepper` (its two buttons already expose
  increase/decrease; adding a duplicate path was not judged cheap or clearly better).

## Unreleased (desktop-parity wave W3a: tab strip and rail, swipe action row, inline name row)

Version still NOT bumped. Additive. Code-complete and JVM-tested (pure logic: 34 new tests); no
gesture, slant clipping, IME or TalkBack behaviour has been seen on a device (all
NEEDS-DEVICE-VALIDATION).

Added (package `com.asystemofcells.hyle.component`):
- `HyleTabStrip`, `HyleTabCell`, `HyleTabOverflowButton` + pure `HyleTabStripLogic.kt`
  (`maxVisibleFor`, `effectiveMaxVisible`, `rowsThatFit`, `overflowSide`, `tabOverflowSpoken`,
  `HyleTabMetrics` 98/121 dp, `HyleSide`, `HyleStripOrientation`). Uses `planTabWindow`; never draws a
  cut tab; one tab at font scale >= 1.5; VERTICAL = rail. Selected tab carries the pointer glyph.
- `HyleSwipeActionRow` + pure state machine `reduceSwipe` (`HyleSwipeLogic.kt`): max 2 actions per
  side, 72x48, `HyleSwipeCommit.RevealOnly` / `OnThreshold(0.40)`, drags starting in the system gesture
  strip (at least 24 dp) ignored, every action also a TalkBack custom action.
- `HyleInlineNameRow` + pure `reduceNameRow` (`HyleNameRowLogic.kt`): editing/error/committing/cancelled,
  error disables commit, IME Done commits, host can push `rejection`.
- `HyleField` gained `keyboardActions` (default unchanged).
- `hyle-probe`: "Composites A" tab.

Deviations from the plan: `HyleSwipeActionRow` takes `endActions` (the plan's `actions`) plus optional
`startActions` and per-side commit modes, because git needs stage-on-right and discard-on-left on one row.
`HyleTabOverflow` has no `hiddenBefore/hiddenAfter` (derived from the window) and gains `noun`/`flagMarks`.
Tab widths 98/121 are exposed in `HyleTabMetrics` but tabs share the width equally instead of fixed dp.
Confirm/cancel buttons in the name row are glyph-only 48 dp (tick, cross; barred circle when commit is off);
the error line carries glyph and word (FAILED).

## Unreleased (desktop-parity wave W3b: composites B)

Version still NOT bumped. Additive. Code-complete and JVM-tested (pure logic: 53 new tests); nothing
here has been looked at on a device. Pointer hover and resize cursor, drag feel, double-click
equalise, hardware arrow / F6 keys, glow, the 2 px match underline, gutter row alignment at large font
scales and TalkBack phrasing are NEEDS-DEVICE-VALIDATION (no 5120 x 1440 display here either).

Added (package `com.asystemofcells.hyle.component`):
- `HyleSplitPane` + `HyleSplitDivider` + `HylePaneFrame`, pure `HyleSplitMath.kt` (`equalise`,
  `normaliseRatios`, `dragDivider`, `arrowResize`, `applyDividerKey`, `hitArea`, `focusCycle`,
  `paneSizesPx`, `splitFits`, `dividerPercent`, `dividerSpoken`, `paneHeaderHeightDp`): 1..4 panes, side
  by side or stacked; the caller owns the ratios and the focused index. Divider = 4 dp bar in a 28 dp
  hit area (overlaid on the 8 dp gutter), drag, double-click or Enter equalises, arrows (Shift = bigger
  step), F6 / Shift+F6 cycle focus, hover / drag lights the bar, keyboard focus shows glyph + word
  RESIZE; TalkBack gets both neighbours' shares and Grow / Shrink / Equalise actions. `HylePaneFrame`:
  header 48 dp touch / 40 dp docked (`HyleDensity`), focused = glyph + word (default FOCUS) + lit top edge
  + accent ring.
- `HyleMatchText` + pure `matchRanges`, `matchSegments`, `hyleMatchAnnotated` (`HyleMatchLogic.kt`):
  matched characters bold + underlined + accent; plain text to TalkBack.
- `HyleWrapGutter` + pure `continuationRows`, `wrapGutterRows`, `visualRowCount`, `gutterDigits`,
  `gutterWidthDp`, `wrapGutterSpoken` (`HyleWrapGutterLogic.kt`): number on the first visual row of a
  logical line, the drawn `HyleMark.WRAP_CONTINUATION` on continuation rows; the caller supplies
  `TextLayoutResult.lineCount` per line.
- `HyleStepper` (integer range) and `HyleLadderStepper` (fixed ladder, e.g. `HyleCodeTextSize.LADDER`) +
  pure `stepValue`, `stepIndex`, `stepperEdges`, `stepperEdgeWord`, `stepperKeyDelta`, `stepperCellDp`
  (`HyleStepperLogic.kt`): drawn minus / plus, 48 dp touch / 32 dp docked, dead end = dashed edge AND the
  word MIN / MAX / FIXED, focused button = pointer glyph + LOWER / RAISE, "Raise tokens limit" spoken
  names, Up/Down/PageUp/PageDown/Home/End on the value.
- `hyle-probe`: "Composites B" tab (`CompositesBProbe`).

Consumers affected: none (new files only; no existing signature, enum or default changed).

Deviations from the plan (smaller, reversible choices):
- Open question Q6 (FOCUS vs FOCUSED PANE) is not decided: `HylePaneFrame(focusWord = "FOCUS")` is a parameter.
- `arrowResize` takes `totalPx` and `minPx` (the plan sketch had only `stepPx`; the clamp needs both).
- `minSizeDp` is `minSize: Dp`; `onFocusedChange` is an optional addition so F6 can work (the focus cycle
  is in the plan's test list but no callback was sketched).
- Divider tooltip is a hover / focus `Popup`, not Material's TooltipBox (no new dependency, same pattern as `HyleKey`).
- `HyleMatchText` uses the platform underline (no thickness control in `SpanStyle`) instead of the design's 2 px.
- `HyleStepper` has no typed entry and no hold-to-repeat (the plan sketch has neither; the design's "field"
  is a display cell here). Two functions (`HyleStepper`, `HyleLadderStepper`) instead of one overloaded
  `HyleStepper(range | steps)`, so a call never has to guess which one it means.
- Positions for `matchRanges` are UTF-16 indices; no code-point translation.

## Unreleased (desktop-parity wave W2a: layout A, confirm dialog, banner, choice card)

Version still NOT bumped (0.3.0 ships after W2). Additive. Code-complete and JVM-tested; nothing
here has been looked at on a device (blur scrim, IME with the typed gate, focus restoration, Back
gesture, TalkBack phrasing, docked 32 dp actions are NEEDS-DEVICE-VALIDATION).

Added (package `com.asystemofcells.hyle.cells`):
- `HyleConfirmDialog` / `HyleConfirmContent` + pure `planHyleConfirm(spec, gateSatisfied, docked)`
  (`HyleConfirmLogic.kt`): one anatomy. Safe answer first, filled, initial focus, Back/Esc/ground
  maps to it; optional neutral second; risky last, outlined (DANGER_OUTLINE with a bolt glyph, or
  WATCHED_OUTLINE with the ring), disabled with its reason until a TICK (`HyleCheckbox`) or TYPED
  (`HyleTypedConfirmField`) gate is met. Stacked unless docked. Blank or "OK" labels and a non-risky
  `riskyTone` fail fast. Built on `HyleFocusLens`.
- `HyleBanner` + pure `bannerLive`, `checkBannerActions` (max 3), `bannerActionHeightDp` (48 / 32),
  `bannerEdge`, `bannerSpoken` (`HyleBannerLogic.kt`): persistent non-modal notice, status glyph +
  word first, ERROR announces assertively. `HyleLive` enum.
- `HyleChoiceCard` + `HyleChoiceGroup` + pure `choiceState` (`HyleCardLogic.kt`, `HyleChoiceCard.kt`):
  radio card, 64 dp, selected = tick-in-ring + SELECTED, unavailable = dashed + lock + NOT AVAILABLE +
  reason (a reason is required when disabled).
- `HyleCardTone { DEFAULT, PENDING_DASHED, WARNING, DANGER, CLOUD }` and a `tone` parameter on
  `HyleCard` (default DEFAULT = unchanged look), pure `resolveHyleCardBorder`.
- `hyle-probe`: "Layout A" tab (`LayoutAProbe`).

Consumers affected: `HyleCard` gained `tone` BEFORE its trailing `content` lambda (callers using the
trailing lambda or named arguments are unaffected; a caller passing `content` positionally as the
4th argument would break, none known). New enums only; no existing exhaustive `when` changes.

Deviations from the plan: `HyleSuggestionCard` is NOT a component (plan D7 body says Hyle gets only
the dashed frame as `HyleCardTone.PENDING_DASHED`; the word and the pending/used state machine are
core). Banner and confirm take `HyleStatusSpec` / plain actions as the plan sketches, but the docked
32 dp action height is applied through Material's `LocalMinimumInteractiveComponentSize` because
`HyleButton` has no height parameter (not added: smaller, reversible). `HyleConfirmDialog` takes a
`layout` parameter and `visible`; the gate's tick/typed state is held inside and resets per spec.

## Unreleased (desktop-parity wave W2b: layout changes to shipped components)

Additive; version still NOT bumped. Every new parameter defaults so the shipped look and
behaviour of existing call sites is unchanged (grepped Android-IDE-core: HyleContextMenu in
LoopRoom/StageView/SettingsRoom, HyleSegmentedToggle, HyleSlashTabBar and HyleTree callers pass no
new args). Code-complete and JVM-tested; render, tap targets, long-press, hardware-keyboard keycaps
and TalkBack phrasing are NEEDS-DEVICE-VALIDATION.

Added:
- `HyleTree`: `density: HyleDensity?` (null = shipped 44 dp; TOUCH 48, POINTER 30 via `hyleTreeRowHeight`),
  `trailing` slot, `rowTogglesFolders` (whole folder row toggles, chevron stops being a separate
  target; pure `hyleTreeBodyAction`, `hyleTreeChevronIsTarget`). `HyleTreeItem`/`HyleTreeRow` gain
  defaulted `labelAnnotated`, `dimmed`, `spokenState`; `flattenHyleTree` carries them. Row semantics:
  spoken label (`hyleTreeSpokenLabel`: label, state, "dimmed") + expanded/collapsed state.
- `HyleContextMenu`/`HyleContextMenuCard`: `showKeycaps`, `density: HyleDensity?` (null = shipped 46 dp;
  TOUCH 48, POINTER 34); `HyleContextMenuItem.trailingKeycap`; pure `shouldShowKeycaps`,
  `hyleMenuKeycapFor`, `hyleMenuSpokenLabel`, `hyleMenuRowHeight`. Keycap text comes from the caller.
- `HyleSlashTabBar`: `showPointerOnSelected` (POINTER mark before the selected label), `height`
  (raised to 48 dp minimum), `seamSlope` (default `HyleSeam.SLOPE`; pass `HyleSlope.SHARED` for 0.2,
  owner Q2). Tabs now carry `Role.Tab` + selected semantics. Pure `slashBarHeight`, `slashSeamRun`.
- `HyleSegmentedToggle`: `height` (default 36 dp), `pointerOnSelected`, `container`. Pure `segmentSlants`
  extracted from the shipped inline logic. Group `selectableGroup`, options `Role.RadioButton` + selected.
- `hyle-probe`: "Layout B" tab (`LayoutBProbe`).

Consumers affected: none required. `HyleTreeItem`/`HyleTreeRow` are data classes, so `copy`/destructuring
of the new trailing components only.

Deviations from the plan: `showPointerOnSelected` defaults FALSE (plan said true) because this wave's
rule is "defaults leave the current look unchanged"; callers wanting the colour-blind-safe pointer opt in
(flip is a one-line owner decision). Tree `density` is nullable rather than defaulting to TOUCH 48 so
the shipped 44 dp stays; same for the menu 46 dp. `rowTogglesFolders` toggles only (does not also
select). `spokenState` on the tree item is the caller-supplied state word the plan's a11y line asks for.

## Unreleased (desktop-parity wave W1b: atoms B)

Additive and source compatible; no version bump. Code-complete and JVM-tested; nothing here has
been looked at on a device (render, glow, press feel, focus ring, IME, snackbar placement are
NEEDS-DEVICE-VALIDATION).

Added:
- `cells/HyleButtonLogic`: `HyleButtonStyle { CLASSIC, FIELD }`, `HyleButtonTone { PRIMARY, SECONDARY,
  TEXT, DANGER_OUTLINE, WATCHED_OUTLINE }`, pure `resolveHyleButton(...)` -> `HyleButtonDecision`.
  `HyleButton` gains `style`, `tone`, `glyph`, `disabledReason` (default CLASSIC, so the default
  look is unchanged; flipping to FIELD is owner question Q4). `secondary` still works and only seeds
  `tone`. FIELD = field card with leaning tick, 16 dp radius, 48 dp target.
- `theme/HyleRadius.CARD` (16 dp, from `radiusXl`).
- `component/HyleField`: `leading`, `trailing`, `minHeight` (default 52 dp), `focusGlow` (violet,
  focused and not errored only); `HyleFieldDecision.glowRole`; `resolveHyleField(..., focusGlow)`.
- `component/HyleTypedConfirmField`, `HyleTypedMatch`, `classifyTyped` (case-sensitive exact; typed
  text trimmed by default, owner question Q5 safe default), status word + glyph + error state.
- `cells/HyleSnackbar`: `HyleSnackbarHost`, `HyleSnackbarState`, `HyleSnackbarMessage`, pure
  `reduceSnackbar`, `snackbarDurationMs` (8000 with action, 4000 without), `snackbarAnnouncement`.
- `hyle-probe`: "Atoms B" tab (`AtomsBProbe`).

Consumers affected: `HyleFieldColorRole` gained `WATCHED` (only `HyleButton` emits it): any
exhaustive `when` over that enum in a consumer needs a branch. `HyleFieldDecision` gained a
defaulted `glowRole` field (data class: `copy`/destructuring of the new last component only).
W1c correction: the default CLASSIC button's disabled look is UNCHANGED from the shipped one
(inset fill, textDisabled label, no glyph, hairline edge only on secondary). The dashed outline,
barred-circle glyph and textMid label apply only to `HyleButtonStyle.FIELD` or when a caller passes
`strongDisabled = true` (new `HyleButton`/`resolveHyleButton` parameter, default false). Core
disabled-button sites to eyeball in the device smoke (default look must be unchanged):
`LoopPackageImportDialog.kt`, `LoopToolUi.kt` in Android-IDE-core.

Deviations from the plan: `HyleSnackbarMessage` takes `mark` + `word` instead of `HyleStatusSpec`
(W1a's type; swap when it lands); `classifyTyped`/`HyleTypedConfirmField` default `trim = true`
(plan said false; task Q5 default wins); no error glow (Hyle has no danger glow kind).

## Unreleased (desktop-parity wave W1a: atoms A)

Version still NOT bumped (0.3.0 ships after W2). Additive. Code-complete and JVM-tested; nothing
here has been looked at on a device. Gestures, key repeat, haptics, pulse, TalkBack phrasing and
the light theme are NEEDS-DEVICE-VALIDATION.

Added (package `com.asystemofcells.hyle`):
- `cells/HyleStatusLabel`: `HyleStatusLabel`, `HyleStatusSpec`, `HyleStatusRole`, `HyleStatuses`
  (the nine words shared by all five surfaces), `checkStatusTable` (reusable integrity check),
  `formatWordDetail`, `statusSpoken`, `statusColor`; `HyleFileChangeMark` (bare glyph = working tree,
  leaning plate = staged; MODIFIED / ADDED / DELETED / CONFLICT only).
- `cells/HyleProvenanceMark`: `HyleProvenanceMark`, `HyleProvenanceSource`, `HyleProvenanceText`
  (label and spoken builders). `watched` is a caller input (owner question Q10).
- `Provenance.Network` (cold cyan, hollow ring, same as Cloud: the WORD tells them apart) and
  `Provenance.withNetwork`.
- `component/HyleCheckbox`: `HyleCheckbox`, `HyleCheckState`, `HyleCheckboxLogic`
  (next, parentState, description, disabledNote).
- `component/HyleToggle`: new optional `words: HyleToggleWords?` (default null = unchanged look),
  `HyleToggleWords` (ON/OFF, ALLOWED/ASK, STAGE/LEAVE, APPLIED/SKIPPED), `toggleWord`.
- `component/HyleOptionToggle`: boolean find-bar option (glyph + word, tick AND fill when on),
  `optionToggleDescription`.
- `cells/HyleSegmentedMeter`: `HyleSegmentedMeter`, `HyleMeterMode`, `HyleMeterLogic`
  (`planSegments`, `meterTwin`, stripes), `Modifier.hyleStripes`.
- `component/HyleKey` + `HyleKeyLogic`: `HyleKey`, `HyleKeyModifierState`, `HyleModifierMachine`,
  `RepeatTimer` (injected clock), `ctrlByte`, `HyleKeyRowLogic` (`fitsInRow`, `shouldShowKeyRow`).
- `hyle-probe`: "Atoms A" tab (`AtomsAProbe`).

Consumers affected (plan Q13): `Provenance` is a sealed interface and gained `Network`, so any
exhaustive `when` over `Provenance` needs a new branch. `Provenance.all` is deliberately UNCHANGED
(still OnDevice, Cloud) so iteration-based code and the existing distinct-glyph invariant keep
working. `HyleToggle` gained a trailing defaulted parameter (source compatible).
`HyleFieldColorRole.WATCHED` and the `HyleButton` tones are NOT in this wave (W1b).

Deviations from the plan, with reasons: `HyleToggle.words` defaults to null, not ON_OFF, so existing
toggles do not change; `planSegments` groups proportionally (12 segments for 3 of 40) because the
plan's "each = ceil(40/12)" would give 10; `HyleKeyRow` layout helper not built (not in this wave's
list), only its pure rules; `HyleFileChangeMark` draws nothing for unsupported marks.

## Unreleased (desktop-parity wave W0: foundations)

Version is NOT bumped here (plan: 0.3.0 ships after wave W2; patch bumps otherwise). All
changes are additive. Code-complete and JVM-tested; nothing here has been looked at on a
device. Glow, pulse, mark legibility at 10 dp and the light theme are NEEDS-DEVICE-VALIDATION.

Added (package `com.asystemofcells.hyle`):
- `theme/HyleSlope` : `HyleSlope.SHARED` (= `HyleSlant`, 0.2) for NEW geometry. `HyleSeam.SLOPE`
  (0.2714) is NOT flipped (owner question Q2); a test pins it.
- `theme/HyleRoles` : `HyleRoles`, `LocalHyleRoles`, `darkHyleRoles()`, `lightHyleRoles()`.
  Dark follows `tokens/*.json`; light values are PROPOSED (clearly labelled in source) and
  `UNSPECIFIED` where no design gives one. `Color.kt`, `HyleColors` and `HyleTokens` colours are
  untouched. Known gap kept visible: light `cloudText` on the proposed `surface3` is 4.35:1.
- `cells/HyleMark` : 24-entry glyph set, `drawHyleMark`, `HyleMarkCanvas` (contentDescription
  is a required parameter, null = decorative), `HyleMarkSize`. Pure path data in `MarkShapes`
  with a Compose-free rasteriser used by `HyleMarkTableTest` to prove distinct silhouettes.
- `cells/HyleGlow` : `Modifier.hyleGlow(kind, radius)` (layered translucent shapes, no blur or
  shader), `Modifier.hyleStatusPulse()` (0.72 to 1.0 over 2400 ms, static when reduced),
  `HyleGlowSpec`, `HyleStatusPulse`, `LocalHyleReducedMotion`. `Pulse.WATCHED` is unchanged.
- `component/HyleDensity` : `HyleDensity`, `LocalHyleDensity`, `HyleRowKind`, `hyleRowHeight`.
  `HyleTree` / `HyleContextMenu` do not use it yet (W2). Note the shipped tree row is 44 dp, the
  design table says 48 dp touch.
- Pure utilities: `HyleCodeTextSize` (12/14/16/18/20 sp ladder), `HyleGestureGuard`,
  `planTabWindow` / `HyleTabWindow`, `pickMarker`.
- `HyleTokens.Dimension.fontSizeMicroExact: Float = 9.5f`. The existing `fontSizeMicro: Int`
  keeps its value (10) and type so no consumer breaks. `scripts/build-tokens.js` now emits
  an `...Exact` Float for any fractional dimension; `HyleTokensTest` compares to
  `tokens/typography.json`.
- `hyle-probe`: "Foundations" tab (`FoundationsProbe`).

Consumers affected: none. No existing enum or sealed type gained entries in this wave (the
`Provenance.Network` and `HyleFieldColorRole.WATCHED` additions belong to wave W1 and will be
listed here when they land).

Docs: `docs/PROPOSAL-status-words.md` (a proposal only; `PHILOSOPHY.md` is not amended).
