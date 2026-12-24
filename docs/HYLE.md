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
- Violet is never flat on a press: it runs from lit to shaded, so it has a direction like everything else.
- On a light ground radium and alien sit inside a dark mark. Alone on white they are 1.3:1 and 1.7:1.
- Words reach 4.5:1, edges 3:1, every pair of colours stays 10 apart (OKLab x100) in ordinary, protan and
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
| Buttons, groups, one of several | `HylePill`, `HyleChoicePill` (older look, `<hy-cells>` still to port) | `<hy-cells>` |
| Sections of a room | `HyleWordTabs` | plain links, chosen one violet and underlined |
| Where it came from | `HyleProvenanceMark` | `<hy-light>` |
| Not here yet | to build | `<hy-mitosis>` |
| Here, working | to build | `<hy-subsurface>` |
| Light and dark | to build | `<hy-theme>` |
| Are you sure | `HyleConfirmDialog` | `confirmSheet()` |

**Capsule.** A full pill with a badge on the left: dot, violet asterisk when it must be filled, "!" when
wrong, tick when right, a short bar when it cannot be used. Light floods out of the badge like a lamp coming
on (640ms) and drains back. The tick and its light stay violet until you leave the field, then turn green.
The focus ring shows for the keyboard only.

**Switch.** The disc's colour changes at once; only the pill turns, clockwise for on, back for off. Off is
grey, or carnelian when off is itself a bad outcome.

**Cells.** The shape comes from a hash of the organism and the name (FNV-1a into mulberry32), never from
position, time or chance. Every side is straight and every corner soft. Corners vary by 55% for a cell alone,
falling to 20% from four in a row. Height 48 (64 large), gap 3 and where the name sits are fixed. Filled is the
one thing to do, dashed is asleep, a disc or ring says where the work will run. Test vectors are in
`scripts/test-hyle.mjs`; a port that disagrees with them is wrong.

**Groups.** Each option is its own tile, and a shared wall belongs to the two names beside it. The chosen name turns
violet and underlined, with no box round it; its tile grows taller and pushes its neighbours aside, so it can be found
without colour. Two chosen neighbours close the gap between them.

**Acts.** A button on its own can carry a verb, `data-act`. Its body shows the act before the press and carries it out
on the press, 420ms in all, before any work starts. Never use a body for a different verb.

| Act | At rest | Pressed | For |
|---|---|---|---|
| `send` | a blunt point on the right | goes out | publish, send, file |
| `back` | a blunt point on the left | goes back | undo, return |
| `copy` | a twin stands behind | the twin walks off | duplicate |
| `join` | two bodies, one waist | the waist closes | merge, combine |
| `reduce` | tall to short | draws in | summarise, compress |
| `find` | a lens with a handle | the light looks along it | search |
| `share` | one bud for each way it holds | the buds become the choices | any menu |
| `keep` | a second wall round the first | the wall closes on it | save, lock |
| `remove` | a piece already coming loose | it comes apart | delete, clear |

## Loading

`<hy-mitosis>` is for a thing that is not here yet. Nothing is drawn before 80ms and nothing divides before
300ms, so a quick load shows no loader. Content never waits for the animation. A stalled region goes still, a
failed one dies, and a press grows it back. `<hy-subsurface>` is for a thing that is here while work goes on
in it: an eighth of the size, at most 20 draws a second. At rest both draw nothing. With reduced motion both
hold one still frame.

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
| Cells vary | 55% to 20% | 20% | 0 to 10% | 55%, one cell | 55%, one cell |
| Moves up to | the whole field | a loop | one transition | one transition | still |

Clackpad, Animalcules and Runout are relatives, outside Hyle.

## Type

Deco signs, Print reads, Grotesk is the interface. Only Deco is an original drawing today; the rest are
stand-ins until theirs are drawn, and no page may present them as finished.

## Not checked on a device

Everything on Android here is compiled and unit-tested only. The touch patterns have been felt on no phone.
