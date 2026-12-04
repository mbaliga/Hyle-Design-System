# Core adoption list (Hyle W0 to W3, for Android-IDE-core)

Status: a worksheet for the core-side adoption PRs (plan W4-4). Nothing here is done in core.
Hyle changes were never built against core on a device. The "core file" column comes from a quick
grep survey of `Android-IDE-core/core-engine/src/main/java/dev/fonebrew/ui/` on 2026-12-02, not
from reading every file: confirm each site when you open the PR. Paths are relative to that `ui/` folder.

## 0. Naming note: `dev.aarso` to `com.asystemofcells`

- Hyle's coordinate is now `com.asystemofcells:hyle` and its packages are `com.asystemofcells.hyle.*`
  (commit 3a8d532). Core source already imports `com.asystemofcells.hyle.*`.
- Stale references still say `dev.aarso:hyle:0.2.0` / `dev.aarso.hyle`: core `CLAUDE.md` (repo map,
  "Hyle" rows), `docs/STATE.md`, `docs/handoff/hyle-extraction.md`, and the Studio repo's `CLAUDE.md`.
  Update them in the first adoption PR. Core's OWN package is `dev.fonebrew` (the `dev.aarso` to
  `dev.fonebrew` app rename is a separate, deferred "Sprint R" item), so do not rewrite
  `dev.fonebrew` to `com.asystemofcells`.
- The wave work ships as the next Hyle minor (plan: 0.3.0). Nothing was bumped in W0 to W3.

## 1. Component to core-file map

