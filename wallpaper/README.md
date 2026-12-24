# Hyle Worlds

A live wallpaper: fourteen dystopias, drawn in code, that move slowly and then rest. Each has one
light, one thing half seen, and air you can't see the end of.

| World | What it is | Its own colours |
| --- | --- | --- |
| Bowl | A coffered dome with one round of open sky | Bone |
| Helix | A cage hung in a shaft, and a light far below | Violet |
| Towers | A curfew city, with something parked across the sky | Dust |
| Arch | A broken gate in black water, and tall shapes on the far side | Dusk |
| Ruins | A broken colonnade, and the figure it was built for | Ember |
| Planet | A field of identical markers under an endless eclipse | Alien |
| Spiral | Walls wound around a pit, and a light down in it | Radium |
| Strands | Columns that hang and move like cloth | Violet |
| Terraces | Black flooded steps up to a door left open | Dust |
| Pillars | A drowned, vaulted hall with a lamp far off | Ember |
| Ridge | Night dunes, one lantern, and the ribs of something huge | Nocturne |
| Rows | Block after block, and an eye on a mast that keeps turning | Ember |
| Coil | A tower whose top nobody has seen, and lamps on the road | Dusk |
| Aperture | Door after door, and somebody standing in one of them | Alien |

Any world can wear any palette, or a custom stone, smog and light. Ember, Violet, Radium and Alien are
derived from the shared tokens (`Palette.kt`), so a change to a token changes the worlds.

## How a frame is made

The worlds are GLSL ES 3.00 in `src/main/assets/worlds`: `_head` + one world + `_tail` make one program,
and only the world on show is compiled.

1. **March.** A world that asks for it (`#define MIST`) also gets real mist: eight samples along each ray
   through drifting banks that light, shade and hide what stands in them. The scene is ray-marched at 0.30, 0.42 or 0.60 of the picture's size (Light, Balanced,
   Fine), with the pixel grid nudged a different way each frame.
2. **Resolve.** Those frames are joined into a picture kept at up to 1080 pixels across. In motion that is
   anti-aliasing; at rest the frames add up to a sharp still, whatever size they were drawn at.
3. **Present.** Tone, vignette, icon dim and a fixed sheet of grain, at the panel's own resolution.

A live wallpaper may not call `setFixedSize`, so the saving is made in step 1 rather than on the surface.

## Battery

`Pacer.kt` decides, and `PacerTest` holds it to it:

- **Calm** (default): drifts for eight seconds after the screen is shown or swiped, eases to a stop,
  sharpens for 24 frames, then the thread sleeps. Nothing is drawn until the next wake.
- **Still**: draws for under three seconds, then sleeps.
- **Always**: drifts while the home screen is in view.
- Hidden: nothing is drawn and the world's clock stops, so it never jumps when you come back.
- Battery saver on, or the phone warm: Still, at the Light size.
- `Budget` starts small, climbs when there is room, and draws fewer pixels when a frame takes more than half its
  time slot. A long frame is followed by a rest, so the rest of the screen stays quick on a slow phone.

## Build

```bash
./gradlew :wallpaper:testDebugUnitTest :wallpaper:assembleSideload
```

The `sideload` build is minified like a release but has its own ID (`…worlds.test`) and a throwaway key
kept in this folder, so one test build installs over the last. CI builds it, runs every world on an
Android emulator (`ci/emulator.sh`) and keeps the pictures. Only `main` refreshes the public
`hyle-worlds-latest` download.

`field/form-world.*` is the July engine that these worlds grew out of. The design system's site still uses
it; the app no longer does.
