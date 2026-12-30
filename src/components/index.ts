/**
 * The older Lit elements: material layers, displays and the tactile samples, with the current controls beside them.
 * An app that only wants the current controls imports 'hyle-design-system' instead, which needs nothing else.
 *
 *   import 'hyle-design-system/hyle.css';
 *   import 'hyle-design-system/samples';     needs lit, chroma-js and iwanthue installed
 *
 * Core law: state is SHOWN by material behavior, never SAID by language.
 */

// — The current controls: capsule, cells, light, loaders, voice, theme —
export * from '../hyle/index.js';

// — Material layer —
export { HyField } from './field/hy-field.js';
export type { HyFieldState } from './field/hy-field.js';
export { HyPane } from './pane/hy-pane.js';
export type { HyPaneDock } from './pane/hy-pane.js';
export { HyPulse } from './pulse/hy-pulse.js';
export type { HyPulseState } from './pulse/hy-pulse.js';

// — Tactile controls (extracted verbatim from the Tactile Kit) —
export { HyKnob } from './knob/hy-knob.js';
export type { HyKnobVariant } from './knob/hy-knob.js';
export { HyFader } from './fader/hy-fader.js';
export { HyToggle } from './toggle/hy-toggle.js';
export type { HyToggleVariant } from './toggle/hy-toggle.js';
export { HyMeter } from './meter/hy-meter.js';
export { HyVu } from './meter/hy-vu.js';
export { HyScrollWheel } from './scroll-wheel/hy-scroll-wheel.js';
export { HySlider } from './slider/hy-slider.js';
export type { HySliderVariant } from './slider/hy-slider.js';
export { HyTransport } from './transport/hy-transport.js';
export { HyKey } from './key/hy-key.js';
export type { HyKeyVariant } from './key/hy-key.js';
export { HyJoystick } from './joystick/hy-joystick.js';
export { HyDial } from './dial/hy-dial.js';

// — Displays & surfaces —
export { HyWaveform } from './waveform/hy-waveform.js';
export { HyScreen } from './screen/hy-screen.js';
export { HyDisplay } from './display/hy-display.js';
export { HyDigitalDisplay } from './digital-display/hy-digital-display.js';
export type { HyDigitalDisplayVariant } from './digital-display/hy-digital-display.js';
export { HyMiniDisplay } from './mini-display/hy-mini-display.js';
export type { HyMiniDisplayKind } from './mini-display/hy-mini-display.js';
export { HyGrille, HyJack } from './surface/hy-surface.js';

// — Controls —
export { HyChip } from './chip/hy-chip.js';
export { HyButton } from './button/hy-button.js';
export type { HyButtonVariant, HyButtonSize } from './button/hy-button.js';
export { HyCrater } from './crater/hy-crater.js';
export type { HyCraterVariant, HyCraterIcon } from './crater/hy-crater.js';
export { HyInput } from './input/hy-input.js';
export type { HyInputSize } from './input/hy-input.js';

// — Surfaces —
export { HyCard } from './card/hy-card.js';
export type { HyCardElevation } from './card/hy-card.js';

// — Colour (the kit's 3D THREE.js picker, verbatim) —
export { HyColorPicker } from './color-picker/hy-color-picker.js';

// — Iconography —
export { HyIcon } from './icon/hy-icon.js';
export { ICONS, ICON_NAMES } from './icon/icons.js';
export type { HyIconName } from './icon/icons.js';

// — Theming (user-selectable accent + iwanthue supporting palette) —
export { createTheme, applyTheme, randomAccent } from '../theme/theme.js';
// `Theme` is the theme file's type, from ../hyle. The older generated palette keeps its own name.
export type { Theme as Palette, ThemeOptions as PaletteOptions } from '../theme/theme.js';
