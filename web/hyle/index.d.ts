/**
 * Hyle on the web, the current parts: capsule, cells, light, loaders, voice, theme.
 * Plain custom elements with no dependencies. It loads on a server too, where it does nothing. They read roles (--hy-*) from hyle.css.
 */
export { HyCells } from './cells.js';
export { HyCapsule, HySelect, HySwitch, confirmSheet } from './capsule.js';
export { words } from './style.js';
export { HyLight } from './light.js';
export { HyMitosis, HySubsurface } from './loaders.js';
export type { Region } from './loaders.js';
export { HyTheme, setMode, getMode, setAccent, wearTheme, themeRoles } from './theme.js';
export { grow, faults, onto, SPECIES, HYLE, LIGHTS, OWN } from './theming.js';
export type { Theme, ThemeFile, Species, Grown, Verdict, Change } from './theming.js';
export type { Mode } from './theme.js';
export { voice, events, render, setSound, soundOn, setTouch, touchOn } from './voice.js';
export { accentRamp, contrast, apart, seenAs, VISION } from './colour.js';
export { gene, fnv, mulberry } from './gene.js';
export { tissue, frame, neck, cellPath, tray } from './membrane.js';
export type { Shape } from './membrane.js';
export { act, ACTS } from './acts.js';
export type { Act } from './acts.js';
import type { HyCells } from './cells.js';
import type { HyCapsule, HySelect, HySwitch } from './capsule.js';
import type { HyLight } from './light.js';
import type { HyMitosis, HySubsurface } from './loaders.js';
import type { HyTheme, Mode } from './theme.js';
declare global {
    interface HTMLElementTagNameMap {
        'hy-cells': HyCells;
        'hy-capsule': HyCapsule;
        'hy-select': HySelect;
        'hy-switch': HySwitch;
        'hy-light': HyLight;
        'hy-mitosis': HyMitosis;
        'hy-subsurface': HySubsurface;
        'hy-theme': HyTheme;
    }
    interface HTMLElementEventMap {
        'hy-change': CustomEvent<{
            value: string;
            label: string;
            on?: boolean;
        }>;
        'hy-pick': CustomEvent<{
            value: string;
            label: string;
        }>;
        'hy-retry': CustomEvent<{
            id: string;
        }>;
        'hy-whole': CustomEvent<null>;
    }
    interface DocumentEventMap {
        'hy-theme': CustomEvent<{
            mode: Mode;
            theme: 'dark' | 'light';
        } | null>;
    }
}
