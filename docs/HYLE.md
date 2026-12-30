# Hyle, written down

One law: **state is shown by how a thing behaves, never said in words.** Every state also has
accessible text, because a screen reader cannot see behaviour.

This file is the contract. Where it and a component disagree, one of them has a bug.
See it working: `page/built/index.html` (built from `page/` by `node scripts/build-page.mjs`).

## Colour

One source, `tokens/color.json`. `tokens/theme.json` says which colour each role reads, dark and light.

| Name | Hex | Says | Form that goes with it |
|---|---|---|---|
| Oxide violet | `#8E7BFF`, lit `#A593FF`, shaded `#7867E6` | press this | a filled cell, lit from the upper left |
| Radium | `#CCEC75` | made on this device | a solid disc |
| Alien | `#3ED4FF` | came from elsewhere | a ring |
| Carnelian | `#FF5C20` | needs you, or gone | a broken ring, "!", an open membrane, a husk |
| Olivine | `#30A568` | on, valid | a tick, an upright pill |

Neutrals: Black silicon `#07070A` (dark ground), Wafer, Die, Pad, Scribe, Silicon, Silica, White (light
ground). Void `#000000` is for pixels that are off.

- The form comes first. Any of these must still read in greyscale.
- Violet is never flat where it fills a shape: on dark it has a bright top, its own colour where the words sit, and a deep
  foot. On light it is the deeper violet `#5B45D6` with white words, because the pale one cannot stand on white (3.3:1).
- Radium lights an edge or a number for one reason only: made here. A violet shape whose work runs on this device has a
  radium edge (`data-where="local"`, `--hy-local-rim`), and a number counted on this device is radium (`--hy-local-ink`).
  Dark only. On light the edge is clear and the number is a dark olive, because light cannot glow on white.
- On a light ground radium and alien sit inside a dark mark. Alone on white they are 1.3:1 and 1.7:1.
- Words reach 4.5:1, the edge of a field's badge 3:1, every pair of colours stays 10 apart (OKLab x100) in ordinary, protan and
  deutan vision. `npm run tokens:check` fails otherwise.
- An accent can be changed. Its lit, shaded and word forms are worked out from it (`setAccent`,
  `deriveRamp`). Radium, alien, carnelian and olivine never change with it.

## The state table

Every change has an onset (starts within 100ms, lasts 120ms at most), a sustain on the cheapest loop that
carries it, and a 300ms release. Weight is shown by size and a long tail, never by a late start.

| State | Form | Sustain | Event | Accessible text |
|---|---|---|---|---|
| At rest | the thing itself | none, no frames drawn | | |
| Working here | disc; the cell divides in two | 2.4s breath, light under the surface | `work-begins`, `work-deepens` | busy |
| Working elsewhere | ring; the cell divides in two | the same, in alien | `leaves-device` | busy, name the place |
| Needs you | broken ring, membrane open | none | `needs-you` | say what is needed |
| Done | whole again | none | `done` | done |
| Failed | "!" on a field; a husk in a loader | none | `failed` | say what failed |
| Not here yet | cells dividing into the coming layout | one division per finished stage | `cell-divides` | busy |
| Stalled | the cell goes still, dashed | none | `needs-you` | stalled, press to try again |
| Asleep | dashed outline, no body | none | | unavailable |

Use the lowest rung that carries it: form, then one short transition, then a loop on the thing itself, then
the whole field.

## Controls

These are the current ones. Anything slanted, the cap switch, the Well toggle and `hy-button`, `hy-chip`,
`hy-input`, `hy-toggle` are retired.

| Need | Android | Web |
|---|---|---|
| Text field | `HyleField` | `<hy-capsule>` |
| Choose from a list | `HyleDropdownField` | `<hy-select>` |
| On or off | `HyleToggleRow`, `HyleDiscToggle` | `<hy-switch>` |
| A button | `HyleCellButton`, with an `act` | `<hy-cells>`, with `data-act` |
| Actions together | `HyleCellGroup` | `<hy-cells>` |
| One of several, any of several | `HyleCellChoice`, `HyleCellSwitches` | `<hy-cells choice>` |
| A button that opens into choices | `HyleCellMenuButton` | `data-form="more"` |
| Sections of a room | `HyleWordTabs` | plain links, chosen one violet and underlined |
| Where it came from | `HyleProvenanceMark` | `<hy-light>` |
| Not here yet | to build | `<hy-mitosis>` |
| Places for things, full or empty | to build | `tray()` |
| Here, working | to build | `<hy-subsurface>` |
| Light and dark | `HyleThemeSwitch` | `<hy-theme>` |
| Are you sure | `HyleConfirmDialog` | `confirmSheet()` |

