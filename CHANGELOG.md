# Changelog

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