| Hyle component | Core file (candidate) | Replaces |
|---|---|---|
| `HyleStatusLabel`, `HyleStatuses` | `develop/AgentRunLogView.kt`, `loops/RunLivePanel.kt`, `components/StateComponents.kt` | App-local status text/colour pills; colour-only states |
| `HyleFileChangeMark` | `ide/ReviewSheet.kt`, `rooms/GitBrowseTree.kt` | Letter or colour-only change markers |
| `HyleProvenanceMark` (+ `Provenance.Network`) | `components/ProvenanceComponents.kt` (`ProvenanceBadge`) | App-local provenance badge; adds the NETWORK/SSH case |
| `HyleCheckbox` | `rooms/ProductRoomFree.kt` | Material `Checkbox` |
| `HyleToggle` words | `ide/ReviewSheet.kt` (`HyleSwitch` at hunk approval to `HyleToggle(words = APPLIED_SKIPPED)`), `rooms/SettingsRoom.kt`, `rooms/FreeTiersScreen.kt`, `semantic/SemanticSettingsSection.kt` | Legacy `cells.HyleSwitch` with no word |
| `HyleOptionToggle` | `search/InChatFind.kt`, `search/SearchOverlay.kt`, `components/CommandPalette.kt` | Ad-hoc case/word/regex chips |
| `HyleSegmentedMeter` | `components/StateComponents.kt` (`BudgetMeter`), `loops/LoopRoom.kt` (step progress) | Linear progress bars |
| `HyleKey`, `HyleModifierMachine` | `remote/TerminalView.kt`, `develop/TerminalFacet.kt` | Slash commands for Ctrl-C/D/Z (`/ctrlc` ...); adds a soft key row |
| `HyleButton` style/tone/`disabledReason` | `loops/LoopPackageImportDialog.kt`, `loops/LoopToolUi.kt` (disabled buttons), `ide/ReviewSheet.kt` | Default look unchanged (CLASSIC); opt-in `style = FIELD` |
| `HyleField` `leading`/`trailing`/`focusGlow` | `search/InChatFind.kt`, `search/SearchOverlay.kt`, `develop/DevelopRoom.kt` | Local search/clear icon wiring |
| `HyleTypedConfirmField` | `loops/LoopRoom.kt` (delete confirm), `rooms/ChatsRoom.kt` | Material `AlertDialog` with free typing |
| `HyleConfirmDialog` | `loops/LoopRoom.kt:~2128`, `rooms/ChatsRoom.kt:~931`, `graph/GraphRoom.kt`, `loops/StageView.kt`, `rooms/FreeTiersScreen.kt`, `ChatScreen.kt`, `search/SearchOverlay.kt` | Material `AlertDialog` (safe answer first, Back maps to safe) |
| `HyleSnackbarHost` | `rooms/ProductRoomFree.kt` ("Marked done" + Undo), `ChatScreen.kt` | Material `SnackbarHost` |
| `HyleBanner` | `develop/AgentFacet.kt`, `ide/ReviewSheet.kt` | Inline error/notice text |
| `HyleChoiceCard` / `HyleChoiceGroup` | `OnboardingScreen.kt`, `rooms/ModelsRoom.kt`, `rooms/SettingsRoom.kt` (on-device vs cloud) | Hand-built radio cards |
| `HyleCardTone` on `HyleCard` | `develop/DevelopRoom.kt:~327`, `rooms/*` | Local dashed/warning card wrappers |
| `HyleTree` density/trailing/annotated/dimmed | `rooms/GitBrowseTree.kt`, `rooms/TreeRoom.kt` | Fixed 44 dp rows, no trailing slot |
| `HyleContextMenu` keycaps/density | `rooms/GitBrowseTree.kt`, `rooms/TreeRoom.kt:~462`, `rooms/ConversationCardMenu.kt` | Menus with no shortcut hint |
| `HyleSlashTabBar` pointer/height | `rooms/ChatsRoom.kt`, `rooms/SettingsRoom.kt` | (opt-in params only) |
| `HyleSegmentedToggle` height/pointer/container | `rooms/SettingsRoom.kt`, `rooms/ChatsRoom.kt` | (opt-in params only) |
| `HyleTabStrip` | `develop/DevelopRoom.kt` (tab row), `develop/TerminalFacet.kt` (sessions) | `HyleTabBar` where overflow or many tabs matter |
| `HyleSwipeActionRow`, `HyleGestureGuard` | `components/ConversationRow.kt`, `rooms/ChatsRoom.kt`, `MessageGestures.kt` | Hand-rolled swipe handling |
| `HyleInlineNameRow` | `rooms/GitBrowseTree.kt` (new file / rename) | Dialog-based naming |
| `HyleSplitPane`, `HylePaneFrame` | `spatial/CenterTabLayout.kt`, `layout/DisplayLocals.kt` (docked) | Single-pane layout on docked displays |
| `HyleMatchText` | `components/CommandPalette.kt`, `domain/workspace/fuzzy/QuickOpenIndex.kt` consumers | Plain result labels |
| `HyleWrapGutter` | `codelens/CodeLensScreen.kt`, `loops/FullScreenTextEditor.kt` | Gutter that miscounts wrapped lines |
| `HyleStepper`, `HyleLadderStepper` | `develop/AgentFacet.kt:~126` (step cap uses two `WireButton`s), `theme/ThemePicker.kt` | `WireButton("-")` / `("+")` pairs |
| `HyleCodeTextSize` | `codelens/CodeLensScreen.kt`, `loops/FullScreenTextEditor.kt` | Ad-hoc sp values |
| `HyleDensity`, `LocalHyleDensity` | `layout/DisplayLocals.kt` provides POINTER when docked | n/a (provider) |
| `HyleRoles`, `LocalHyleRoles` | `theme/Theme.kt` provides roles beside `LocalHyleColors` | n/a (provider) |
| `HyleMark`, `hyleGlow`, `hyleStatusPulse` | used through the components above; direct use in `components/*` | Local glyph drawing |

## 2. Default-flip candidates (OWNER APPROVAL REQUIRED, nothing flipped)

Each is a one-line change in Hyle or at the core call site. The safe default shipped in every case
is "unchanged look".

1. **`HyleButton` default style CLASSIC to FIELD** (plan Q4). Flip after seeing the probe's
   "Atoms B" side-by-side. Check core's disabled-button sites first (`LoopPackageImportDialog.kt`,
   `LoopToolUi.kt`): FIELD uses the stronger dashed disabled look.