`HylePill` and `HyleChoicePill` are the older Android buttons. They stay for the apps that use them; new work uses the
cells. The shapes come from one place, `src/hyle`: `scripts/build-vectors.mjs` writes their points, and
`HyleTissueTest` fails if Android draws any of them differently.

**Capsule.** A full pill with a badge on the left: dot, violet asterisk when it must be filled, "!" when
wrong, tick when right, a short bar when it cannot be used. Light floods out of the badge like a lamp coming
on (640ms) and drains back. The tick and its light stay violet until you leave the field, then turn green.
The focus ring shows for the keyboard only.

**Switch.** The disc's colour changes at once; only the pill turns, clockwise for on, back for off. Off is
grey, or carnelian when off is itself a bad outcome.

**Square and round.** Square holds a thing: a state, an action, a menu. A capsule holds a value: every field, every
switch, and one or any of several. `<hy-cells choice>` is a capsule unless it says `shape="square"`, which a control
over states should.

**Groups.** The outside is one hard shape and is the same for every name. Only the seams inside are irregular, and a
seam belongs to the two names beside it, so neighbours lock together and a group looks the same wherever it appears.
Seams come from a hash of the organism and the two names (FNV-1a into mulberry32), never from position, time or chance.
Height 48 (64 large), gap 2 and where the name sits are fixed. Test vectors are in `scripts/test-hyle.mjs`; a port that
disagrees with them is wrong.

The chosen tile is filled with the accent, lit from above, and its name is set in the ground colour, 4.5:1 or
better for any accent. Nothing is underlined and nothing swells. The fill is found by lightness alone. Screen readers get
`aria-checked` or `aria-pressed`.

**Acts.** A button on its own can carry a verb, `data-act`. One rule makes every shape: **the square is the thing, the
round part is what happens to it.** Only straight lines and arcs. It shows before the press and moves on the press, 300ms
in all, no further than a quarter of the height, before any work starts. Never use a shape for a different verb.

| Act | The square | The round part | For |
|---|---|---|---|
| `send` | what goes | its right end, the way it leaves | publish, send, file |
| `back` | what returns | its left end, the way it comes back | undo, return |
| `copy` | two of them | the corner of the second, where it steps out | duplicate |
| `join` | two of them | an end that fits the other's hollow | merge, combine |
| `reduce` | all of it | the small end it runs down to | summarise, compress |
| `find` | the handle | the lens | search |
| `share` | what is shared | one outlet for each way out; they become the menu | any menu |
| `keep` | what holds | a disc held inside | save, lock |
| `remove` | what stays | a disc bitten out of it | delete, clear |

**In a form, by keyboard, and read aloud.** A choice, a select and a switch go with their form like the plain ones: `name`,
`required`, `disabled`, a reset, and a tile's `value` in place of its words. Something needed and empty is shown where it
is, and the first one takes focus. Arrows move a choice, a select and a menu; Home and End go to the ends; Escape leaves
things as they were. A screen reader hears each option of a select as it passes. Words, options and `disabled` can change
at any time and the shape follows. An address being typed is not called wrong until the field is left.

They come in opposites: send and back, copy and join, keep and remove, reduce and share. Filled is the one thing to do,
dashed is asleep, a disc or ring beside the word says where the work will run.

**When controls join.** Fuse two controls when one sets the other, or when one came out of the other. Keep them apart when
each works alone. The join is a neck, never a shared outline, and each part keeps its own name and its own 44 of touch.

- Light and dark with Auto: Auto sets the switch. The neck is full while Auto is on, and thins to a thread once a hand has
  set it.
- A button and the menu that came out of it: joined for as long as the menu is open.
- Sound stands apart from light and dark. File it stands apart from Clear: nothing is ever fused to a control that destroys.

## Loading

