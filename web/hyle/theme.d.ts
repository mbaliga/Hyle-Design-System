import { type Grown, type ThemeFile, type Verdict } from './theming.js';
import { Base } from './style.js';
export type Mode = 'light' | 'dark' | 'auto';
/** The theme in force, set as data-theme on the root. Fires hy-theme on the document. */
export declare function setMode(m: Mode, keep?: boolean): void;
export declare const getMode: () => Mode;
/** Any accent: its lit and shaded edges, words on it, and words in it are worked out so they stay readable. */
export declare function setAccent(hex: string | null): void;
/** A grown theme as custom properties, for one ground. */
export declare function themeRoles(g: Grown, th: 'dark' | 'light', id?: string): string;
/**
 * Put a theme on the page, or on one part of it. A theme that cannot be worn changes nothing and says why.
 * `wearTheme(null)` takes it off again. Parts can wear their own theme inside a page that wears another.
 */
export declare function wearTheme(theme: ThemeFile | null, on?: HTMLElement): Verdict | null;
/** <hy-theme>: a capsule with the sun or the moon, and a clock that runs while the system decides.
 * The two are fused because one drives the other: the neck is full while Auto sets the switch, and draws thin once a
 * hand has. */
export declare class HyTheme extends Base {
    private turns;
    private hold;
    private raf;
    private paint?;
    private kept;
    disconnectedCallback(): void;
    connectedCallback(): void;
    private fuse;
}
