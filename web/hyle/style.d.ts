/** What an element extends. On a server there is no HTMLElement: the file still loads there, and the elements start in the browser. */
export declare const Base: typeof HTMLElement;
/** Every word Hyle says by itself. Set your own before or after the page is up: `Object.assign(words, { needed: 'Requis' })`. */
export declare const words: {
    local: string;
    cloud: string;
    open: string;
    dead: string;
    needed: string;
    select: string;
    choose: string;
    yes: string;
    no: string;
    dark: string;
    light: string;
    toLight: string;
    toDark: string;
    system: string;
    loading: string;
    stalled: string;
    failed: string;
    whole: string;
};
/** The gradients, named hy-body, hy-lit and hy-on. A column is drawn turned, so its own are turned back. */
export declare const fills: (id?: string) => string;
/** Points every fill at one theme's gradients. */
export declare const filled: (id: string) => [string, string][];
/** One stylesheet for every element here. Colours are roles (--hy-*) from tokens/theme.json, never values. */
export declare const css: string;
/** Puts a stylesheet of Hyle's own on the page under a name, changes it, or with null takes it off. A page whose rules allow no <style> gets it another way. */
export declare function dress(id: string, text: string | null, first?: boolean): void;
/** Adds the stylesheet and the shared fills: once to the page, and once to each shadow root a control is put in. */
export declare function wear(at?: Node): void;
/** Nothing should move here: the person asked for less motion, or the theme's species holds still. */
export declare const still: (el?: Element) => boolean;
export declare function define(name: string, c: CustomElementConstructor): void;