`<hy-mitosis>` is for a thing that is not here yet. Nothing is drawn before 80ms and nothing divides before
300ms, so a quick load shows no loader. Content never waits for the animation. A stalled region goes still, a
failed one dies, and a press grows it back. `<hy-subsurface>` (light alone, so the page says "busy" itself) is for a thing that is here while work goes on
in it: an eighth of the size, at most 20 draws a second. At rest both draw nothing. With reduced motion both
hold one still frame.

## Nothing to show

| Screen | Form | The way out |
|---|---|---|
| One part failed | its cell dies, the rest of the screen stays | press the husk and it grows back |
| The whole screen failed | one dead cell with a carnelian point, or the picture for that place | one filled button that says the way out |
| Empty | the places its things will go, `tray(names, cols, w, h)` | the first empty place is the button |
| Waiting | cells growing into the layout that is coming | none needed; a stalled cell asks |

Say what happened in one short line and nothing else. Never use a whole-screen picture for one failed part, and never
show an empty tray while things may still arrive: that is waiting. In a tray the walls lean by the names beside them and
rows are staggered, so three walls meet and never four. A full place keeps the shape it had when it was empty.

Five places can have a picture: failed, offline, nothing found, no permission and picture missing. `page/pictures/README.md`
says how each is named and framed. A place without one shows the dead cell.

`samples/field-notes.json` is twelve notes for screens and tests. The insects are real; the places, dates and counts
are made up. Use the last three to break a layout: a long name, a blank note, and a picture that will not load.

## Sound and touch

Thirteen events in `voice/hyle.registry.json`, in HAfx's own registry format, so HAfx Studio, Android and the
web read one file. `node scripts/build-voice.mjs` writes it. The materials are glass, metal, stone, sand and
ferrofluid. The cloud is the same strike with a distant tail. A strike is under 120ms; only `done` and
`leaves-device` ring on. Sound is off until someone turns it on.

## Species

One set of rules, five bodies. A species belongs to a surface, not to an app.

| | Glass | Instrument | Paper | Glance | Plate |
|---|---|---|---|---|---|
| Where | app screens | tools you operate | reading, writing | a wrist, a widget | posters, sites, decks |
| Ground | black silicon or white | black silicon | the page | void | black silicon |
| Seams lean | 55% | 20% | 0 to 10% | none, one cell | none, one cell |
| Moves up to | the whole field | a loop | one transition | one transition | still |

Clackpad, Animalcules and Runout are relatives, outside Hyle.

## Themes

A theme is a species and a few choices, in a flat JSON file. Everything else is grown from it, by the same steps on the
web (`src/hyle/theming.ts`) and on Android (`HyleTheme.kt`). Four are in `themes/`: Hyle, Brine, Loam and Orchid.

| It says | It decides | If left out |
|---|---|---|
| `species` | how far seams lean, how much may move, the grounds, from the table above | must be said |
| `accent` | press this: its light from above, its word form, its deeper form on light, and what reads on it | must be said |
| `matter` | the hue of every neutral, by the same lightness steps as Hyle's own | Hyle's silicon |
| `size` | the height of a control, 40 to 64; on Android a cell is never drawn under 48 | 48 |
| `face` | the typeface of the interface | the page's own |
| `organism` | whose seams these are, one word per app | `hyle` |

**Not a theme's to change:** the square and round rule, seams that belong to two names, a form for every state, the four
lights (radium, alien, carnelian, olivine) and the acts.

**Corrected.** Words are moved in lightness until they reach 4.5:1 on every surface, edges until 3:1. An accent closer than
10 to one of the four lights, in ordinary or red-green sight, moves to the nearest colour that is not. Each correction is
reported with its reason.

**Refused.** When no colour near the accent can be told from the lights, or the file says something else wrong, the theme is
not worn, the old one stays, and the answer says why in plain words.

- Web: `wearTheme(theme)` for the page, `wearTheme(theme, element)` for one part of it, `wearTheme(null)` to take it off.
- Android: `HyleTheme.read(json)`, then `HyleWear(theme) { }` round a screen or a part of one. The app ships its own fonts.
- `setAccent` stays as the quick way to try one colour. It keeps words readable and does not check the lights.

## Type

Deco signs, Print reads, Grotesk is the interface. Only Deco is an original drawing today; the rest are
stand-ins until theirs are drawn, and no page may present them as finished.

## Not checked on a device

Everything on Android here is compiled, tested and drawn on a build machine only. The touch patterns have been felt on no phone.
