/**
 * Themes. A theme is seven plain choices in a flat JSON file; everything else is worked out from them, the same way on
 * the web and on Android. What makes it Hyle is not a choice: the square and round rule, seams that belong to two
 * names, a form for every state, the four lights that carry meaning, and words that can be read.
 * No DOM here. `wearTheme` in theme.ts puts a grown theme on a page or on a part of one.
 */
export type Species = 'glass' | 'instrument' | 'paper' | 'glance' | 'plate';
export interface Theme {
    name: string;
    /** Which of the five bodies this surface has: how far seams lean, how much may move, which grounds it stands on. */
    species: Species;
    /** Press this. Any colour; moved if it could be mistaken for one of the four lights. */
    accent: string;
    /** What the neutrals are made of. A colour whose hue tints them. Leave it out for Hyle's own silicon. */
    matter?: string;
    /** Height of a control, 40 to 64. */
    size?: number;
    /** Typeface for the interface, as CSS writes a font family. Android looks the first name up. */
    face?: string;
    /** Whose tissue this is: the same names under another organism get other seams. One per app. */
    organism?: string;
}
/** A theme as it comes out of a JSON file, where `species` is only known to be text. It is checked when it is worn. */
export type ThemeFile = Omit<Partial<Theme>, 'species'> & {
    species?: string;
};
/** `moves`: 3 the whole field, 2 a loop, 1 one transition, 0 still. `lift`: how far below white the light ground stands. */
export declare const SPECIES: Record<Species, {
    lean: number;
    moves: number;
    grounds: 'both' | 'dark' | 'void';
    lift: number;
}>;
export declare const HYLE: Theme;
/** They say where a thing came from, that it needs you, that it is on. No theme changes them. */
export declare const LIGHTS: {
    readonly local: "#ccec75";
    readonly cloud: "#3ed4ff";
    readonly signal: "#ff5c20";
    readonly ok: "#30a568";
};
type Roles = Record<string, string>;
/** Hyle's own values from tokens/theme.json. scripts/test-hyle.mjs fails if the two drift apart. */
export declare const OWN: Record<'dark' | 'light', Roles>;
export interface Change {
    what: string;
    from: string;
    to: string;
    why: string;
}
export interface Grown {
    theme: Required<Omit<Theme, 'matter' | 'face'>> & Pick<Theme, 'matter' | 'face'>;
    dark: Roles;
    light: Roles;
    lean: number;
    moves: number;
    changes: Change[];
}
export type Verdict = {
    ok: true;
    grown: Grown;
} | {
    ok: false;
    problems: string[];
};
/** A colour with alpha, as it looks on a ground. */
export declare const onto: (h: string, ground: string) => string;
/** What is wrong with a theme before anything is grown from it. Empty when it can be tried. */
export declare function faults(t: ThemeFile): string[];
/** Everything a theme decides, or why it cannot be worn. */
export declare function grow(raw: ThemeFile): Verdict;
export {};