2. **`HyleSlashTabBar.showPointerOnSelected` false to true.** The pointer glyph on the selected tab is
   the colour-blind-safe cue; false only keeps today's look. The probe's "Layout B" shows both.
3. **`HyleSegmentedToggle.height` 36 dp to 48 dp.** 36 dp fails the 48 dp touch rule on phones; kept
   only to leave shipped screens unchanged. Raising it touches every caller's layout.
4. **Slope flip** (plan Q2): `HyleSeam.SLOPE` 0.2714 to `HyleSlope.SHARED` 0.2. Pass `seamSlope =
   HyleSlope.SHARED` per call site to try it; a test pins the old constant so a flip is a deliberate diff.
5. Not a default flip but needs a decision: light `HyleRoles` values are PROPOSED (Q1, Q7); the status
   words text in `docs/PROPOSAL-status-words.md` (Q12); FOCUS vs FOCUSED PANE (Q6).
6. `HyleMark` 9.5 sp micro label (Q9): until answered only 10/11/12 are used.

## 3. Consumer-breaking notes for the adoption PRs

- `Provenance` (sealed) gained `Network`: exhaustive `when` over it needs a branch. `Provenance.all`
  is unchanged.
- `HyleFieldColorRole` gained `WATCHED`: exhaustive `when` needs a branch.
- `HyleCard` gained `tone` before the trailing `content` lambda: pass `content` as a trailing lambda.
- `HyleTreeItem` / `HyleTreeRow` / `HyleFieldDecision` are data classes that gained trailing
  defaulted fields: `copy` and destructuring only.

## 4. Owner-verified device checklist

Everything below is NEEDS-DEVICE-VALIDATION. The JVM gate and the Robolectric render smoke prove only
that code composes and that the pure logic (state tables, geometry, key maps) is right. Use the probe
home (`hyle-probe`): each screen is reachable from the index, with theme, density, font scale
100/150/200, reduced motion and RTL toggles at the top.

- [ ] Light theme: every light role is PROPOSED. Read each screen in light; judge contrast by eye.
- [ ] Glow and status pulse feel and cost on OLED; reduced motion makes them static.
- [ ] Mark legibility at 10 dp; greyscale: every state still readable by glyph and word.
- [ ] Buttons: CLASSIC vs FIELD, press feel, disabled reason; focus ring and tick geometry.
- [ ] Field: IME with leading/trailing slots, focus glow, typed-confirm gate, error state.
- [ ] Soft keys: modifier NEXT / LOCK, hold-to-repeat cadence, haptics, hardware keyboard.
- [ ] Confirm dialog: blur scrim, Back goes to the safe answer, focus restore, IME with typed gate, docked side-by-side.
- [ ] Snackbar placement above the IME and gesture bar; timeouts (8 s with action, 4 s without).
- [ ] Banner: ERROR is announced assertively by TalkBack.
- [ ] Tree: long-press vs swipe, keycaps with a hardware keyboard, row toggles folders.
- [ ] Tab strip: no cut tab at 98 dp; one tab at 1.5x font and above; MORE flag; rail in landscape.
- [ ] Swipe row: swipe against the system back inset under real gesture navigation; threshold commit at 40%.
- [ ] Name row: IME Done commits; error line shows glyph and word.
- [ ] Split pane: drag, double-click equalise, arrows, F6, on a docked 5120 x 1440 display; 4 panes.
- [ ] Match text underline thickness (platform underline, not the design's 2 px); wrap gutter at 200% font.
- [ ] Stepper: dead-end word MIN / MAX / FIXED, Up/Down/Page keys.
- [ ] RTL: mirrored layouts for tab strip, swipe sides, split pane, gutter.
- [ ] TalkBack phrasing for every screen: compare to the exact spoken line the probe prints.
- [ ] Font scale 200% with the real system setting (the probe's scale is only a simulation).
