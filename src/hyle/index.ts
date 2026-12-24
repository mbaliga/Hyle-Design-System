/**
 * Hyle on the web, the current parts: capsule, cells, light, loaders, voice, theme.
 * Plain custom elements with no dependencies. They read roles (--hy-*) from build/web/themes.css.
 */
export { HyCells } from './cells.js';
export { HyCapsule, HySelect, HySwitch, confirmSheet } from './capsule.js';
export { HyLight } from './light.js';
export { HyMitosis, HySubsurface } from './loaders.js';
export type { Region } from './loaders.js';
export { HyTheme, setMode, getMode, setAccent, wearTheme, themeRoles } from './theme.js';
export { grow, faults, onto, SPECIES, HYLE, LIGHTS, OWN } from './theming.js';
export type { Theme, Species, Grown, Verdict, Change } from './theming.js';
export type { Mode } from './theme.js';
export { voice, events, render, setSound, soundOn, setTouch, touchOn } from './voice.js';
export { accentRamp, contrast, apart, seenAs, VISION } from './colour.js';
export { gene, fnv, mulberry } from './gene.js';
export { tissue, frame, neck, cellPath } from './membrane.js';
export type { Shape } from './membrane.js';
export { act, ACTS } from './acts.js';
export type { Act } from './acts.js';
